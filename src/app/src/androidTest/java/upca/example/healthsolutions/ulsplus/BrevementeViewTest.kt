package upca.example.healthsolutions.ulsplus

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import upca.example.healthsolutions.ulsplus.ui.brevemente.BrevementeView
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme

// «Área de entretenimento» ainda por fazer (ROADMAP M3.4): ecrã «Brevemente»
@RunWith(AndroidJUnit4::class)
class BrevementeViewTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun brevemente_mostraEAlternativa() {
        var quizzes = false
        composeTestRule.setContent {
            ULSPLUSTheme {
                BrevementeView(title = "Área de entretenimento", texto = "Estamos a preparar jogos.",
                    botao = "Experimentar os quizzes", onBotao = { quizzes = true })
            }
        }
        composeTestRule.onNodeWithText("Brevemente").assertIsDisplayed()
        composeTestRule.onNodeWithText("Área de entretenimento").assertIsDisplayed()
        composeTestRule.onNodeWithText("Experimentar os quizzes").performClick()
        assertEquals(true, quizzes)
    }
}
