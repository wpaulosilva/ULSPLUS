package upca.example.healthsolutions.ulsplus.repositories

import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import org.json.JSONArray
import org.json.JSONObject
import upca.example.healthsolutions.ulsplus.models.Cuidador
import javax.inject.Inject

// ROADMAP M8.1: os contactos dos cuidadores ficam na conta do utente (users/{uid}/cuidadores).
// Só o próprio os vê; a ULS+ não envia mensagens a ninguém.
class CuidadoresRepository(
    private val context: Context,
    private val db: FirebaseFirestore,
    private val uidAtual: () -> String?,
    private val comFicheiroGeral: Boolean = true
) {
    @Inject constructor(@ApplicationContext context: Context, db: FirebaseFirestore, auth: FirebaseAuth) :
        this(context, db, { auth.currentUser?.uid })

    private var idsGuardados = emptySet<String>()

    fun fetchCuidadores(): Flow<ResultWrapper<List<Cuidador>>> = flow {
        try {
            emit(ResultWrapper.Loading())
            val uid = uidAtual()
            if (uid == null) {
                emit(ResultWrapper.Error(ERRO_SEM_SESSAO_DADOS))
            } else {
                val colecao = db.doUtente(uid, COLECAO)
                val antigos = lerCuidadores(context.tirarDadosAntigos("cuidadores", uid, CHAVE, comFicheiroGeral))
                if (antigos.isNotEmpty()) {
                    val batch = db.batch()
                    antigos.forEach { batch.set(colecao.document(it.id), it) }
                    batch.commit()
                }
                colecao.snapshotComErro().collect { result ->
                    val cuidadores = result.documents.mapNotNull { doc ->
                        doc.toObject(Cuidador::class.java)?.also { it.id = doc.id }
                    }
                    idsGuardados = cuidadores.map { it.id }.toSet()
                    // pela ordem em que foram juntados (o id é a hora)
                    emit(ResultWrapper.Success(cuidadores.sortedBy { it.id.toLongOrNull() ?: 0L }))
                }
            }
        } catch (e: Exception) {
            emit(ResultWrapper.Error(mensagemDoErro(e)))
        }
    }.flowOn(Dispatchers.IO)

    fun guardarCuidadores(cuidadores: List<Cuidador>): Flow<ResultWrapper<List<Cuidador>>> = flow {
        try {
            emit(ResultWrapper.Loading())
            val uid = uidAtual()
            if (uid == null) {
                emit(ResultWrapper.Error(ERRO_SEM_SESSAO_DADOS))
            } else {
                val colecao = db.doUtente(uid, COLECAO)
                val batch = db.batch()
                (idsGuardados - cuidadores.map { it.id }.toSet()).forEach { batch.delete(colecao.document(it)) }
                cuidadores.forEach { batch.set(colecao.document(it.id), it) }
                batch.commit()
                idsGuardados = cuidadores.map { it.id }.toSet()
                emit(ResultWrapper.Success(cuidadores))
            }
        } catch (e: Exception) {
            emit(ResultWrapper.Error(mensagemDoErro(e)))
        }
    }.flowOn(Dispatchers.IO)

    companion object {
        const val COLECAO = "cuidadores"
        private const val CHAVE = "lista"

        // formato antigo (telemóvel), usado para passar os cuidadores para a conta
        fun escreverCuidadores(cuidadores: List<Cuidador>): String {
            val array = JSONArray()
            cuidadores.forEach {
                array.put(JSONObject()
                    .put("id", it.id)
                    .put("nome", it.nome)
                    .put("telefone", it.telefone)
                    .put("concordou", it.concordou))
            }
            return array.toString()
        }

        fun lerCuidadores(json: String?): List<Cuidador> {
            if (json.isNullOrBlank()) return emptyList()
            val array = JSONArray(json)
            return (0 until array.length()).map { i ->
                val o = array.getJSONObject(i)
                Cuidador(o.optString("id"), o.optString("nome"), o.optString("telefone"), o.optBoolean("concordou"))
            }.filter { it.id.isNotBlank() }
        }
    }
}
