package upca.example.healthsolutions.ulsplus

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import upca.example.healthsolutions.ulsplus.models.Cuidador
import upca.example.healthsolutions.ulsplus.models.Medicacao
import upca.example.healthsolutions.ulsplus.ui.cuidadores.CuidadoresContent
import upca.example.healthsolutions.ulsplus.ui.cuidadores.CuidadoresViewState
import upca.example.healthsolutions.ulsplus.ui.medicacao.MedicacaoContent
import upca.example.healthsolutions.ulsplus.ui.medicacao.MedicacaoViewState
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme

// ROADMAP M5.3 («Tomei agora») e M8.1 (editar cuidador)
@RunWith(AndroidJUnit4::class)
class SoSePrecisarCuidadorViewTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val sos = Medicacao(id = "b", nome = "Medicamento B", seNecessario = true)

    @Test
    fun soSePrecisar_temTomeiAgora() {
        var pedido : Medicacao? = null
        composeTestRule.setContent {
            ULSPLUSTheme {
                MedicacaoContent(
                    uiState = MedicacaoViewState(medicacoes = listOf(sos, Medicacao(id = "a", nome = "Medicamento A", horarios = listOf("08:00")))),
                    onTomeiAgora = { pedido = it }
                )
            }
        }
        composeTestRule.onNodeWithText("Ainda sem tomas registadas").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Tomei agora Medicamento B").performClick()
        assertEquals("b", pedido?.id)
    }

    @Test
    fun tomeiAgora_pedeConfirmacao() {
        var confirmou = false
        composeTestRule.setContent {
            ULSPLUSTheme {
                MedicacaoContent(
                    uiState = MedicacaoViewState(medicacoes = listOf(sos), confirmarTomei = sos),
                    onConfirmarTomei = { confirmou = true }
                )
            }
        }
        composeTestRule.onNodeWithText("Tomou agora?").assertIsDisplayed()
        composeTestRule.onNodeWithText("Sim, tomei").performClick()
        assertTrue(confirmou)
    }

    @Test
    fun cuidador_botaoEditarEFormularioComTitulo() {
        var editar : Cuidador? = null
        val ana = Cuidador("1", "Ana", "912 345 678", true)
        composeTestRule.setContent {
            ULSPLUSTheme {
                CuidadoresContent(uiState = CuidadoresViewState(cuidadores = listOf(ana)), onEditar = { editar = it })
            }
        }
        composeTestRule.onNodeWithContentDescription("Editar Ana").performClick()
        assertEquals("1", editar?.id)
    }

    @Test
    fun cuidador_formularioDeEdicao() {
        val ana = Cuidador("1", "Ana", "912 345 678", true)
        composeTestRule.setContent {
            ULSPLUSTheme {
                CuidadoresContent(uiState = CuidadoresViewState(cuidadores = listOf(ana), aAdicionar = true,
                    aEditar = ana, nome = "Ana", telefone = "912 345 678"))
            }
        }
        composeTestRule.onNodeWithText("Editar cuidador").assertIsDisplayed()
    }
}
