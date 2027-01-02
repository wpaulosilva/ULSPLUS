package upca.example.healthsolutions.ulsplus

import android.graphics.Bitmap
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.google.firebase.Timestamp
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import upca.example.healthsolutions.ulsplus.models.Cuidador
import upca.example.healthsolutions.ulsplus.models.EstadoToma
import upca.example.healthsolutions.ulsplus.models.Medicacao
import upca.example.healthsolutions.ulsplus.models.Pergunta
import upca.example.healthsolutions.ulsplus.models.Toma
import upca.example.healthsolutions.ulsplus.ui.cuidadores.CuidadoresContent
import upca.example.healthsolutions.ulsplus.ui.cuidadores.CuidadoresViewState
import upca.example.healthsolutions.ulsplus.ui.inicio.InicioContent
import upca.example.healthsolutions.ulsplus.ui.inicio.InicioViewState
import upca.example.healthsolutions.ulsplus.ui.medicacao.HistoricoContent
import upca.example.healthsolutions.ulsplus.ui.medicacao.HistoricoViewState
import upca.example.healthsolutions.ulsplus.ui.medicacao.MedicacaoContent
import upca.example.healthsolutions.ulsplus.ui.medicacao.MedicacaoViewState
import upca.example.healthsolutions.ulsplus.ui.medicacao.MedicamentoFormContent
import upca.example.healthsolutions.ulsplus.ui.medicacao.MedicamentoFormViewState
import upca.example.healthsolutions.ulsplus.ui.perfil.PerfilContent
import upca.example.healthsolutions.ulsplus.ui.perfil.PerfilViewState
import upca.example.healthsolutions.ulsplus.ui.perguntas.PerguntasContent
import upca.example.healthsolutions.ulsplus.ui.perguntas.PerguntasViewState
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme
import java.io.File
import java.util.Date

// ROADMAP M1.4: os ecrãs num tablet deitado (1280x800 dp). Guarda uma imagem de cada um
// em files/tablet/ para se ver se algo fica esticado. Dados de demonstração.
@RunWith(AndroidJUnit4::class)
class TabletTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun ecra(nome : String, conteudo : @Composable () -> Unit) {
        composeTestRule.setContent {
            val d = LocalDensity.current
            // o emulador é um telemóvel: baixa a densidade para os 1280 dp do tablet caberem na largura
            val largura = InstrumentationRegistry.getInstrumentation().targetContext.resources.displayMetrics.widthPixels
            CompositionLocalProvider(LocalDensity provides Density(largura / 1280f, fontScale = d.fontScale)) {
                ULSPLUSTheme {
                    // como na MainActivity: o conteúdo fica com LARGURA_MAXIMA ao centro
                    Box(modifier = Modifier.requiredSize(1280.dp, 800.dp), contentAlignment = Alignment.TopCenter) {
                        Box(modifier = Modifier.widthIn(max = LARGURA_MAXIMA).fillMaxHeight()) { conteudo() }
                    }
                }
            }
        }
        val imagem = composeTestRule.onRoot().captureToImage().asAndroidBitmap()
        val pasta = File(InstrumentationRegistry.getInstrumentation().targetContext.filesDir, "tablet").apply { mkdirs() }
        File(pasta, "$nome.png").outputStream().use { imagem.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private val agora = Date()
    private val medA = Medicacao(id = "a", nome = "Medicamento A 500 mg", dose = "1 comprimido", horarios = listOf("08:00", "20:00"))
    private val medB = Medicacao(id = "b", nome = "Medicamento B", seNecessario = true)

    @Test fun inicio() = ecra("inicio") {
        InicioContent(uiState = InicioViewState(greeting = "Boa tarde, Maria!",
            proximaToma = Toma(id = "1", idMedicacao = "a", dataHora = Timestamp(Date(agora.time + 600_000L))), medicacao = medA))
    }

    @Test fun medicacao() = ecra("medicacao") {
        MedicacaoContent(uiState = MedicacaoViewState(medicacoes = listOf(medA, medB), horaExata = false))
    }

    @Test fun formulario() = ecra("formulario") {
        MedicamentoFormContent(uiState = MedicamentoFormViewState(id = "a", nome = "Medicamento A 500 mg", dose = "1 comprimido",
            dias = listOf(true, false, true, false, true, false, false)))
    }

    @Test fun perfil() = ecra("perfil") {
        PerfilContent(uiState = PerfilViewState(nome = "Maria"))
    }

    @Test fun historico() = ecra("historico") {
        HistoricoContent(agora = agora, uiState = HistoricoViewState(
            medicacoes = mapOf("a" to medA),
            tomas = listOf(Toma(id = "1", idMedicacao = "a", dataHora = Timestamp(Date(agora.time - 600_000L)), estado = EstadoToma.agendada),
                Toma(id = "2", idMedicacao = "a", dataHora = Timestamp(Date(agora.time - 86_400_000L)), estado = EstadoToma.tomada))))
    }

    @Test fun cuidadores() = ecra("cuidadores") {
        CuidadoresContent(uiState = CuidadoresViewState(cuidadores = listOf(Cuidador("1", "Ana Maria", "912 345 678"))))
    }

    @Test fun perguntas() = ecra("perguntas") {
        PerguntasContent(uiState = PerguntasViewState(perguntas = listOf(Pergunta("1", "Posso tomar com o café?", "28/12/2026"))))
    }

    @Test fun boasVindas() = ecra("boasvindas") { upca.example.healthsolutions.ulsplus.ui.welcome.WelcomeView() }
    @Test fun ajuda() = ecra("ajuda") { upca.example.healthsolutions.ulsplus.ui.ajuda.AjudaContent() }
    @Test fun consultas() = ecra("consultas") { upca.example.healthsolutions.ulsplus.ui.consultas.ConsultasContent() }
    @Test fun contactos() = ecra("contactos") { upca.example.healthsolutions.ulsplus.ui.contactos.ContactosContent() }
    @Test fun literacia() = ecra("literacia") { upca.example.healthsolutions.ulsplus.ui.literacia.LiteraciaContent() }
    @Test fun capitulo() = ecra("capitulo") {
        upca.example.healthsolutions.ulsplus.ui.literacia.GuiaDetailContent(guia = upca.example.healthsolutions.ulsplus.ui.literacia.guiaLiteracia("primeiros-socorros"))
    }
    @Test fun seguranca() = ecra("seguranca") { upca.example.healthsolutions.ulsplus.ui.seguranca.SegurancaContent() }
    @Test fun tema() = ecra("tema") { upca.example.healthsolutions.ulsplus.ui.seguranca.TemaContent() }
    @Test fun temaCirurgia() = ecra("tema-cirurgia") { upca.example.healthsolutions.ulsplus.ui.seguranca.TemaContent(tema = upca.example.healthsolutions.ulsplus.ui.seguranca.temaSeguranca("cirurgia")) }
    @Test fun preparar() = ecra("preparar") { upca.example.healthsolutions.ulsplus.ui.seguranca.PrepararContent() }
    @Test fun quedas() = ecra("quedas") { upca.example.healthsolutions.ulsplus.ui.seguranca.QuedasContent() }
    @Test fun cartoes() = ecra("cartoes") {
        upca.example.healthsolutions.ulsplus.ui.seguranca.CartoesContent(uiState = upca.example.healthsolutions.ulsplus.ui.seguranca.CartoesViewState(
            tema = upca.example.healthsolutions.ulsplus.ui.seguranca.temasSeguranca[1]))
    }
    @Test fun checklist() = ecra("checklist") {
        upca.example.healthsolutions.ulsplus.ui.seguranca.ChecklistContent(uiState = upca.example.healthsolutions.ulsplus.ui.seguranca.ChecklistViewState(verificados = setOf(0)))
    }
    @Test fun aprender() = ecra("aprender") { upca.example.healthsolutions.ulsplus.ui.aprender.AprenderContent() }
    @Test fun quiz() = ecra("quiz") {
        upca.example.healthsolutions.ulsplus.ui.aprender.QuizContent(uiState = upca.example.healthsolutions.ulsplus.ui.aprender.QuizViewState(escolha = 0))
    }
    @Test fun brevemente() = ecra("brevemente") {
        upca.example.healthsolutions.ulsplus.ui.brevemente.BrevementeView(title = "Área de entretenimento",
            texto = "Estamos a preparar jogos e desafios sobre saúde.", botao = "Experimentar os quizzes")
    }
    @Test fun jogoMemoria() = ecra("jogomemoria") {
        val jogo = upca.example.healthsolutions.ulsplus.ui.entretenimento.novoJogo(random = kotlin.random.Random(1))
        upca.example.healthsolutions.ulsplus.ui.entretenimento.JogoMemoriaContent(
            uiState = upca.example.healthsolutions.ulsplus.ui.entretenimento.JogoMemoriaViewState(jogo = jogo))
    }
    @Test fun pontos() = ecra("pontos") {
        upca.example.healthsolutions.ulsplus.ui.pontos.PontosContent(uiState = upca.example.healthsolutions.ulsplus.ui.pontos.PontosViewState(
            pontos = upca.example.healthsolutions.ulsplus.models.PontosDoUtente(acumulados = 30, atividades = mapOf("quiz_quedas_0" to null)),
            parceiros = listOf(upca.example.healthsolutions.ulsplus.models.Parceiro(id = "a", nome = "Parceiro de teste", descricao = "Desconto de teste", pontos = 20, ativo = true))))
    }
}
