package upca.example.healthsolutions.ulsplus

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import upca.example.healthsolutions.ulsplus.models.Pergunta
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import upca.example.healthsolutions.ulsplus.repositories.PerguntasRepository
import upca.example.healthsolutions.ulsplus.repositories.ResultWrapper
import upca.example.healthsolutions.ulsplus.repositories.nomePreferencias
import upca.example.healthsolutions.ulsplus.ui.perguntas.ERRO_PERGUNTA_VAZIA
import upca.example.healthsolutions.ulsplus.ui.perguntas.PerguntasContent
import upca.example.healthsolutions.ulsplus.ui.perguntas.PerguntasViewModel
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme

// ROADMAP M3.3: escrever, guardar, apagar e mostrar perguntas (guardadas a sério no telemóvel)

@RunWith(AndroidJUnit4::class)
class PerguntasViewTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val conta = FirestoreDeTeste.contaNova("perguntas")
    private fun repositorio() = PerguntasRepository(context, FirestoreDeTeste.db, { conta }, comFicheiroGeral = false)

    @Before
    fun limpar() {
        context.deleteSharedPreferences(nomePreferencias("perguntas", conta))
    }

    private fun abrir(viewModel: PerguntasViewModel) {
        composeTestRule.setContent {
            val uiState by viewModel.uiState.collectAsState()
            ULSPLUSTheme {
                PerguntasContent(
                    uiState = uiState,
                    onTexto = { viewModel.updateTexto(it) },
                    onGuardar = { viewModel.guardar() },
                    onApagar = { viewModel.apagar(it) },
                    onMostrar = { viewModel.mostrar(it) }
                )
            }
        }
    }

    @Test
    fun guardarSemTexto_mostraErro() {
        val viewModel = PerguntasViewModel(repositorio())
        abrir(viewModel)
        composeTestRule.onNodeWithText("Ainda não guardou nenhuma pergunta.").assertIsDisplayed()
        composeTestRule.onNodeWithText("Mostrar ao profissional").performScrollTo().assertIsNotEnabled()
        composeTestRule.onNodeWithText("Guardar pergunta").performClick()
        composeTestRule.onNodeWithText(ERRO_PERGUNTA_VAZIA).assertIsDisplayed()
    }

    @Test
    fun guardarMostrarEApagar_ficaGuardadoNoTelemovel() {
        val viewModel = PerguntasViewModel(repositorio())
        abrir(viewModel)
        composeTestRule.onNodeWithContentDescription("Nova pergunta").performTextInput("Posso conduzir com este medicamento?")
        composeTestRule.onNodeWithText("Guardar pergunta").performClick()
        composeTestRule.waitUntil(5000) { viewModel.uiState.value.perguntas.size == 1 }
        composeTestRule.onNodeWithText("Posso conduzir com este medicamento?").assertIsDisplayed()

        // ficou guardada em users/{uid}/perguntas: um repositório novo lê a mesma pergunta
        val lida = runBlocking {
            repositorio().fetchPerguntas().first { it is ResultWrapper.Success } as ResultWrapper.Success
        }
        assertEquals(listOf("Posso conduzir com este medicamento?"), lida.data?.map { it.texto })

        composeTestRule.onNodeWithText("Mostrar ao profissional").performScrollTo().performClick()
        composeTestRule.onNodeWithText("As minhas perguntas").assertIsDisplayed()
        composeTestRule.onNodeWithText("1. Posso conduzir com este medicamento?").assertIsDisplayed()
        composeTestRule.onNodeWithText("Fechar").performScrollTo().performClick()

        composeTestRule.onNodeWithContentDescription("Apagar pergunta: Posso conduzir com este medicamento?").performScrollTo().performClick()
        composeTestRule.waitUntil(5000) { viewModel.uiState.value.perguntas.isEmpty() }
        composeTestRule.onNodeWithText("Ainda não guardou nenhuma pergunta.").assertIsDisplayed()
    }

    @Test
    fun repositorio_lerEEscrever() {
        val lista = listOf(Pergunta("1", "Texto com \"aspas\" e acentos: ç ã", "28/12/2026"))
        assertEquals(lista, PerguntasRepository.lerPerguntas(PerguntasRepository.escreverPerguntas(lista)))
        assertEquals(emptyList<Pergunta>(), PerguntasRepository.lerPerguntas(null))
    }
}
