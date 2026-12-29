package upca.example.healthsolutions.ulsplus.repositories

import android.content.Context
import android.content.SharedPreferences
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.QuerySnapshot
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

// Perguntas, cuidadores e checklist ficam no Firestore, em users/{uid}/..., como a medicação.
// Antes de 29/12/2026 ficavam só no telemóvel (SharedPreferences): o que lá estiver
// é enviado uma vez para a conta que entrar e depois apagado do telemóvel.

const val SEM_SESSAO = "sem_sessao"
const val ERRO_SEM_SESSAO_DADOS = "Sem sessão iniciada"
const val ERRO_SEM_PERMISSAO = "sem-permissao"

// o Firestore recusou (regras): não é falta de internet — sem rede, o Firestore guarda no telemóvel
fun mensagemDoErro(e : Exception) : String =
    if (e is FirebaseFirestoreException && e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) ERRO_SEM_PERMISSAO
    else e.localizedMessage ?: "Erro"

// texto para o utente
fun textoDoErro(mensagem : String?, oQue : String) : String = when (mensagem) {
    ERRO_SEM_PERMISSAO -> "A sua conta ainda não pode guardar $oQue (o servidor não deu permissão). Os medicamentos continuam a funcionar."
    ERRO_SEM_SESSAO_DADOS -> "Entre na sua conta para ver $oQue."
    else -> "Não foi possível abrir ou guardar $oQue. Tente outra vez."
}

fun nomePreferencias(base : String, uid : String?) : String =
    "${base}_${uid?.takeIf { it.isNotBlank() } ?: SEM_SESSAO}"

fun FirebaseFirestore.doUtente(uid : String, colecao : String) : CollectionReference =
    collection("users").document(uid).collection(colecao)

// dados antigos do telemóvel (ficheiro único de antes e o ficheiro por conta); lidos e apagados
fun Context.tirarDadosAntigos(base : String, uid : String, chave : String, comFicheiroGeral : Boolean = true) : String? {
    var valor : String? = null
    (if (comFicheiroGeral) listOf(base, nomePreferencias(base, uid)) else listOf(nomePreferencias(base, uid))).forEach { nome ->
        val prefs : SharedPreferences = getSharedPreferences(nome, Context.MODE_PRIVATE)
        if (valor == null) valor = prefs.getString(chave, null)?.takeIf { it.isNotBlank() }
        if (prefs.all.isNotEmpty()) prefs.edit().clear().commit()
    }
    return valor
}

// como o snapshotFlow da equipa, mas avisa quando o Firestore recusa (ex.: regras por publicar)
fun com.google.firebase.firestore.Query.snapshotComErro() : Flow<QuerySnapshot> = callbackFlow {
    val registo = addSnapshotListener { value, error ->
        if (error != null) { close(error); return@addSnapshotListener }
        if (value != null) trySend(value)
    }
    awaitClose { registo.remove() }
}

fun DocumentReference.snapshotComErro() : Flow<DocumentSnapshot> = callbackFlow {
    val registo = addSnapshotListener { value, error ->
        if (error != null) { close(error); return@addSnapshotListener }
        if (value != null) trySend(value)
    }
    awaitClose { registo.remove() }
}
