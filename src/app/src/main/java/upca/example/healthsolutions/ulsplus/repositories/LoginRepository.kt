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
import upca.example.healthsolutions.ulsplus.phoneToEmail
import javax.inject.Inject

class LoginRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val db: FirebaseFirestore
) {
    fun login(phoneNumber: String, password: String): Flow<ResultWrapper<FirebaseUser>> = flow {
        try {
            emit(ResultWrapper.Loading())
            val authResult = auth.signInWithEmailAndPassword(phoneNumber.phoneToEmail(), password).await()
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

    fun register(utente: Utente, password: String): Flow<ResultWrapper<FirebaseUser>> = flow {
        try {
            emit(ResultWrapper.Loading())
            val authResult = auth.createUserWithEmailAndPassword(utente.telemovel!!.phoneToEmail(), password).await()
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
}
