package upca.example.healthsolutions.ulsplus.repositories

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import upca.example.healthsolutions.ulsplus.models.Medicacao
import javax.inject.Inject

class MedicacaoRepository @Inject constructor(
    private val db: FirebaseFirestore
) {
    fun fetchMedicacao(userId: String, medicacaoId: String): Flow<ResultWrapper<Medicacao?>> = flow {
        try {
            emit(ResultWrapper.Loading())
            db.collection("users")
                .document(userId)
                .collection("medicacoes")
                .document(medicacaoId)
                .snapshotFlow()
                .collect { doc ->
                    val medicacao = doc.toObject(Medicacao::class.java)
                    medicacao?.id = doc.id
                    emit(ResultWrapper.Success(medicacao))
                }
        } catch (e: Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: ""))
        }
    }.flowOn(Dispatchers.IO)
}
