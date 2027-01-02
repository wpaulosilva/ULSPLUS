package upca.example.healthsolutions.ulsplus

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.last
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import upca.example.healthsolutions.ulsplus.models.Licenca
import upca.example.healthsolutions.ulsplus.repositories.LICENCA_APACHE
import upca.example.healthsolutions.ulsplus.repositories.LICENCA_NUNITO
import upca.example.healthsolutions.ulsplus.repositories.LicencaRepository
import upca.example.healthsolutions.ulsplus.ui.licencas.LicencaDetailContent
import upca.example.healthsolutions.ulsplus.ui.licencas.LicencaDetailViewState
import upca.example.healthsolutions.ulsplus.ui.licencas.LicencasContent
import upca.example.healthsolutions.ulsplus.ui.licencas.LicencasViewState
import upca.example.healthsolutions.ulsplus.ui.perfil.PerfilContent
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme

// ROADMAP M10.3: licenças da letra e das bibliotecas
class LicencasViewTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun repositorio_temALetraEOTextoDaApache() = runBlocking {
        val repository = LicencaRepository(InstrumentationRegistry.getInstrumentation().targetContext)
        val ids = repository.fetchLicencas().last().data.orEmpty().map { it.id }
        assertTrue(ids.containsAll(listOf(LICENCA_NUNITO, LICENCA_APACHE)))
        assertTrue(repository.fetchLicenca(LICENCA_NUNITO).last().data?.texto.orEmpty().contains("SIL OPEN FONT LICENSE"))
        assertTrue(repository.fetchLicenca(LICENCA_APACHE).last().data?.texto.orEmpty().contains("Version 2.0, January 2004"))
    }

    @Test
    fun lista_abreALicencaCerta() {
        var aberta = ""
        composeTestRule.setContent {
            ULSPLUSTheme {
                LicencasContent(
                    uiState = LicencasViewState(licencas = listOf(Licenca("nunito", "Letra Nunito"), Licenca("0-46", "Activity Compose"))),
                    onLicenca = { aberta = it.id }
                )
            }
        }
        composeTestRule.onNodeWithText("Activity Compose").assertIsDisplayed().performClick()
        assertEquals("0-46", aberta)
    }

    @Test
    fun detalhe_soComEndereco_abreOSite() {
        var link = ""
        composeTestRule.setContent {
            ULSPLUSTheme {
                LicencaDetailContent(
                    uiState = LicencaDetailViewState(licenca = Licenca("0-46", texto = "https://www.apache.org/licenses/LICENSE-2.0.txt")),
                    onAbrir = { link = it }
                )
            }
        }
        composeTestRule.onNodeWithText("Ver a licença").performClick()
        assertEquals("https://www.apache.org/licenses/LICENSE-2.0.txt", link)
    }

    @Test
    fun perfil_abreAsLicencas() {
        var abriu = false
        composeTestRule.setContent { ULSPLUSTheme { PerfilContent(onLicencas = { abriu = true }) } }
        composeTestRule.onNodeWithText("Licenças").performScrollTo().performClick()
        assertTrue(abriu)
    }
}
