package upca.example.healthsolutions.ulsplus

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import upca.example.healthsolutions.ulsplus.ui.seguranca.CartoesViewModel
import upca.example.healthsolutions.ulsplus.ui.seguranca.TEMA_QUEDAS
import upca.example.healthsolutions.ulsplus.ui.seguranca.quadradosQuedas
import upca.example.healthsolutions.ulsplus.ui.seguranca.temaSeguranca
import upca.example.healthsolutions.ulsplus.ui.seguranca.temasSeguranca

// ROADMAP M3.1: cartões dos temas de segurança
class CartoesViewModelTest {

    @Test
    fun abreNoCartaoPedido_eViraParaAResposta() {
        val viewModel = CartoesViewModel()
        viewModel.abrir(TEMA_QUEDAS, 2)
        assertEquals(2, viewModel.uiState.value.indice)
        assertEquals("O que devo fazer quando me levanto à noite?", viewModel.uiState.value.texto)
        viewModel.virar()
        assertEquals("Acenda a luz antes de começar a andar.", viewModel.uiState.value.texto)
    }

    @Test
    fun mudarDeCartao_voltaAPergunta_eNaoPassaDosLimites() {
        val viewModel = CartoesViewModel()
        viewModel.abrir("identificacao", 0)
        assertFalse(viewModel.uiState.value.temAnterior)
        viewModel.anterior()
        assertEquals(0, viewModel.uiState.value.indice)

        viewModel.virar()
        viewModel.seguinte()
        assertEquals(1, viewModel.uiState.value.indice)
        assertFalse(viewModel.uiState.value.virado)

        viewModel.seguinte()
        viewModel.seguinte()
        assertEquals(2, viewModel.uiState.value.indice)
        assertFalse(viewModel.uiState.value.temSeguinte)
    }

    @Test
    fun cartaoForaDoLimite_ficaNoUltimo_eTemaDesconhecido_abreOPrimeiro() {
        val viewModel = CartoesViewModel()
        viewModel.abrir("cirurgia", 99)
        assertEquals(2, viewModel.uiState.value.indice)
        assertEquals(temasSeguranca.first().id, temaSeguranca("nao-existe").id)
    }

    @Test
    fun conteudo_comoNoFigma() {
        assertEquals(listOf(TEMA_QUEDAS, "identificacao", "medicacao-segura", "cirurgia"), temasSeguranca.map { it.id })
        // cada quadrado de «Evitar quedas» abre o cartão com o mesmo índice
        assertEquals(quadradosQuedas.size, temaSeguranca(TEMA_QUEDAS).cartoes.size)
        assertTrue(temasSeguranca.drop(1).all { it.cartoes.size == 3 && it.resumo.isNotBlank() })
    }
}
