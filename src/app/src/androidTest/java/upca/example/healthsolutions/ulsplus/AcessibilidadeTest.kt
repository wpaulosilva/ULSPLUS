package upca.example.healthsolutions.ulsplus

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import upca.example.healthsolutions.ulsplus.ui.components.MyBottomBar
import upca.example.healthsolutions.ulsplus.ui.components.MyTopBar
import upca.example.healthsolutions.ulsplus.ui.perguntas.PerguntasContent
import upca.example.healthsolutions.ulsplus.ui.seguranca.TemaContent
import upca.example.healthsolutions.ulsplus.ui.seguranca.temaSeguranca
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme

// ROADMAP M1.4: TalkBack e letra grande
@RunWith(AndroidJUnit4::class)
class AcessibilidadeTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun voltar_temNomeParaOTalkBack() {
        composeTestRule.setContent { ULSPLUSTheme { MyTopBar(title = "Ajuda") } }
        composeTestRule.onNodeWithContentDescription("Voltar").assertIsDisplayed()
    }

    @Test
    fun barraDeBaixo_naoLeOMesmoNomeDuasVezes() {
        composeTestRule.setContent { ULSPLUSTheme { MyBottomBar() } }
        composeTestRule.onNodeWithText("Segurança").assertIsDisplayed()
        composeTestRule.onAllNodesWithContentDescription("Segurança").assertCountEquals(0)
    }

    @Test
    fun letraGrande_botoesETemasContinuamLegiveis() {
        composeTestRule.setContent {
            val d = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(d.density, fontScale = 1.5f)) {
                ULSPLUSTheme { TemaContent(tema = temaSeguranca("medicacao-segura")) }
            }
        }
        // com letra grande, cada cartão fica numa linha e o texto aparece inteiro
        composeTestRule.onNodeWithText("Medicamento certo").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Peça ajuda se tiver dúvidas").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun letraGrande_guardarPerguntaAparece() {
        composeTestRule.setContent {
            val d = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(d.density, fontScale = 1.5f)) {
                ULSPLUSTheme { PerguntasContent() }
            }
        }
        composeTestRule.onNodeWithText("Guardar pergunta").assertIsDisplayed()
    }
}
