package upca.example.healthsolutions.ulsplus

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import upca.example.healthsolutions.ulsplus.models.Medicacao
import upca.example.healthsolutions.ulsplus.ui.medicacao.MedicacaoContent
import upca.example.healthsolutions.ulsplus.ui.medicacao.MedicacaoViewState
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme

// ROADMAP M6.1/M6.3: aviso quando o Android não deixa os lembretes tocar à hora certa
@RunWith(AndroidJUnit4::class)
class AvisoHoraCertaViewTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val comHora = Medicacao(id = "a", nome = "Medicamento A", horarios = listOf("08:00"))

    @Test
    fun semHoraExata_mostraAvisoEBotao() {
        var pediu = false
        composeTestRule.setContent {
            ULSPLUSTheme {
                MedicacaoContent(uiState = MedicacaoViewState(medicacoes = listOf(comHora), horaExata = false),
                    onHoraCerta = { pediu = true })
            }
        }
        composeTestRule.onNodeWithText("Os lembretes podem atrasar").assertIsDisplayed()
        composeTestRule.onNodeWithText("Permitir hora certa").performClick()
        assertTrue(pediu)
    }

    @Test
    fun soSePrecisar_naoPrecisaDeHoraCerta() {
        composeTestRule.setContent {
            ULSPLUSTheme {
                MedicacaoContent(uiState = MedicacaoViewState(horaExata = false,
                    medicacoes = listOf(Medicacao(id = "b", nome = "Medicamento B", seNecessario = true))))
            }
        }
        composeTestRule.onAllNodesWithText("Os lembretes podem atrasar").assertCountEquals(0)
    }

    @Test
    fun semNotificacoes_primeiroPedeNotificacoes() {
        composeTestRule.setContent {
            ULSPLUSTheme {
                MedicacaoContent(uiState = MedicacaoViewState(medicacoes = listOf(comHora), podeNotificar = false, horaExata = false))
            }
        }
        composeTestRule.onNodeWithText("Os lembretes estão desligados").assertIsDisplayed()
        composeTestRule.onAllNodesWithText("Os lembretes podem atrasar").assertCountEquals(0)
    }
}
