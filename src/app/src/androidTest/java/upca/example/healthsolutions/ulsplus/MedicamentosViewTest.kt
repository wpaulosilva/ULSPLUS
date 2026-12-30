package upca.example.healthsolutions.ulsplus

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.firebase.Timestamp
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import upca.example.healthsolutions.ulsplus.models.Medicamento
import upca.example.healthsolutions.ulsplus.ui.medicacao.MedicamentoFormContent
import upca.example.healthsolutions.ulsplus.ui.medicacao.MedicamentoFormViewState
import upca.example.healthsolutions.ulsplus.ui.medicamentos.MedicamentoDetailContent
import upca.example.healthsolutions.ulsplus.ui.medicamentos.MedicamentoDetailViewState
import upca.example.healthsolutions.ulsplus.ui.medicamentos.MedicamentosContent
import upca.example.healthsolutions.ulsplus.ui.medicamentos.MedicamentosViewState
import upca.example.healthsolutions.ulsplus.ui.medicamentos.agruparMedicamentos
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme
import java.util.Date

// ROADMAP M4.3: «Escolher da lista» e ficha do medicamento, com dados de demonstração
@RunWith(AndroidJUnit4::class)
class MedicamentosViewTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val medicamento = Medicamento(
        codigo = "1", nome = "Medicamento A", dosagem = "500 mg", forma = "Comprimido", substanciasAtivas = listOf("Substância X"),
        indicacoes = "Texto das indicações", comoTomar = "Texto da toma", apresentacaoPt = true,
        fonte = "Demonstração", fonteUrl = "https://exemplo.pt", atualizadoEm = Timestamp(Date())
    )
    private val lista = agruparMedicamentos(listOf(medicamento, Medicamento(codigo = "2", nome = "Medicamento B", dosagem = "1 g")))

    private fun ficha(m : Medicamento, escolher : Boolean = false, onEscolher : (Medicamento) -> Unit = {}, onAbrir : (String) -> Unit = {}) {
        composeTestRule.setContent {
            ULSPLUSTheme {
                MedicamentoDetailContent(uiState = MedicamentoDetailViewState(medicamento = m), escolher = escolher,
                    onEscolher = onEscolher, onAbrir = onAbrir)
            }
        }
    }

    @Test
    fun formulario_abreALista() {
        var abriu = false
        composeTestRule.setContent { ULSPLUSTheme { MedicamentoFormContent(onEscolherDaLista = { abriu = true }) } }
        composeTestRule.onNodeWithText("Escolher da lista").performScrollTo().performClick()
        assertEquals(true, abriu)
    }

    @Test
    fun formulario_depoisDeEscolher_abreAFicha() {
        var ficha : String? = null
        composeTestRule.setContent {
            ULSPLUSTheme {
                MedicamentoFormContent(uiState = MedicamentoFormViewState(nome = "Medicamento A 500 mg", codigo = "1", noCatalogo = true), onVerFicha = { ficha = it })
            }
        }
        composeTestRule.onNodeWithText("Escolhido da lista", useUnmergedTree = true).assertIsDisplayed()
        composeTestRule.onNodeWithText("Escolher da lista").assertDoesNotExist()
        composeTestRule.onNodeWithText("Ver para que serve").performClick()
        assertEquals("1", ficha)
    }

    @Test
    fun pesquisar_eEscolher() {
        var estado by mutableStateOf(MedicamentosViewState(medicamentos = lista))
        var aberto : String? = null
        composeTestRule.setContent {
            ULSPLUSTheme {
                MedicamentosContent(uiState = estado, onPesquisa = { estado = estado.copy(pesquisa = it) }, onMedicamento = { aberto = it.codigo })
            }
        }
        composeTestRule.onNodeWithText("Medicamento B 1 g").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Procurar pelo nome").performTextInput("substancia")
        composeTestRule.onNodeWithText("Medicamento B 1 g").assertDoesNotExist()
        composeTestRule.onNodeWithText("Medicamento A 500 mg").performClick()
        assertEquals("1", aberto)
    }

    @Test
    fun nadaEncontrado_deixaEscreverONome() {
        var escrever = false
        composeTestRule.setContent {
            ULSPLUSTheme {
                MedicamentosContent(uiState = MedicamentosViewState(medicamentos = lista, pesquisa = "xpto"), onEscreverNome = { escrever = true })
            }
        }
        composeTestRule.onNodeWithText("Não encontrámos «xpto»", substring = true).assertIsDisplayed()
        composeTestRule.onNodeWithText("Escrever o nome").performClick()
        assertEquals(true, escrever)
    }

    @Test
    fun comErro_deixaTentarOutraVez() {
        var tentativas = 0
        composeTestRule.setContent {
            ULSPLUSTheme { MedicamentosContent(uiState = MedicamentosViewState(error = "sem rede"), onTentarOutraVez = { tentativas++ }) }
        }
        composeTestRule.onNodeWithText("Tentar outra vez").performClick()
        assertEquals(1, tentativas)
    }

    @Test
    fun ficha_mostraFonte_eConfirmaAEscolha() {
        var escolhido : String? = null
        var link : String? = null
        ficha(medicamento, escolher = true, onEscolher = { escolhido = it.codigo }, onAbrir = { link = it })
        composeTestRule.onNodeWithText("Texto das indicações").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Estas são as doses habituais, não a sua.", substring = true).performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Ver na fonte").performScrollTo().performClick()
        composeTestRule.onNodeWithText("Sim, é este").performClick()
        assertEquals("https://exemplo.pt", link)
        assertEquals("1", escolhido)
    }

    @Test
    fun ficha_antigaEuropeiaEIncompleta_avisa() {
        ficha(medicamento.copy(apresentacaoPt = false, precaucoes = null, atualizadoEm = Timestamp(Date(0))))
        composeTestRule.onNodeWithText("Esta ficha é europeia", substring = true).assertIsDisplayed()
        composeTestRule.onNodeWithText("pode ter mudado", substring = true).performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Ainda não temos esta informação", substring = true).performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Sim, é este").assertDoesNotExist()
    }

    @Test
    fun semFicha_mandaLerOFolheto() {
        composeTestRule.setContent {
            ULSPLUSTheme { MedicamentoDetailContent(uiState = MedicamentoDetailViewState(naoEncontrado = true)) }
        }
        composeTestRule.onNodeWithText("ainda não tem ficha", substring = true).assertIsDisplayed()
    }

    // ROADMAP M5.2: nome escrito à mão avisa que a substância não foi verificada
    @Test
    fun formulario_nomeEscritoAMao_avisaQueASubstanciaNaoFoiVerificada() {
        var estado by mutableStateOf(MedicamentoFormViewState(nome = "Medicamento A"))
        composeTestRule.setContent { ULSPLUSTheme { MedicamentoFormContent(uiState = estado) } }
        composeTestRule.onNodeWithText("Substância ativa ainda não verificada", substring = true).assertIsDisplayed()
        estado = estado.copy(substancias = listOf("Substância X"))
        composeTestRule.onNodeWithText("Substância ativa ainda não verificada", substring = true).assertDoesNotExist()
    }
}
