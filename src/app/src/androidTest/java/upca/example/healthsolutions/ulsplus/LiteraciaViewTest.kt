package upca.example.healthsolutions.ulsplus

import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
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
import upca.example.healthsolutions.ulsplus.ui.literacia.GuiaDetailContent
import upca.example.healthsolutions.ulsplus.ui.literacia.LiteraciaContent
import upca.example.healthsolutions.ulsplus.ui.literacia.PAGINA_LITERACIA_ULSBE
import upca.example.healthsolutions.ulsplus.ui.literacia.guiaLiteracia
import upca.example.healthsolutions.ulsplus.ui.literacia.guiasLiteracia
import upca.example.healthsolutions.ulsplus.ui.literacia.partesDoGuia
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme

@RunWith(AndroidJUnit4::class)
class LiteraciaViewTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun lerGuia_abreOCapitulo_eOSite() {
        val abertos = mutableListOf<String>()
        composeTestRule.setContent {
            ULSPLUSTheme { LiteraciaContent(onAbrir = { abertos.add(it) }, onLer = { abertos.add(it.id) }) }
        }
        composeTestRule.onNodeWithText("Gravidez e Pós-Parto").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Ler guia Primeiros Socorros").performScrollTo().performClick()
        composeTestRule.onNodeWithContentDescription("Ler guia Doente Cirúrgico").performScrollTo().performClick()
        composeTestRule.onNodeWithText("Site da ULSBE").performScrollTo().performClick()
        assertEquals(listOf("primeiros-socorros", "cirurgia", PAGINA_LITERACIA_ULSBE), abertos)
    }

    @Test
    fun capitulo_mostraOTexto_ouve_eAbreOPdf() {
        val guia = guiaLiteracia("medicamento")
        var ouviu = false
        var aberto = ""
        composeTestRule.setContent {
            ULSPLUSTheme { GuiaDetailContent(guia = guia, onOuvir = { ouviu = true }, onAbrir = { aberto = it }) }
        }
        composeTestRule.onNodeWithText("Ouvir").performScrollTo().performClick()
        composeTestRule.onNodeWithText("Tomar bem").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Abrir o PDF").performScrollTo().performClick()
        composeTestRule.onNodeWithText("novembro de 2024", substring = true).performScrollTo().assertIsDisplayed()
        assertEquals(true, ouviu)
        assertEquals(guia.pdf, aberto)
    }

    @Test
    fun todosOsCapitulos_mostramAsPartesTodas() {
        var guia by mutableStateOf(guiasLiteracia.first())
        composeTestRule.setContent {
            ULSPLUSTheme { key(guia.id) { GuiaDetailContent(guia = guia) } }
        }
        guiasLiteracia.forEach { capitulo ->
            guia = capitulo
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithText(capitulo.titulo).assertIsDisplayed()
            partesDoGuia(capitulo.id).flatMap { it.frases }.forEach {
                composeTestRule.onNodeWithText(it).performScrollTo().assertIsDisplayed()
            }
            composeTestRule.onNodeWithText("Abrir o PDF").performScrollTo().assertIsDisplayed()
        }
    }
}
