package upca.example.healthsolutions.ulsplus

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import upca.example.healthsolutions.ulsplus.models.Noticia
import upca.example.healthsolutions.ulsplus.repositories.NoticiaRepository
import upca.example.healthsolutions.ulsplus.repositories.ResultWrapper
import upca.example.healthsolutions.ulsplus.ui.noticias.NoticiasContent
import upca.example.healthsolutions.ulsplus.ui.noticias.NoticiasViewState
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme
import java.io.File
import java.io.IOException

// ROADMAP M2.5: sem internet, as últimas notícias abertas continuam a ler-se (dados inventados)
@RunWith(AndroidJUnit4::class)
class NoticiasGuardadasTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val ficheiro = File(context.cacheDir, NoticiaRepository.FICHEIRO_GUARDADAS)

    // cliente que falha sempre, como se não houvesse internet
    private val semRede = OkHttpClient.Builder()
        .addInterceptor { throw IOException("sem rede") }
        .build()

    private val json = """[
        {"id": 7, "date": "2026-12-28T09:11:19", "link": "https://www.ulsbe.min-saude.pt/7",
         "title": {"rendered": "Notícia guardada"}, "content": {"rendered": "<p>Texto.</p>"}}
    ]"""

    @After
    fun limpar() { ficheiro.delete() }

    @Test
    fun semRede_devolveAsGuardadas() = runBlocking {
        ficheiro.writeText(json)
        val repositorio = NoticiaRepository(semRede, context)
        val erro = repositorio.fetchNoticias().toList().last()
        assertTrue(erro is ResultWrapper.Error)
        assertEquals(NoticiaRepository.ERRO_SEM_REDE_NOTICIAS, erro.message)
        assertEquals(listOf("Notícia guardada"), erro.data?.map { it.titulo })
        // o detalhe também abre a guardada
        assertEquals("Notícia guardada", repositorio.fetchNoticia("7").toList().last().data?.titulo)
    }

    @Test
    fun semRedeESemGuardadas_ficaOErro() = runBlocking {
        ficheiro.delete()
        val ultimo = NoticiaRepository(semRede, context).fetchNoticias().toList().last()
        assertTrue(ultimo is ResultWrapper.Error)
        assertTrue(ultimo.data.isNullOrEmpty())
    }

    @Test
    fun ecra_mostraOAvisoEDeixaTentarOutraVez() {
        var tentativas = 0
        composeTestRule.setContent {
            ULSPLUSTheme {
                NoticiasContent(
                    uiState = NoticiasViewState(noticias = listOf(Noticia(id = "7", titulo = "Notícia guardada")),
                        guardadasEm = 1_798_000_000_000L),
                    onTentarOutraVez = { tentativas++ }
                )
            }
        }
        composeTestRule.onNodeWithText("Estas são as notícias guardadas", substring = true).assertIsDisplayed()
        composeTestRule.onNodeWithText("Notícia guardada").assertIsDisplayed()
        composeTestRule.onNodeWithText("Tentar outra vez").performClick()
        assertEquals(1, tentativas)
    }
}
