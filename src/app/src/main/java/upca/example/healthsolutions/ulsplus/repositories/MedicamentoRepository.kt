package upca.example.healthsolutions.ulsplus.repositories

import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.functions.FirebaseFunctions
import com.google.firebase.functions.FirebaseFunctionsException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.tasks.await
import upca.example.healthsolutions.ulsplus.models.Medicamento
import upca.example.healthsolutions.ulsplus.ui.medicamentos.agruparMedicamentos
import upca.example.healthsolutions.ulsplus.ui.medicamentos.palavrasParaPesquisar
import upca.example.healthsolutions.ulsplus.ui.medicamentos.pesquisarMedicamentos
import upca.example.healthsolutions.ulsplus.ui.medicamentos.podePesquisar
import javax.inject.Inject
import java.util.concurrent.TimeUnit

data class ConsultaCaixa(
    val medicamento: Medicamento?,
    val falhou: Boolean = false,
    val doInfomed: Boolean = false
)

class MedicamentoRepository @Inject constructor(
    private val db: FirebaseFirestore
) {
    // M4.5: uma consulta por leitura. A lista e as fichas do catálogo continuam a usar os seus listeners.
    suspend fun identificarCaixa(numero: String?, gtin: String?): ConsultaCaixa {
        val remoto = numero?.let { consultarInfomed(it) }
        if (remoto?.medicamento != null) return remoto

        val doc = try {
            numero?.let { db.collection("medicamentos").document(it).get().await() }
        } catch (e: FirebaseFirestoreException) {
            // Uma caixa pode estar na cache pelo GTIN mesmo sem o documento do NN.
            if (e.code != FirebaseFirestoreException.Code.UNAVAILABLE || gtin == null) throw e
            null
        }
        val porGtin = if (doc?.exists() != true && gtin != null) procurarGtin(gtin) else null
        val medicamento = doc?.toMedicamento() ?: porGtin?.documents?.firstOrNull()?.toMedicamento()
        val cacheVazia = medicamento == null && (doc?.metadata?.isFromCache == true || porGtin?.metadata?.isFromCache == true)
        val falhou = remoto?.falhou == true || cacheVazia
        return ConsultaCaixa(medicamento, falhou)
    }

    // O resultado por nome identifica a forma e a dosagem, mas não o NN da embalagem.
    suspend fun pesquisarPorNome(nome: String, forma: String): List<Medicamento> {
        val dados = chamarInfomed(mapOf("nome" to nome, "forma" to forma)).getOrNull() as? List<*>
        val fichas = dados.orEmpty().mapNotNull { lerFicha(it, null) }
        if (fichas.isNotEmpty()) return fichas
        val lista = agruparMedicamentos(procurarNoCatalogo(nome).medicamentos)
        return pesquisarMedicamentos(lista, nome).map { it.medicamento }
    }

    // ROADMAP M4.3: pesquisa no catálogo pelo início do nome ou da substância ativa.
    // O catálogo do Infomed tem milhares de fichas: não se lê a coleção toda.
    fun pesquisarCatalogo(pesquisa: String): Flow<ResultWrapper<List<Medicamento>>> = flow {
        try {
            emit(ResultWrapper.Loading())
            val resultado = procurarNoCatalogo(pesquisa)
            // nada e da cache quer dizer que o telemóvel ainda não conseguiu falar com o servidor
            if (resultado.medicamentos.isEmpty() && resultado.daCache) {
                emit(ResultWrapper.Error("Sem ligação à internet"))
            } else {
                emit(ResultWrapper.Success(resultado.medicamentos))
            }
        } catch (e: Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: ""))
        }
    }.flowOn(Dispatchers.IO)

    private class Encontrados(val medicamentos: List<Medicamento>, val daCache: Boolean)

    // primeiro tudo o que se escreveu («ben u ron 500»); se não houver, só a primeira palavra,
    // e a lista filtra o resto no telemóvel (palavras por outra ordem)
    private suspend fun procurarNoCatalogo(pesquisa: String): Encontrados {
        if (!podePesquisar(pesquisa)) return Encontrados(emptyList(), false)
        val palavras = palavrasParaPesquisar(pesquisa)
        val inteira = procurarPeloInicio(palavras.joinToString(" "), 60)
        if (inteira.medicamentos.isNotEmpty() || palavras.size == 1) return inteira
        return procurarPeloInicio(palavras.first(), 200)
    }

    private suspend fun procurarPeloInicio(inicio: String, limite: Long): Encontrados {
        val respostas = listOf("nomePesquisa", "substanciaPesquisa").map { campo ->
            db.collection("medicamentos")
                .orderBy(campo)
                .startAt(inicio)
                .endAt(inicio + "\uf8ff")
                .limit(limite)
                .get()
                .await()
        }
        return Encontrados(
            medicamentos = respostas.flatMap { r -> r.documents.mapNotNull { it.toMedicamento() } }.distinctBy { it.codigo },
            daCache = respostas.any { it.metadata.isFromCache }
        )
    }

    private suspend fun chamarInfomed(parametros: Map<String, String>): Result<Any?> {
        return try {
            val dados = FirebaseFunctions.getInstance("europe-west1")
                .getHttpsCallable("consultarMedicamento")
                .withTimeout(20, TimeUnit.SECONDS)
                .call(parametros)
                .await().data
            Result.success(dados)
        } catch (e: FirebaseFunctionsException) {
            Result.failure(e)
        } catch (e: java.io.IOException) {
            Result.failure(e)
        }
    }

    private suspend fun consultarInfomed(numero: String): ConsultaCaixa {
        val resposta = chamarInfomed(mapOf("numero" to numero))
        if (resposta.isFailure) return ConsultaCaixa(null, falhou = true)
        val dados = resposta.getOrNull() ?: return ConsultaCaixa(null)
        val medicamento = lerFicha(dados, numero) ?: return ConsultaCaixa(null, falhou = true)
        return ConsultaCaixa(medicamento, doInfomed = true)
    }

    private fun lerFicha(dados: Any?, numero: String?): Medicamento? {
        val ficha = dados as? Map<*, *> ?: return null
        val nome = ficha["nome"] as? String
        if (ficha["codigo"] != numero || nome.isNullOrBlank()) return null
        return Medicamento(
            codigo = numero,
            apresentacaoPt = numero != null,
            nome = nome,
            substanciasAtivas = (ficha["substanciasAtivas"] as? List<*>)?.filterIsInstance<String>().orEmpty(),
            forma = ficha["forma"] as? String,
            dosagem = ficha["dosagem"] as? String,
            laboratorio = ficha["laboratorio"] as? String,
            fonte = ficha["fonte"] as? String,
            fonteUrl = ficha["fonteUrl"] as? String
        )
    }

    // ROADMAP M4.1: o id do documento é o número de registo nacional; se não houver, procura pelo GTIN.
    // Devolve null quando o medicamento não está no catálogo.
    fun fetchMedicamento(codigo: String): Flow<ResultWrapper<Medicamento?>> = flow {
        try {
            emit(ResultWrapper.Loading())
            db.collection("medicamentos")
                .document(codigo)
                .snapshotComErro()
                .collect { doc ->
                    val medicamento = doc.toMedicamento() ?: fetchPorGtin(codigo)
                    emit(ResultWrapper.Success(medicamento))
                }
        } catch (e: Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: ""))
        }
    }.flowOn(Dispatchers.IO)

    // ROADMAP M4.3: o catálogo todo, para pesquisar no telemóvel; fica na cache e abre sem internet
    fun fetchMedicamentos(): Flow<ResultWrapper<List<Medicamento>>> = flow {
        try {
            emit(ResultWrapper.Loading())
            db.collection("medicamentos")
                .snapshotComErro()
                .collect { result ->
                    // vazio e da cache quer dizer que o telemóvel ainda não conseguiu falar com o servidor
                    if (result.isEmpty && result.metadata.isFromCache) {
                        emit(ResultWrapper.Error("Sem ligação à internet"))
                    } else {
                        val medicamentos = ArrayList<Medicamento>()
                        for (doc in result.documents) {
                            val medicamento = doc.toMedicamento()
                            medicamento?.let { medicamentos.add(it) }
                        }
                        emit(ResultWrapper.Success(medicamentos.toList()))
                    }
                }
        } catch (e: Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: ""))
        }
    }.flowOn(Dispatchers.IO)

    private suspend fun procurarGtin(gtin: String) = db.collection("medicamentos")
        .whereArrayContains("gtins", gtin)
        .limit(1)
        .get()
        .await()

    private suspend fun fetchPorGtin(gtin: String): Medicamento? =
        procurarGtin(gtin).documents.firstOrNull()?.toMedicamento()

    private fun DocumentSnapshot.toMedicamento(): Medicamento? {
        val medicamento = toObject(Medicamento::class.java)
        medicamento?.codigo = id
        return medicamento
    }
}
