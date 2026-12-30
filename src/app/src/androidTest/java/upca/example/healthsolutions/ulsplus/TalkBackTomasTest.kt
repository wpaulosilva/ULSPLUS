package upca.example.healthsolutions.ulsplus

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.firebase.Timestamp
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import upca.example.healthsolutions.ulsplus.models.EstadoToma
import upca.example.healthsolutions.ulsplus.models.Medicacao
import upca.example.healthsolutions.ulsplus.models.Toma
import upca.example.healthsolutions.ulsplus.ui.inicio.ProximaTomaCard
import upca.example.healthsolutions.ulsplus.ui.medicacao.HistoricoContent
import upca.example.healthsolutions.ulsplus.ui.medicacao.HistoricoViewState
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme
import java.util.Calendar
import java.util.Date

// ROADMAP M1.4: com TalkBack, cada «Tomei» diz de que medicamento e a que hora é
@RunWith(AndroidJUnit4::class)
class TalkBackTomasTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val agora : Date = Calendar.getInstance().apply {
        set(2026, Calendar.DECEMBER, 28, 13, 10, 0); set(Calendar.MILLISECOND, 0)
    }.time

    private fun em(h : Int) = Timestamp(Calendar.getInstance().apply {
        time = agora; set(Calendar.HOUR_OF_DAY, h); set(Calendar.MINUTE, 0)
    }.time)

    @Test
    fun historico_tomeiDizMedicamentoEHora() {
        var confirmada : String? = null
        composeTestRule.setContent {
            ULSPLUSTheme {
                HistoricoContent(
                    agora = agora,
                    uiState = HistoricoViewState(
                        medicacoes = mapOf("a" to Medicacao(id = "a", nome = "Medicamento A"),
                            "b" to Medicacao(id = "b", nome = "Medicamento B")),
                        tomas = listOf(
                            Toma(id = "1", idMedicacao = "a", dataHora = em(13), estado = EstadoToma.agendada),
                            Toma(id = "2", idMedicacao = "b", dataHora = em(13), estado = EstadoToma.agendada)
                        )
                    ),
                    onTomei = { confirmada = it.id }
                )
            }
        }
        composeTestRule.onNodeWithContentDescription("Tomei Medicamento A das 13:00").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Tomei Medicamento B das 13:00").performClick()
        assertEquals("2", confirmada)
    }

    @Test
    fun inicio_tomeiDizMedicamentoEHora() {
        composeTestRule.setContent {
            ULSPLUSTheme {
                ProximaTomaCard(
                    toma = Toma(id = "1", idMedicacao = "a", dataHora = em(14)),
                    medicacao = Medicacao(id = "a", nome = "Medicamento A"),
                    agora = agora
                )
            }
        }
        composeTestRule.onNodeWithContentDescription("Tomei Medicamento A das 14:00").assertIsDisplayed()
    }

    @Test
    fun inicio_tomaDaquiAMuitasHoras_semTomei() {
        composeTestRule.setContent {
            ULSPLUSTheme {
                ProximaTomaCard(
                    toma = Toma(id = "1", idMedicacao = "a", dataHora = em(20)),
                    medicacao = Medicacao(id = "a", nome = "Medicamento A"),
                    agora = agora
                )
            }
        }
        composeTestRule.onNodeWithText("20:00").assertIsDisplayed()
        composeTestRule.onAllNodesWithText("Tomei").assertCountEquals(0)
    }
}
