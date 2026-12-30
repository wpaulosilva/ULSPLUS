package upca.example.healthsolutions.ulsplus.repositories

import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

// «A minha casa é segura?»: pontos já verificados (índices da lista), na conta do utente:
// users/{uid}/checklist/{lista} com o campo «verificados»
class ChecklistRepository(
    private val context: Context,
    private val db: FirebaseFirestore,
    private val uidAtual: () -> String?,
    private val comFicheiroGeral: Boolean = true
) {
    @Inject constructor(@ApplicationContext context: Context, db: FirebaseFirestore, auth: FirebaseAuth) :
        this(context, db, { auth.currentUser?.uid })

    fun fetchVerificados(lista: String): Flow<ResultWrapper<Set<Int>>> = flow {
        try {
            emit(ResultWrapper.Loading())
            val uid = uidAtual()
            if (uid == null) {
                emit(ResultWrapper.Error(ERRO_SEM_SESSAO_DADOS))
            } else {
                val doc = db.doUtente(uid, COLECAO).document(lista)
                val antigos = lerVerificados(context.tirarDadosAntigos("checklist", uid, lista, comFicheiroGeral))
                if (antigos.isNotEmpty()) doc.set(mapOf(CAMPO to antigos.sorted()))
                doc.snapshotComErro().collect { snapshot ->
                    val lidos = (snapshot.get(CAMPO) as? List<*>)
                        ?.mapNotNull { (it as? Number)?.toInt() }?.toSet() ?: emptySet()
                    emit(ResultWrapper.Success(lidos))
                }
            }
        } catch (e: Exception) {
            emit(ResultWrapper.Error(mensagemDoErro(e)))
        }
    }.flowOn(Dispatchers.IO)

    fun guardarVerificados(lista: String, verificados: Set<Int>): Flow<ResultWrapper<Set<Int>>> = flow {
        try {
            emit(ResultWrapper.Loading())
            val uid = uidAtual()
            if (uid == null) {
                emit(ResultWrapper.Error(ERRO_SEM_SESSAO_DADOS))
            } else {
                db.doUtente(uid, COLECAO).document(lista).set(mapOf(CAMPO to verificados.sorted()))
                emit(ResultWrapper.Success(verificados))
            }
        } catch (e: Exception) {
            emit(ResultWrapper.Error(mensagemDoErro(e)))
        }
    }.flowOn(Dispatchers.IO)

    companion object {
        const val COLECAO = "checklist"
        const val CAMPO = "verificados"

        fun escreverVerificados(verificados: Set<Int>): String = verificados.sorted().joinToString(",")

        fun lerVerificados(texto: String?): Set<Int> =
            texto?.split(",")?.mapNotNull { it.trim().toIntOrNull() }?.toSet() ?: emptySet()
    }
}
