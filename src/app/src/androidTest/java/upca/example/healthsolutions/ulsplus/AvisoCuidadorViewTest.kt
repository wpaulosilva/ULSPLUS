package upca.example.healthsolutions.ulsplus

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.firebase.Timestamp
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import upca.example.healthsolutions.ulsplus.models.Cuidador
import upca.example.healthsolutions.ulsplus.models.EstadoToma
import upca.example.healthsolutions.ulsplus.models.Medicacao
import upca.example.healthsolutions.ulsplus.models.Toma
import upca.example.healthsolutions.ulsplus.ui.components.MyAvisoSemInternet
import upca.example.healthsolutions.ulsplus.ui.medicacao.HistoricoContent
import upca.example.healthsolutions.ulsplus.ui.medicacao.HistoricoViewState
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme
import java.util.Calendar
import java.util.Date

// ROADMAP M8.2 (aviso ao cuidador pelo utente) e M5.4 (aviso de sem internet)
@RunWith(AndroidJUnit4::class)
class AvisoCuidadorViewTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val agora : Date = Calendar.getInstance().apply {
        set(2026, Calendar.DECEMBER, 28, 15, 0, 0); set(Calendar.MILLISECOND, 0)
    }.time

    private fun estado(cuidadores : List<Cuidador>) = HistoricoViewState(
        medicacoes = mapOf("a" to Medicacao(id = "a", nome = "Medicamento A")),
        tomas = listOf(Toma(id = "1", idMedicacao = "a",
            dataHora = Timestamp(Date(agora.time - 3_600_000L)), estado = EstadoToma.naoConfirmada)),
        cuidadores = cuidadores
    )

    @Test
    fun comUmCuidador_avisaDireto() {
        var avisado : String? = null
        composeTestRule.setContent {
            ULSPLUSTheme {
                HistoricoContent(agora = agora, uiState = estado(listOf(Cuidador("1", "Maria", "912 345 678", true))),
                    onAvisar = { avisado = it.nome })
            }
        }
        composeTestRule.onNodeWithText("Hoje ficou uma toma por confirmar").assertIsDisplayed()
        composeTestRule.onNodeWithText("Avisar um cuidador").performClick()
        assertEquals("Maria", avisado)
    }

    @Test
    fun variosCuidadores_escolheQuem() {
        var avisado : String? = null
        composeTestRule.setContent {
            ULSPLUSTheme {
                HistoricoContent(agora = agora, uiState = estado(listOf(
                    Cuidador("1", "Maria", "912 345 678", true), Cuidador("2", "Rui", "913 000 000", true))),
                    onAvisar = { avisado = it.nome })
            }
        }
        composeTestRule.onNodeWithText("Avisar um cuidador").performClick()
        composeTestRule.onNodeWithText("Avisar quem?").assertIsDisplayed()
        composeTestRule.onNodeWithText("Rui").performClick()
        assertEquals("Rui", avisado)
    }

    @Test
    fun semCuidadores_levaAGuardar() {
        var guardar = false
        composeTestRule.setContent {
            ULSPLUSTheme {
                HistoricoContent(agora = agora, uiState = estado(emptyList()), onGuardarCuidador = { guardar = true })
            }
        }
        composeTestRule.onNodeWithText("Guardar um cuidador").performClick()
        assertEquals(true, guardar)
    }

    @Test
    fun avisoSemInternet() {
        composeTestRule.setContent { ULSPLUSTheme { MyAvisoSemInternet() } }
        composeTestRule.onNodeWithText("Sem internet. Pode continuar: o que guardar fica neste telemóvel e é enviado quando a ligação voltar.").assertIsDisplayed()
    }
}
