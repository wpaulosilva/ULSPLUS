package upca.example.healthsolutions.ulsplus

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.firebase.Timestamp
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import upca.example.healthsolutions.ulsplus.models.EstadoToma
import upca.example.healthsolutions.ulsplus.models.Medicacao
import upca.example.healthsolutions.ulsplus.models.Toma
import upca.example.healthsolutions.ulsplus.ui.medicacao.HistoricoContent
import upca.example.healthsolutions.ulsplus.ui.medicacao.HistoricoViewState
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme
import java.util.Calendar
import java.util.Date

// ROADMAP M5.3: ecrã «Histórico das tomas»
@RunWith(AndroidJUnit4::class)
class HistoricoViewTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val agora : Date = Calendar.getInstance().apply {
        set(2026, Calendar.DECEMBER, 28, 15, 0, 0); set(Calendar.MILLISECOND, 0)
    }.time

    private fun em(h : Int) = Timestamp(Calendar.getInstance().apply {
        time = agora; set(Calendar.HOUR_OF_DAY, h); set(Calendar.MINUTE, 0)
    }.time)

    @Test
    fun historico_mostraEstados_eTomei() {
        var confirmada : String? = null
        composeTestRule.setContent {
            ULSPLUSTheme {
                HistoricoContent(
                    agora = agora,
                    uiState = HistoricoViewState(
                        medicacoes = mapOf("a" to Medicacao(id = "a", nome = "Medicamento A")),
                        tomas = listOf(
                            Toma(id = "1", idMedicacao = "a", dataHora = em(8), estado = EstadoToma.tomada),
                            Toma(id = "2", idMedicacao = "a", dataHora = em(13), estado = EstadoToma.naoConfirmada),
                            Toma(id = "3", idMedicacao = "a", dataHora = em(15)),
                            Toma(id = "4", idMedicacao = "x", dataHora = em(20))
                        )
                    ),
                    onTomei = { confirmada = it.id }
                )
            }
        }
        composeTestRule.onNodeWithText("1 de 3 tomas confirmadas").assertIsDisplayed()
        composeTestRule.onNodeWithText("Hoje").assertIsDisplayed()
        composeTestRule.onNodeWithText("Medicamento apagado").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Não confirmada", useUnmergedTree = true).performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Tomei", useUnmergedTree = true).performScrollTo().performClick()
        assertEquals("3", confirmada)
    }
}
