package upca.example.healthsolutions.ulsplus.repositories

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.tasks.await
import upca.example.healthsolutions.ulsplus.models.Utente
import javax.inject.Inject

class LoginRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val db: FirebaseFirestore
) {
    fun login(email: String, password: String): Flow<ResultWrapper<FirebaseUser>> = flow {
        try {
            emit(ResultWrapper.Loading())
            val authResult = auth.signInWithEmailAndPassword(email, password).await()
            val user = authResult.user
            if (user != null) {
                emit(ResultWrapper.Success(user))
            } else {
                emit(ResultWrapper.Error("User is null"))
            }
        } catch (e: Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: "Authentication failed"))
        }
    }.flowOn(Dispatchers.IO)

    fun register(utente: Utente, email: String, password: String): Flow<ResultWrapper<FirebaseUser>> = flow {
        try {
            emit(ResultWrapper.Loading())
            val authResult = auth.createUserWithEmailAndPassword(email, password).await()
            val user = authResult.user
            if (user != null) {
                utente.id = user.uid
                db.collection("users")
                    .document(user.uid)
                    .set(utente)
                    .await()
                emit(ResultWrapper.Success(user))
            } else {
                emit(ResultWrapper.Error("User is null"))
            }
        } catch (e: Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: "Registration failed"))
        }
    }.flowOn(Dispatchers.IO)

    // ROADMAP M1.3: dados do utente em users/{uid}; se o documento não existir, devolve um utente vazio
    fun fetchUtente(): Flow<ResultWrapper<Utente>> = flow {
        try {
            emit(ResultWrapper.Loading())
            val uid = auth.currentUser?.uid
            if (uid == null) {
                emit(ResultWrapper.Error("Sem sessão iniciada"))
            } else {
                val documento = db.collection("users").document(uid).get().await()
                val utente = documento.toObject(Utente::class.java) ?: Utente(id = uid)
                emit(ResultWrapper.Success(utente))
            }
        } catch (e: Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: "Profile failed"))
        }
    }.flowOn(Dispatchers.IO)

    // ROADMAP M1.3: fonte única do utilizador com sessão iniciada
    fun uidAtual(): String? = auth.currentUser?.uid

    fun emailAtual(): String? = auth.currentUser?.email

    fun logout() {
        auth.signOut()
    }

    // RF02 / ROADMAP M1.2: o Firebase envia o email para repor a palavra-passe
    fun recuperarPalavraPasse(email: String): Flow<ResultWrapper<Unit>> = flow {
        try {
            emit(ResultWrapper.Loading())
            auth.sendPasswordResetEmail(email).await()
            emit(ResultWrapper.Success(Unit))
        } catch (e: Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: "Password reset failed"))
        }
    }.flowOn(Dispatchers.IO)
}
