package upca.example.healthsolutions.ulsplus

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import upca.example.healthsolutions.ulsplus.ui.aprender.QuizViewModel
import upca.example.healthsolutions.ulsplus.ui.aprender.quiz
import upca.example.healthsolutions.ulsplus.ui.aprender.quizzes

// ROADMAP M7.1: quizzes do separador Aprender
class QuizViewModelTest {

    @Test
    fun conteudo_cadaPerguntaTemUmaRespostaCerta_eUmGuiaDaULSBE() {
        assertEquals(listOf("medicacao", "quedas"), quizzes.map { it.id })
        quizzes.forEach { q ->
            assertTrue(q.guia.pdf.startsWith("https://www.ulsbe.min-saude.pt/"))
            q.perguntas.forEach { p ->
                assertEquals(3, p.respostas.size)
                assertTrue(p.certa in p.respostas.indices)
                assertTrue(p.explicacao.isNotBlank())
            }
        }
    }

    @Test
    fun responderTudoCerto_acerta3de3() {
        val viewModel = QuizViewModel()
        viewModel.abrir("quedas")
        quiz("quedas").perguntas.forEach { p ->
            viewModel.escolher(p.certa)
            viewModel.seguinte()
        }
        assertTrue(viewModel.uiState.value.terminado)
        assertEquals(3, viewModel.uiState.value.acertos)
    }

    @Test
    fun soContaAPrimeiraEscolha_eNaoAvancaSemResposta() {
        val viewModel = QuizViewModel()
        viewModel.abrir("medicacao")
        viewModel.seguinte()
        assertEquals(0, viewModel.uiState.value.indice)

        viewModel.escolher(0)              // errada (a certa é a B)
        viewModel.escolher(1)              // já não conta
        assertFalse(viewModel.uiState.value.acertou)
        assertEquals(0, viewModel.uiState.value.acertos)

        viewModel.seguinte()
        assertEquals(1, viewModel.uiState.value.indice)
        assertFalse(viewModel.uiState.value.respondeu)
    }

    @Test
    fun repetir_voltaAoInicioDoMesmoQuiz() {
        val viewModel = QuizViewModel()
        viewModel.abrir("quedas")
        viewModel.escolher(1)
        viewModel.seguinte()
        viewModel.repetir()
        assertEquals("quedas", viewModel.uiState.value.quiz.id)
        assertEquals(0, viewModel.uiState.value.indice)
        assertEquals(0, viewModel.uiState.value.acertos)
    }
}
