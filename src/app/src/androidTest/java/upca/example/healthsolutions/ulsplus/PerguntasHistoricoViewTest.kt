package upca.example.healthsolutions.ulsplus

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.firebase.Timestamp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import upca.example.healthsolutions.ulsplus.models.EstadoToma
import upca.example.healthsolutions.ulsplus.models.Medicacao
import upca.example.healthsolutions.ulsplus.models.Pergunta
import upca.example.healthsolutions.ulsplus.models.Toma
import upca.example.healthsolutions.ulsplus.ui.medicacao.HistoricoContent
import upca.example.healthsolutions.ulsplus.ui.medicacao.HistoricoViewState
import upca.example.healthsolutions.ulsplus.ui.perguntas.PerguntasContent
import upca.example.healthsolutions.ulsplus.ui.perguntas.PerguntasViewState
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme
import java.util.Calendar
import java.util.Date

// ROADMAP M3.3 («Já perguntei») e M5.3 (partilhar o histórico)
@RunWith(AndroidJUnit4::class)
class PerguntasHistoricoViewTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun perguntas_jaPerguntei() {
        var marcada : String? = null
        composeTestRule.setContent {
            ULSPLUSTheme {
                PerguntasContent(
                    uiState = PerguntasViewState(perguntas = listOf(Pergunta("1", "Posso tomar com o café?", "28/12/2026"))),
                    onPerguntei = { marcada = it }
                )
            }
        }
        composeTestRule.onNodeWithContentDescription("Já perguntei: Posso tomar com o café?").performScrollTo().performClick()
        assertEquals("1", marcada)
    }

    @Test
    fun perguntas_todasFeitas_naoHaNadaParaMostrar() {
        composeTestRule.setContent {
            ULSPLUSTheme {
                PerguntasContent(uiState = PerguntasViewState(
                    perguntas = listOf(Pergunta("1", "Posso tomar com o café?", "28/12/2026", jaPerguntei = true))))
            }
        }
        composeTestRule.onNodeWithText("28/12/2026 · Já perguntada").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Voltar a perguntar").assertIsDisplayed()
        composeTestRule.onNodeWithText("Mostrar ao profissional").performScrollTo().assertIsNotEnabled()
    }

    @Test
    fun historico_botaoPartilhar() {
        val agora = Calendar.getInstance().apply { set(2026, Calendar.DECEMBER, 28, 15, 0, 0) }.time
        var partilhou = false
        composeTestRule.setContent {
            ULSPLUSTheme {
                HistoricoContent(
                    agora = agora,
                    uiState = HistoricoViewState(
                        medicacoes = mapOf("a" to Medicacao(id = "a", nome = "Medicamento A")),
                        tomas = listOf(Toma(id = "1", idMedicacao = "a",
                            dataHora = Timestamp(Date(agora.time - 3_600_000L)), estado = EstadoToma.tomada))
                    ),
                    onPartilhar = { partilhou = true }
                )
            }
        }
        composeTestRule.onNodeWithText("Partilhar o histórico").performClick()
        assertTrue(partilhou)
    }
}
