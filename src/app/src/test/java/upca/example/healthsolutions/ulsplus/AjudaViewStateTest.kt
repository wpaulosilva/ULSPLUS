package upca.example.healthsolutions.ulsplus

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import upca.example.healthsolutions.ulsplus.ui.ajuda.AjudaViewState
import upca.example.healthsolutions.ulsplus.ui.ajuda.categoriasAjuda
import upca.example.healthsolutions.ulsplus.ui.ajuda.topicosAjuda

// ROADMAP M2.1: pesquisa e temas do ecrã Ajuda
class AjudaViewStateTest {

    @Test
    fun semPesquisa_mostraOTemaEscolhido() {
        val state = AjudaViewState(categoria = "Quedas")
        assertEquals(3, state.topicos.size)
        assertTrue(state.topicos.all { it.categoria == "Quedas" })
    }

    @Test
    fun pesquisa_procuraEmTodosOsTemas_semAcentos() {
        // «jejum» está em Exames, mas o tema escolhido é Medicação
        val state = AjudaViewState(categoria = "Medicação", pesquisa = "  JEJUM ")
        assertEquals(listOf("exames-jejum"), state.topicos.map { it.id })
        // «medicacao» sem acento encontra «medicação»
        assertTrue(AjudaViewState(pesquisa = "medicacao").topicos.isNotEmpty())
    }

    @Test
    fun pesquisa_semResultados() {
        assertTrue(AjudaViewState(pesquisa = "xyz123").topicos.isEmpty())
    }

    @Test
    fun cadaTemaTemTopicos_eOsIdsSaoUnicos() {
        categoriasAjuda.forEach { categoria ->
            assertTrue(categoria, AjudaViewState(categoria = categoria).topicos.isNotEmpty())
        }
        assertEquals(topicosAjuda.size, topicosAjuda.map { it.id }.toSet().size)
    }
}
