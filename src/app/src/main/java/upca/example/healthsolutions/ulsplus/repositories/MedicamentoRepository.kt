package upca.example.healthsolutions.ulsplus.repositories

import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.tasks.await
import upca.example.healthsolutions.ulsplus.models.Medicamento
import javax.inject.Inject

class MedicamentoRepository @Inject constructor(
    private val db: FirebaseFirestore
) {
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

    private suspend fun fetchPorGtin(gtin: String): Medicamento? {
        val result = db.collection("medicamentos")
            .whereArrayContains("gtins", gtin)
            .limit(1)
            .get()
            .await()
        return result.documents.firstOrNull()?.toMedicamento()
    }

    private fun DocumentSnapshot.toMedicamento(): Medicamento? {
        val medicamento = toObject(Medicamento::class.java)
        medicamento?.codigo = id
        return medicamento
    }
}
