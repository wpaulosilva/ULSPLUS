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
