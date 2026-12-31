package upca.example.healthsolutions.ulsplus

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import upca.example.healthsolutions.ulsplus.models.Medicacao
import upca.example.healthsolutions.ulsplus.ui.medicacao.MedicacaoContent
import upca.example.healthsolutions.ulsplus.ui.medicacao.MedicacaoViewState
import upca.example.healthsolutions.ulsplus.ui.medicacao.MedicamentoFormContent
import upca.example.healthsolutions.ulsplus.ui.medicacao.MedicamentoFormViewState
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme
import java.util.Calendar

// ROADMAP M5.1 / M6.1: ecrãs da medicação no telemóvel
@RunWith(AndroidJUnit4::class)
class MedicacaoViewTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val segunda10h = Calendar.getInstance().apply { set(2026, Calendar.DECEMBER, 28, 10, 0, 0) }

    @Test
    fun lista_vazia_mostraComoComecar() {
        var adicionar = false
        composeTestRule.setContent {
            ULSPLUSTheme { MedicacaoContent(uiState = MedicacaoViewState(), onAdicionar = { adicionar = true }) }
        }
        composeTestRule.onNodeWithText("Ainda não tem medicamentos").assertIsDisplayed()
        composeTestRule.onNodeWithText("Adicionar medicamento").performClick()
        assertEquals(true, adicionar)
    }

    @Test
    fun lista_mostraProximaToma_avisoDeLembretes_eOuvir() {
        var aberto : String? = null
        var ouvido : String? = null
        var ligar = false
        val m = Medicacao(id = "a1", nome = "Medicamento A", dose = "1 comprimido", horarios = listOf("08:00", "20:00"))
        composeTestRule.setContent {
            ULSPLUSTheme {
                MedicacaoContent(
                    uiState = MedicacaoViewState(medicacoes = listOf(m), podeNotificar = false),
                    agora = segunda10h,
                    onAbrir = { aberto = it.id },
                    onOuvir = { ouvido = it.nome },
                    onLigarLembretes = { ligar = true }
                )
            }
        }
        composeTestRule.onNodeWithText("Os lembretes estão desligados").assertIsDisplayed()
        composeTestRule.onNodeWithText("Ligar lembretes").performClick()
        composeTestRule.onNodeWithText("Próxima toma hoje às 20:00").assertIsDisplayed()
        composeTestRule.onNodeWithText("Todos os dias · 08:00, 20:00").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Ouvir Medicamento A").performClick()
        composeTestRule.onNodeWithText("Medicamento A · 1 comprimido").performClick()
        assertEquals(true, ligar)
        assertEquals("Medicamento A", ouvido)
        assertEquals("a1", aberto)
    }

    @Test
    fun lista_mostraSubstanciaRepetida() {
        var ver = false
        composeTestRule.setContent {
            ULSPLUSTheme {
                MedicacaoContent(
                    uiState = MedicacaoViewState(medicacoes = listOf(
                        Medicacao(id = "1", nome = "Aprovel", horarios = listOf("08:00"), substanciasAtivas = listOf("Irbesartan")),
                        Medicacao(id = "2", nome = "CoAprovel", horarios = listOf("08:00"), substanciasAtivas = listOf("Irbesartan", "Hidroclorotiazida"))
                    )),
                    agora = segunda10h,
                    onVerSubstancias = { ver = it }
                )
            }
        }
        composeTestRule.onNodeWithText("Atenção: 2 medicamentos têm a mesma substância").performScrollTo().performClick()
        assertEquals(true, ver)
    }

    @Test
    fun formulario_mesmaSubstanciaDeixaCancelarOuContinuar() {
        var cancelou = false
        var continuou = false
        var ouvido = ""
        composeTestRule.setContent {
            ULSPLUSTheme {
                MedicamentoFormContent(
                    uiState = MedicamentoFormViewState(avisoRepetido = "Têm a mesma substância ativa: irbesartan.", mesmaSubstancia = true),
                    onFecharRepetido = { cancelou = true },
                    onGuardarRepetido = { continuou = true },
                    onOuvirAviso = { ouvido = it }
                )
            }
        }
        composeTestRule.onNodeWithText("Ouvir o aviso").performScrollTo().performClick()
        composeTestRule.onNodeWithText("Cancelar").performScrollTo().performClick()
        composeTestRule.onNodeWithText("Continuar").performScrollTo().performClick()
        assertEquals(true, ouvido.contains("irbesartan"))
        assertEquals(true, cancelou)
        assertEquals(true, continuou)
    }

    @Test
    fun formulario_frequencia_dias_eApagar() {
        var vezes = -1
        var dia = -1
        var apagar = false
        composeTestRule.setContent {
            ULSPLUSTheme {
                MedicamentoFormContent(
                    uiState = MedicamentoFormViewState(id = "a1", nome = "Medicamento A", confirmarApagar = false),
                    onFrequencia = { vezes = it },
                    onDia = { dia = it },
                    onPedirApagar = { apagar = it }
                )
            }
        }
        composeTestRule.onNodeWithText("2 vezes").assertIsSelected()
        composeTestRule.onNodeWithText("13:00").assertIsDisplayed()
        composeTestRule.onNodeWithText("Só se precisar").performClick()
        composeTestRule.onNodeWithContentDescription("Sábado").performScrollTo().performClick()
        composeTestRule.onNodeWithText("Apagar medicamento").performScrollTo().performClick()
        assertEquals(0, vezes)
        assertEquals(5, dia)
        assertEquals(true, apagar)
    }
}
