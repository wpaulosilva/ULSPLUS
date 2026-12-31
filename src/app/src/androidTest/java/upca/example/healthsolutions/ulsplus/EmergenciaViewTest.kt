package upca.example.healthsolutions.ulsplus

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import upca.example.healthsolutions.ulsplus.ui.inicio.InicioContent
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme

// ROADMAP M2.3: o botão «Emergência 112» pergunta antes de abrir o telefone
@RunWith(AndroidJUnit4::class)
class EmergenciaViewTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun abrir(ligados : MutableList<String>) {
        composeTestRule.setContent {
            var confirmar by remember { mutableStateOf(false) }
            ULSPLUSTheme {
                InicioContent(
                    confirmarEmergencia = confirmar,
                    onEmergencia = { confirmar = true },
                    onLigar112 = { confirmar = false; ligados.add("112") },
                    onLigarSns24 = { confirmar = false; ligados.add("808 24 24 24") },
                    onCancelarEmergencia = { confirmar = false }
                )
            }
        }
        composeTestRule.onNodeWithText("Emergência 112").performScrollTo().performClick()
    }

    @Test
    fun botao_pergunta_eLigaPara112() {
        val ligados = mutableListOf<String>()
        abrir(ligados)
        composeTestRule.onNodeWithText("Ligar para o 112?").assertIsDisplayed()
        assertEquals(emptyList<String>(), ligados)
        composeTestRule.onNodeWithText("Ligar 112").performClick()
        assertEquals(listOf("112"), ligados)
        composeTestRule.onNodeWithText("Ligar para o 112?").assertDoesNotExist()
    }

    @Test
    fun naoUrgente_ligaParaOSns24() {
        val ligados = mutableListOf<String>()
        abrir(ligados)
        composeTestRule.onNodeWithText("Não é urgente? Ligar SNS\u00A024").performClick()
        assertEquals(listOf("808 24 24 24"), ligados)
    }

    @Test
    fun cancelar_naoLiga() {
        val ligados = mutableListOf<String>()
        abrir(ligados)
        composeTestRule.onNodeWithText("Cancelar").performClick()
        composeTestRule.onNodeWithText("Ligar para o 112?").assertDoesNotExist()
        assertEquals(emptyList<String>(), ligados)
    }
}
