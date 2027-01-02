package upca.example.healthsolutions.ulsplus.ui.medicacao

import android.app.AlarmManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationManagerCompat
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.last
import kotlinx.coroutines.launch
import upca.example.healthsolutions.ulsplus.models.EstadoToma
import upca.example.healthsolutions.ulsplus.models.Medicacao
import upca.example.healthsolutions.ulsplus.repositories.TomaRepository
import java.util.Date

// ROADMAP M6.1 / M6.2: recebe o alarme, mostra a notificação e trata «Tomei» e «Adiar».
// Também volta a marcar os alarmes quando o telemóvel reinicia, muda a hora ou a app é atualizada.
class LembreteReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return   // sem sessão não há lembretes
        when (intent.action) {
            // ROADMAP M6.2/M6.3: reinício, mudança de hora/fuso e app atualizada
            Intent.ACTION_BOOT_COMPLETED, Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED, Intent.ACTION_MY_PACKAGE_REPLACED,
            AlarmManager.ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED -> {
                reagendarTudo(uid, context)
                Lembretes.verPrazosJa(context, uid)
            }
            else -> if (!Lembretes.eDaConta(intent, uid)) {
                // lembrete de outra conta que usou este telemóvel: não mostra e não volta a marcar
                intent.getStringExtra(Lembretes.EXTRA_ID)?.let { Lembretes.cancelar(context, it) }
                return
            }
        }
        when (intent.action) {
            Lembretes.ACAO_TOCAR -> {
                if (intent.getBooleanExtra("adiado", false)) {
                    mostrarAdiado(uid, context, intent)
                } else {
                    Lembretes.mostrarNotificacao(context, intent)
                    // ROADMAP M6.2: começa com o prazo mais curto; se o do utente for maior, o alarme volta a marcar-se
                    intent.getStringExtra(Lembretes.EXTRA_ID)?.let {
                        Lembretes.marcarPrazo(context, it, intent.getLongExtra(Lembretes.EXTRA_QUANDO, System.currentTimeMillis()), uid, 30)
                    }
                    // ROADMAP M6.3: atraso em relação à hora marcada (os adiados não contam)
                    registarPontualidade(context, intent.getLongExtra(Lembretes.EXTRA_QUANDO, -1L), System.currentTimeMillis())
                    Lembretes.agendar(context, Lembretes.medicacaoDoIntent(intent))
                }
            }
            Lembretes.ACAO_PRAZO -> verPrazos(uid, context, intent)
            Lembretes.ACAO_TOMEI -> {
                fecharNotificacao(context, intent)
                atualizarToma(uid, intent, mapOf(
                    "estado" to EstadoToma.tomada.name,
                    "confirmadaEm" to Timestamp(Date())
                ))
            }
            Lembretes.ACAO_ADIAR -> {
                if (!podeAdiar(intent.getIntExtra(Lembretes.EXTRA_ADIAMENTOS, 0))) return
                fecharNotificacao(context, intent)
                Lembretes.adiar(context, intent)
                atualizarToma(uid, intent, mapOf(
                    "estado" to EstadoToma.adiada.name,
                    "adiamentos" to FieldValue.increment(1)
                ))
            }
        }
    }

    // o adiado só aparece se a toma ainda não foi confirmada na app
    private fun mostrarAdiado(uid: String, context: Context, intent: Intent) {
        val quando = intent.getLongExtra(Lembretes.EXTRA_QUANDO, 0L)
        val pendente = goAsync()
        FirebaseFirestore.getInstance()
            .collection("users").document(uid).collection("tomas")
            .whereEqualTo("idMedicacao", intent.getStringExtra(Lembretes.EXTRA_ID))
            .get(Source.CACHE)
            .addOnCompleteListener { tarefa ->
                val tomas = if (tarefa.isSuccessful) tarefa.result.documents else emptyList()
                val tomada = tomas.any {
                    it.getTimestamp("dataHora")?.toDate()?.time == quando && it.getString("estado") == EstadoToma.tomada.name
                }
                if (!tomada) Lembretes.mostrarNotificacao(context, intent)
                pendente.finish()
            }
    }

    // ROADMAP M6.2 / M8.2: acabou o prazo. A toma por confirmar passa a «não confirmada» e o aviso
    // ao cuidador fica na fila; se ainda há outra dentro do prazo, marca o alarme para ela.
    private fun verPrazos(uid: String, context: Context, intent: Intent) {
        val quando = intent.getLongExtra(Lembretes.EXTRA_QUANDO, 0L)
        val pendente = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val vistos = TomaRepository(FirebaseFirestore.getInstance())
                    .fecharForaDoPrazo(uid, Date(), intent.getStringExtra(Lembretes.EXTRA_ID), if (quando > 0) Date(quando) else null)
                    .last().data ?: return@launch
                AvisosCuidador.pedir(context, uid, vistos.naoConfirmadas)
                vistos.proxima?.let { t ->
                    Lembretes.marcarPrazo(context, t.idMedicacao ?: return@let, t.dataHora!!.toDate().time, uid, vistos.prazoMinutos)
                }
            } finally {
                pendente.finish()
            }
        }
    }

    private fun fecharNotificacao(context: Context, intent: Intent) {
        val id = intent.getStringExtra(Lembretes.EXTRA_ID) ?: return
        NotificationManagerCompat.from(context).cancel(Lembretes.codigo(id))
    }

    // procura a toma desta medicação a esta hora em users/{uid}/tomas
    private fun atualizarToma(uid: String, intent: Intent, campos: Map<String, Any>) {
        val id = intent.getStringExtra(Lembretes.EXTRA_ID) ?: return
        val quando = intent.getLongExtra(Lembretes.EXTRA_QUANDO, 0L)
        val pendente = goAsync()
        FirebaseFirestore.getInstance()
            .collection("users").document(uid).collection("tomas")
            .whereEqualTo("idMedicacao", id)
            .get()
            .addOnSuccessListener { result ->
                // só mexe em tomas ainda por confirmar (evita confirmar duas vezes — ROADMAP M5.3)
                // «Tomei» depois do prazo também conta: a toma «não confirmada» passa a «tomada»
                val pendentes = setOf(EstadoToma.agendada.name, EstadoToma.notificada.name, EstadoToma.adiada.name) +
                    if (campos["estado"] == EstadoToma.tomada.name) setOf(EstadoToma.naoConfirmada.name) else emptySet()
                val doc = result.documents.firstOrNull { (it.getTimestamp("dataHora")?.toDate()?.time ?: -1L) == quando }
                if (doc != null) {
                    if (doc.getString("estado") in pendentes) doc.reference.update(campos)
                } else if (quando > 0) {
                    // ROADMAP M5.3: a toma ainda não estava criada (tomas além dos 7 dias); cria-a agora
                    val nova = result.query.firestore.collection("users").document(uid).collection("tomas").document()
                    nova.set(mapOf("id" to nova.id, "idMedicacao" to id, "dataHora" to Timestamp(Date(quando))) + campos)
                }
                pendente.finish()
            }
            .addOnFailureListener { pendente.finish() }
    }

    private fun reagendarTudo(uid: String, context: Context) {
        val pendente = goAsync()
        FirebaseFirestore.getInstance()
            .collection("users").document(uid).collection("medicacoes")
            .get()
            .addOnSuccessListener { result ->
                for (doc in result.documents) {
                    val m = doc.toObject(Medicacao::class.java) ?: continue
                    m.id = doc.id
                    Lembretes.agendar(context, m)
                }
                pendente.finish()
            }
            .addOnFailureListener { pendente.finish() }
    }
}
