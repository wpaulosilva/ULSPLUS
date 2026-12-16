package upca.example.healthsolutions.ulsplus.repositories

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import upca.example.healthsolutions.ulsplus.models.Utente
import javax.inject.Inject

class UserRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val db: FirebaseFirestore
) {
    // Escuta em tempo real o documento do utente com sessão iniciada
    // (nome, pontos, ...), para os ecrãs se atualizarem sozinhos.
    fun fetchCurrentUser(): Flow<ResultWrapper<Utente>> = flow {
        emit(ResultWrapper.Loading())
        val uid = auth.currentUser?.uid
        if (uid == null) {
            emit(ResultWrapper.Error("Sem sessão iniciada"))
            return@flow
        }
        db.collection("users")
            .document(uid)
            .snapshotFlow()
            .collect { doc ->
                val utente = doc.toObject(Utente::class.java)
                if (utente != null) {
                    utente.id = doc.id
                    emit(ResultWrapper.Success(utente))
                } else {
                    emit(ResultWrapper.Error("Utente não encontrado"))
                }
            }
    }.catch { e ->
        emit(ResultWrapper.Error(e.localizedMessage ?: ""))
    }.flowOn(Dispatchers.IO)
}
