package upca.example.healthsolutions.ulsplus

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import upca.example.healthsolutions.ulsplus.models.Cuidador
import upca.example.healthsolutions.ulsplus.ui.cuidadores.CuidadoresContent
import upca.example.healthsolutions.ulsplus.ui.cuidadores.CuidadoresViewState
import upca.example.healthsolutions.ulsplus.ui.cuidadores.ERRO_CUIDADOR_NOME
import upca.example.healthsolutions.ulsplus.ui.cuidadores.validarCuidador
import upca.example.healthsolutions.ulsplus.ui.seguranca.ChecklistContent
import upca.example.healthsolutions.ulsplus.ui.seguranca.ChecklistViewState
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme

// ROADMAP M8.1 e checklist da casa, no telemóvel
@RunWith(AndroidJUnit4::class)
class CuidadoresChecklistViewTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun cuidadores_ligar_apagar_eAvisoSemAcordo() {
        var ligado : String? = null
        var apagar : String? = null
        composeTestRule.setContent {
            ULSPLUSTheme {
                CuidadoresContent(
                    uiState = CuidadoresViewState(cuidadores = listOf(Cuidador("1", "Maria", "912 345 678", false))),
                    onLigar = { ligado = it.telefone },
                    onPedirApagar = { apagar = it?.id }
                )
            }
        }
        composeTestRule.onNodeWithContentDescription("Ligar a Maria, 912 345 678", useUnmergedTree = true).performClick()
        composeTestRule.onNodeWithContentDescription("Apagar Maria", useUnmergedTree = true).performClick()
        assertEquals("912 345 678", ligado)
        assertEquals("1", apagar)
    }

    @Test
    fun cuidadores_formulario_mostraErros() {
        var estado = CuidadoresViewState(aAdicionar = true)
        composeTestRule.setContent {
            ULSPLUSTheme {
                CuidadoresContent(uiState = estado)
            }
        }
        composeTestRule.onNodeWithText("Adicionar cuidador").assertIsDisplayed()
        assertEquals(ERRO_CUIDADOR_NOME, validarCuidador("", "").nome)
    }

    // ROADMAP M8.1: no primeiro cuidador, pede o nome do utente
    @Test
    fun primeiroCuidador_pedeONomeDoUtente() {
        var escrito = ""
        composeTestRule.setContent {
            ULSPLUSTheme {
                CuidadoresContent(uiState = CuidadoresViewState(aAdicionar = true, pedirNomeUtente = true,
                    erros = upca.example.healthsolutions.ulsplus.ui.cuidadores.ErrosCuidador(
                        nomeUtente = upca.example.healthsolutions.ulsplus.ui.cuidadores.ERRO_NOME_UTENTE)),
                    onNomeUtente = { escrito = it })
            }
        }
        composeTestRule.onNodeWithText("O cuidador tem de saber de quem é o aviso", substring = true).assertIsDisplayed()
        composeTestRule.onNodeWithText("Escreva o seu nome", substring = true).assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("O seu nome").performTextInput("Ana")
        assertEquals("Ana", escrito)
    }

    @Test
    fun checklist_marcarPontos() {
        val viewModelFalso = androidx.compose.runtime.mutableStateOf(ChecklistViewState())
        composeTestRule.setContent {
            val uiState by viewModelFalso
            ULSPLUSTheme {
                ChecklistContent(
                    uiState = uiState,
                    onTrocar = { i -> viewModelFalso.value = uiState.copy(verificados = uiState.verificados + i) }
                )
            }
        }
        composeTestRule.onNodeWithText("0 de 6 verificados").assertIsDisplayed()
        composeTestRule.onNodeWithText("Luz acesa à noite").performClick()
        composeTestRule.onNodeWithText("1 de 6 verificados").assertIsDisplayed()
        composeTestRule.onNodeWithText("Feito").assertIsDisplayed()
        composeTestRule.onNodeWithText("Recomeçar a verificação").performScrollTo().assertIsDisplayed()
    }
}
