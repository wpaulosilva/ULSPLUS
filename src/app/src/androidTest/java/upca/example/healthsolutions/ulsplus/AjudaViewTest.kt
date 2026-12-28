package upca.example.healthsolutions.ulsplus

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import upca.example.healthsolutions.ulsplus.ui.ajuda.AjudaContent
import upca.example.healthsolutions.ulsplus.ui.ajuda.AjudaViewModel
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme

// ROADMAP M2.1: testa o ecrã Ajuda no telemóvel (não precisa de Firebase)
@RunWith(AndroidJUnit4::class)
class AjudaViewTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun abrirAjuda() {
        val viewModel = AjudaViewModel()
        composeTestRule.setContent {
            val uiState by viewModel.uiState.collectAsState()
            ULSPLUSTheme {
                AjudaContent(
                    uiState = uiState,
                    onPesquisa = { viewModel.updatePesquisa(it) },
                    onCategoria = { viewModel.updateCategoria(it) },
                    onToggle = { viewModel.toggleTopico(it) }
                )
            }
        }
    }

    @Test
    fun abreComOPrimeiroTopicoAberto() {
        abrirAjuda()
        composeTestRule.onNodeWithText("Ajuda por tema").assertIsDisplayed()
        composeTestRule.onNodeWithText("Esqueci-me de tomar um medicamento").assertIsDisplayed()
        composeTestRule.onNodeWithText("Não tome uma dose a dobrar", substring = true).assertIsDisplayed()
        composeTestRule.onNodeWithText("Ouvir").assertIsDisplayed()
    }

    @Test
    fun mudarDeTema_mostraOsTopicosDesseTema() {
        abrirAjuda()
        composeTestRule.onNodeWithText("Quedas").performClick()
        composeTestRule.onNodeWithText("Como tornar a casa mais segura").assertIsDisplayed()
        composeTestRule.onNodeWithText("Esqueci-me de tomar um medicamento").assertDoesNotExist()
    }

    @Test
    fun abrirEFecharUmTopico() {
        abrirAjuda()
        composeTestRule.onNodeWithText("Tenho um efeito que não esperava").performClick()
        composeTestRule.onNodeWithText("Anote o que sentiu", substring = true).assertIsDisplayed()
        composeTestRule.onNodeWithText("Tenho um efeito que não esperava").performClick()
        composeTestRule.onNodeWithText("Anote o que sentiu", substring = true).assertDoesNotExist()
    }

    @Test
    fun pesquisarComEsemResultados() {
        abrirAjuda()
        composeTestRule.onNodeWithContentDescription("Procurar um tópico").performTextInput("jejum")
        composeTestRule.onNodeWithText("Resultados da pesquisa").assertIsDisplayed()
        composeTestRule.onNodeWithText("Preciso de estar em jejum").assertIsDisplayed()

        composeTestRule.onNodeWithContentDescription("Procurar um tópico").performTextInput("xyz")
        composeTestRule.onNodeWithText("Não encontrámos tópicos", substring = true).assertIsDisplayed()
    }
}
