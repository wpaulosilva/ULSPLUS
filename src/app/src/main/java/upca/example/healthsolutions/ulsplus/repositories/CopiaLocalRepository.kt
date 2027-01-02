package upca.example.healthsolutions.ulsplus.repositories

import android.content.Context
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout
import upca.example.healthsolutions.ulsplus.ULSPlusApp
import javax.inject.Inject

// contas que saíram sem rede e ainda têm registos por enviar
const val PREFS_POR_ENVIAR = "contas_por_enviar"
const val ESPERA_ENVIO_MS = 5_000L

// ROADMAP M10.2: a cópia que o Firestore guarda no telemóvel (medicação, tomas, perguntas, cuidadores)
class CopiaLocalRepository @Inject constructor(
    private val db: FirebaseFirestore,
    @ApplicationContext private val context: Context
) {
    // Chamar antes de fechar a sessão (o envio precisa dela). Devolve true se a cópia ficou apagada.
    // Sem rede, ou se outra conta ainda tem registos por enviar, a cópia fica: apagá-la perdia essas tomas.
    fun apagarAoSair(userId: String, esperaMs: Long = ESPERA_ENVIO_MS): Flow<ResultWrapper<Boolean>> = flow {
        try {
            emit(ResultWrapper.Loading())
            withTimeout(esperaMs) { db.waitForPendingWrites().await() }
            emit(ResultWrapper.Success(apagar(userId)))
        } catch (e: TimeoutCancellationException) {
            porEnviar().edit().putBoolean(userId, true).commit()
            emit(ResultWrapper.Success(false))
        } catch (e: Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: ""))
        }
    }.flowOn(Dispatchers.IO)

    // a conta já foi apagada no servidor: não há nada para enviar
    fun apagarDaConta(userId: String): Flow<ResultWrapper<Boolean>> = flow {
        try {
            emit(ResultWrapper.Loading())
            // dados de versões antigas, que esta conta ainda não tinha passado para o Firestore
            for (nome in listOf("perguntas", "cuidadores", "checklist")) {
                context.deleteSharedPreferences(nomePreferencias(nome, userId))
            }
            emit(ResultWrapper.Success(apagar(userId)))
        } catch (e: Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: ""))
        }
    }.flowOn(Dispatchers.IO)

    private suspend fun apagar(userId: String): Boolean {
        porEnviar().edit().remove(userId).commit()
        if (porEnviar().all.isNotEmpty()) return false
        db.terminate().await()
        db.clearPersistence().await()
        (context as? ULSPlusApp)?.firestoreDaDemonstracao()
        return true
    }

    private fun porEnviar() = context.getSharedPreferences(PREFS_POR_ENVIAR, Context.MODE_PRIVATE)
}
