package upca.example.healthsolutions.ulsplus

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import upca.example.healthsolutions.ulsplus.ui.medicacao.AVISO_CODIGO_INVALIDO
import upca.example.healthsolutions.ulsplus.ui.medicacao.MedicamentoFormContent
import upca.example.healthsolutions.ulsplus.ui.medicacao.MedicamentoFormViewState
import upca.example.healthsolutions.ulsplus.ui.medicacao.lerCodigoCaixa
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme

// ROADMAP M4.4/M4.5: «Ler o código da caixa» no formulário do medicamento
@RunWith(AndroidJUnit4::class)
class LerCaixaViewTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun botao_abreOLeitor() {
        var leu = false
        composeTestRule.setContent {
            ULSPLUSTheme { MedicamentoFormContent(uiState = MedicamentoFormViewState(), onLerCaixa = { leu = true }) }
        }
        composeTestRule.onNodeWithText("Ler o código da caixa").performClick()
        assertEquals(true, leu)
    }

    @Test
    fun botaoFotografar_abreCamara() {
        var abriu = false
        composeTestRule.setContent {
            ULSPLUSTheme { MedicamentoFormContent(onFotografar = { abriu = true }) }
        }
        composeTestRule.onNodeWithText("Fotografar a caixa").performClick()
        assertEquals(true, abriu)
    }

    @Test
    fun alternativaAoLeitor_fotografaCodigoSemAbrirLeitorDeTexto() {
        var abriu = false
        composeTestRule.setContent {
            ULSPLUSTheme { MedicamentoFormContent(onFotoCodigo = { abriu = true }) }
        }
        composeTestRule.onNodeWithText("Fotografar o código").performClick()
        assertEquals(true, abriu)
    }

    @Test
    fun numeroManual_soPesquisaComSeteAlgarismos() {
        var numero: String? = null
        composeTestRule.setContent {
            ULSPLUSTheme { MedicamentoFormContent(onPesquisarNumero = { numero = it }) }
        }
        composeTestRule.onNodeWithText("Escrever o número de registo (NN)").performClick()
        val campo = composeTestRule.onNodeWithContentDescription("Número de registo")
        campo.performTextInput("385458")
        composeTestRule.onNodeWithText("Pesquisar").assertIsNotEnabled()
        campo.performTextInput("5")
        composeTestRule.onNodeWithText("Pesquisar").performClick()
        assertEquals("3854585", numero)
    }

    @Test
    fun leituraInvalida_avisaMesmoComUmCodigoGuardado() {
        composeTestRule.setContent {
            ULSPLUSTheme {
                MedicamentoFormContent(uiState = MedicamentoFormViewState(id = "1", nome = "Medicamento A", codigo = "1234567", avisoLeitura = AVISO_CODIGO_INVALIDO))
            }
        }
        composeTestRule.onNodeWithText(AVISO_CODIGO_INVALIDO, useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    fun codigoLido_semCatalogo_eValidadePassada() {
        val caixa = lerCodigoCaixa("(01)05601234567890(17)240100(10)AB12")!!
        composeTestRule.setContent {
            ULSPLUSTheme {
                MedicamentoFormContent(uiState = MedicamentoFormViewState(caixa = caixa, codigo = caixa.gtin, noCatalogo = false))
            }
        }
        composeTestRule.onNodeWithText("Ainda não está na lista de medicamentos da ULS+. Escreva o nome que vem na caixa.", useUnmergedTree = true).assertIsDisplayed()
        composeTestRule.onNodeWithText("Lote: AB12", useUnmergedTree = true).assertIsDisplayed()
        composeTestRule.onNodeWithText("Validade: 01/2024", useUnmergedTree = true).assertIsDisplayed()
        composeTestRule.onNodeWithText("Atenção: a validade desta caixa já passou. Fale com o seu farmacêutico antes de a tomar.", useUnmergedTree = true).assertIsDisplayed()
    }
}
