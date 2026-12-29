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
import upca.example.healthsolutions.ulsplus.models.Pergunta
import javax.inject.Inject

// ROADMAP M3.3: as perguntas ficam na conta do utente (users/{uid}/perguntas).
// Só o próprio as vê; não são enviadas a nenhum profissional.
class PerguntasRepository(
    private val context: Context,
    private val db: FirebaseFirestore,
    private val uidAtual: () -> String?,
    private val comFicheiroGeral: Boolean = true
) {
    @Inject constructor(@ApplicationContext context: Context, db: FirebaseFirestore, auth: FirebaseAuth) :
        this(context, db, { auth.currentUser?.uid })

    // ids que estão no Firestore (para saber o que apagar ao guardar a lista)
    private var idsGuardados = emptySet<String>()

    fun fetchPerguntas(): Flow<ResultWrapper<List<Pergunta>>> = flow {
        try {
            emit(ResultWrapper.Loading())
            val uid = uidAtual()
            if (uid == null) {
                emit(ResultWrapper.Error(ERRO_SEM_SESSAO_DADOS))
            } else {
                val colecao = db.doUtente(uid, COLECAO)
                // as que estavam só no telemóvel passam para a conta
                val antigas = lerPerguntas(context.tirarDadosAntigos("perguntas", uid, CHAVE, comFicheiroGeral))
                if (antigas.isNotEmpty()) {
                    val batch = db.batch()
                    antigas.forEach { batch.set(colecao.document(it.id), it) }
                    batch.commit()
                }
                colecao.snapshotComErro().collect { result ->
                    val perguntas = result.documents.mapNotNull { doc ->
                        doc.toObject(Pergunta::class.java)?.also { it.id = doc.id }
                    }
                    idsGuardados = perguntas.map { it.id }.toSet()
                    // mais recente primeiro (o id é a hora em que foi escrita)
                    emit(ResultWrapper.Success(perguntas.sortedByDescending { it.id.toLongOrNull() ?: 0L }))
                }
            }
        } catch (e: Exception) {
            emit(ResultWrapper.Error(mensagemDoErro(e)))
        }
    }.flowOn(Dispatchers.IO)

    // sem await: o Firestore guarda primeiro no telemóvel e envia quando houver rede
    fun guardarPerguntas(perguntas: List<Pergunta>): Flow<ResultWrapper<List<Pergunta>>> = flow {
        try {
            emit(ResultWrapper.Loading())
            val uid = uidAtual()
            if (uid == null) {
                emit(ResultWrapper.Error(ERRO_SEM_SESSAO_DADOS))
            } else {
                val colecao = db.doUtente(uid, COLECAO)
                val batch = db.batch()
                (idsGuardados - perguntas.map { it.id }.toSet()).forEach { batch.delete(colecao.document(it)) }
                perguntas.forEach { batch.set(colecao.document(it.id), it) }
                batch.commit()
                idsGuardados = perguntas.map { it.id }.toSet()
                emit(ResultWrapper.Success(perguntas))
            }
        } catch (e: Exception) {
            emit(ResultWrapper.Error(mensagemDoErro(e)))
        }
    }.flowOn(Dispatchers.IO)

    companion object {
        const val COLECAO = "perguntas"
        private const val CHAVE = "lista"

        // formato antigo (telemóvel), usado para passar as perguntas para a conta
        fun escreverPerguntas(perguntas: List<Pergunta>): String {
            val array = JSONArray()
            perguntas.forEach {
                array.put(JSONObject().put("id", it.id).put("texto", it.texto).put("data", it.data))
            }
            return array.toString()
        }

        fun lerPerguntas(json: String?): List<Pergunta> {
            if (json.isNullOrBlank()) return emptyList()
            val array = JSONArray(json)
            return (0 until array.length()).map { i ->
                val o = array.getJSONObject(i)
                Pergunta(o.optString("id"), o.optString("texto"), o.optString("data"))
            }.filter { it.id.isNotBlank() }
        }
    }
}
