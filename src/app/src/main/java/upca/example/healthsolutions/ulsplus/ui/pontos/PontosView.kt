package upca.example.healthsolutions.ulsplus.ui.pontos

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import upca.example.healthsolutions.ulsplus.R
import upca.example.healthsolutions.ulsplus.models.Parceiro
import upca.example.healthsolutions.ulsplus.models.PontosDoUtente
import upca.example.healthsolutions.ulsplus.models.Troca
import upca.example.healthsolutions.ulsplus.ui.components.rememberSpeaker
import upca.example.healthsolutions.ulsplus.ui.seguranca.OuvirButton
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme
import upca.example.healthsolutions.ulsplus.ui.theme.UlsCardBorder
import upca.example.healthsolutions.ulsplus.ui.theme.UlsGreen
import upca.example.healthsolutions.ulsplus.ui.theme.UlsGreenDark
import upca.example.healthsolutions.ulsplus.ui.theme.UlsInicioBackground
import upca.example.healthsolutions.ulsplus.ui.theme.UlsTextSecondary
import java.text.SimpleDateFormat
import java.util.Locale

private val Amarelo = Color(0xFFF7C62F)
private val AmareloClaro = Color(0xFFFFF4CC)
private val VerdeClaro = Color(0xFFDFF3E6)

// ROADMAP M7.2 / M7.3: pontos, nível, medalhas e trocas por descontos de parceiros
@Composable
fun PontosView(
    modifier : Modifier = Modifier
) {
    val viewModel : PontosViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.fetchPontos()
        viewModel.fetchParceiros()
    }

    // ROADMAP M1.4: «Ouvir»
    val speaker = rememberSpeaker()

    PontosContent(
        modifier = modifier,
        uiState = uiState,
        onOuvir = { speaker.speak(textoOuvirPontos(uiState.pontos.saldo, uiState.pontos.acumulados)) },
        onTrocar = { viewModel.pedirTroca(it) },
        onConfirmarTroca = { viewModel.confirmarTroca() },
        onCancelarTroca = { viewModel.pedirTroca(null) },
        onFecharAviso = { viewModel.fecharAviso() },
        onTentarOutraVez = { viewModel.fetchParceiros() }
    )
}

@Composable
fun PontosContent(
    modifier : Modifier = Modifier,
    uiState : PontosViewState = PontosViewState(),
    onOuvir : () -> Unit = {},
    onTrocar : (Parceiro) -> Unit = {},
    onConfirmarTroca : () -> Unit = {},
    onCancelarTroca : () -> Unit = {},
    onFecharAviso : () -> Unit = {},
    onTentarOutraVez : () -> Unit = {}
) {
    val pontos = uiState.pontos
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(UlsInicioBackground)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        CartaoSaldo(pontos = pontos)
        OuvirButton(onClick = onOuvir)
        uiState.error?.let { Text(it, style = MaterialTheme.typography.bodyLarge, color = UlsTextSecondary) }

        uiState.trocaFeita?.let { TrocaFeita(troca = it, parceiros = uiState.parceiros, onFechar = onFecharAviso) }
        uiState.erroTroca?.let {
            Aviso(texto = it, onFechar = onFecharAviso)
        }

        Titulo("As minhas medalhas")
        medalhas(pontos.atividades.keys, pontos.acumulados).chunked(2).forEach { linha ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                linha.forEach { MedalhaCard(medalha = it, modifier = Modifier.weight(1f)) }
                if (linha.size == 1) Spacer(modifier = Modifier.weight(1f))
            }
        }

        Titulo("Como ganhar pontos")
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White, RoundedCornerShape(22.dp))
                .border(2.dp, UlsCardBorder, RoundedCornerShape(22.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            LinhaComoGanhar(
                nome = "Cada resposta certa num quiz",
                valor = PONTOS_POR_PERGUNTA,
                estado = "${respostasCertas(pontos.atividades.keys)} certas",
                feita = false
            )
            PONTOS_ATIVIDADES.forEach { (id, valor) ->
                val feita = id in pontos.atividades
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.semantics(mergeDescendants = true) {
                        contentDescription = "${NOMES_ATIVIDADES[id]}: ${textoPontos(valor)}, " + if (feita) "feito" else "por fazer"
                    }
                ) {
                    Text(NOMES_ATIVIDADES[id] ?: id, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                    Text(if (feita) "Feito" else "+$valor",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (feita) UlsGreenDark else Color(0xFF654600),
                        modifier = Modifier
                            .background(if (feita) VerdeClaro else AmareloClaro, RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
            Text(TEXTO_REGRAS_PONTOS,
                style = MaterialTheme.typography.bodyMedium, color = UlsTextSecondary)
        }

        Titulo("Trocar pontos")
        Text(TEXTO_PARCEIROS,
            style = MaterialTheme.typography.bodyLarge, color = UlsTextSecondary)
        when {
            uiState.parceiros.isNotEmpty() -> uiState.parceiros.forEach { parceiro ->
                ParceiroCard(parceiro = parceiro, saldo = pontos.saldo, onTrocar = { onTrocar(parceiro) })
            }
            uiState.aCarregarParceiros -> Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = UlsGreen)
            }
            uiState.erroParceiros != null -> {
                Text(uiState.erroParceiros, style = MaterialTheme.typography.bodyLarge, color = UlsTextSecondary)
                OutlinedButton(onClick = onTentarOutraVez, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)) {
                    Text("Tentar outra vez", style = MaterialTheme.typography.titleMedium, color = UlsGreenDark)
                }
            }
            else -> Text("Ainda não há parceiros. Quando a ULS juntar descontos, aparecem aqui.",
                style = MaterialTheme.typography.bodyLarge, color = UlsTextSecondary)
        }

        if (pontos.trocas.isNotEmpty()) {
            Titulo("As minhas trocas")
            pontos.trocas.forEach { troca -> TrocaLinha(troca = troca, parceiros = uiState.parceiros) }
        }
    }

    uiState.aTrocar?.let { parceiro ->
        AlertDialog(
            containerColor = Color.White,
            onDismissRequest = onCancelarTroca,
            title = { Text("Trocar ${textoPontos(parceiro.pontos)}?", style = MaterialTheme.typography.headlineMedium) },
            text = {
                Text("Recebe: ${parceiro.descricao.orEmpty()} em ${parceiro.nome.orEmpty()}. " +
                    "Os pontos saem do seu saldo e a troca não se pode desfazer.",
                    style = MaterialTheme.typography.bodyLarge)
            },
            confirmButton = {
                Button(
                    onClick = onConfirmarTroca,
                    enabled = !uiState.trocando,
                    colors = ButtonDefaults.buttonColors(containerColor = UlsGreen),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text(if (uiState.trocando) "A trocar..." else "Trocar", style = MaterialTheme.typography.titleMedium) }
            },
            dismissButton = {
                TextButton(onClick = onCancelarTroca, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text("Cancelar", style = MaterialTheme.typography.titleMedium, color = UlsGreenDark)
                }
            }
        )
    }
}

@Composable
private fun Titulo(texto : String) {
    Text(texto, style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(top = 8.dp))
}

@Composable
fun CartaoSaldo(pontos : PontosDoUtente) {
    val nivel = nivelDe(pontos.acumulados)
    val proximo = proximoNivel(pontos.acumulados)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(UlsGreen, RoundedCornerShape(26.dp))
            .padding(22.dp)
            .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(56.dp).background(Amarelo, RoundedCornerShape(18.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(painterResource(R.drawable.ic_star), contentDescription = null,
                    tint = Color(0xFF654600), modifier = Modifier.size(34.dp))
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column {
                Text("Tem", style = MaterialTheme.typography.titleMedium, color = Color.White)
                Text(textoPontos(pontos.saldo),
                    style = MaterialTheme.typography.headlineLarge.copy(fontSize = 34.sp, fontWeight = FontWeight.Black),
                    color = Color.White)
            }
        }
        Text("Nível ${nivel.numero}: ${nivel.nome}", style = MaterialTheme.typography.titleLarge, color = Color.White)
        if (proximo != null) {
            LinearProgressIndicator(
                progress = { ((pontos.acumulados - nivel.desde).toFloat() / (proximo.desde - nivel.desde)).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                color = Amarelo,
                trackColor = Color.White.copy(alpha = 0.3f),
                drawStopIndicator = {}
            )
        }
        Text(textoProximoNivel(pontos.acumulados), style = MaterialTheme.typography.bodyLarge, color = Color.White)
    }
}

@Composable
fun MedalhaCard(medalha : Medalha, modifier : Modifier = Modifier) {
    Column(
        modifier = modifier
            .heightIn(min = 120.dp)
            .background(if (medalha.ganha) AmareloClaro else Color.White, RoundedCornerShape(20.dp))
            .border(2.dp, if (medalha.ganha) Amarelo else UlsCardBorder, RoundedCornerShape(20.dp))
            .padding(12.dp)
            .semantics(mergeDescendants = true) {
                contentDescription = "Medalha ${medalha.nome}: ${medalha.descricao}. " + if (medalha.ganha) "Ganha" else "Ainda não ganha"
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(painterResource(R.drawable.ic_star), contentDescription = null,
            tint = if (medalha.ganha) Color(0xFF9A6B00) else Color(0xFFB7C4BD), modifier = Modifier.size(32.dp))
        Text(medalha.nome, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center,
            color = if (medalha.ganha) Color(0xFF3D2B00) else UlsTextSecondary)
        Text(if (medalha.ganha) "Ganha!" else medalha.descricao,
            style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center, color = UlsTextSecondary)
    }
}

@Composable
fun ParceiroCard(parceiro : Parceiro, saldo : Long, onTrocar : () -> Unit = {}) {
    val chega = saldo >= parceiro.pontos
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(22.dp))
            .border(2.dp, UlsCardBorder, RoundedCornerShape(22.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(parceiro.nome.orEmpty(), style = MaterialTheme.typography.titleLarge)
        parceiro.descricao?.let { Text(it, style = MaterialTheme.typography.bodyLarge) }
        parceiro.localidade?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = UlsTextSecondary) }
        Button(
            onClick = onTrocar,
            enabled = chega,
            colors = ButtonDefaults.buttonColors(containerColor = UlsGreen),
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
        ) { Text("Trocar por ${textoPontos(parceiro.pontos)}", style = MaterialTheme.typography.titleMedium) }
        if (!chega) Text("Faltam ${textoPontos(parceiro.pontos - saldo)}.",
            style = MaterialTheme.typography.bodyMedium, color = UlsTextSecondary)
    }
}

private fun nomeDoParceiro(id : String, parceiros : List<Parceiro>) =
    parceiros.firstOrNull { it.id == id }?.nome ?: "Parceiro"

@Composable
fun TrocaFeita(troca : Troca, parceiros : List<Parceiro>, onFechar : () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(VerdeClaro, RoundedCornerShape(22.dp))
            .border(2.dp, UlsGreen, RoundedCornerShape(22.dp))
            .padding(16.dp)
            .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text("Troca feita!", style = MaterialTheme.typography.titleLarge, color = UlsGreenDark)
        Text("Mostre este código em ${nomeDoParceiro(troca.parceiro, parceiros)}:", style = MaterialTheme.typography.bodyLarge)
        Text(codigoDaTroca(troca.id), style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black, letterSpacing = 3.sp))
        TextButton(onClick = onFechar, modifier = Modifier.heightIn(min = 48.dp)) {
            Text("Fechar", style = MaterialTheme.typography.titleMedium, color = UlsGreenDark)
        }
    }
}

@Composable
private fun Aviso(texto : String, onFechar : () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(AmareloClaro, RoundedCornerShape(22.dp))
            .padding(16.dp)
            .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite }
    ) {
        Text(texto, style = MaterialTheme.typography.bodyLarge)
        TextButton(onClick = onFechar, modifier = Modifier.heightIn(min = 48.dp)) {
            Text("Fechar", style = MaterialTheme.typography.titleMedium, color = UlsGreenDark)
        }
    }
}

@Composable
fun TrocaLinha(troca : Troca, parceiros : List<Parceiro>) {
    val data = troca.em?.let { SimpleDateFormat("d/M/yyyy", Locale("pt", "PT")).format(it) } ?: "a confirmar"
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(18.dp))
            .border(2.dp, UlsCardBorder, RoundedCornerShape(18.dp))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(nomeDoParceiro(troca.parceiro, parceiros), style = MaterialTheme.typography.titleMedium)
            Text("$data · ${textoPontos(troca.pontos)}", style = MaterialTheme.typography.bodyMedium, color = UlsTextSecondary)
        }
        Text(codigoDaTroca(troca.id), style = MaterialTheme.typography.titleMedium.copy(letterSpacing = 2.sp), color = UlsGreenDark)
    }
}

// mensagem no fim de uma atividade
@Composable
fun PontosGanhos(pontos : Long, modifier : Modifier = Modifier) {
    if (pontos <= 0) return
    Row(
        modifier = modifier
            .background(AmareloClaro, RoundedCornerShape(16.dp))
            .border(2.dp, Amarelo, RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(painterResource(R.drawable.ic_star), contentDescription = null, tint = Color(0xFF9A6B00), modifier = Modifier.size(26.dp))
        Spacer(modifier = Modifier.width(10.dp))
        Text("Ganhou ${textoPontos(pontos)}! Veja-os no seu perfil.", style = MaterialTheme.typography.titleMedium, color = Color(0xFF3D2B00))
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun PontosPreview() {
    ULSPLUSTheme {
        PontosContent(uiState = PontosViewState(
            pontos = PontosDoUtente(acumulados = 30, atividades = mapOf("quiz-quedas" to null, "jogo-memoria" to null)),
            parceiros = listOf(Parceiro(id = "demo", nome = "Parceiro de demonstração", descricao = "Desconto de exemplo", pontos = 40, ativo = true))
        ))
    }
}

@Composable
private fun LinhaComoGanhar(nome : String, valor : Long, estado : String, feita : Boolean) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.semantics(mergeDescendants = true) {
            contentDescription = "$nome: ${textoPontos(valor)}, $estado"
        }
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(nome, style = MaterialTheme.typography.bodyLarge)
            Text(estado, style = MaterialTheme.typography.bodyMedium, color = UlsTextSecondary)
        }
        Text("+$valor",
            style = MaterialTheme.typography.titleMedium,
            color = if (feita) UlsGreenDark else Color(0xFF654600),
            modifier = Modifier
                .background(if (feita) VerdeClaro else AmareloClaro, RoundedCornerShape(10.dp))
                .padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}
