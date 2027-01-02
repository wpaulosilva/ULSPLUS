package upca.example.healthsolutions.ulsplus.ui.medicacao

import android.content.Context
import android.util.Log
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import com.google.firebase.functions.FirebaseFunctions
import com.google.firebase.functions.FirebaseFunctionsException
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout
import upca.example.healthsolutions.ulsplus.BuildConfig
import upca.example.healthsolutions.ulsplus.models.Toma
import java.util.Date
import java.util.concurrent.TimeUnit
import javax.inject.Inject

// ROADMAP M8.2 / RNF04: fila do aviso ao cuidador. O pedido fica no WorkManager até haver rede,
// mesmo com a app fechada. Está desligada (AVISOS_CUIDADOR) até haver WhatsApp Business.
class AvisosCuidador @Inject constructor(
    @ApplicationContext private val context: Context
) {
    fun pedir(uid : String, tomas : List<Toma>) = pedir(context, uid, tomas)

    companion object {
        const val ETIQUETA = "aviso-cuidador"
        const val TOMA = "toma"
        const val UID = "uid"

        fun nomeDoTrabalho(tomaId : String) : String = "aviso-$tomaId"

        fun pedir(context: Context, uid : String, tomas : List<Toma>, ligado : Boolean = BuildConfig.AVISOS_CUIDADOR) {
            if (!ligado) return
            val agora = Date()
            tomas.filter { it.id != null && deveAvisarCuidador(it, agora) }.forEach { toma ->
                val pedido = OneTimeWorkRequestBuilder<AvisoCuidadorWorker>()
                    .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
                    .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
                    .setInputData(workDataOf(TOMA to toma.id, UID to uid))
                    .addTag(ETIQUETA)
                    .build()
                // um pedido por toma: pedir outra vez não junta outro
                WorkManager.getInstance(context).enqueueUniqueWork(nomeDoTrabalho(toma.id!!), ExistingWorkPolicy.KEEP, pedido)
            }
        }

        // ao sair ou apagar a conta
        fun cancelarTodos(context: Context) {
            WorkManager.getInstance(context).cancelAllWorkByTag(ETIQUETA)
        }
    }
}

// vale a pena repetir? Só quando o problema é passageiro (rede ou servidor ocupado)
fun repetirAviso(codigo : FirebaseFunctionsException.Code) : Boolean = codigo in setOf(
    FirebaseFunctionsException.Code.UNAVAILABLE, FirebaseFunctionsException.Code.DEADLINE_EXCEEDED,
    FirebaseFunctionsException.Code.INTERNAL, FirebaseFunctionsException.Code.ABORTED,
    FirebaseFunctionsException.Code.RESOURCE_EXHAUSTED
)

// com a espera a dobrar (30 s, 1 min, 2 min…) dá cerca de 8 horas; sem rede não gasta tentativas
const val MAX_TENTATIVAS_AVISO = 10

// confirma no servidor que a toma continua por confirmar e só depois pede o envio
class AvisoCuidadorWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val tomaId = inputData.getString(AvisosCuidador.TOMA) ?: return Result.failure()
        val uid = inputData.getString(AvisosCuidador.UID) ?: return Result.failure()
        // outra conta entrou neste telemóvel: o aviso já não é desta
        if (FirebaseAuth.getInstance().currentUser?.uid != uid) return Result.failure()
        val db = FirebaseFirestore.getInstance()
        return try {
            withTimeout(60_000) {
                // um «Tomei» ou um «não confirmada» feito sem rede tem de chegar primeiro ao servidor
                db.waitForPendingWrites().await()
                val toma = db.collection("users").document(uid).collection("tomas").document(tomaId)
                    .get(Source.SERVER).await().toObject(Toma::class.java)
                if (toma != null && deveAvisarCuidador(toma, Date())) {
                    FirebaseFunctions.getInstance("europe-west1").getHttpsCallable("avisarCuidadores")
                        .withTimeout(30, TimeUnit.SECONDS)
                        .call(mapOf("toma" to tomaId)).await()
                }
                Result.success()
            }
        } catch (e: FirebaseFunctionsException) {
            Log.w(AvisosCuidador.ETIQUETA, "a função respondeu ${e.code}")
            if (repetirAviso(e.code)) repetir() else Result.failure()
        } catch (e: Exception) {
            // o Android parou o trabalho; o tempo esgotado do withTimeout repete-se
            if (e is CancellationException && isStopped) throw e
            // só o tipo de erro: nada sobre a pessoa nem a toma
            Log.w(AvisosCuidador.ETIQUETA, "sem resposta do servidor (${e.javaClass.simpleName})")
            repetir()
        }
    }

    private fun repetir(): Result =
        if (runAttemptCount + 1 < MAX_TENTATIVAS_AVISO) Result.retry() else Result.failure()
}
