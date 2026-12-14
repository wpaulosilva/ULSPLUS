package upca.example.healthsolutions.ulsplus.repositories

import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import upca.example.healthsolutions.ulsplus.models.EstadoToma
import upca.example.healthsolutions.ulsplus.models.Toma
import java.util.Date
import javax.inject.Inject

class TomaRepository @Inject constructor(
    private val db: FirebaseFirestore
) {
    // tomas que ainda faltam tomar
    private val estadosPorTomar = listOf(
        EstadoToma.agendada.name,
        EstadoToma.notificada.name,
        EstadoToma.adiada.name
    )

    fun fetchProximaToma(userId: String): Flow<ResultWrapper<Toma?>> = flow {
        try {
            emit(ResultWrapper.Loading())
            db.collection("users")
                .document(userId)
                .collection("tomas")
                .whereIn("estado", estadosPorTomar)
                .snapshotFlow()
                .collect { result ->
                    val tomas = ArrayList<Toma>()
                    for (doc in result.documents) {
                        val toma = doc.toObject(Toma::class.java)
                        toma?.id = doc.id
                        toma?.let { tomas.add(it) }
                    }
                    val proximaToma = tomas.minByOrNull { it.dataHora?.toDate()?.time ?: Long.MAX_VALUE }
                    emit(ResultWrapper.Success(proximaToma))
                }
        } catch (e: Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: ""))
        }
    }.flowOn(Dispatchers.IO)

    fun confirmar(userId: String, tomaId: String): Flow<ResultWrapper<Unit>> = flow {
        try {
            emit(ResultWrapper.Loading())
            db.collection("users")
                .document(userId)
                .collection("tomas")
                .document(tomaId)
                .update(
                    mapOf(
                        "estado" to EstadoToma.tomada.name,
                        "confirmadaEm" to Timestamp(Date())
                    )
                )
            emit(ResultWrapper.Success(Unit))
        } catch (e: Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: ""))
        }
    }.flowOn(Dispatchers.IO)
}
