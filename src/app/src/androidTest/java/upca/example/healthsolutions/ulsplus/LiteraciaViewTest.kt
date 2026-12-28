package upca.example.healthsolutions.ulsplus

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
import upca.example.healthsolutions.ulsplus.ui.literacia.LiteraciaContent
import upca.example.healthsolutions.ulsplus.ui.literacia.PAGINA_LITERACIA_ULSBE
import upca.example.healthsolutions.ulsplus.ui.literacia.guiaLiteracia
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme

@RunWith(AndroidJUnit4::class)
class LiteraciaViewTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun lerGuia_abreOPdfCerto_eOSite() {
        val abertos = mutableListOf<String>()
        composeTestRule.setContent {
            ULSPLUSTheme { LiteraciaContent(onAbrir = { abertos.add(it) }) }
        }
        composeTestRule.onNodeWithText("Gravidez e Pós-Parto").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Ler guia Primeiros Socorros").performScrollTo().performClick()
        composeTestRule.onNodeWithText("Site da ULSBE").performScrollTo().performClick()
        assertEquals(listOf(guiaLiteracia("primeiros-socorros").pdf, PAGINA_LITERACIA_ULSBE), abertos)
    }
}
