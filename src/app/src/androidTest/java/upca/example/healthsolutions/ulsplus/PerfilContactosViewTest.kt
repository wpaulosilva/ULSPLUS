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

    // ROADMAP M2.3: o Gabinete do Cidadão aparece com a morada e liga para o número certo
    @Test
    fun contactos_gabineteDoCidadao() {
        val ligados = mutableListOf<String>()
        composeTestRule.setContent {
            ULSPLUSTheme { ContactosContent(onLigar = { ligados.add(it.numero) }) }
        }
        composeTestRule.onNodeWithText("Morada: Rua Dr. Abel Varzim, 4750-253 Barcelos").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Ligar para Gabinete do Cidadão, 253 808 307").performScrollTo().performClick()
        assertEquals(listOf("253 808 307"), ligados)
    }

    @Test
    fun perfil_mostraDados_ePedeConfirmacaoParaSair() {
        composeTestRule.setContent {
            ULSPLUSTheme {
                PerfilContent(uiState = PerfilViewState(nome = "Maria Teste"))
            }
        }
        composeTestRule.onNodeWithText("Maria Teste").assertIsDisplayed()
        composeTestRule.onNodeWithText("Sair da conta").performScrollTo().assertIsDisplayed()
    }

    // ROADMAP M6.3: o perfil mostra se os lembretes tocam a horas
    @Test
    fun perfil_mostraPontualidadeDosLembretes() {
        composeTestRule.setContent {
            ULSPLUSTheme {
                PerfilContent(uiState = PerfilViewState(nome = "Maria Teste"),
                    pontualidade = upca.example.healthsolutions.ulsplus.ui.medicacao.resumirPontualidade(listOf(0L, 5_000L)))
            }
        }
        composeTestRule.onNodeWithText("2 lembretes · 100% tocaram até 1 minuto depois da hora.").performScrollTo().assertIsDisplayed()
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
