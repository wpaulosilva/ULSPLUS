package upca.example.healthsolutions.ulsplus.repositories

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.userProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.tasks.await
import upca.example.healthsolutions.ulsplus.models.Utente
import upca.example.healthsolutions.ulsplus.phoneToAuthEmail
import java.util.Date
import javax.inject.Inject

class LoginRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val db: FirebaseFirestore
) {

    // RF02: entrar com o número de telemóvel e a palavra-passe
    fun login(phone: String, password: String): Flow<ResultWrapper<FirebaseUser>> = flow {
        try {
            emit(ResultWrapper.Loading())
            val authResult = auth
                .signInWithEmailAndPassword(phone.phoneToAuthEmail(), password)
                .await()
            val user = authResult.user
            if (user != null) {
                emit(ResultWrapper.Success(user))
            } else {
                emit(ResultWrapper.Error("Não foi possível entrar. Tente outra vez."))
            }
        } catch (e: Exception) {
            emit(ResultWrapper.Error(e.toFriendlyMessage()))
        }
    }.flowOn(Dispatchers.IO)

    // RF01: criar conta com nome completo, data de nascimento, telemóvel e palavra-passe
    fun register(
        nome: String,
        dataNascimento: Date,
        phone: String,
        password: String
    ): Flow<ResultWrapper<FirebaseUser>> = flow {
        try {
            emit(ResultWrapper.Loading())
            val authResult = auth
                .createUserWithEmailAndPassword(phone.phoneToAuthEmail(), password)
                .await()
            val user = authResult.user
            if (user == null) {
                emit(ResultWrapper.Error("Não foi possível criar a conta. Tente outra vez."))
                return@flow
            }

            user.updateProfile(userProfileChangeRequest { displayName = nome }).await()

            val utente = Utente(
                nome = nome,
                dataNascimento = dataNascimento,
                telemovel = phone,
            )
            db.collection("users")
                .document(user.uid)
                .set(utente)
                .await()

            emit(ResultWrapper.Success(user))
        } catch (e: Exception) {
            emit(ResultWrapper.Error(e.toFriendlyMessage()))
        }
    }.flowOn(Dispatchers.IO)

    fun logout() {
        auth.signOut()
    }
}

// Mensagens curtas e em português para o utente, em vez do texto do Firebase
private fun Exception.toFriendlyMessage(): String = when (this) {
    is FirebaseAuthInvalidUserException,
    is FirebaseAuthInvalidCredentialsException -> "O número ou a palavra-passe não estão certos."
    is FirebaseAuthUserCollisionException -> "Já existe uma conta com este número de telemóvel."
    is FirebaseAuthWeakPasswordException -> "A palavra-passe tem de ter pelo menos 6 caracteres."
    else -> localizedMessage ?: "Aconteceu um erro. Tente outra vez."
}
