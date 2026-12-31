package upca.example.healthsolutions.ulsplus

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import upca.example.healthsolutions.ulsplus.models.Noticia
import upca.example.healthsolutions.ulsplus.Screen
import upca.example.healthsolutions.ulsplus.ui.ajuda.AjudaContent
import upca.example.healthsolutions.ulsplus.ui.inicio.InicioContent
import upca.example.healthsolutions.ulsplus.ui.noticias.NoticiaDetailContent
import upca.example.healthsolutions.ulsplus.ui.noticias.NoticiaDetailViewState
import upca.example.healthsolutions.ulsplus.ui.noticias.NoticiasContent
import upca.example.healthsolutions.ulsplus.ui.noticias.NoticiasViewState
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme

// ROADMAP M2.5: notícias da ULSBE, com dados de demonstração (não precisa de internet)
@RunWith(AndroidJUnit4::class)
class NoticiasViewTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val noticias = (1..3).map {
        Noticia(
            id = "$it",
            titulo = "Notícia número $it",
            texto = "Texto da notícia $it",
            publicadaEm = "2026-12-28T09:11:19".toServerDate(),
            link = "https://www.ulsbe.min-saude.pt/$it"
        )
    }

    private fun noticiaJson(embedded : String) = JSONObject("""
        {"id": 7, "date": "2026-12-28T09:11:19", "link": "https://www.ulsbe.min-saude.pt/7",
         "title": {"rendered": "Sa&uacute;de &#8211; hoje"},
         "content": {"rendered": "<p>Primeiro.</p>\n\n\n<figure><img src=\"a.jpg\"/></figure>\n<p>Segundo <b>texto</b>.</p>"}
         $embedded}
    """)

    @Test
    fun lerJson_tiraOHtml_eEscolheAImagem() {
        val noticia = Noticia.fromJson(noticiaJson(
            """, "_embedded": {"wp:featuredmedia": [{"source_url": "original.jpg",
                "media_details": {"sizes": {"large": {"source_url": "large.jpg"}}}}]}"""
        ))
        assertEquals("7", noticia.id)
        assertEquals("Saúde – hoje", noticia.titulo)
        assertEquals("Primeiro.\n\nSegundo texto.", noticia.texto)
        assertEquals("28 de dezembro de 2026", noticia.publicadaEm?.toLongDate())
        assertEquals("large.jpg", noticia.imagem)
    }

    @Test
    fun lerJson_semImagemOuSemTamanhoLarge() {
        assertNull(Noticia.fromJson(noticiaJson("")).imagem)
        val noticia = Noticia.fromJson(noticiaJson(
            """, "_embedded": {"wp:featuredmedia": [{"source_url": "original.jpg", "media_details": {}}]}"""
        ))
        assertEquals("original.jpg", noticia.imagem)
    }

    // as notícias têm um cartão próprio no Início e saíram do fim da Ajuda
    @Test
    fun inicio_cartaoAbreAsNoticias() {
        var rota : String? = null
        composeTestRule.setContent {
            ULSPLUSTheme {
                InicioContent(onNavigate = { rota = it })
            }
        }
        composeTestRule.onNodeWithText("Notícias da ULSBE").performScrollTo().performClick()
        assertEquals(Screen.Noticias.route, rota)
    }

    @Test
    fun ajuda_jaNaoTemNoticias() {
        composeTestRule.setContent {
            ULSPLUSTheme { AjudaContent() }
        }
        composeTestRule.onNodeWithText("Notícias da ULSBE").assertDoesNotExist()
    }

    @Test
    fun lista_abreANoticiaCerta() {
        var aberta : String? = null
        composeTestRule.setContent {
            ULSPLUSTheme {
                NoticiasContent(uiState = NoticiasViewState(noticias = noticias), onNoticia = { aberta = it.id })
            }
        }
        composeTestRule.onNodeWithText("Notícia número 1").performClick()
        assertEquals("1", aberta)
    }

    @Test
    fun comErro_deixaTentarOutraVez() {
        var tentativas = 0
        composeTestRule.setContent {
            ULSPLUSTheme {
                NoticiasContent(uiState = NoticiasViewState(error = "sem rede"), onTentarOutraVez = { tentativas++ })
            }
        }
        composeTestRule.onNodeWithText("Não foi possível abrir as notícias", substring = true).assertIsDisplayed()
        composeTestRule.onNodeWithText("Tentar outra vez").performClick()
        assertEquals(1, tentativas)
    }

    @Test
    fun semNoticias_mostraAviso() {
        composeTestRule.setContent {
            ULSPLUSTheme { NoticiasContent() }
        }
        composeTestRule.onNodeWithText("Ainda não há notícias.").assertIsDisplayed()
    }

    @Test
    fun detalhe_mostraDataETexto_eAbreAFonte() {
        var link : String? = null
        composeTestRule.setContent {
            ULSPLUSTheme {
                NoticiaDetailContent(uiState = NoticiaDetailViewState(noticia = noticias[0]), onAbrir = { link = it })
            }
        }
        composeTestRule.onNodeWithText("28 de dezembro de 2026").assertIsDisplayed()
        composeTestRule.onNodeWithText("Texto da notícia 1").assertIsDisplayed()
        composeTestRule.onNodeWithText("Ver no site da ULSBE").performScrollTo().performClick()
        assertEquals("https://www.ulsbe.min-saude.pt/1", link)
    }
}
