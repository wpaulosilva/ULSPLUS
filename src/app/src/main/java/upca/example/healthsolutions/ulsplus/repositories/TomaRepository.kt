package upca.example.healthsolutions.ulsplus.repositories

import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import upca.example.healthsolutions.ulsplus.models.EstadoToma
import upca.example.healthsolutions.ulsplus.models.Toma
import upca.example.healthsolutions.ulsplus.models.Utente
import upca.example.healthsolutions.ulsplus.ui.medicacao.HORAS_MAX_AVISO
import upca.example.healthsolutions.ulsplus.ui.medicacao.expirou
import upca.example.healthsolutions.ulsplus.ui.medicacao.proximaAExpirar
import upca.example.healthsolutions.ulsplus.ui.medicacao.tomasExpiradas
import java.util.Date
import kotlinx.coroutines.tasks.await
import com.google.firebase.firestore.FieldValue
import javax.inject.Inject

// sem o perfil no telemóvel não se sabe o prazo: espera-se pelo maior (o último de PRAZOS_CONFIRMACAO)
const val PRAZO_MAXIMO = 120L

// ROADMAP M6.2: resultado de ver os prazos — as que acabaram agora e a próxima a acabar
data class PrazosVistos(
    val naoConfirmadas : List<Toma> = emptyList(),
    val proxima : Toma? = null,
    val prazoMinutos : Long = 30
)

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

    // ROADMAP M5.3: «Tomei agora» de um medicamento «Só se precisar» (sem await: funciona sem rede)
    fun registarTomaAgora(userId: String, medicacaoId: String): Flow<ResultWrapper<Unit>> = flow {
        try {
            emit(ResultWrapper.Loading())
            val doc = db.collection("users").document(userId).collection("tomas").document()
            val agora = Timestamp(Date())
            doc.set(Toma(id = doc.id, idMedicacao = medicacaoId, dataHora = agora,
                estado = EstadoToma.tomada, confirmadaEm = agora))
            emit(ResultWrapper.Success(Unit))
        } catch (e: Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: ""))
        }
    }.flowOn(Dispatchers.IO)

    // ROADMAP M5.3: todas as tomas por confirmar (o Início escolhe a que ainda está no prazo)
    fun fetchTomasPorTomar(userId: String): Flow<ResultWrapper<List<Toma>>> = flow {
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
                    emit(ResultWrapper.Success(tomas.toList()))
                }
        } catch (e: Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: ""))
        }
    }.flowOn(Dispatchers.IO)

    // ROADMAP M5.3: deixa em users/{uid}/tomas só as tomas futuras que estão no horário.
    // Junta as que faltam e apaga as agendadas que já não existem (horário mudado ou medicação apagada).
    // Não mexe nas tomas passadas nem nas já confirmadas (histórico).
    fun agendarTomas(userId: String, medicacaoId: String, datas: List<Date>): Flow<ResultWrapper<Unit>> = flow {
        try {
            emit(ResultWrapper.Loading())
            val colecao = db.collection("users").document(userId).collection("tomas")
            val existentes = colecao.whereEqualTo("idMedicacao", medicacaoId).get().await()
            val agora = Date()
            val queridas = datas.filter { it.after(agora) }.map { it.time }.toSet()
            val jaHa = HashSet<Long>()
            val batch = db.batch()
            for (doc in existentes.documents) {
                val toma = doc.toObject(Toma::class.java) ?: continue
                val quando = toma.dataHora?.toDate() ?: continue
                if (toma.estado == EstadoToma.agendada && quando.after(agora) && quando.time !in queridas) {
                    batch.delete(doc.reference)
                } else {
                    jaHa.add(quando.time)
                }
            }
            for (millis in queridas - jaHa) {
                val doc = colecao.document()
                batch.set(doc, Toma(id = doc.id, idMedicacao = medicacaoId, dataHora = Timestamp(Date(millis))))
            }
            batch.commit()
            emit(ResultWrapper.Success(Unit))
        } catch (e: Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: ""))
        }
    }.flowOn(Dispatchers.IO)

    // ROADMAP M10.1: as tomas de todos os medicamentos (id -> datas), um de cada vez,
    // para o ecrã que a pessoa abrir não ficar à espera destes pedidos
    fun agendarTomasDeTodas(userId: String, datas: Map<String, List<Date>>): Flow<ResultWrapper<Unit>> = flow {
        try {
            emit(ResultWrapper.Loading())
            for ((medicacaoId, lista) in datas) {
                agendarTomas(userId, medicacaoId, lista).collect()
            }
            emit(ResultWrapper.Success(Unit))
        } catch (e: Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: ""))
        }
    }.flowOn(Dispatchers.IO)

    // ROADMAP M5.3: tomas a partir de uma data (para o histórico)
    fun fetchTomasDesde(userId: String, desde: Date): Flow<ResultWrapper<List<Toma>>> = flow {
        try {
            emit(ResultWrapper.Loading())
            db.collection("users")
                .document(userId)
                .collection("tomas")
                .whereGreaterThanOrEqualTo("dataHora", Timestamp(desde))
                .snapshotFlow()
                .collect { result ->
                    val tomas = ArrayList<Toma>()
                    for (doc in result.documents) {
                        val toma = doc.toObject(Toma::class.java)
                        toma?.id = doc.id
                        toma?.let { tomas.add(it) }
                    }
                    emit(ResultWrapper.Success(tomas.sortedBy { it.dataHora?.toDate()?.time ?: 0L }))
                }
        } catch (e: Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: ""))
        }
    }.flowOn(Dispatchers.IO)

    // passou o prazo sem confirmação: fica «não confirmada» (e deixa de aparecer como próxima toma)
    fun marcarNaoConfirmadas(userId: String, tomaIds: List<String>): Flow<ResultWrapper<Unit>> = flow {
        try {
            emit(ResultWrapper.Loading())
            if (tomaIds.isNotEmpty()) {
                val batch = db.batch()
                val colecao = db.collection("users").document(userId).collection("tomas")
                tomaIds.forEach { batch.update(colecao.document(it), "estado", EstadoToma.naoConfirmada.name) }
                batch.commit()
            }
            emit(ResultWrapper.Success(Unit))
        } catch (e: Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: ""))
        }
    }.flowOn(Dispatchers.IO)

    // ROADMAP M6.2: fim do prazo com a app fechada. Passa a «não confirmada» o que ficou por confirmar
    // nas últimas 24 horas. medicacaoId e quando: a toma do alarme, criada se ainda não existir.
    fun fecharForaDoPrazo(userId: String, agora: Date, medicacaoId: String? = null, quando: Date? = null): Flow<ResultWrapper<PrazosVistos>> = flow {
        try {
            emit(ResultWrapper.Loading())
            val utente = db.collection("users").document(userId)
            val prazo = try {
                utente.get().await().toObject(Utente::class.java)?.prazoConfirmacao ?: 30
            } catch (e: Exception) {
                PRAZO_MAXIMO
            }
            val colecao = utente.collection("tomas")
            val desde = Date(agora.time - HORAS_MAX_AVISO * 3_600_000L)
            val result = colecao
                .whereGreaterThanOrEqualTo("dataHora", Timestamp(desde))
                .whereLessThanOrEqualTo("dataHora", Timestamp(agora))
                .get().await()
            val tomas = ArrayList<Toma>()
            for (doc in result.documents) {
                val toma = doc.toObject(Toma::class.java)
                toma?.id = doc.id
                toma?.let { tomas.add(it) }
            }
            val batch = db.batch()
            // ROADMAP M5.3: tomas além dos 7 dias ainda não estão criadas
            if (medicacaoId != null && quando != null && !quando.before(desde) && !quando.after(agora) &&
                tomas.none { it.idMedicacao == medicacaoId && it.dataHora?.toDate()?.time == quando.time }) {
                val doc = colecao.document()
                val nova = Toma(id = doc.id, idMedicacao = medicacaoId, dataHora = Timestamp(quando))
                if (expirou(nova, agora, prazo)) batch.set(doc, nova)
                tomas.add(nova)
            }
            val expiradas = tomasExpiradas(tomas, agora, prazo)
            expiradas.forEach { batch.update(colecao.document(it.id!!), "estado", EstadoToma.naoConfirmada.name) }
            if (expiradas.isNotEmpty()) batch.commit()
            emit(ResultWrapper.Success(PrazosVistos(
                expiradas.map { it.copy(estado = EstadoToma.naoConfirmada) }, proximaAExpirar(tomas, agora, prazo), prazo)))
        } catch (e: Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: ""))
        }
    }.flowOn(Dispatchers.IO)

    // ROADMAP M5.3: confirma uma vez só; a segunda vez não muda a hora da confirmação
    fun confirmar(userId: String, tomaId: String): Flow<ResultWrapper<Unit>> = flow {
        try {
            emit(ResultWrapper.Loading())
            val toma = db.collection("users")
                .document(userId)
                .collection("tomas")
                .document(tomaId)
            if (toma.get().await().getString("estado") == EstadoToma.tomada.name) {
                emit(ResultWrapper.Success(Unit))
                return@flow
            }
            toma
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
