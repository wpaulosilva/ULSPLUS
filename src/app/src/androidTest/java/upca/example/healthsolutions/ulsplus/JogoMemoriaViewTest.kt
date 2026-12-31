package upca.example.healthsolutions.ulsplus

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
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
import upca.example.healthsolutions.ulsplus.ui.entretenimento.JogoMemoriaContent
import upca.example.healthsolutions.ulsplus.ui.entretenimento.JogoMemoriaViewState
import upca.example.healthsolutions.ulsplus.ui.entretenimento.novoJogo
import upca.example.healthsolutions.ulsplus.ui.entretenimento.virar
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme
import kotlin.random.Random

// ROADMAP M3.4: jogo da memória na Área de entretenimento
@RunWith(AndroidJUnit4::class)
class JogoMemoriaViewTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val inicial = novoJogo(random = Random(7))

    @Test
    fun virarDuasIguais_contaOPar() {
        val par = inicial.cartas.indices.first { it != 0 && inicial.cartas[it].figura == inicial.cartas[0].figura }
        composeTestRule.setContent {
            var jogo by remember { mutableStateOf(inicial) }
            ULSPLUSTheme { JogoMemoriaContent(uiState = JogoMemoriaViewState(jogo), onCarta = { jogo = jogo.virar(it) }) }
        }
        composeTestRule.onNodeWithText("Pares: 0 de 6 · Jogadas: 0").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Carta 1, virada para baixo").performClick()
        composeTestRule.onNodeWithContentDescription("Carta 1: ${inicial.cartas[0].figura.nome}").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Carta ${par + 1}, virada para baixo").performScrollTo().performClick()
        composeTestRule.onNodeWithText("Pares: 1 de 6 · Jogadas: 1").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Carta 1: ${inicial.cartas[0].figura.nome}, par encontrado").assertExists()
    }

    @Test
    fun noFim_deixaJogarOutraVez() {
        var j = inicial
        while (!j.terminado) {
            val i = j.cartas.indices.first { !j.cartas[it].encontrada }
            j = j.virar(i).virar(j.cartas.indices.first { it != i && j.cartas[it].figura == j.cartas[i].figura })
        }
        var recomecou = 0
        composeTestRule.setContent {
            ULSPLUSTheme { JogoMemoriaContent(uiState = JogoMemoriaViewState(j), onRecomecar = { recomecou++ }) }
        }
        composeTestRule.onNodeWithText("Encontrou todos os pares em 6 jogadas.").assertIsDisplayed()
        composeTestRule.onNodeWithText("Jogar outra vez").performScrollTo().performClick()
        assertEquals(1, recomecou)
    }

    @Test
    fun temOsQuizzes() {
        var quizzes = 0
        composeTestRule.setContent {
            ULSPLUSTheme { JogoMemoriaContent(onQuizzes = { quizzes++ }) }
        }
        composeTestRule.onNodeWithText("Experimentar os quizzes").performScrollTo().performClick()
        assertEquals(1, quizzes)
    }
}
