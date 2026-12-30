package upca.example.healthsolutions.ulsplus

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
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
import upca.example.healthsolutions.ulsplus.ui.seguranca.CartoesContent
import upca.example.healthsolutions.ulsplus.ui.seguranca.CartoesViewModel
import upca.example.healthsolutions.ulsplus.ui.seguranca.QuedasContent
import upca.example.healthsolutions.ulsplus.ui.seguranca.SegurancaContent
import upca.example.healthsolutions.ulsplus.ui.seguranca.TEMA_QUEDAS
import upca.example.healthsolutions.ulsplus.ui.seguranca.TemaContent
import upca.example.healthsolutions.ulsplus.ui.seguranca.temaSeguranca
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme

// ROADMAP M3.1: ecrãs de Segurança no telemóvel (não precisa de Firebase)
@RunWith(AndroidJUnit4::class)
class SegurancaViewTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun lista_mostraOsQuatroTemas_eAbreOTemaTocado() {
        var aberto : String? = null
        composeTestRule.setContent {
            ULSPLUSTheme { SegurancaContent(onTema = { aberto = it.id }) }
        }
        composeTestRule.onNodeWithText("O que quer aprender?").assertIsDisplayed()
        listOf("Evitar quedas", "Identificação correta", "Tomar os medicamentos bem").forEach {
            composeTestRule.onNodeWithText(it).assertIsDisplayed()
        }
        composeTestRule.onNodeWithText("Exames e cirurgias").performScrollTo().performClick()
        assertEquals("cirurgia", aberto)
    }

    @Test
    fun quedas_cadaQuadradoAbreOSeuCartao() {
        var cartao = -1
        composeTestRule.setContent {
            ULSPLUSTheme { QuedasContent(onQuadrado = { cartao = it }) }
        }
        composeTestRule.onNodeWithText("Casa segura").assertIsDisplayed()
        composeTestRule.onNodeWithText("Luz de noite").performClick()
        assertEquals(2, cartao)
    }

    @Test
    fun tema_mostraResumoCartoesEBotao() {
        var cartoes = false
        composeTestRule.setContent {
            ULSPLUSTheme { TemaContent(tema = temaSeguranca("identificacao"), onCartoes = { cartoes = true }) }
        }
        composeTestRule.onNodeWithText("Confirmar o nome completo", substring = true).assertIsDisplayed()
        composeTestRule.onNodeWithText("Veja a pulseira").assertIsDisplayed()
        composeTestRule.onNodeWithText("Ver cartões").performScrollTo().performClick()
        assertEquals(true, cartoes)
    }

    @Test
    fun cartoes_virarENavegar() {
        val viewModel = CartoesViewModel()
        viewModel.abrir(TEMA_QUEDAS, 0)
        composeTestRule.setContent {
            val uiState by viewModel.uiState.collectAsState()
            ULSPLUSTheme {
                CartoesContent(
                    uiState = uiState,
                    onVirar = { viewModel.virar() },
                    onAnterior = { viewModel.anterior() },
                    onSeguinte = { viewModel.seguinte() }
                )
            }
        }
        composeTestRule.onNodeWithText("Pergunta").assertIsDisplayed()
        composeTestRule.onNodeWithText("Como posso tornar a casa mais segura?").assertIsDisplayed()
        composeTestRule.onNodeWithText("Anterior").assertIsNotEnabled()

        composeTestRule.onNodeWithText("Virar cartão").performClick()
        composeTestRule.onNodeWithText("Resposta").assertIsDisplayed()
        composeTestRule.onNodeWithText("Retire fios e tapetes soltos das zonas onde passa.").assertIsDisplayed()

        composeTestRule.onNodeWithText("Seguinte").performScrollTo().performClick()
        composeTestRule.onNodeWithText("Cartão 2 de 6").assertIsDisplayed()
        composeTestRule.onNodeWithText("Que calçado devo usar em casa?").assertIsDisplayed()
        composeTestRule.onNodeWithText("Anterior").assertIsEnabled()
    }
}
