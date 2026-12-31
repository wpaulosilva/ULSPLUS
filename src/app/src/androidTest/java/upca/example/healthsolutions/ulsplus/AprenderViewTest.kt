package upca.example.healthsolutions.ulsplus

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import upca.example.healthsolutions.ulsplus.ui.aprender.AprenderContent
import upca.example.healthsolutions.ulsplus.ui.aprender.QuizContent
import upca.example.healthsolutions.ulsplus.ui.aprender.QuizViewModel
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme

// ROADMAP M7.1: separador Aprender e quiz no telemóvel
@RunWith(AndroidJUnit4::class)
class AprenderViewTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun aprender_abreALiteracia_eOsQuizzes() {
        var literacia = false
        var aberto : String? = null
        composeTestRule.setContent {
            ULSPLUSTheme { AprenderContent(onLiteracia = { literacia = true }, onQuiz = { aberto = it.id }) }
        }
        composeTestRule.onNodeWithText("Abrir").performClick()
        composeTestRule.onNodeWithText("Quiz: Evitar quedas").performScrollTo().performClick()
        assertEquals(true, literacia)
        assertEquals("quedas", aberto)
    }

    @Test
    fun quiz_respostaErrada_mostraACerta_eChegaAoResultado() {
        val viewModel = QuizViewModel()
        viewModel.abrir("quedas")
        composeTestRule.setContent {
            val uiState by viewModel.uiState.collectAsState()
            ULSPLUSTheme {
                QuizContent(
                    uiState = uiState,
                    onEscolher = { viewModel.escolher(it) },
                    onSeguinte = { viewModel.seguinte() },
                    onRepetir = { viewModel.repetir() }
                )
            }
        }
        composeTestRule.onNodeWithText("Pergunta 1 de 3").assertIsDisplayed()
        composeTestRule.onNodeWithText("Escolha uma resposta").performScrollTo().assertIsNotEnabled()

        // errada
        composeTestRule.onNodeWithText("Andar depressa").performClick()
        composeTestRule.onNodeWithText("Não é bem assim. A resposta certa é a B.").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Pergunta seguinte").performScrollTo().performClick()

        // certas
        composeTestRule.onNodeWithText("Sentar-se primeiro e levantar-se devagar").performScrollTo().performClick()
        composeTestRule.onNodeWithText("Muito bem!").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Pergunta seguinte").performScrollTo().performClick()
        composeTestRule.onNodeWithText("Sentar-se e pedir ajuda").performScrollTo().performClick()
        composeTestRule.onNodeWithText("Ver resultado").performScrollTo().performClick()

        composeTestRule.onNodeWithText("Acertou 2 de 3!").assertIsDisplayed()
        composeTestRule.onNodeWithText("Repetir o quiz").performScrollTo().performClick()
        composeTestRule.onNodeWithText("Pergunta 1 de 3").assertIsDisplayed()
    }

    // ROADMAP M7.1: desafios práticos abrem a checklist e o jogo da memória
    @Test
    fun desafiosPraticos_abremAChecklistEOJogo() {
        var checklist = 0
        var jogo = 0
        composeTestRule.setContent {
            ULSPLUSTheme { AprenderContent(onChecklist = { checklist++ }, onJogo = { jogo++ }) }
        }
        composeTestRule.onNodeWithText("Desafios práticos").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("A minha casa é segura?").performScrollTo().performClick()
        composeTestRule.onNodeWithText("Jogo da memória").performScrollTo().performClick()
        assertEquals(1, checklist)
        assertEquals(1, jogo)
    }
}
