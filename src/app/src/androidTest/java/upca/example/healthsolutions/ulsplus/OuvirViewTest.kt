package upca.example.healthsolutions.ulsplus

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import upca.example.healthsolutions.ulsplus.ui.contactos.ContactosContent
import upca.example.healthsolutions.ulsplus.ui.cuidadores.CuidadoresContent
import upca.example.healthsolutions.ulsplus.ui.perfil.PerfilContent
import upca.example.healthsolutions.ulsplus.ui.perfil.PerfilViewState
import upca.example.healthsolutions.ulsplus.ui.pontos.PontosContent
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme

// ROADMAP M1.4: «Ouvir» nos ecrãs com explicações
class OuvirViewTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private var ouviu = 0

    private fun ouvir(conteudo : @Composable () -> Unit) {
        composeTestRule.setContent { ULSPLUSTheme { conteudo() } }
        composeTestRule.onNodeWithText("Ouvir").performScrollTo().performClick()
        assertEquals(1, ouviu)
    }

    @Test fun contactos() = ouvir { ContactosContent(onOuvir = { ouviu++ }) }
    @Test fun cuidadores() = ouvir { CuidadoresContent(onOuvir = { ouviu++ }) }
    @Test fun pontos() = ouvir { PontosContent(onOuvir = { ouviu++ }) }
    @Test fun perfil() = ouvir { PerfilContent(onOuvir = { ouviu++ }) }

    @Test
    fun apagarConta_ouvirOAviso() {
        composeTestRule.setContent {
            ULSPLUSTheme { PerfilContent(uiState = PerfilViewState(confirmarApagar = true), onOuvirApagar = { ouviu++ }) }
        }
        // um «Ouvir» no ecrã e outro no aviso
        composeTestRule.onNode(
            androidx.compose.ui.test.hasText("Ouvir") and
                androidx.compose.ui.test.hasAnyAncestor(androidx.compose.ui.test.isDialog())
        ).performClick()
        assertEquals(1, ouviu)
    }
}
