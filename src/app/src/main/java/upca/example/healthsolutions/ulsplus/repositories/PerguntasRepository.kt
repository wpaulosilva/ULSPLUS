package upca.example.healthsolutions.ulsplus.repositories

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import org.json.JSONArray
import org.json.JSONObject
import upca.example.healthsolutions.ulsplus.models.Pergunta
import javax.inject.Inject

// ROADMAP M3.3: as perguntas ficam só neste telemóvel (decisão: guardar e mostrar na consulta).
// Não vão para o Firestore nem para nenhum profissional.
class PerguntasRepository @Inject constructor(
    @ApplicationContext context: Context
) {
    private val prefs = context.getSharedPreferences("perguntas", Context.MODE_PRIVATE)

    fun fetchPerguntas(): Flow<ResultWrapper<List<Pergunta>>> = flow {
        try {
            emit(ResultWrapper.Loading())
            emit(ResultWrapper.Success(lerPerguntas(prefs.getString(CHAVE, null))))
        } catch (e: Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: "Read failed"))
        }
    }.flowOn(Dispatchers.IO)

    fun guardarPerguntas(perguntas: List<Pergunta>): Flow<ResultWrapper<List<Pergunta>>> = flow {
        try {
            emit(ResultWrapper.Loading())
            prefs.edit().putString(CHAVE, escreverPerguntas(perguntas)).apply()
            emit(ResultWrapper.Success(perguntas))
        } catch (e: Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: "Save failed"))
        }
    }.flowOn(Dispatchers.IO)

    companion object {
        private const val CHAVE = "lista"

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
            }
        }
    }
}
