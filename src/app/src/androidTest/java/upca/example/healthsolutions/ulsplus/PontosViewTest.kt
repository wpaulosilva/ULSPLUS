package upca.example.healthsolutions.ulsplus

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import upca.example.healthsolutions.ulsplus.models.Parceiro
import upca.example.healthsolutions.ulsplus.models.PontosDoUtente
import upca.example.healthsolutions.ulsplus.models.Troca
import upca.example.healthsolutions.ulsplus.repositories.PontosRepository
import upca.example.healthsolutions.ulsplus.repositories.ResultWrapper
import upca.example.healthsolutions.ulsplus.ui.perfil.PerfilContent
import upca.example.healthsolutions.ulsplus.ui.pontos.PontosContent
import upca.example.healthsolutions.ulsplus.ui.pontos.PontosGanhos
import upca.example.healthsolutions.ulsplus.ui.pontos.PontosViewState
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme
import java.util.Date

// ROADMAP M7.2 / M7.3: pontos, medalhas e trocas (parceiros inventados, só para o teste)
@RunWith(AndroidJUnit4::class)
class PontosViewTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val barato = Parceiro(id = "a", nome = "Parceiro de teste A", descricao = "Desconto de teste", pontos = 15, ativo = true)
    private val caro = Parceiro(id = "b", nome = "Parceiro de teste B", descricao = "Outro desconto", pontos = 500, ativo = true)
    private val pontos = PontosDoUtente(acumulados = 15, atividades = mapOf("quiz_quedas_0" to Date(), "jogo-memoria" to Date()))

    @Test
    fun mostraSaldoNivelEMedalhas() {
        composeTestRule.setContent { ULSPLUSTheme { PontosContent(uiState = PontosViewState(pontos = pontos)) } }
        composeTestRule.onNodeWithText("15 pontos").assertIsDisplayed()
        composeTestRule.onNodeWithText("Nível 2: Aprendiz").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Medalha Resposta certa: Acertar uma pergunta de um quiz. Ganha").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Medalha Casa segura: Verificar a casa toda. Ainda não ganha").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Cada resposta certa num quiz: 5 pontos, 1 certas").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Tomar a medicação não dá pontos", substring = true).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun semParceiros_mostraAviso() {
        composeTestRule.setContent { ULSPLUSTheme { PontosContent(uiState = PontosViewState(pontos = pontos)) } }
        composeTestRule.onNodeWithText("Ainda não há parceiros", substring = true).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun trocar_soComSaldo_ePedeConfirmacao() {
        var pedido : Parceiro? = null
        composeTestRule.setContent {
            ULSPLUSTheme { PontosContent(uiState = PontosViewState(pontos = pontos, parceiros = listOf(barato, caro)), onTrocar = { pedido = it }) }
        }
        composeTestRule.onNodeWithText("Trocar por 500 pontos").performScrollTo().assertIsNotEnabled()
        composeTestRule.onNodeWithText("Faltam 485 pontos.").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Trocar por 15 pontos").performScrollTo().assertIsEnabled().performClick()
        assertEquals("a", pedido?.id)
    }

    @Test
    fun confirmar_eMostrarOCodigo() {
        var confirmou = 0
        composeTestRule.setContent {
            ULSPLUSTheme { PontosContent(uiState = PontosViewState(pontos = pontos, parceiros = listOf(barato), aTrocar = barato), onConfirmarTroca = { confirmou++ }) }
        }
        composeTestRule.onNodeWithText("Trocar 15 pontos?").assertIsDisplayed()
        composeTestRule.onNodeWithText("a troca não se pode desfazer", substring = true).assertIsDisplayed()
        composeTestRule.onNodeWithText("Trocar").performClick()
        assertEquals(1, confirmou)
    }

    @Test
    fun trocaFeita_mostraCodigo() {
        val troca = Troca("ab12cd34ef56", "a", 15, Date())
        composeTestRule.setContent {
            ULSPLUSTheme { PontosContent(uiState = PontosViewState(pontos = pontos.copy(gastos = 15, trocas = listOf(troca)), parceiros = listOf(barato), trocaFeita = troca)) }
        }
        composeTestRule.onNodeWithText("Troca feita!").assertIsDisplayed()
        composeTestRule.onNodeWithText("Mostre este código em Parceiro de teste A:").assertIsDisplayed()
        composeTestRule.onNodeWithText("As minhas trocas").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun fimDeAtividade_eperfil() {
        var abriu = 0
        composeTestRule.setContent {
            ULSPLUSTheme {
                androidx.compose.foundation.layout.Column {
                    PontosGanhos(pontos = 5)
                    PerfilContent(pontos = pontos, onPontos = { abriu++ })
                }
            }
        }
        composeTestRule.onNodeWithText("Ganhou 5 pontos! Veja-os no seu perfil.").assertIsDisplayed()
        composeTestRule.onNodeWithText("15 pontos · nível 2", substring = true).performScrollTo().performClick()
        assertEquals(1, abriu)
    }

    // repositório com o Firestore de teste (sem internet): cada atividade só conta uma vez
    @Test
    fun ganhar_umaVezPorAtividade() = runBlocking {
        val conta = FirestoreDeTeste.contaNova("pontos")
        val db = FirestoreDeTeste.db
        db.collection("users").document(conta).set(mapOf("id" to conta, "pontosAcumulados" to 0L))
        val repo = PontosRepository(db) { conta }
        assertEquals(5L, repo.ganhar("quiz_quedas_0"))
        assertEquals(0L, repo.ganhar("quiz_quedas_0"))
        assertEquals(0L, repo.ganhar("tomar-medicacao"))
        assertEquals(10L, repo.ganhar("jogo-memoria"))
        val lidos = withTimeout(10_000) {
            (repo.fetchPontos().first { it is ResultWrapper.Success && it.data?.acumulados == 15L } as ResultWrapper.Success).data!!
        }
        assertEquals(setOf("quiz_quedas_0", "jogo-memoria"), lidos.atividades.keys)
        assertEquals(15L, lidos.saldo)
    }
}
