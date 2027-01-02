package upca.example.healthsolutions.ulsplus.repositories

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.withTimeoutOrNull
import com.google.firebase.Timestamp
import java.util.Date
import upca.example.healthsolutions.ulsplus.models.Utente
import javax.inject.Inject

const val ERRO_APAGAR_PALAVRA_PASSE = "A palavra-passe não está certa."
const val ERRO_ENTRAR_DADOS = "Email ou palavra-passe errados."
const val ERRO_ENTRAR = "Não foi possível entrar. Verifique a internet e tente outra vez."
const val ERRO_APAGAR_SEM_REDE = "Sem internet não é possível apagar a conta. Tente quando tiver rede."
const val ERRO_APAGAR_A_MEIO = "A ligação falhou a meio. Tente outra vez para acabar de apagar a conta."
// tempo para apagar tudo no servidor; sem isto, sem rede o Firestore ficava à espera para sempre
const val ESPERA_APAGAR_MS = 60_000L
const val ERRO_APAGAR = "Não foi possível apagar a conta. Tente outra vez."

// tudo o que a app guarda em users/{uid}/... (as mesmas subcoleções das regras do Firestore)
// as medicações ficam para o fim: se falhar a meio, a segunda tentativa ainda sabe que alarmes cancelar
// os cuidadores saem primeiro: desliga logo os avisos
val SUBCOLECOES_DO_UTENTE = listOf("cuidadores", "tomas", "perguntas", "checklist", "medicacoes")

// ROADMAP M1.1: o registo foi interrompido entre o Auth e o Firestore (sem rede ou app fechada).
// A conta só se cria depois de aceitar a política, por isso o consentimento é a data da conta.
// Os campos são os que as regras do Firestore aceitam ao criar (prazo 30 e 0 pontos).
fun utenteRecuperado(uid : String, contaCriadaEm : Long?) : Utente = Utente(
    id = uid,
    consentimentoEm = Timestamp(Date(contaCriadaEm?.takeIf { it > 0 } ?: System.currentTimeMillis()))
)

// tempo de espera pela gravação no registo; depois disso fica na fila do Firestore
const val ESPERA_REGISTO_MS = 10_000L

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
                garantirDocumento(user)
                emit(ResultWrapper.Success(user))
            } else {
                emit(ResultWrapper.Error(ERRO_ENTRAR))
            }
        } catch (e: FirebaseAuthException) {
            emit(ResultWrapper.Error(ERRO_ENTRAR_DADOS))
        } catch (e: Exception) {
            emit(ResultWrapper.Error(ERRO_ENTRAR))
        }
    }.flowOn(Dispatchers.IO)

    fun register(utente: Utente, email: String, password: String): Flow<ResultWrapper<FirebaseUser>> = flow {
        try {
            emit(ResultWrapper.Loading())
            val authResult = auth.createUserWithEmailAndPassword(email, password).await()
            val user = authResult.user
            if (user != null) {
                utente.id = user.uid
                // ROADMAP M1.1: sem rede a gravação fica na fila do Firestore e segue quando houver ligação
                val gravacao = db.collection("users").document(user.uid).set(utente)
                withTimeoutOrNull(ESPERA_REGISTO_MS) { gravacao.await() }
                emit(ResultWrapper.Success(user))
            } else {
                emit(ResultWrapper.Error("User is null"))
            }
        } catch (e: Exception) {
            val mensagem = when (e) {
                is FirebaseAuthUserCollisionException -> "Já existe uma conta com este email."
                is FirebaseAuthWeakPasswordException -> "Escolha uma palavra-passe mais forte."
                is FirebaseNetworkException -> "Verifique a ligação à internet e tente novamente."
                else -> "Não foi possível criar a conta. Tente outra vez."
            }
            emit(ResultWrapper.Error(mensagem))
        }
    }.flowOn(Dispatchers.IO)

    // ROADMAP M1.1: se faltar o documento do utente (registo interrompido), cria-o.
    // Não impede a entrada: se não der para ver agora, tenta-se na próxima vez.
    private suspend fun garantirDocumento(user: FirebaseUser) {
        try {
            val documento = db.collection("users").document(user.uid)
            if (!documento.get(Source.SERVER).await().exists()) {
                documento.set(utenteRecuperado(user.uid, user.metadata?.creationTimestamp))
            }
        } catch (e: Exception) {
            // sem rede: o documento só se pode confirmar no servidor
        }
    }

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

    fun logout() {
        auth.signOut()
    }

    // ROADMAP M1.3 / M6.2: o utente muda o nome e o tempo para confirmar a toma.
    // Só estes dois campos (as regras do Firestore não deixam mudar outros). Sem await: funciona sem rede.
    fun atualizarPerfil(nome: String, prazoConfirmacao: Long): Flow<ResultWrapper<Unit>> = flow {
        try {
            emit(ResultWrapper.Loading())
            val uid = auth.currentUser?.uid
            if (uid == null) {
                emit(ResultWrapper.Error("Sem sessão iniciada"))
            } else {
                db.collection("users").document(uid)
                    .update(mapOf("nome" to nome, "prazoConfirmacao" to prazoConfirmacao))
                emit(ResultWrapper.Success(Unit))
            }
        } catch (e: Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: "Profile update failed"))
        }
    }.flowOn(Dispatchers.IO)

    // UC27 / ROADMAP M10.2: apagar a conta e todos os dados. Pede a palavra-passe outra vez
    // (o Firebase obriga) e só apaga a conta depois de os dados estarem apagados no servidor.
    // Devolve os ids das medicações, para a app cancelar os lembretes.
    fun apagarConta(password: String): Flow<ResultWrapper<List<String>>> = flow {
        try {
            emit(ResultWrapper.Loading())
            val user = auth.currentUser
            val email = user?.email
            if (user == null || email == null) {
                emit(ResultWrapper.Error(ERRO_APAGAR))
            } else {
                user.reauthenticate(EmailAuthProvider.getCredential(email, password)).await()
                val utente = db.collection("users").document(user.uid)
                val medicacoes = ArrayList<String>()
                withTimeout(ESPERA_APAGAR_MS) {
                    // as tomas vão duas vezes: outro ecrã pode tê-las renovado enquanto se apagava
                    for (nome in SUBCOLECOES_DO_UTENTE + "tomas") {
                        // do servidor: a cópia do telemóvel pode não ter tudo
                        val docs = utente.collection(nome).get(Source.SERVER).await().documents
                        if (nome == "medicacoes") docs.forEach { medicacoes.add(it.id) }
                        // o Firestore aceita até 500 operações por lote
                        docs.chunked(400).forEach { parte ->
                            val lote = db.batch()
                            parte.forEach { lote.delete(it.reference) }
                            lote.commit().await()
                        }
                    }
                    utente.delete().await()
                    user.delete().await()
                }
                emit(ResultWrapper.Success(medicacoes.toList()))
            }
        } catch (e: TimeoutCancellationException) {
            emit(ResultWrapper.Error(ERRO_APAGAR_A_MEIO))
        } catch (e: FirebaseAuthInvalidCredentialsException) {
            emit(ResultWrapper.Error(ERRO_APAGAR_PALAVRA_PASSE))
        } catch (e: FirebaseNetworkException) {
            emit(ResultWrapper.Error(ERRO_APAGAR_SEM_REDE))
        } catch (e: Exception) {
            emit(ResultWrapper.Error(ERRO_APAGAR))
        }
    }.flowOn(Dispatchers.IO)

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
