package upca.example.healthsolutions.ulsplus.ui.medicacao

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.qualifiers.ApplicationContext
import upca.example.healthsolutions.ulsplus.MainActivity
import upca.example.healthsolutions.ulsplus.R
import upca.example.healthsolutions.ulsplus.models.Medicacao
import upca.example.healthsolutions.ulsplus.models.Toma
import java.util.Calendar
import java.util.Date
import javax.inject.Inject

// ROADMAP M6.1: lembretes locais (AlarmManager + notificação). Cada medicação tem um alarme
// para a próxima toma; quando toca, o recetor marca logo o alarme seguinte.
class Lembretes @Inject constructor(
    @ApplicationContext private val context: Context
) {
    fun agendar(medicacao : Medicacao) = agendar(context, medicacao)
    fun cancelar(medicacaoId : String) = cancelar(context, medicacaoId)
    fun fecharNotificacao(toma : Toma) = fecharNotificacao(context, toma)
    fun agendarTodas(medicacoes : List<Medicacao>) = medicacoes.forEach { agendar(context, it) }
    fun podeNotificar() : Boolean = podeNotificar(context)
    fun horaExata() : Boolean = horaExata(context)

    companion object {
        const val CANAL = "lembretes"
        const val ACAO_TOCAR = "upca.ulsplus.lembrete.TOCAR"
        const val ACAO_TOMEI = "upca.ulsplus.lembrete.TOMEI"
        const val ACAO_ADIAR = "upca.ulsplus.lembrete.ADIAR"
        // ROADMAP M6.2: segundo alarme, no fim do prazo para confirmar
        const val ACAO_PRAZO = "upca.ulsplus.lembrete.PRAZO"
        const val EXTRA_ADIAMENTOS = "adiamentos"
        const val EXTRA_ID = "id"
        const val EXTRA_NOME = "nome"
        const val EXTRA_DOSE = "dose"
        const val EXTRA_HORARIOS = "horarios"
        const val EXTRA_DIAS = "dias"
        const val EXTRA_QUANDO = "quando"
        // ROADMAP M6.1: último dia do tratamento, para o alarme seguinte não passar dele
        const val EXTRA_FIM = "fim"
        const val EXTRA_UID = "uid"
        // ROADMAP M6.1: a notificação abre o ecrã onde se confirma a toma
        const val EXTRA_ABRIR = "abrir"
        const val ABRIR_HISTORICO = "historico"
        const val MINUTOS_ADIAR = 10

        fun podeNotificar(context: Context) : Boolean =
            Build.VERSION.SDK_INT < 33 ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

        // ROADMAP M6.1/M6.3: no Android 12+ a hora exata precisa de autorização; sem ela o
        // Android pode atrasar o alarme (no emulador, até ~10 minutos)
        fun horaExata(context: Context) : Boolean =
            Build.VERSION.SDK_INT < 31 || context.getSystemService(AlarmManager::class.java).canScheduleExactAlarms()

        fun agendar(context: Context, m : Medicacao) {
            val id = m.id ?: return
            if (m.suspensa) {
                cancelar(context, id)
                return
            }
            // aqui só cancela o alarme da toma seguinte, a notificação e o adiado ficam
            cancelarAlarme(context, codigo(id))
            val quando = proximaToma(m, Calendar.getInstance()) ?: return
            marcarAlarme(context, intentDaMedicacao(context, m, quando.timeInMillis), quando.timeInMillis, codigo(id))
        }

        // adiar: alarme só desta vez, com outro código para não apagar o alarme seguinte
        fun adiar(context: Context, base : Intent) {
            val daqui = System.currentTimeMillis() + MINUTOS_ADIAR * 60_000L
            val intent = Intent(base).setClass(context, LembreteReceiver::class.java).setAction(ACAO_TOCAR)
                .putExtra(EXTRA_QUANDO, base.getLongExtra(EXTRA_QUANDO, daqui))
                .putExtra("adiado", true)
                .putExtra(EXTRA_ADIAMENTOS, base.getIntExtra(EXTRA_ADIAMENTOS, 0) + 1)
            marcarAlarme(context, intent, daqui, codigo(base.getStringExtra(EXTRA_ID) ?: "") + 1)
        }

        // ROADMAP M6.2: alarme do fim do prazo, contado desde a hora da toma (os adiamentos não o mudam).
        // Um por medicamento: cada um vê todas as tomas por confirmar, por isso nenhuma se perde.
        fun marcarPrazo(context: Context, id : String, quando : Long, uid : String, prazoMinutos : Long) {
            val intent = Intent(context, LembreteReceiver::class.java).setAction(ACAO_PRAZO)
                .putExtra(EXTRA_ID, id)
                .putExtra(EXTRA_QUANDO, quando)
                .putExtra(EXTRA_UID, uid)
            marcarAlarme(context, intent, quando + prazoMinutos * 60_000L + 1_000L, codigo(id))
        }

        // depois de reiniciar: vê já as tomas que acabaram o prazo com o telemóvel desligado
        fun verPrazosJa(context: Context, uid : String) {
            val intent = Intent(context, LembreteReceiver::class.java).setAction(ACAO_PRAZO).putExtra(EXTRA_UID, uid)
            marcarAlarme(context, intent, System.currentTimeMillis() + 1_000L, 0)
        }

        fun cancelar(context: Context, id : String) {
            cancelarAlarme(context, codigo(id), ACAO_PRAZO)
            cancelarAlarme(context, codigo(id))
            cancelarAlarme(context, codigo(id) + 1)
            NotificationManagerCompat.from(context).cancel(codigo(id))
        }

        private fun cancelarAlarme(context: Context, codigo : Int, acao : String = ACAO_TOCAR) {
            val am = context.getSystemService(AlarmManager::class.java)
            PendingIntent.getBroadcast(context, codigo, Intent(context, LembreteReceiver::class.java).setAction(acao),
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE)?.let { am.cancel(it); it.cancel() }
        }

        // RNF07: as definições de notificações da app só existem do Android 8 em diante
        fun definicoesDeNotificacoes(context: Context, sdk : Int = Build.VERSION.SDK_INT) : Intent =
            if (sdk >= 26) Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            else Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))

        // a toma foi confirmada na app: fecha a notificação dessa hora
        fun fecharNotificacao(context: Context, toma : Toma) {
            val codigo = codigo(toma.idMedicacao ?: return)
            val quando = toma.dataHora?.toDate()?.time ?: return
            val nm = context.getSystemService(NotificationManager::class.java)
            if (nm.activeNotifications.any { it.id == codigo && it.notification.extras.getLong(EXTRA_QUANDO) == quando }) {
                nm.cancel(codigo)
            }
        }

        // o lembrete é desta conta? (lembretes antigos, sem uid, contam como sendo)
        fun eDaConta(intent : Intent, uid : String) : Boolean =
            intent.getStringExtra(EXTRA_UID).let { it == null || it == uid }

        fun codigo(id : String) : Int = (id.hashCode() and 0x0FFFFFFF) * 2

        fun intentDaMedicacao(context: Context, m : Medicacao, quando : Long) : Intent =
            Intent(context, LembreteReceiver::class.java).setAction(ACAO_TOCAR)
                .putExtra(EXTRA_ID, m.id)
                .putExtra(EXTRA_NOME, m.nome)
                .putExtra(EXTRA_DOSE, m.dose)
                .putExtra(EXTRA_HORARIOS, m.horarios.toTypedArray())
                .putExtra(EXTRA_DIAS, m.diasSemana)
                .putExtra(EXTRA_QUANDO, quando)
                .putExtra(EXTRA_FIM, m.dataFim?.toDate()?.time ?: -1L)
                // de quem é o lembrete: se outra pessoa entrar neste telemóvel, não vê a medicação
                .putExtra(EXTRA_UID, FirebaseAuth.getInstance().currentUser?.uid)

        fun medicacaoDoIntent(intent : Intent) : Medicacao = Medicacao(
            id = intent.getStringExtra(EXTRA_ID),
            nome = intent.getStringExtra(EXTRA_NOME),
            dose = intent.getStringExtra(EXTRA_DOSE),
            horarios = intent.getStringArrayExtra(EXTRA_HORARIOS)?.toList() ?: emptyList(),
            diasSemana = intent.getStringExtra(EXTRA_DIAS),
            dataFim = intent.getLongExtra(EXTRA_FIM, -1L).takeIf { it > 0 }?.let { Timestamp(Date(it)) }
        )

        private fun marcarAlarme(context: Context, intent : Intent, quando : Long, codigo : Int) {
            val am = context.getSystemService(AlarmManager::class.java)
            val pi = PendingIntent.getBroadcast(context, codigo, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            // hora exata quando o Android deixa; senão pode tocar uns minutos depois
            if (Build.VERSION.SDK_INT < 31 || am.canScheduleExactAlarms()) {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, quando, pi)
            } else {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, quando, pi)
            }
        }

        fun mostrarNotificacao(context: Context, intent : Intent) {
            if (!podeNotificar(context)) return
            // RNF07: a versão «Compat» não faz nada no Android 7, que ainda não tem canais (o outro caminho fechava a app)
            NotificationManagerCompat.from(context).createNotificationChannel(
                NotificationChannelCompat.Builder(CANAL, NotificationManagerCompat.IMPORTANCE_HIGH)
                    .setName("Lembretes da medicação")
                    .setDescription("Avisa à hora de tomar os medicamentos")
                    .build()
            )
            val id = intent.getStringExtra(EXTRA_ID) ?: return
            val nome = intent.getStringExtra(EXTRA_NOME) ?: "o seu medicamento"
            val dose = intent.getStringExtra(EXTRA_DOSE).orEmpty()
            val quando = Calendar.getInstance().apply { timeInMillis = intent.getLongExtra(EXTRA_QUANDO, System.currentTimeMillis()) }
            val h = hora(quando.get(Calendar.HOUR_OF_DAY), quando.get(Calendar.MINUTE))

            fun acao(acao : String, extra : Int) = PendingIntent.getBroadcast(context, codigo(id) + extra,
                Intent(intent).setClass(context, LembreteReceiver::class.java).setAction(acao),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

            val abrir = PendingIntent.getActivity(context, codigo(id),
                Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                    .putExtra(EXTRA_ABRIR, ABRIR_HISTORICO),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

            val adiamentos = intent.getIntExtra(EXTRA_ADIAMENTOS, 0)
            val builder = NotificationCompat.Builder(context, CANAL)
                .setSmallIcon(R.drawable.ic_pill)
                .setContentTitle("Hora da medicação · $h")
                .setContentText(textoLembrete(nome, dose, adiamentos))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                // no Android 7 o som vem da notificação; do 8 em diante, do canal
                .setDefaults(NotificationCompat.DEFAULT_ALL)
                .setCategory(NotificationCompat.CATEGORY_REMINDER)
                .setContentIntent(abrir)
                .setAutoCancel(true)
                .addExtras(Bundle().apply { putLong(EXTRA_QUANDO, quando.timeInMillis) })
                .addAction(R.drawable.ic_check, "Tomei", acao(ACAO_TOMEI, 3))
            // ROADMAP M6.2: depois de MAX_ADIAMENTOS já não se pode adiar
            if (podeAdiar(adiamentos)) builder.addAction(R.drawable.ic_clock, "Adiar $MINUTOS_ADIAR minutos", acao(ACAO_ADIAR, 5))
            val notificacao = builder.build()
            try {
                NotificationManagerCompat.from(context).notify(codigo(id), notificacao)
            } catch (e: SecurityException) {
                // a permissão foi tirada entretanto: não há nada a mostrar
            }
        }
    }
}
