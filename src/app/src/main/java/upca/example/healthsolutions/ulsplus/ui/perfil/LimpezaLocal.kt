package upca.example.healthsolutions.ulsplus.ui.perfil

import android.content.Context
import androidx.core.app.NotificationManagerCompat
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout
import upca.example.healthsolutions.ulsplus.ULSPlusApp
import upca.example.healthsolutions.ulsplus.repositories.nomePreferencias
import upca.example.healthsolutions.ulsplus.ui.medicacao.AvisosCuidador
import upca.example.healthsolutions.ulsplus.ui.medicacao.PREFS_PONTUALIDADE
import java.io.File
import javax.inject.Inject

// pastas da cache com dados de saúde (as mesmas de res/xml/foto_caixa.xml)
val PASTAS_PRIVADAS = listOf("foto_caixa", "partilha")

// ROADMAP M10.2: ao sair ou apagar a conta, não fica no telemóvel nada da pessoa
// que outro utente possa ver: a foto da caixa, o PDF da lista e as notificações à vista.
fun limparDadosLocais(context: Context) {
    PASTAS_PRIVADAS.forEach { File(context.cacheDir, it).deleteRecursively() }
    NotificationManagerCompat.from(context).cancelAll()
    // ROADMAP M8.2: avisos desta conta que ainda esperavam pela rede
    AvisosCuidador.cancelarTodos(context)
    // as horas dos lembretes dizem quando a pessoa toma a medicação
    context.getSharedPreferences(PREFS_PONTUALIDADE, Context.MODE_PRIVATE).edit().clear().apply()
}

// contas que saíram sem rede e ainda têm registos por enviar
const val PREFS_POR_ENVIAR = "contas_por_enviar"
const val ESPERA_ENVIO_MS = 5_000L

// ROADMAP M10.2: apaga a cópia que o Firestore guarda no telemóvel (medicação, tomas, perguntas, cuidadores).
// Sem rede, ou se outra conta ainda tem registos por enviar, a cópia fica: apagá-la perdia essas tomas.
// Devolve true se ficou apagada. Chamar antes de fechar a sessão (o envio precisa dela).
suspend fun apagarCopiaLocal(context: Context, db: FirebaseFirestore, uid: String, contaApagada: Boolean = false,
                             esperaMs: Long = ESPERA_ENVIO_MS): Boolean {
    val porEnviar = context.getSharedPreferences(PREFS_POR_ENVIAR, Context.MODE_PRIVATE)
    return try {
        if (!contaApagada) withTimeout(esperaMs) { db.waitForPendingWrites().await() }
        porEnviar.edit().remove(uid).commit()
        if (porEnviar.all.isNotEmpty()) return false
        db.terminate().await()
        db.clearPersistence().await()
        true
    } catch (e: TimeoutCancellationException) {
        porEnviar.edit().putBoolean(uid, true).commit()
        false
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        false
    }
}

// dados de versões antigas, guardados só no telemóvel, que esta conta ainda não tinha passado para o Firestore
fun apagarDadosAntigos(context: Context, uid: String) {
    listOf("perguntas", "cuidadores", "checklist").forEach {
        context.deleteSharedPreferences(nomePreferencias(it, uid))
    }
}

class LimpezaLocal @Inject constructor(
    @ApplicationContext private val context: Context
) {
    fun limpar() = limparDadosLocais(context)

    // antes de fechar a sessão
    suspend fun aoSair(uid: String) {
        apagarCopiaLocal(context, FirebaseFirestore.getInstance(), uid)
        (context as? ULSPlusApp)?.firestoreDaDemonstracao()
    }

    suspend fun aoApagarConta(uid: String) {
        apagarDadosAntigos(context, uid)
        apagarCopiaLocal(context, FirebaseFirestore.getInstance(), uid, contaApagada = true)
        (context as? ULSPlusApp)?.firestoreDaDemonstracao()
    }
}
