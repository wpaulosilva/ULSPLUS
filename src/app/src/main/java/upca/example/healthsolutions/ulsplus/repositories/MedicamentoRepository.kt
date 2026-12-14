package upca.example.healthsolutions.ulsplus.repositories

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import upca.example.healthsolutions.ulsplus.models.Medicamento
import javax.inject.Inject

class MedicamentoRepository @Inject constructor(
    private val db: FirebaseFirestore
) {
    // o id do documento é o código do medicamento
    fun fetchMedicamento(codigo: String): Flow<ResultWrapper<Medicamento?>> = flow {
        try {
            emit(ResultWrapper.Loading())
            db.collection("medicamentos")
                .document(codigo)
                .snapshotFlow()
                .collect { doc ->
                    val medicamento = doc.toObject(Medicamento::class.java)
                    medicamento?.codigo = doc.id
                    emit(ResultWrapper.Success(medicamento))
                }
        } catch (e: Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: ""))
        }
    }.flowOn(Dispatchers.IO)
}
