package upca.example.healthsolutions.ulsplus

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.hasContentDescription
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import upca.example.healthsolutions.ulsplus.models.Medicacao
import upca.example.healthsolutions.ulsplus.ui.components.MyTextField
import upca.example.healthsolutions.ulsplus.ui.medicacao.MedicacaoContent
import upca.example.healthsolutions.ulsplus.ui.medicacao.MedicacaoViewState
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme

// ROADMAP M1.4 (campos de entrar/criar conta) e M5.1 («Partilhar a lista»)
@RunWith(AndroidJUnit4::class)
class LoginAcessibilidadeTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun campo_temNome_eOlhoMudaDeTexto() {
        composeTestRule.setContent {
            ULSPLUSTheme {
                var visivel by remember { mutableStateOf(false) }
                MyTextField(
                    label = "Palavra-passe",
                    isPassword = true,
                    passwordVisible = visivel,
                    onTogglePassword = { visivel = !visivel }
                )
            }
        }
        // o TalkBack encontra a caixa de edição pelo nome
        composeTestRule.onNode(hasSetTextAction() and hasContentDescription("Palavra-passe")).assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Mostrar palavra-passe").performClick()
        composeTestRule.onNodeWithContentDescription("Esconder palavra-passe").assertIsDisplayed()
    }

    @Test
    fun medicacao_partilharALista() {
        var partilhou = false
        composeTestRule.setContent {
            ULSPLUSTheme {
                MedicacaoContent(
                    uiState = MedicacaoViewState(medicacoes = listOf(Medicacao(id = "a", nome = "Medicamento A", seNecessario = true))),
                    onPartilhar = { partilhou = true }
                )
            }
        }
        composeTestRule.onNodeWithText("Partilhar a lista").performClick()
        assertEquals(true, partilhou)
    }
}
