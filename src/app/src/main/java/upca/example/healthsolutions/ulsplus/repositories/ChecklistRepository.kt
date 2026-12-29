package upca.example.healthsolutions.ulsplus.repositories

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

// «A minha casa é segura?»: guarda neste telemóvel os pontos já verificados (índices da lista)
class ChecklistRepository @Inject constructor(
    @ApplicationContext context: Context
) {
    private val prefs = context.getSharedPreferences("checklist", Context.MODE_PRIVATE)

    fun fetchVerificados(lista: String): Flow<ResultWrapper<Set<Int>>> = flow {
        try {
            emit(ResultWrapper.Loading())
            emit(ResultWrapper.Success(lerVerificados(prefs.getString(lista, null))))
        } catch (e: Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: "Read failed"))
        }
    }.flowOn(Dispatchers.IO)

    fun guardarVerificados(lista: String, verificados: Set<Int>): Flow<ResultWrapper<Set<Int>>> = flow {
        try {
            emit(ResultWrapper.Loading())
            prefs.edit().putString(lista, escreverVerificados(verificados)).apply()
            emit(ResultWrapper.Success(verificados))
        } catch (e: Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: "Save failed"))
        }
    }.flowOn(Dispatchers.IO)

    companion object {
        fun escreverVerificados(verificados: Set<Int>): String = verificados.sorted().joinToString(",")

        fun lerVerificados(texto: String?): Set<Int> =
            texto?.split(",")?.mapNotNull { it.trim().toIntOrNull() }?.toSet() ?: emptySet()
    }
}
