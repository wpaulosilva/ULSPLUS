package upca.example.healthsolutions.ulsplus

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import org.junit.Assert.assertTrue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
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
import java.util.Date

// ROADMAP M1.4: em cada ecrã, todos os botões têm pelo menos 48 dp (fáceis de tocar)
// (tamanho que se vê, não só a zona de toque) e um nome que o TalkBack consegue dizer. Dados de demonstração.
@RunWith(AndroidJUnit4::class)
class BotoesAcessiveisTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun ecra(nome : String, conteudo : @Composable () -> Unit) {
        composeTestRule.setContent {
            ULSPLUSTheme {
                Box(modifier = Modifier.requiredSize(393.dp, 852.dp)) { conteudo() }
            }
        }
        val problemas = mutableListOf<String>()
        composeTestRule.onAllNodes(hasClickAction(), useUnmergedTree = false).fetchSemanticsNodes().forEach { n ->
            val nomeBotao = (n.config.getOrNull(SemanticsProperties.ContentDescription).orEmpty() +
                n.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text }).joinToString(" ").trim()
            // caixas de escrita: a parte tocável é o texto, a caixa à volta tem 56 dp
            if (n.config.contains(SemanticsActions.SetText)) return@forEach
            val largura = with(composeTestRule.density) { n.size.width.toDp() }
            val altura = with(composeTestRule.density) { n.size.height.toDp() }
            // só conta o que está visível no ecrã (o resto fica fora da área)
            if (n.boundsInRoot.height <= 0f) return@forEach
            if (nomeBotao.isEmpty()) problemas += "sem nome (${largura.value.toInt()}x${altura.value.toInt()})"
            if (largura < 47.5.dp || altura < 47.5.dp) problemas += "pequeno: «$nomeBotao» ${largura.value.toInt()}x${altura.value.toInt()} dp"
        }
        assertTrue("$nome: " + problemas.joinToString("; "), problemas.isEmpty())
    }

    // prova que o teste apanha um botão pequeno e sem nome
    @Test fun testeApanhaBotaoMau() {
        val erro = runCatching {
            ecra("mau") { Box(modifier = Modifier.size(20.dp).clickable { }) }
        }.exceptionOrNull()
        assertTrue(erro?.message.orEmpty(), erro?.message.orEmpty().contains("sem nome") && erro?.message.orEmpty().contains("pequeno"))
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
    @Test fun noticias() = ecra("noticias") {
        upca.example.healthsolutions.ulsplus.ui.noticias.NoticiasContent(uiState = upca.example.healthsolutions.ulsplus.ui.noticias.NoticiasViewState(
            noticias = listOf(upca.example.healthsolutions.ulsplus.models.Noticia(id = "1", titulo = "Título da notícia", publicadaEm = agora))))
    }
    @Test fun noticia() = ecra("noticia") {
        upca.example.healthsolutions.ulsplus.ui.noticias.NoticiaDetailContent(uiState = upca.example.healthsolutions.ulsplus.ui.noticias.NoticiaDetailViewState(
            noticia = upca.example.healthsolutions.ulsplus.models.Noticia(id = "1", titulo = "Título da notícia", texto = "Texto da notícia.",
                publicadaEm = agora, link = "https://www.ulsbe.min-saude.pt/")))
    }
    private val medicamento = upca.example.healthsolutions.ulsplus.models.Medicamento(codigo = "1", nome = "Medicamento A", dosagem = "500 mg", forma = "Comprimido",
        substanciasAtivas = listOf("Substância X"), indicacoes = "Texto.", fonte = "Demonstração", fonteUrl = "https://exemplo.pt")
    @Test fun medicamentos() = ecra("medicamentos") {
        upca.example.healthsolutions.ulsplus.ui.medicamentos.MedicamentosContent(uiState = upca.example.healthsolutions.ulsplus.ui.medicamentos.MedicamentosViewState(
            medicamentos = upca.example.healthsolutions.ulsplus.ui.medicamentos.agruparMedicamentos(listOf(medicamento))))
    }
    @Test fun medicamento() = ecra("medicamento") {
        upca.example.healthsolutions.ulsplus.ui.medicamentos.MedicamentoDetailContent(uiState = upca.example.healthsolutions.ulsplus.ui.medicamentos.MedicamentoDetailViewState(medicamento = medicamento), escolher = true)
    }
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
    @Test fun licencas() = ecra("licencas") {
        upca.example.healthsolutions.ulsplus.ui.licencas.LicencasContent(uiState = upca.example.healthsolutions.ulsplus.ui.licencas.LicencasViewState(
            licencas = listOf(upca.example.healthsolutions.ulsplus.models.Licenca("apache", "Licença Apache 2.0, texto completo"), upca.example.healthsolutions.ulsplus.models.Licenca("0-46", "Activity Compose"))))
    }
    @Test fun licenca() = ecra("licenca") {
        upca.example.healthsolutions.ulsplus.ui.licencas.LicencaDetailContent(uiState = upca.example.healthsolutions.ulsplus.ui.licencas.LicencaDetailViewState(
            licenca = upca.example.healthsolutions.ulsplus.models.Licenca("0-46", texto = "https://www.apache.org/licenses/LICENSE-2.0.txt")))
    }
    @Test fun pontos() = ecra("pontos") {
        upca.example.healthsolutions.ulsplus.ui.pontos.PontosContent(uiState = upca.example.healthsolutions.ulsplus.ui.pontos.PontosViewState(
            pontos = upca.example.healthsolutions.ulsplus.models.PontosDoUtente(acumulados = 30, atividades = mapOf("quiz_quedas_0" to null)),
            parceiros = listOf(upca.example.healthsolutions.ulsplus.models.Parceiro(id = "a", nome = "Parceiro de teste", descricao = "Desconto de teste", pontos = 20, ativo = true))))
    }
}
