package upca.example.healthsolutions.ulsplus.ui.seguranca

import upca.example.healthsolutions.ulsplus.ui.pontos.ATIVIDADE_CHECKLIST
import upca.example.healthsolutions.ulsplus.ui.pontos.PontosGanhos
import upca.example.healthsolutions.ulsplus.ui.pontos.PontosViewModel
import upca.example.healthsolutions.ulsplus.ui.components.letraGrande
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import upca.example.healthsolutions.ulsplus.R
import upca.example.healthsolutions.ulsplus.ui.components.MyLinkRow
import upca.example.healthsolutions.ulsplus.ui.components.MyFonte
import upca.example.healthsolutions.ulsplus.ui.components.rememberSpeaker
import upca.example.healthsolutions.ulsplus.ui.literacia.abrirGuia
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme
import upca.example.healthsolutions.ulsplus.ui.theme.UlsGreen
import upca.example.healthsolutions.ulsplus.ui.theme.UlsGreenDark
import upca.example.healthsolutions.ulsplus.ui.theme.UlsRed
import upca.example.healthsolutions.ulsplus.ui.theme.UlsSafetyInk
import upca.example.healthsolutions.ulsplus.ui.theme.UlsTextSecondary

// ROADMAP M3.1 / M3.2: «A minha casa é segura?» (no Figma: /temas/quedas/checklist)
@Composable
fun ChecklistView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController()
){
    val viewModel : ChecklistViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()
    val speaker = rememberSpeaker()

    LaunchedEffect(Unit) {
        viewModel.fetchVerificados()
    }

    // ROADMAP M7.2: verificar a casa toda dá pontos (uma vez)
    val pontosViewModel : PontosViewModel = hiltViewModel()
    val pontosState by pontosViewModel.uiState.collectAsState()
    val completa = uiState.pontos.isNotEmpty() && uiState.feitos == uiState.pontos.size && !uiState.isLoading
    LaunchedEffect(completa) {
        if (completa) pontosViewModel.ganhar(ATIVIDADE_CHECKLIST)
    }

    ChecklistContent(
        modifier = modifier,
        uiState = uiState,
        onTrocar = { viewModel.trocar(it) },
        onRecomecar = { viewModel.recomecar() },
        onOuvir = {
            speaker.speak("A minha casa é segura? Verifique: " + uiState.pontos.joinToString(". ") + ".")
        },
        onGuia = { abrirGuia(navController, temaSeguranca(TEMA_QUEDAS).guia) },
        pontosGanhos = pontosState.ganhos
    )
}

@Composable
fun ChecklistContent(
    modifier: Modifier = Modifier,
    uiState : ChecklistViewState = ChecklistViewState(),
    onTrocar: (Int) -> Unit = {},
    onRecomecar: () -> Unit = {},
    onOuvir: () -> Unit = {},
    onGuia: () -> Unit = {},
    pontosGanhos: Long = 0
){
    val total = uiState.pontos.size
    Column(
        modifier = modifier
            .fillMaxSize()
            .fundoSeguranca()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp)
            .padding(top = 7.dp, bottom = 26.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // progresso (no Figma: check-progress-card)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White, RoundedCornerShape(22.dp))
                .padding(18.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("${uiState.feitos} de $total verificados",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f)
                )
            }
            Box(
                modifier = Modifier
                    .padding(top = 12.dp)
                    .fillMaxWidth()
                    .height(12.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xFFE1EEE6))
            ) {
                if (uiState.feitos > 0) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(uiState.feitos.toFloat() / total)
                            .height(12.dp)
                            .background(UlsGreen, RoundedCornerShape(6.dp))
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            OuvirButton(onClick = onOuvir)
        }

        uiState.pontos.forEachIndexed { i, ponto ->
            val feito = i in uiState.verificados
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 76.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(if (feito) Color(0xFFEDF8F1) else Color.White)
                    .border(2.dp, if (feito) UlsGreen else Color(0xFFCCDED5), RoundedCornerShape(20.dp))
                    .clickable(role = Role.Checkbox) { onTrocar(i) }
                    .semantics(mergeDescendants = true) {
                        stateDescription = if (feito) "verificado" else "por verificar"
                    }
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(if (feito) UlsGreen else Color.White, CircleShape)
                        .border(2.dp, if (feito) UlsGreen else Color(0xFFA9C6B4), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (feito) {
                        Icon(painter = painterResource(R.drawable.ic_check), contentDescription = null,
                            tint = Color.White, modifier = Modifier.size(24.dp))
                    }
                }
                Spacer(modifier = Modifier.width(14.dp))
                Text(ponto,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 19.sp, fontWeight = FontWeight.Black),
                    color = UlsSafetyInk,
                    modifier = Modifier.weight(1f)
                )
                // com letra grande o círculo já mostra se está feito; o texto sai para o ponto caber
                if (!letraGrande()) Text(if (feito) "Feito" else "Verificar",
                    style = MaterialTheme.typography.titleMedium,
                    color = if (feito) UlsGreenDark else UlsTextSecondary
                )
            }
        }

        if (uiState.feitos == total) {
            Text("Muito bem! A sua casa está mais segura. Volte a verificar de vez em quando.",
                style = MaterialTheme.typography.titleMedium,
                color = UlsGreenDark,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFDFF1E6), RoundedCornerShape(15.dp))
                    .padding(14.dp)
            )
            PontosGanhos(pontos = pontosGanhos)
        }
        if (uiState.error != null) {
            Text(uiState.error, style = MaterialTheme.typography.bodyLarge, color = UlsRed)
        }
        if (uiState.feitos > 0) {
            TextButton(modifier = Modifier.heightIn(min = 52.dp), onClick = onRecomecar) {
                Text("Recomeçar a verificação", style = MaterialTheme.typography.titleMedium, color = UlsGreenDark)
            }
        }

        MyLinkRow(
            titulo = "Guia da ULSBE",
            subtitulo = temaSeguranca(TEMA_QUEDAS).guia.titulo,
            onClick = onGuia
        )
        MyFonte()
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun ChecklistViewPreview(){
    ULSPLUSTheme {
        ChecklistContent(uiState = ChecklistViewState(verificados = setOf(0, 4)))
    }
}
