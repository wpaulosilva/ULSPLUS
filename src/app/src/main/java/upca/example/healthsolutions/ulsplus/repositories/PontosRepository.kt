package upca.example.healthsolutions.ulsplus.repositories

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldPath
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull
import upca.example.healthsolutions.ulsplus.models.Parceiro
import upca.example.healthsolutions.ulsplus.models.PontosDoUtente
import upca.example.healthsolutions.ulsplus.models.Troca
import upca.example.healthsolutions.ulsplus.models.lerPontos
import upca.example.healthsolutions.ulsplus.ui.pontos.PONTOS_ATIVIDADES
import upca.example.healthsolutions.ulsplus.ui.pontos.novoIdDeTroca
import javax.inject.Inject

const val ERRO_TROCA_SEM_REDE = "sem-rede-troca"
const val ESPERA_TROCA_MS = 15_000L

// ROADMAP M7.2 / M7.3: pontos, trocas e parceiros. As regras do Firestore validam cada mudança.
class PontosRepository(
    private val db: FirebaseFirestore,
    private val uidAtual: () -> String?
) {
    @Inject constructor(db: FirebaseFirestore, auth: FirebaseAuth) : this(db, { auth.currentUser?.uid })

    fun fetchPontos(): Flow<ResultWrapper<PontosDoUtente>> = flow {
        try {
            emit(ResultWrapper.Loading())
            val uid = uidAtual()
            if (uid == null) {
                emit(ResultWrapper.Error(ERRO_SEM_SESSAO_DADOS))
            } else {
                db.collection("users").document(uid).snapshotComErro().collect {
                    emit(ResultWrapper.Success(lerPontos(it.data)))
                }
            }
        } catch (e: Exception) {
            emit(ResultWrapper.Error(mensagemDoErro(e)))
        }
    }.flowOn(Dispatchers.IO)

    // devolve os pontos ganhos agora (0 se a atividade já contou). Sem await: sem rede fica na fila.
    suspend fun ganhar(atividade: String): Long {
        val pontos = PONTOS_ATIVIDADES[atividade] ?: return 0
        val uid = uidAtual() ?: return 0
        val doc = db.collection("users").document(uid)
        return try {
            val atual = try { doc.get().await() } catch (e: Exception) { doc.get(Source.CACHE).await() }
            if (!atual.exists() || lerPontos(atual.data).atividades.containsKey(atividade)) return 0
            doc.update(
                FieldPath.of("atividades", atividade), FieldValue.serverTimestamp(),
                "pontosAcumulados", FieldValue.increment(pontos)
            )
            pontos
        } catch (e: Exception) {
            0
        }
    }

    fun fetchParceiros(): Flow<ResultWrapper<List<Parceiro>>> = flow {
        try {
            emit(ResultWrapper.Loading())
            val lidos = db.collection("parceiros").whereEqualTo("ativo", true).get().await()
                .documents.mapNotNull { d -> d.toObject(Parceiro::class.java)?.also { it.id = d.id } }
                .sortedWith(compareBy({ it.pontos }, { it.nome }))
            emit(ResultWrapper.Success(lidos))
        } catch (e: Exception) {
            emit(ResultWrapper.Error(mensagemDoErro(e)))
        }
    }.flowOn(Dispatchers.IO)

    // a troca precisa de internet: as regras confirmam o parceiro e o saldo no servidor
    fun trocar(parceiro: Parceiro): Flow<ResultWrapper<Troca>> = flow {
        try {
            emit(ResultWrapper.Loading())
            val uid = uidAtual()
            if (uid == null) {
                emit(ResultWrapper.Error(ERRO_SEM_SESSAO_DADOS))
            } else {
                val id = novoIdDeTroca()
                val gravacao = db.collection("users").document(uid).update(
                    FieldPath.of("trocas", id),
                    mapOf("parceiro" to parceiro.id, "pontos" to parceiro.pontos, "em" to FieldValue.serverTimestamp()),
                    "pontosGastos", FieldValue.increment(parceiro.pontos)
                )
                if (withTimeoutOrNull(ESPERA_TROCA_MS) { gravacao.await() } == null) {
                    emit(ResultWrapper.Error(ERRO_TROCA_SEM_REDE))
                } else {
                    emit(ResultWrapper.Success(Troca(id, parceiro.id, parceiro.pontos)))
                }
            }
        } catch (e: Exception) {
            emit(ResultWrapper.Error(mensagemDoErro(e)))
        }
    }.flowOn(Dispatchers.IO)
}
