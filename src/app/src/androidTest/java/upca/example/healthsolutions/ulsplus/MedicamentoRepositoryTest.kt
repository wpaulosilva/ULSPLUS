package upca.example.healthsolutions.ulsplus

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.firebase.Timestamp
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import upca.example.healthsolutions.ulsplus.models.Medicamento
import upca.example.healthsolutions.ulsplus.repositories.MedicamentoRepository
import upca.example.healthsolutions.ulsplus.repositories.ResultWrapper
import upca.example.healthsolutions.ulsplus.ui.medicamentos.textoParaPesquisar
import java.util.Date

// ROADMAP M4.1: ler a ficha do catálogo pelo código nacional ou pelo GTIN.
// Dados inventados, num Firestore só de testes e sem internet.
@RunWith(AndroidJUnit4::class)
class MedicamentoRepositoryTest {

    private val repository = MedicamentoRepository(FirestoreDeTeste.db)
    private val codigo = FirestoreDeTeste.contaNova("medicamento")
    private val gtin1 = "$codigo-gtin1"
    private val gtin2 = "$codigo-gtin2"

    private fun guardar(campos : Map<String, Any>) {
        // sem internet a escrita fica na cache; não se espera pelo servidor
        FirestoreDeTeste.db.collection("medicamentos").document(codigo).set(campos)
    }

    private fun procurar(codigo : String) : Medicamento? = runBlocking {
        withTimeout(20_000) {
            val result = repository.fetchMedicamento(codigo).first { it !is ResultWrapper.Loading }
            assertTrue(result.message, result is ResultWrapper.Success)
            result.data
        }
    }

    @Test
    fun peloCodigoNacional_leTodosOsCampos() {
        val data = Timestamp(Date(1_798_000_000_000L))
        guardar(mapOf(
            "gtins" to listOf(gtin1), "numeroUe" to "EU/1/00/000/001", "apresentacaoPt" to true, "nome" to "Medicamento A", "substanciasAtivas" to listOf("Substância X", "Substância Y"),
            "forma" to "Comprimido", "dosagem" to "500 mg", "apresentacao" to "20 comprimidos", "laboratorio" to "Laboratório",
            "indicacoes" to "Para que serve", "comoTomar" to "Como se toma", "precaucoes" to "Cuidados",
            "explicacaoSimples" to "Explicação", "verificado" to true,
            "fonte" to "Demonstração", "fonteUrl" to "https://exemplo.pt", "atualizadoEm" to data
        ))
        assertEquals(
            Medicamento(
                codigo = codigo, gtins = listOf(gtin1), numeroUe = "EU/1/00/000/001", apresentacaoPt = true, nome = "Medicamento A",
                substanciasAtivas = listOf("Substância X", "Substância Y"), forma = "Comprimido", dosagem = "500 mg",
                apresentacao = "20 comprimidos", laboratorio = "Laboratório", indicacoes = "Para que serve",
                comoTomar = "Como se toma", precaucoes = "Cuidados", explicacaoSimples = "Explicação", verificado = true,
                fonte = "Demonstração", fonteUrl = "https://exemplo.pt", atualizadoEm = data
            ),
            procurar(codigo)
        )
    }

    @Test
    fun peloGtin_encontraAMesmaFicha() {
        guardar(mapOf("nome" to "Medicamento A", "gtins" to listOf(gtin1, gtin2)))
        assertEquals(codigo, procurar(gtin1)?.codigo)
        assertEquals(codigo, procurar(gtin2)?.codigo)
    }

    @Test
    fun fichaIncompleta_naoFalha() {
        guardar(mapOf("nome" to "Medicamento A"))
        val medicamento = procurar(codigo)!!
        assertTrue(medicamento.gtins.isEmpty() && medicamento.substanciasAtivas.isEmpty())
        assertFalse(medicamento.verificado || medicamento.apresentacaoPt)
    }

    @Test
    fun lista_trazTodasAsFichas() = runBlocking {
        guardar(mapOf("nome" to "Medicamento A"))
        val result = withTimeout(20_000) { repository.fetchMedicamentos().first { it !is ResultWrapper.Loading } }
        assertTrue(result.message, result is ResultWrapper.Success)
        assertEquals("Medicamento A", result.data?.firstOrNull { it.codigo == codigo }?.nome)
    }

    @Test
    fun codigoDesconhecido_devolveNull() {
        assertNull(procurar("$codigo-nao-existe"))
    }

    // ROADMAP M4.3: o catálogo do Infomed é grande; pesquisa pelo início do nome ou da substância
    private fun pesquisar(texto : String) = runBlocking {
        withTimeout(20_000) { repository.pesquisarCatalogo(texto).first { it !is ResultWrapper.Loading } }
    }

    @Test
    fun pesquisa_peloInicioDoNomeOuDaSubstancia() {
        val marca = textoParaPesquisar(codigo) // diferente em cada execução
        guardar(mapOf("nome" to "Medicamento A", "dosagem" to "500 mg",
            "nomePesquisa" to "$marca medicamento a 500 mg comprimido", "substanciaPesquisa" to "${marca}x substancia"))
        assertEquals(listOf(codigo), pesquisar("$marca Medicamento").data?.map { it.codigo })
        assertEquals(listOf(codigo), pesquisar("${marca}X").data?.map { it.codigo })
        // palavras por outra ordem: procura pela primeira e a lista filtra o resto no telemóvel
        assertEquals(listOf(codigo), pesquisar("$marca 500 medicamento").data?.map { it.codigo })
    }

    @Test
    fun pesquisa_comMenosDeDuasLetras_naoProcura() {
        val result = pesquisar("a")
        assertTrue(result is ResultWrapper.Success && result.data!!.isEmpty())
    }

    @Test
    fun pesquisa_semNadaNaCacheESemRede_avisa() {
        val result = pesquisar("zzz${textoParaPesquisar(codigo)}")
        assertTrue(result is ResultWrapper.Error)
    }
}
