package upca.example.healthsolutions.ulsplus

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import upca.example.healthsolutions.ulsplus.ui.contactos.ContactosContent
import upca.example.healthsolutions.ulsplus.ui.perfil.PerfilContent
import upca.example.healthsolutions.ulsplus.ui.perfil.PerfilViewState
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme

// ROADMAP M1.3 (perfil e sair) e M2.3 (contactos)
@RunWith(AndroidJUnit4::class)
class PerfilContactosViewTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun contactos_ligarParaOContactoCerto() {
        val ligados = mutableListOf<String>()
        composeTestRule.setContent {
            ULSPLUSTheme { ContactosContent(onLigar = { ligados.add(it.numero) }) }
        }
        composeTestRule.onNodeWithContentDescription("Ligar para Emergência, 112").performClick()
        composeTestRule.onNodeWithContentDescription("Ligar para SNS 24, 808 24 24 24").performScrollTo().performClick()
        assertEquals(listOf("112", "808 24 24 24"), ligados)
    }

    @Test
    fun perfil_mostraDados_ePedeConfirmacaoParaSair() {
        composeTestRule.setContent {
            ULSPLUSTheme {
                PerfilContent(uiState = PerfilViewState(nome = "Maria Teste", email = "maria@exemplo.pt"))
            }
        }
        composeTestRule.onNodeWithText("Maria Teste").assertIsDisplayed()
        composeTestRule.onNodeWithText("maria@exemplo.pt").assertIsDisplayed()
        composeTestRule.onNodeWithText("Sair da conta").assertIsDisplayed()
    }

    @Test
    fun perfil_dialogoDeSair() {
        var confirmou = false
        composeTestRule.setContent {
            ULSPLUSTheme {
                PerfilContent(
                    uiState = PerfilViewState(nome = "Maria Teste", confirmarSair = true),
                    onConfirmarSair = { confirmou = true }
                )
            }
        }
        composeTestRule.onNodeWithText("Sair da conta?").assertIsDisplayed()
        composeTestRule.onNodeWithText("Sair").performClick()
        assertEquals(true, confirmou)
    }

    @Test
    fun perfil_semNome_mostraUtente() {
        composeTestRule.setContent {
            ULSPLUSTheme { PerfilContent(uiState = PerfilViewState(nome = null)) }
        }
        composeTestRule.onNodeWithText("Utente").assertIsDisplayed()
    }
}
