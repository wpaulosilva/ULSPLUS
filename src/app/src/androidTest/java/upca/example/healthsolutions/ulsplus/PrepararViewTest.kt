package upca.example.healthsolutions.ulsplus

import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import upca.example.healthsolutions.ulsplus.ui.seguranca.PrepararContent
import upca.example.healthsolutions.ulsplus.ui.seguranca.TEMA_CIRURGIA
import upca.example.healthsolutions.ulsplus.ui.seguranca.TemaContent
import upca.example.healthsolutions.ulsplus.ui.seguranca.preparar
import upca.example.healthsolutions.ulsplus.ui.seguranca.temaSeguranca
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme

// M3.2: atalhos «Vou ser operado» e «Vou ter alta»
class PrepararViewTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun temaCirurgia_abreOsDoisAtalhos() {
        val abertos = mutableListOf<String>()
        composeTestRule.setContent {
            ULSPLUSTheme { TemaContent(tema = temaSeguranca(TEMA_CIRURGIA), onPreparar = { abertos += it.id }) }
        }
        composeTestRule.onNodeWithText("Vou ser operado").performScrollTo().performClick()
        composeTestRule.onNodeWithText("Vou ter alta").performScrollTo().performClick()
        assertEquals(listOf("operacao", "alta"), abertos)
    }

    @Test
    fun outrosTemas_naoTemAtalhos() {
        composeTestRule.setContent { ULSPLUSTheme { TemaContent(tema = temaSeguranca("identificacao")) } }
        composeTestRule.onNodeWithText("Vou ser operado").assertDoesNotExist()
    }

    @Test
    fun cadaAtalho_mostraOsPassos_eAbreAsPerguntas() {
        var atual by mutableStateOf(preparar.first())
        var perguntas = 0
        var ouvido = ""
        composeTestRule.setContent {
            ULSPLUSTheme {
                key(atual.id) { PrepararContent(preparar = atual, onOuvir = { ouvido = it }, onPerguntas = { perguntas++ }) }
            }
        }
        preparar.forEach { item ->
            atual = item
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithText("Ouvir").performScrollTo().performClick()
            item.passos.forEach {
                composeTestRule.onNodeWithText(it.texto, substring = true).performScrollTo().assertIsDisplayed()
                assertTrue(ouvido.contains(it.texto))
            }
            composeTestRule.onNodeWithText(item.alerta).performScrollTo().assertIsDisplayed()
            composeTestRule.onNodeWithText("Preparar perguntas para o profissional").performScrollTo().performClick()
        }
        assertEquals(2, perguntas)
    }
}
