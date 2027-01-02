package upca.example.healthsolutions.ulsplus.repositories

import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import org.json.JSONArray
import org.json.JSONObject
import upca.example.healthsolutions.ulsplus.models.Cuidador
import upca.example.healthsolutions.ulsplus.models.EstadoCuidador
import javax.inject.Inject

// ROADMAP M8.1: os contactos dos cuidadores ficam na conta do utente (users/{uid}/cuidadores).
// A app nunca escreve o estado de quem já lá está: esse é do servidor (ver EstadoCuidador).
class CuidadoresRepository(
    private val context: Context,
    private val db: FirebaseFirestore,
    private val uidAtual: () -> String?,
    private val comFicheiroGeral: Boolean = true
) {
    @Inject constructor(@ApplicationContext context: Context, db: FirebaseFirestore, auth: FirebaseAuth) :
        this(context, db, { auth.currentUser?.uid })

    // id -> telefone do que está guardado
    private var guardados = emptyMap<String, String>()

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
                    guardados = cuidadores.associate { it.id to it.telefone }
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
                (guardados.keys - cuidadores.map { it.id }.toSet()).forEach { batch.delete(colecao.document(it)) }
                // ROADMAP M8.1: contacto novo ou com outro número ainda não foi contactado
                val novos = cuidadores.map {
                    if (guardados[it.id] == it.telefone) it else it.copy(estado = EstadoCuidador.porContactar)
                }
                novos.forEach {
                    if (guardados[it.id] == it.telefone) {
                        batch.set(colecao.document(it.id), mapOf("id" to it.id, "nome" to it.nome), SetOptions.merge())
                    } else {
                        batch.set(colecao.document(it.id), it)
                    }
                }
                batch.commit()
                guardados = novos.associate { it.id to it.telefone }
                emit(ResultWrapper.Success(novos))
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
                    .put("telefone", it.telefone))
            }
            return array.toString()
        }

        fun lerCuidadores(json: String?): List<Cuidador> {
            if (json.isNullOrBlank()) return emptyList()
            val array = JSONArray(json)
            return (0 until array.length()).map { i ->
                val o = array.getJSONObject(i)
                Cuidador(o.optString("id"), o.optString("nome"), o.optString("telefone"))
            }.filter { it.id.isNotBlank() }
        }
    }
}
