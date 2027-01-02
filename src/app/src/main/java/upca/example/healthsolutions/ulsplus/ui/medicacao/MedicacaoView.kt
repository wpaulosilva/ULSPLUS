package upca.example.healthsolutions.ulsplus.ui.medicacao

import upca.example.healthsolutions.ulsplus.ui.components.letraGrande
import android.Manifest
import android.content.Intent
import android.os.Build
import android.provider.Settings
import upca.example.healthsolutions.ulsplus.ui.components.MedirTempo
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.TextButton
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import upca.example.healthsolutions.ulsplus.R
import upca.example.healthsolutions.ulsplus.Screen
import upca.example.healthsolutions.ulsplus.models.Medicacao
import upca.example.healthsolutions.ulsplus.ui.components.MyLinkRow
import upca.example.healthsolutions.ulsplus.ui.components.rememberSpeaker
import upca.example.healthsolutions.ulsplus.ui.consultas.UlsCoral
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme
import upca.example.healthsolutions.ulsplus.ui.theme.UlsGreen
import upca.example.healthsolutions.ulsplus.ui.theme.UlsGreenDark
import upca.example.healthsolutions.ulsplus.ui.theme.UlsRed
import upca.example.healthsolutions.ulsplus.ui.theme.UlsSafetyBackground
import upca.example.healthsolutions.ulsplus.ui.theme.UlsTextSecondary
import java.util.Calendar

// cores dos ícones como no Figma: verde, laranja e coral
private val coresIcone = listOf(
    Color(0xFFDFF3E6) to UlsGreen,
    Color(0xFFFFF0D5) to Color(0xFFB36A00),
    Color(0xFFFFE5DE) to UlsCoral
)

@Composable
fun MedicacaoView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController()
){
    val viewModel : MedicacaoViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val speaker = rememberSpeaker()
    var jaPediu by remember { mutableStateOf(false) }

    val pedirPermissao = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        jaPediu = true
        viewModel.atualizarPermissao()
    }

    LaunchedEffect(Unit) {
        viewModel.fetchMedicacoes()
    }
    // ao voltar das definições do Android
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.atualizarPermissao()
    }

    // ROADMAP M10.1: até 2 segundos (RNF03)
    MedirTempo("lista de medicacao", pronto = uiState.medicacoes.isNotEmpty())

    MedicacaoContent(
        modifier = modifier,
        uiState = uiState,
        onAdicionar = { navController.navigate(Screen.MedicacaoEditar.route.replace("{id}", NOVA_MEDICACAO)) },
        onAbrir = { navController.navigate(Screen.MedicacaoEditar.route.replace("{id}", it.id ?: NOVA_MEDICACAO)) },
        onHistorico = { navController.navigate(Screen.MedicacaoHistorico.route) },
        // ROADMAP M5.5: em PDF (com o texto junto, para as aplicações que não abrem PDF)
        onPartilhar = { partilharMedicacao(context, uiState.medicacoes) },
        onTomeiAgora = { viewModel.pedirTomei(it) },
        onConfirmarTomei = { viewModel.tomeiAgora() },
        onCancelarTomei = { viewModel.pedirTomei(null) },
        onOuvir = { m ->
            val repetida = uiState.repetidas[m.id]?.let { "Substância repetida: ${it.joinToString(", ")}" }
            speaker.speak(listOfNotNull(m.nome, m.dose, repetida, textoProximaToma(m, Calendar.getInstance()), textoHorario(m)).joinToString(". "))
        },
        onVerSubstancias = { viewModel.abrirSubstancias(it) },
        onOuvirAviso = { speaker.speak(it) },
        onHoraCerta = {
            if (Build.VERSION.SDK_INT >= 31) {
                context.startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                    android.net.Uri.parse("package:" + context.packageName)))
            }
        },
        onLigarLembretes = {
            if (Build.VERSION.SDK_INT >= 33 && !jaPediu) {
                pedirPermissao.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                context.startActivity(Lembretes.definicoesDeNotificacoes(context))
            }
        }
    )
}

@Composable
fun MedicacaoContent(
    modifier: Modifier = Modifier,
    uiState : MedicacaoViewState = MedicacaoViewState(),
    agora : Calendar = Calendar.getInstance(),
    onAdicionar: () -> Unit = {},
    onAbrir: (Medicacao) -> Unit = {},
    onOuvir: (Medicacao) -> Unit = {},
    onHistorico: () -> Unit = {},
    onPartilhar: () -> Unit = {},
    onTomeiAgora: (Medicacao) -> Unit = {},
    onConfirmarTomei: () -> Unit = {},
    onCancelarTomei: () -> Unit = {},
    onLigarLembretes: () -> Unit = {},
    onHoraCerta: () -> Unit = {},
    onVerSubstancias: (Boolean) -> Unit = {},
    onOuvirAviso: (String) -> Unit = {}
){
    if (uiState.verSubstancias && uiState.repetidas.isNotEmpty()) {
        AvisoSubstanciaDialog(
            texto = textoSubstanciasDaLista(uiState.medicacoes, uiState.repetidas),
            onOuvir = onOuvirAviso,
            onCancelar = { onVerSubstancias(false) }
        )
    }

    uiState.confirmarTomei?.let { m ->
        AlertDialog(
            onDismissRequest = onCancelarTomei,
            title = { Text("Tomou agora?", style = MaterialTheme.typography.titleLarge) },
            text = { Text("Fica registado no histórico que tomou ${m.nome ?: "este medicamento"} agora. " +
                    "Respeite o intervalo indicado pelo médico ou farmacêutico.",
                style = MaterialTheme.typography.bodyLarge) },
            confirmButton = {
                TextButton(onClick = onConfirmarTomei) {
                    Text("Sim, tomei", style = MaterialTheme.typography.titleMedium, color = UlsGreenDark)
                }
            },
            dismissButton = {
                TextButton(onClick = onCancelarTomei) {
                    Text("Cancelar", style = MaterialTheme.typography.titleMedium, color = UlsTextSecondary)
                }
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(UlsSafetyBackground)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(top = 7.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (uiState.repetidas.isNotEmpty()) {
                AvisoSubstanciaCard(texto = tituloSubstancias(uiState.repetidas), onClick = { onVerSubstancias(true) })
            }
            if (!uiState.podeNotificar && uiState.medicacoes.isNotEmpty()) {
                AvisoLembretes(onLigar = onLigarLembretes)
            } else if (!uiState.horaExata && uiState.medicacoes.any { !it.seNecessario && !it.suspensa }) {
                AvisoLembretes(
                    titulo = "Os lembretes podem atrasar",
                    texto = "Sem autorização, o telemóvel pode avisar até 10 minutos depois da hora. Autorize a ULS+ a usar «Alarmes e lembretes».",
                    botao = "Permitir hora certa",
                    onLigar = onHoraCerta
                )
            }

            when {
                uiState.error != null -> {
                    Text(uiState.error,
                        style = MaterialTheme.typography.bodyLarge,
                        color = UlsRed,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFFBE5E1), RoundedCornerShape(18.dp))
                            .padding(16.dp)
                    )
                }
                uiState.isLoading && uiState.medicacoes.isEmpty() -> {
                    Box(modifier = Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = UlsGreen)
                    }
                }
                uiState.medicacoes.isEmpty() -> SemMedicacao()
                else -> ordenarParaLista(uiState.medicacoes, agora).forEachIndexed { i, m ->
                    MedicacaoCard(
                        // ROADMAP M1.4: sem transparência (baixava o contraste); o texto «Em pausa» e o fim da lista chegam
                        medicacao = m,
                        agora = agora,
                        cores = coresIcone[minOf(i, coresIcone.lastIndex)],
                        ultimaVez = m.id?.let { uiState.ultimas[it] }?.let { textoUltimaVez(it, agora.time) },
                        repetidas = uiState.repetidas[m.id].orEmpty(),
                        onTomeiAgora = { onTomeiAgora(m) },
                        onClick = { onAbrir(m) },
                        onOuvir = { onOuvir(m) }
                    )
                }
            }

            if (uiState.medicacoes.isNotEmpty()) {
                OutlinedButton(
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .fillMaxWidth()
                        .heightIn(min = 58.dp),
                    shape = RoundedCornerShape(17.dp),
                    border = BorderStroke(2.dp, UlsGreen),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White, contentColor = UlsGreenDark),
                    onClick = onPartilhar
                ) {
                    Icon(painter = painterResource(R.drawable.ic_share), contentDescription = null, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Partilhar a lista", style = MaterialTheme.typography.titleLarge, color = UlsGreenDark)
                }
                MyLinkRow(
                    modifier = Modifier.padding(top = 4.dp),
                    titulo = "Histórico das tomas",
                    subtitulo = "O que tomou nos últimos 7 dias",
                    icon = R.drawable.ic_clock,
                    onClick = onHistorico
                )
            }

            Text("Siga sempre as indicações do seu médico ou farmacêutico.",
                style = MaterialTheme.typography.bodyMedium,
                color = UlsTextSecondary,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        Button(
            modifier = Modifier
                .padding(horizontal = 18.dp, vertical = 12.dp)
                .fillMaxWidth()
                .heightIn(min = 62.dp),
            enabled = uiState.error == null,
            shape = RoundedCornerShape(19.dp),
            colors = ButtonDefaults.buttonColors(containerColor = UlsGreen, contentColor = Color.White),
            onClick = onAdicionar
        ) {
            Icon(painter = painterResource(R.drawable.ic_pill), contentDescription = null, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Text("Adicionar medicamento", style = MaterialTheme.typography.titleLarge, color = Color.White)
        }
    }
}

@Composable
fun AvisoLembretes(
    titulo : String = "Os lembretes estão desligados",
    texto : String = "Para o telemóvel avisar à hora de cada toma, autorize as notificações da ULS+.",
    botao : String = "Ligar lembretes",
    onLigar : () -> Unit
){
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFFFF4D6), RoundedCornerShape(20.dp))
            .border(2.dp, Color(0xFFF2C14E), RoundedCornerShape(20.dp))
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(painter = painterResource(R.drawable.ic_bell), contentDescription = null,
                tint = Color(0xFF6B4A00), modifier = Modifier.size(26.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Text(titulo,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                color = Color(0xFF4A3300))
        }
        Text(texto,
            style = MaterialTheme.typography.bodyLarge,
            color = Color(0xFF4A3300),
            modifier = Modifier.padding(top = 6.dp)
        )
        Button(
            modifier = Modifier.padding(top = 12.dp).fillMaxWidth().heightIn(min = 56.dp),
            shape = RoundedCornerShape(17.dp),
            colors = ButtonDefaults.buttonColors(containerColor = UlsGreenDark, contentColor = Color.White),
            onClick = onLigar
        ) {
            Text(botao, style = MaterialTheme.typography.titleLarge, color = Color.White)
        }
    }
}

@Composable
fun SemMedicacao(){
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(22.dp))
            .padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(72.dp).background(Color(0xFFDFF3E6), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(painter = painterResource(R.drawable.ic_pill), contentDescription = null,
                tint = UlsGreen, modifier = Modifier.size(38.dp))
        }
        Text("Ainda não tem medicamentos",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(top = 14.dp)
        )
        Text("Adicione os medicamentos que toma e o telemóvel lembra-o à hora certa.",
            style = MaterialTheme.typography.bodyLarge,
            color = UlsTextSecondary,
            modifier = Modifier.padding(top = 6.dp)
        )
    }
}

@Composable
fun MedicacaoCard(
    modifier : Modifier = Modifier,
    medicacao : Medicacao,
    agora : Calendar,
    cores : Pair<Color, Color>,
    ultimaVez : String? = null,
    repetidas : List<String> = emptyList(),
    onTomeiAgora : () -> Unit = {},
    onClick : () -> Unit,
    onOuvir : () -> Unit
){
    val titulo = listOfNotNull(medicacao.nome, medicacao.dose?.takeIf { it.isNotBlank() }).joinToString(" · ")
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 102.dp)
            .dropShadow(
                shape = RoundedCornerShape(22.dp),
                shadow = Shadow(radius = 18.dp, color = Color(0xFF10303A).copy(alpha = 0.06f), offset = DpOffset(0.dp, 5.dp))
            )
            .clip(RoundedCornerShape(22.dp))
            .background(Color.White)
            .then(if (repetidas.isNotEmpty()) Modifier.border(2.dp, UlsRed, RoundedCornerShape(22.dp)) else Modifier)
            .clickable(role = Role.Button, onClickLabel = "editar") { onClick() }
            .padding(horizontal = 15.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // com letra grande o ícone sai, para o nome caber sem partir as palavras
        if (!letraGrande()) {
            Box(
                modifier = Modifier.size(56.dp).background(cores.first, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(painter = painterResource(R.drawable.ic_pill), contentDescription = null,
                    tint = cores.second, modifier = Modifier.size(30.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(titulo,
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 19.sp, fontWeight = FontWeight.Black)
            )
            if (repetidas.isNotEmpty()) {
                EtiquetaSubstancia(texto = repetidas.joinToString(", "))
            }
            Row(modifier = Modifier.padding(top = 7.dp)) {
                Icon(painter = painterResource(R.drawable.ic_clock), contentDescription = null,
                    tint = UlsTextSecondary, modifier = Modifier.padding(top = 2.dp).size(17.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Column {
                    Text(textoProximaToma(medicacao, agora),
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFF304B43))
                    if (!medicacao.seNecessario) {
                        Text(textoHorario(medicacao),
                            style = MaterialTheme.typography.bodyMedium,
                            color = UlsTextSecondary)
                    } else {
                        Text(ultimaVez ?: "Ainda sem tomas registadas",
                            style = MaterialTheme.typography.bodyMedium,
                            color = UlsTextSecondary)
                    }
                }
            }
            // ROADMAP M5.3: registar a toma de um medicamento «Só se precisar»
            if (medicacao.seNecessario && !medicacao.suspensa) {
                OutlinedButton(
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .heightIn(min = 48.dp)
                        .semantics { contentDescription = "Tomei agora ${medicacao.nome ?: ""}" },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(2.dp, UlsGreen),
                    onClick = onTomeiAgora
                ) {
                    Text("Tomei agora", style = MaterialTheme.typography.titleMedium, color = UlsGreenDark)
                }
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(Color(0xFFD9F1F2))
                .clickable(role = Role.Button) { onOuvir() }
                .semantics { contentDescription = "Ouvir ${medicacao.nome ?: ""}" },
            contentAlignment = Alignment.Center
        ) {
            Icon(painter = painterResource(R.drawable.ic_speaker), contentDescription = null,
                tint = UlsGreenDark, modifier = Modifier.size(24.dp))
        }
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun MedicacaoViewPreview(){
    ULSPLUSTheme {
        MedicacaoContent(
            uiState = MedicacaoViewState(
                podeNotificar = false,
                medicacoes = listOf(
                    Medicacao(id = "1", nome = "Medicamento A", dose = "1 comprimido", horarios = listOf("08:00", "20:00")),
                    Medicacao(id = "2", nome = "Medicamento B", dose = "", seNecessario = true)
                )
            )
        )
    }
}
