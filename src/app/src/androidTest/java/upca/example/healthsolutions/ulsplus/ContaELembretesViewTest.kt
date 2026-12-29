package upca.example.healthsolutions.ulsplus

import android.content.Intent
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.util.Calendar
import upca.example.healthsolutions.ulsplus.ui.medicacao.Lembretes
import upca.example.healthsolutions.ulsplus.ui.medicacao.MedicamentoFormContent
import upca.example.healthsolutions.ulsplus.ui.medicacao.MedicamentoFormViewState
import upca.example.healthsolutions.ulsplus.ui.perfil.PerfilContent
import upca.example.healthsolutions.ulsplus.ui.perfil.PerfilViewState
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme

// UC27 / ROADMAP M10.2 (apagar a conta), M5.2 (medicamento repetido) e M6.2 (lembretes por conta)
@RunWith(AndroidJUnit4::class)
class ContaELembretesViewTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun perfil_botaoApagarAbreAConfirmacao() {
        var pedido : Boolean? = null
        composeTestRule.setContent {
            ULSPLUSTheme { PerfilContent(uiState = PerfilViewState(nome = "Utente"), onPedirApagar = { pedido = it }) }
        }
        composeTestRule.onNodeWithText("Apagar a minha conta").performScrollTo().performClick()
        assertEquals(true, pedido)
    }

    @Test
    fun perfil_confirmacaoExplicaEPedePalavraPasse() {
        var apagou = false
        composeTestRule.setContent {
            ULSPLUSTheme {
                PerfilContent(
                    uiState = PerfilViewState(confirmarApagar = true, erroApagar = "A palavra-passe não está certa."),
                    onApagar = { apagou = true }
                )
            }
        }
        composeTestRule.onNodeWithText("Apagar a sua conta?").assertIsDisplayed()
        composeTestRule.onNodeWithText("Não é possível desfazer", substring = true).assertIsDisplayed()
        composeTestRule.onNodeWithText("Palavra-passe").assertIsDisplayed()
        composeTestRule.onNodeWithText("A palavra-passe não está certa.").assertIsDisplayed()
        composeTestRule.onNodeWithText("Apagar tudo").performClick()
        assertTrue(apagou)
    }

    @Test
    fun formulario_avisoDeRepetidoDeixaVoltarOuGuardar() {
        var voltou = false
        var guardou = false
        composeTestRule.setContent {
            ULSPLUSTheme {
                MedicamentoFormContent(
                    uiState = MedicamentoFormViewState(nome = "Medicamento A", avisoRepetido = "Já tem «Medicamento A» na sua lista."),
                    onFecharRepetido = { voltou = true },
                    onGuardarRepetido = { guardou = true }
                )
            }
        }
        composeTestRule.onNodeWithText("Este medicamento já está na lista").assertIsDisplayed()
        composeTestRule.onNodeWithText("Voltar").performClick()
        composeTestRule.onNodeWithText("Guardar mesmo assim").performClick()
        assertTrue(voltou)
        assertTrue(guardou)
    }

    @Test
    fun formulario_novoMostraDuracaoSemPausa() {
        composeTestRule.setContent { ULSPLUSTheme { MedicamentoFormContent(uiState = MedicamentoFormViewState()) } }
        composeTestRule.onNodeWithText("Durante quanto tempo?").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Sem data para acabar").performScrollTo().assertIsDisplayed()
        composeTestRule.onAllNodesWithText("Em pausa").assertCountEquals(0)
    }

    @Test
    fun formulario_editarDeixaPorEmPausa() {
        var pausa : Boolean? = null
        var escolher = false
        composeTestRule.setContent {
            ULSPLUSTheme {
                MedicamentoFormContent(
                    uiState = MedicamentoFormViewState(id = "a", nome = "Medicamento A",
                        fim = Calendar.getInstance().apply { set(2027, Calendar.JANUARY, 5, 12, 0) }.time),
                    onPausa = { pausa = it },
                    onEscolherFim = { escolher = true }
                )
            }
        }
        composeTestRule.onNodeWithText("Último dia: 5 de janeiro de 2027").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Mudar a data").performScrollTo().performClick()
        composeTestRule.onNodeWithText("Em pausa").performScrollTo().performClick()
        assertTrue(escolher)
        assertEquals(true, pausa)
    }

    @Test
    fun perfil_editarMostraNomeEPrazo() {
        var abriu : Boolean? = null
        composeTestRule.setContent {
            ULSPLUSTheme {
                PerfilContent(
                    uiState = PerfilViewState(nome = "Utente", prazoConfirmacao = 60),
                    onEditar = { abriu = it }
                )
            }
        }
        composeTestRule.onNodeWithText("Confirmar a toma: até 1 hora").assertIsDisplayed()
        composeTestRule.onNodeWithText("Editar os meus dados").performClick()
        assertEquals(true, abriu)
    }

    @Test
    fun perfil_janelaEditarEscolhePrazoEGuarda() {
        var prazo : Long? = null
        var guardou = false
        composeTestRule.setContent {
            ULSPLUSTheme {
                PerfilContent(
                    uiState = PerfilViewState(editar = true, nomeEditar = "", prazoEditar = 30, erroEditar = "Escreva o seu nome."),
                    onPrazo = { prazo = it },
                    onGuardarPerfil = { guardou = true }
                )
            }
        }
        composeTestRule.onNodeWithText("Os meus dados").assertIsDisplayed()
        composeTestRule.onNodeWithText("Escreva o seu nome.").assertIsDisplayed()
        composeTestRule.onNodeWithText("2 horas").performClick()
        composeTestRule.onNodeWithText("Guardar").performClick()
        assertEquals(120L, prazo)
        assertTrue(guardou)
    }

    @Test
    fun lembrete_soEDaContaQueOMarcou() {
        val deOutra = Intent().putExtra(Lembretes.EXTRA_UID, "conta-a")
        assertTrue(Lembretes.eDaConta(deOutra, "conta-a"))
        assertFalse(Lembretes.eDaConta(deOutra, "conta-b"))
        // lembretes marcados antes desta versão não têm uid
        assertTrue(Lembretes.eDaConta(Intent(), "conta-b"))
    }
}
