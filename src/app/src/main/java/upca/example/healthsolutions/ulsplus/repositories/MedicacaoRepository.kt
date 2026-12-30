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

    // ROADMAP M5.1: lista da medicação do utente (users/{uid}/medicacoes)
    fun fetchMedicacoes(userId: String): Flow<ResultWrapper<List<Medicacao>>> = flow {
        try {
            emit(ResultWrapper.Loading())
            db.collection("users")
                .document(userId)
                .collection("medicacoes")
                .snapshotFlow()
                .collect { result ->
                    val medicacoes = ArrayList<Medicacao>()
                    for (doc in result.documents) {
                        val medicacao = doc.toObject(Medicacao::class.java)
                        medicacao?.id = doc.id
                        medicacao?.let { medicacoes.add(it) }
                    }
                    emit(ResultWrapper.Success(medicacoes.sortedBy { it.nome?.lowercase() }))
                }
        } catch (e: Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: ""))
        }
    }.flowOn(Dispatchers.IO)

    // sem await: o Firestore guarda primeiro no telemóvel e envia quando houver rede
    fun guardarMedicacao(userId: String, medicacao: Medicacao): Flow<ResultWrapper<Medicacao>> = flow {
        try {
            emit(ResultWrapper.Loading())
            val colecao = db.collection("users").document(userId).collection("medicacoes")
            val doc = if (medicacao.id.isNullOrBlank()) colecao.document() else colecao.document(medicacao.id!!)
            val guardada = medicacao.copy(id = doc.id)
            doc.set(guardada)
            emit(ResultWrapper.Success(guardada))
        } catch (e: Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: ""))
        }
    }.flowOn(Dispatchers.IO)

    fun apagarMedicacao(userId: String, medicacaoId: String): Flow<ResultWrapper<Unit>> = flow {
        try {
            emit(ResultWrapper.Loading())
            db.collection("users")
                .document(userId)
                .collection("medicacoes")
                .document(medicacaoId)
                .delete()
            emit(ResultWrapper.Success(Unit))
        } catch (e: Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: ""))
        }
    }.flowOn(Dispatchers.IO)
}
