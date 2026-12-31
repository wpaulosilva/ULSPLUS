package upca.example.healthsolutions.ulsplus.ui.entretenimento

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import upca.example.healthsolutions.ulsplus.ui.pontos.ATIVIDADE_JOGO
import upca.example.healthsolutions.ulsplus.ui.pontos.PontosGanhos
import upca.example.healthsolutions.ulsplus.ui.pontos.PontosViewModel
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import kotlin.random.Random
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme
import upca.example.healthsolutions.ulsplus.ui.theme.UlsCardBorder
import upca.example.healthsolutions.ulsplus.ui.theme.UlsGreen
import upca.example.healthsolutions.ulsplus.ui.theme.UlsGreenDark
import upca.example.healthsolutions.ulsplus.ui.theme.UlsInicioBackground
import upca.example.healthsolutions.ulsplus.ui.theme.UlsTextSecondary

// ROADMAP M3.4: Área de entretenimento com o jogo da memória
@Composable
fun JogoMemoriaView(
    modifier : Modifier = Modifier,
    viewModel : JogoMemoriaViewModel = hiltViewModel(),
    onQuizzes : () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    // ROADMAP M7.2: acabar o jogo dá pontos (uma vez)
    val pontosViewModel : PontosViewModel = hiltViewModel()
    val pontosState by pontosViewModel.uiState.collectAsState()
    LaunchedEffect(uiState.jogo.terminado) {
        if (uiState.jogo.terminado) pontosViewModel.ganhar(ATIVIDADE_JOGO)
    }
    JogoMemoriaContent(
        modifier = modifier,
        uiState = uiState,
        onCarta = viewModel::virar,
        onRecomecar = viewModel::recomecar,
        onQuizzes = onQuizzes,
        pontosGanhos = pontosState.ganhos
    )
}

@Composable
fun JogoMemoriaContent(
    modifier : Modifier = Modifier,
    uiState : JogoMemoriaViewState = JogoMemoriaViewState(),
    onCarta : (Int) -> Unit = {},
    onRecomecar : () -> Unit = {},
    onQuizzes : () -> Unit = {},
    pontosGanhos : Long = 0
) {
    val jogo = uiState.jogo
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(UlsInicioBackground)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Jogo da memória", style = MaterialTheme.typography.headlineMedium)
        Text("Toque em duas cartas para as virar. Encontre os pares iguais.",
            style = MaterialTheme.typography.bodyLarge,
            color = UlsTextSecondary,
            textAlign = TextAlign.Center
        )
        Text(
            text = if (jogo.terminado) textoFimDoJogo(jogo.jogadas)
                   else "Pares: ${jogo.pares} de ${jogo.totalPares} · Jogadas: ${jogo.jogadas}",
            style = MaterialTheme.typography.titleMedium,
            color = UlsGreenDark,
            textAlign = TextAlign.Center,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
        )
        // 3 colunas: cartas grandes, fáceis de tocar
        jogo.cartas.indices.chunked(3).forEach { linha ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                linha.forEach { indice ->
                    CartaMemoria(
                        modifier = Modifier.weight(1f),
                        carta = jogo.cartas[indice],
                        numero = indice + 1,
                        onClick = { onCarta(indice) }
                    )
                }
            }
        }
        if (jogo.terminado) {
            PontosGanhos(pontos = pontosGanhos)
            Button(
                onClick = onRecomecar,
                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = UlsGreen)
            ) { Text("Jogar outra vez", style = MaterialTheme.typography.titleMedium) }
        } else {
            OutlinedButton(
                onClick = onRecomecar,
                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
            ) { Text("Recomeçar", style = MaterialTheme.typography.titleMedium, color = UlsGreenDark) }
        }
        OutlinedButton(
            onClick = onQuizzes,
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
        ) { Text("Experimentar os quizzes", style = MaterialTheme.typography.titleMedium, color = UlsGreenDark) }
        Text("Brevemente: mais jogos e histórias.",
            style = MaterialTheme.typography.bodyMedium,
            color = UlsTextSecondary
        )
    }
}

@Composable
fun CartaMemoria(
    modifier : Modifier = Modifier,
    carta : Carta,
    numero : Int,
    onClick : () -> Unit = {}
) {
    val aberta = carta.virada || carta.encontrada
    val descricao = when {
        carta.encontrada -> "Carta $numero: ${carta.figura.nome}, par encontrado"
        carta.virada -> "Carta $numero: ${carta.figura.nome}"
        else -> "Carta $numero, virada para baixo"
    }
    Box(
        modifier = modifier
            .aspectRatio(0.8f)
            .clip(RoundedCornerShape(18.dp))
            .background(
                when {
                    carta.encontrada -> Color(0xFFDFF3E6)
                    aberta -> Color.White
                    else -> UlsGreen
                }
            )
            .border(2.dp, if (carta.encontrada) UlsGreen else UlsCardBorder, RoundedCornerShape(18.dp))
            .clickable(enabled = !aberta, role = Role.Button, onClick = onClick)
            .semantics(mergeDescendants = true) { contentDescription = descricao },
        contentAlignment = Alignment.Center
    ) {
        if (aberta) {
            Image(
                painter = painterResource(carta.figura.imagem),
                contentDescription = null,
                modifier = Modifier.fillMaxSize().padding(10.dp)
            )
        } else {
            Text("?", style = MaterialTheme.typography.headlineLarge, color = Color.White)
        }
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun JogoMemoriaPreview() {
    ULSPLUSTheme {
        val jogo = novoJogo(random = Random(1))
        JogoMemoriaContent(uiState = JogoMemoriaViewState(jogo = jogo.virar(0)))
    }
}
