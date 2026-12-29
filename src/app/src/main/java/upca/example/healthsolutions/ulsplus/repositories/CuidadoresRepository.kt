package upca.example.healthsolutions.ulsplus.repositories

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import org.json.JSONArray
import org.json.JSONObject
import upca.example.healthsolutions.ulsplus.models.Cuidador
import javax.inject.Inject

// ROADMAP M8.1: os contactos dos cuidadores ficam só neste telemóvel (SharedPreferences).
// Não vão para o Firestore (as regras ainda não preveem cuidadores) e não são enviados a ninguém.
class CuidadoresRepository @Inject constructor(
    @ApplicationContext context: Context
) {
    private val prefs = context.getSharedPreferences("cuidadores", Context.MODE_PRIVATE)

    fun fetchCuidadores(): Flow<ResultWrapper<List<Cuidador>>> = flow {
        try {
            emit(ResultWrapper.Loading())
            emit(ResultWrapper.Success(lerCuidadores(prefs.getString(CHAVE, null))))
        } catch (e: Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: "Read failed"))
        }
    }.flowOn(Dispatchers.IO)

    fun guardarCuidadores(cuidadores: List<Cuidador>): Flow<ResultWrapper<List<Cuidador>>> = flow {
        try {
            emit(ResultWrapper.Loading())
            prefs.edit().putString(CHAVE, escreverCuidadores(cuidadores)).apply()
            emit(ResultWrapper.Success(cuidadores))
        } catch (e: Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: "Save failed"))
        }
    }.flowOn(Dispatchers.IO)

    companion object {
        private const val CHAVE = "lista"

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
            }
        }
    }
}
