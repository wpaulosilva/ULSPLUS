package upca.example.healthsolutions.ulsplus.repositories

import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.functions.FirebaseFunctions
import com.google.firebase.functions.FirebaseFunctionsException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.tasks.await
import upca.example.healthsolutions.ulsplus.models.Medicamento
import javax.inject.Inject
import java.util.concurrent.TimeUnit

data class ConsultaCaixa(
    val medicamento: Medicamento?,
    val falhou: Boolean = false,
    val doInfomed: Boolean = false
)

class MedicamentoRepository @Inject constructor(
    private val db: FirebaseFirestore
) {
    // M4.5: uma consulta por leitura. A lista e as fichas do catálogo continuam a usar os seus listeners.
    suspend fun identificarCaixa(numero: String?, gtin: String?): ConsultaCaixa {
        val remoto = numero?.let { consultarInfomed(it) }
        if (remoto?.medicamento != null) return remoto

        val doc = try {
            numero?.let { db.collection("medicamentos").document(it).get().await() }
        } catch (e: FirebaseFirestoreException) {
            // Uma caixa pode estar na cache pelo GTIN mesmo sem o documento do NN.
            if (e.code != FirebaseFirestoreException.Code.UNAVAILABLE || gtin == null) throw e
            null
        }
        val porGtin = if (doc?.exists() != true && gtin != null) procurarGtin(gtin) else null
        val medicamento = doc?.toMedicamento() ?: porGtin?.documents?.firstOrNull()?.toMedicamento()
        val cacheVazia = medicamento == null && (doc?.metadata?.isFromCache == true || porGtin?.metadata?.isFromCache == true)
        val falhou = remoto?.falhou == true || cacheVazia
        return ConsultaCaixa(medicamento, falhou)
    }

    private suspend fun consultarInfomed(numero: String): ConsultaCaixa {
        val dados = try {
            FirebaseFunctions.getInstance("europe-west1")
                .getHttpsCallable("consultarMedicamento")
                .withTimeout(20, TimeUnit.SECONDS)
                .call(mapOf("numero" to numero))
                .await().data
        } catch (e: FirebaseFunctionsException) {
            return ConsultaCaixa(null, falhou = true)
        } catch (e: java.io.IOException) {
            return ConsultaCaixa(null, falhou = true)
        }
        if (dados == null) return ConsultaCaixa(null)
        val ficha = dados as? Map<*, *> ?: return ConsultaCaixa(null, falhou = true)
        val nome = ficha["nome"] as? String
        if (ficha["codigo"] != numero || nome.isNullOrBlank()) return ConsultaCaixa(null, falhou = true)
        val medicamento = Medicamento(
            codigo = numero,
            apresentacaoPt = true,
            nome = nome,
            substanciasAtivas = (ficha["substanciasAtivas"] as? List<*>)?.filterIsInstance<String>().orEmpty(),
            forma = ficha["forma"] as? String,
            dosagem = ficha["dosagem"] as? String,
            laboratorio = ficha["laboratorio"] as? String,
            fonte = ficha["fonte"] as? String,
            fonteUrl = ficha["fonteUrl"] as? String
        )
        return ConsultaCaixa(medicamento, doInfomed = true)
    }

    // ROADMAP M4.1: o id do documento é o número de registo nacional; se não houver, procura pelo GTIN.
    // Devolve null quando o medicamento não está no catálogo.
    fun fetchMedicamento(codigo: String): Flow<ResultWrapper<Medicamento?>> = flow {
        try {
            emit(ResultWrapper.Loading())
            db.collection("medicamentos")
                .document(codigo)
                .snapshotComErro()
                .collect { doc ->
                    val medicamento = doc.toMedicamento() ?: fetchPorGtin(codigo)
                    emit(ResultWrapper.Success(medicamento))
                }
        } catch (e: Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: ""))
        }
    }.flowOn(Dispatchers.IO)

    // ROADMAP M4.3: o catálogo todo, para pesquisar no telemóvel; fica na cache e abre sem internet
    fun fetchMedicamentos(): Flow<ResultWrapper<List<Medicamento>>> = flow {
        try {
            emit(ResultWrapper.Loading())
            db.collection("medicamentos")
                .snapshotComErro()
                .collect { result ->
                    // vazio e da cache quer dizer que o telemóvel ainda não conseguiu falar com o servidor
                    if (result.isEmpty && result.metadata.isFromCache) {
                        emit(ResultWrapper.Error("Sem ligação à internet"))
                    } else {
                        emit(ResultWrapper.Success(result.documents.mapNotNull { it.toMedicamento() }))
                    }
                }
        } catch (e: Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: ""))
        }
    }.flowOn(Dispatchers.IO)

    private suspend fun procurarGtin(gtin: String) = db.collection("medicamentos")
        .whereArrayContains("gtins", gtin)
        .limit(1)
        .get()
        .await()

    private suspend fun fetchPorGtin(gtin: String): Medicamento? =
        procurarGtin(gtin).documents.firstOrNull()?.toMedicamento()

    private fun DocumentSnapshot.toMedicamento(): Medicamento? {
        val medicamento = toObject(Medicamento::class.java)
        medicamento?.codigo = id
        return medicamento
    }
}
