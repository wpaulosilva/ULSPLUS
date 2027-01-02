package upca.example.healthsolutions.ulsplus.ui.aprender

import androidx.compose.material3.CircularProgressIndicator
import upca.example.healthsolutions.ulsplus.ui.pontos.atividadePergunta
import upca.example.healthsolutions.ulsplus.ui.pontos.PontosGanhos
import upca.example.healthsolutions.ulsplus.ui.pontos.PontosViewModel
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import upca.example.healthsolutions.ulsplus.R
import upca.example.healthsolutions.ulsplus.ui.components.MyFonte
import upca.example.healthsolutions.ulsplus.ui.components.MyLinkRow
import upca.example.healthsolutions.ulsplus.ui.literacia.abrirGuia
import upca.example.healthsolutions.ulsplus.ui.components.rememberSpeaker
import upca.example.healthsolutions.ulsplus.ui.seguranca.OuvirButton
import upca.example.healthsolutions.ulsplus.ui.seguranca.fundoSeguranca
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme
import upca.example.healthsolutions.ulsplus.ui.theme.UlsGreen
import upca.example.healthsolutions.ulsplus.ui.theme.UlsGreenDark

private val Verde = Color(0xFF087B43)
private val Vermelho = Color(0xFFB83932)

@Composable
fun QuizView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController(),
    quizId : String
){
    val viewModel : QuizViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()
    val speaker = rememberSpeaker()

    // ROADMAP M9.1: o quiz vem do portal da ULS (ou da app, sem internet)
    val quizzesViewModel : QuizzesViewModel = hiltViewModel()
    val quizzesState by quizzesViewModel.uiState.collectAsState()
    LaunchedEffect(Unit) { quizzesViewModel.fetchQuizzes() }
    // espera pela lista do Firestore (ou da cache) antes de abrir, para mostrar a versão da ULS
    val escolhido = quizzesState.quizzes.firstOrNull { it.id == quizId }.takeUnless { quizzesState.isLoading }
    LaunchedEffect(escolhido) {
        escolhido?.let { viewModel.abrir(it) }
    }

    // ROADMAP M7.2: cada resposta certa dá pontos (uma vez por pergunta)
    val pontosViewModel : PontosViewModel = hiltViewModel()
    val pontosState by pontosViewModel.uiState.collectAsState()
    LaunchedEffect(uiState.indice, uiState.escolha) {
        if (uiState.respondeu && uiState.acertou) {
            pontosViewModel.ganhar(atividadePergunta(uiState.quiz.id, uiState.indice))
        }
    }

    if (escolhido == null) {
        QuizIndisponivel(aCarregar = quizzesState.isLoading, onSair = { navController.popBackStack() })
        return
    }

    QuizContent(
        modifier = modifier,
        uiState = uiState,
        onEscolher = { viewModel.escolher(it) },
        onSeguinte = { viewModel.seguinte() },
        onRepetir = { viewModel.repetir(); pontosViewModel.recomecarSessao() },
        onSair = { navController.popBackStack() },
        onOuvir = { speaker.speak(it) },
        onGuia = { abrirGuia(navController, uiState.quiz.guia) },
        pontosGanhos = pontosState.ganhosSessao,
        pontosPergunta = if (pontosState.ultimaGanha == atividadePergunta(uiState.quiz.id, uiState.indice)) pontosState.ganhos else 0
    )
}

// o quiz ainda está a carregar, ou a ULS retirou-o
@Composable
fun QuizIndisponivel(aCarregar : Boolean, onSair : () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().fundoSeguranca().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (aCarregar) {
            CircularProgressIndicator(color = UlsGreen)
        } else {
            Text("Este quiz já não está disponível.", style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
            Button(
                onClick = onSair,
                modifier = Modifier.padding(top = 16.dp).fillMaxWidth().heightIn(min = 56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = UlsGreen)
            ) { Text("Voltar", style = MaterialTheme.typography.titleMedium) }
        }
    }
}

@Composable
fun QuizContent(
    modifier: Modifier = Modifier,
    uiState : QuizViewState = QuizViewState(),
    onEscolher: (Int) -> Unit = {},
    onSeguinte: () -> Unit = {},
    onRepetir: () -> Unit = {},
    onSair: () -> Unit = {},
    onOuvir: (String) -> Unit = {},
    onGuia: () -> Unit = {},
    pontosGanhos: Long = 0,
    pontosPergunta: Long = 0
){
    Column(
        modifier = modifier
            .fillMaxSize()
            .fundoSeguranca()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp)
            .padding(top = 7.dp, bottom = 28.dp)
    ){
        if (uiState.terminado) {
            Resultado(uiState = uiState, onRepetir = onRepetir, onSair = onSair, onGuia = onGuia, pontosGanhos = pontosGanhos)
        } else {
            Pergunta(uiState = uiState, onEscolher = onEscolher, onSeguinte = onSeguinte, onOuvir = onOuvir, pontosPergunta = pontosPergunta)
        }
    }
}

@Composable
fun Pergunta(
    uiState : QuizViewState,
    onEscolher : (Int) -> Unit,
    onSeguinte : () -> Unit,
    onOuvir : (String) -> Unit,
    pontosPergunta : Long = 0
){
    val total = uiState.quiz.perguntas.size

    // progresso
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(20.dp))
            .padding(16.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Pergunta ${uiState.indice + 1} de $total", style = MaterialTheme.typography.titleMedium)
            Text("${(uiState.indice + 1) * 100 / total}%", style = MaterialTheme.typography.titleMedium, color = Verde)
        }
        Box(
            modifier = Modifier
                .padding(top = 10.dp)
                .fillMaxWidth()
                .height(12.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(Color(0xFFE1EEE6))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth((uiState.indice + 1f) / total)
                    .height(12.dp)
                    .background(Verde, RoundedCornerShape(6.dp))
            )
        }
    }

    // pergunta
    Column(
        modifier = Modifier
            .padding(top = 16.dp)
            .fillMaxWidth()
            .background(Color(0xFFDDF1F1), RoundedCornerShape(25.dp))
            .padding(22.dp)
    ) {
        Text(uiState.pergunta.pergunta,
            style = MaterialTheme.typography.headlineMedium.copy(fontSize = 25.sp, lineHeight = 30.sp)
        )
        Spacer(modifier = Modifier.height(14.dp))
        OuvirButton(onClick = {
            onOuvir(uiState.pergunta.pergunta + " " + uiState.pergunta.respostas.withIndex()
                .joinToString(" ") { "${'A' + it.index}: ${it.value}." })
        })
    }

    // respostas
    Column(
        modifier = Modifier.padding(top = 17.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        uiState.pergunta.respostas.forEachIndexed { i, resposta ->
            val certa = uiState.respondeu && i == uiState.pergunta.certa
            val errada = uiState.respondeu && i == uiState.escolha && !uiState.acertou
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 74.dp)
                    .clip(RoundedCornerShape(21.dp))
                    .background(when { certa -> Color(0xFFEDF8F1); errada -> Color(0xFFFFF0ED); else -> Color.White })
                    .border(3.dp, when { certa -> Verde; errada -> Vermelho; else -> Color(0xFFCCDDD2) }, RoundedCornerShape(21.dp))
                    .clickable(enabled = !uiState.respondeu, role = Role.Button) { onEscolher(i) }
                    .semantics(mergeDescendants = true) {
                        if (certa) stateDescription = "Resposta certa"
                        if (errada) stateDescription = "Resposta errada"
                    }
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .background(when { certa -> Verde; errada -> Vermelho; else -> Color(0xFFE4F1E7) }, RoundedCornerShape(15.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("${'A' + i}",
                        style = MaterialTheme.typography.titleLarge,
                        color = if (certa || errada) Color.White else UlsGreenDark
                    )
                }
                Spacer(modifier = Modifier.width(13.dp))
                Text(resposta,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 19.sp, fontWeight = FontWeight.Black),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }

    // resposta certa e explicação
    if (uiState.respondeu) {
        Row(
            modifier = Modifier
                .padding(top = 15.dp)
                .fillMaxWidth()
                .background(if (uiState.acertou) Color(0xFFDFF1E6) else Color(0xFFFBE5E1), RoundedCornerShape(15.dp))
                .padding(14.dp)
                .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite }
        ) {
            Icon(
                painter = painterResource(if (uiState.acertou) R.drawable.ic_check else R.drawable.ic_close),
                contentDescription = null,
                tint = if (uiState.acertou) Verde else Vermelho,
                modifier = Modifier.size(26.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(if (uiState.acertou) "Muito bem!" else "Não é bem assim. A resposta certa é a ${'A' + uiState.pergunta.certa}.",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                    color = if (uiState.acertou) Verde else Vermelho
                )
                Text(uiState.pergunta.explicacao,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color(0xFF253B32)
                )
            }
        }
        PontosGanhos(pontos = pontosPergunta, modifier = Modifier.padding(top = 10.dp))
    }

    Button(
        modifier = Modifier
            .padding(top = 18.dp)
            .fillMaxWidth()
            .heightIn(min = 62.dp),
        enabled = uiState.respondeu,
        shape = RoundedCornerShape(19.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = UlsGreen,
            contentColor = Color.White,
            disabledContainerColor = Color(0xFFE1EEE6),
            disabledContentColor = Color(0xFF526B60)
        ),
        onClick = onSeguinte
    ) {
        Text(
            when {
                !uiState.respondeu -> "Escolha uma resposta"
                uiState.ultima -> "Ver resultado"
                else -> "Pergunta seguinte"
            },
            style = MaterialTheme.typography.titleLarge,
            color = if (uiState.respondeu) Color.White else Color(0xFF526B60)
        )
    }
}

@Composable
fun Resultado(
    uiState : QuizViewState,
    onRepetir : () -> Unit,
    onSair : () -> Unit,
    onGuia : () -> Unit,
    pontosGanhos : Long = 0
){
    val total = uiState.quiz.perguntas.size
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(26.dp))
            .border(3.dp, UlsGreen, RoundedCornerShape(26.dp))
            .padding(24.dp)
            .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(84.dp)
                .background(Color(0xFFF7C62F), RoundedCornerShape(26.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_check),
                contentDescription = null,
                tint = Color(0xFF654600),
                modifier = Modifier.size(50.dp)
            )
        }
        Text("Quiz concluído",
            style = MaterialTheme.typography.titleMedium,
            color = Verde,
            modifier = Modifier.padding(top = 14.dp)
        )
        Text("Acertou ${uiState.acertos} de $total!",
            style = MaterialTheme.typography.headlineMedium.copy(fontSize = 30.sp),
            textAlign = TextAlign.Center
        )
        PontosGanhos(pontos = pontosGanhos, modifier = Modifier.padding(top = 10.dp))
        Text(
            if (uiState.acertos == total) "Muito bem! Já sabe mais sobre como cuidar da sua saúde com segurança."
            else "Pode repetir o quiz e ler o guia da ULSBE para saber mais.",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 10.dp)
        )
    }

    MyLinkRow(
        modifier = Modifier.padding(top = 16.dp),
        titulo = "Guia da ULSBE",
        subtitulo = uiState.quiz.guia.titulo,
        onClick = onGuia
    )
    MyFonte(modifier = Modifier.padding(top = 12.dp), texto = uiState.quiz.fonte)

    Button(
        modifier = Modifier
            .padding(top = 16.dp)
            .fillMaxWidth()
            .heightIn(min = 62.dp),
        shape = RoundedCornerShape(19.dp),
        colors = ButtonDefaults.buttonColors(containerColor = UlsGreen, contentColor = Color.White),
        onClick = onSair
    ) {
        Text("Voltar a Aprender", style = MaterialTheme.typography.titleLarge, color = Color.White)
    }
    OutlinedButton(
        modifier = Modifier
            .padding(top = 12.dp)
            .fillMaxWidth()
            .heightIn(min = 60.dp),
        shape = RoundedCornerShape(19.dp),
        border = BorderStroke(2.dp, UlsGreen),
        colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White, contentColor = UlsGreenDark),
        onClick = onRepetir
    ) {
        Text("Repetir o quiz", style = MaterialTheme.typography.titleLarge, color = UlsGreenDark)
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun QuizViewPreview(){
    ULSPLUSTheme {
        QuizContent(uiState = QuizViewState(escolha = 0))
    }
}
