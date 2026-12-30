package upca.example.healthsolutions.ulsplus

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import upca.example.healthsolutions.ulsplus.ui.consultas.ConsultasContent
import upca.example.healthsolutions.ulsplus.ui.consultas.TELEFONE_UNIDADE
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme

// ROADMAP M2.2: guia para marcar e desmarcar consultas
@RunWith(AndroidJUnit4::class)
class ConsultasViewTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun mostraOsDoisGuias_comOsPassos() {
        composeTestRule.setContent { ULSPLUSTheme { ConsultasContent() } }
        composeTestRule.onNodeWithText("Quero marcar uma consulta").assertIsDisplayed()
        composeTestRule.onNodeWithText("Diga de que consulta precisa.").assertIsDisplayed()
        composeTestRule.onNodeWithText("Quero desmarcar").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Confirme que ficou desmarcada.").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun ligarEOuvir_chamamAsAcoes() {
        var ligou = 0
        val ouvidos = mutableListOf<String>()
        composeTestRule.setContent {
            ULSPLUSTheme { ConsultasContent(onLigar = { ligou++ }, onOuvir = { ouvidos.add(it.titulo) }) }
        }
        composeTestRule.onAllNodesWithContentDescription("Ligar para $TELEFONE_UNIDADE")[0].performClick()
        composeTestRule.onAllNodesWithText("Ouvir")[0].performClick()
        composeTestRule.onAllNodesWithText("Ouvir")[1].performScrollTo().performClick()
        assertEquals(1, ligou)
        assertEquals(listOf("Quero marcar uma consulta", "Quero desmarcar"), ouvidos)
    }
}
