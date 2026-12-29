package upca.example.healthsolutions.ulsplus.ui.medicacao

import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.TextButton
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import upca.example.healthsolutions.ulsplus.Screen
import upca.example.healthsolutions.ulsplus.models.Cuidador
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.google.firebase.Timestamp
import upca.example.healthsolutions.ulsplus.R
import upca.example.healthsolutions.ulsplus.models.EstadoToma
import upca.example.healthsolutions.ulsplus.models.Medicacao
import upca.example.healthsolutions.ulsplus.models.Toma
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme
import upca.example.healthsolutions.ulsplus.ui.theme.UlsGreen
import upca.example.healthsolutions.ulsplus.ui.theme.UlsGreenDark
import upca.example.healthsolutions.ulsplus.ui.theme.UlsRed
import upca.example.healthsolutions.ulsplus.ui.theme.UlsSafetyBackground
import upca.example.healthsolutions.ulsplus.ui.theme.UlsTextSecondary
import java.util.Calendar
import java.util.Date

@Composable
fun HistoricoView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController()
){
    val viewModel : HistoricoViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.abrir()
    }

    val context = LocalContext.current

    HistoricoContent(
        modifier = modifier,
        uiState = uiState,
        onTomei = { viewModel.confirmar(it) },
        // abre a aplicação de SMS do utente com a mensagem escrita; é ele que decide enviar
        onAvisar = { c ->
            val sms = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:" + c.telefone.filter { it.isDigit() || it == '+' }))
                .putExtra("sms_body", textoAvisoCuidador(c.nome))
            try { context.startActivity(sms) } catch (e : ActivityNotFoundException) {
                context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + c.telefone.filter { it.isDigit() || it == '+' })))
            }
        },
        onGuardarCuidador = { navController.navigate(Screen.Cuidadores.route) },
        onPartilhar = {
            val envio = Intent(Intent.ACTION_SEND)
                .setType("text/plain")
                .putExtra(Intent.EXTRA_SUBJECT, "Histórico das tomas")
                .putExtra(Intent.EXTRA_TEXT, textoPartilhaHistorico(uiState.tomas, { uiState.nomeDe(it) }, Date(), uiState.prazoMinutos))
            context.startActivity(Intent.createChooser(envio, "Partilhar o histórico"))
        }
    )
}

@Composable
fun HistoricoContent(
    modifier: Modifier = Modifier,
    uiState : HistoricoViewState = HistoricoViewState(),
    agora : Date = Date(),
    onTomei: (Toma) -> Unit = {},
    onAvisar: (Cuidador) -> Unit = {},
    onGuardarCuidador: () -> Unit = {},
    onPartilhar: () -> Unit = {}
){
    var escolher by remember { mutableStateOf(false) }
    if (escolher) {
        AlertDialog(
            onDismissRequest = { escolher = false },
            title = { Text("Avisar quem?", style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    uiState.cuidadores.forEach { c ->
                        OutlinedButton(
                            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                            shape = RoundedCornerShape(16.dp),
                            onClick = { escolher = false; onAvisar(c) }
                        ) { Text(c.nome, style = MaterialTheme.typography.titleMedium, color = UlsGreenDark) }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { escolher = false }) {
                    Text("Cancelar", style = MaterialTheme.typography.titleMedium, color = UlsTextSecondary)
                }
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(UlsSafetyBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp)
            .padding(top = 7.dp, bottom = 26.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        when {
            uiState.error != null -> Text(uiState.error,
                style = MaterialTheme.typography.bodyLarge,
                color = UlsRed,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFFBE5E1), RoundedCornerShape(18.dp))
                    .padding(16.dp)
            )
            uiState.isLoading && uiState.tomas.isEmpty() -> Box(
                modifier = Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center
            ) { CircularProgressIndicator(color = UlsGreen) }
            else -> {
                val dias = agruparPorDia(uiState.tomas, agora)
                val (feitas, total) = resumoSemana(uiState.tomas, agora)

                // resumo dos últimos 7 dias
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White, RoundedCornerShape(22.dp))
                        .padding(18.dp)
                ) {
                    Text("Últimos $DIAS_HISTORICO dias", style = MaterialTheme.typography.titleMedium, color = UlsTextSecondary)
                    Text(if (total == 0) "Ainda sem tomas registadas" else "$feitas de $total tomas confirmadas",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    if (total > 0) {
                        Box(
                            modifier = Modifier
                                .padding(top = 12.dp)
                                .fillMaxWidth()
                                .height(12.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFFE1EEE6))
                        ) {
                            if (feitas > 0) Box(
                                modifier = Modifier
                                    .fillMaxWidth(feitas.toFloat() / total)
                                    .height(12.dp)
                                    .background(UlsGreen, RoundedCornerShape(6.dp))
                            )
                        }
                    }
                }

                if (total > 0) {
                    OutlinedButton(
                        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(2.dp, UlsGreen),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White, contentColor = UlsGreenDark),
                        onClick = onPartilhar
                    ) {
                        Icon(painter = painterResource(R.drawable.ic_share), contentDescription = null, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Partilhar o histórico", style = MaterialTheme.typography.titleMedium, color = UlsGreenDark)
                    }
                }

                if (naoConfirmadasHoje(uiState.tomas, agora, uiState.prazoMinutos) > 0) {
                    AvisoCuidador(
                        temCuidadores = uiState.cuidadores.isNotEmpty(),
                        onAvisar = {
                            if (uiState.cuidadores.size == 1) onAvisar(uiState.cuidadores.first()) else escolher = true
                        },
                        onGuardarCuidador = onGuardarCuidador
                    )
                }

                if (dias.isEmpty()) {
                    Text("As tomas aparecem aqui depois de adicionar medicamentos com hora marcada.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = UlsTextSecondary
                    )
                }
                dias.forEach { (dia, tomas) ->
                    Text(dia, style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 8.dp))
                    tomas.reversed().forEach { t ->
                        LinhaToma(
                            nome = uiState.nomeDe(t),
                            toma = t,
                            estado = estadoVisivel(t, agora, uiState.prazoMinutos),
                            onTomei = { onTomei(t) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LinhaToma(
    nome : String,
    toma : Toma,
    estado : EstadoVisivel,
    onTomei : () -> Unit
){
    val quando = Calendar.getInstance().apply { time = toma.dataHora!!.toDate() }
    val h = hora(quando.get(Calendar.HOUR_OF_DAY), quando.get(Calendar.MINUTE))
    val (fundo, cor, texto) = when (estado) {
        EstadoVisivel.TOMADA -> Triple(Color(0xFFDFF3E6), UlsGreenDark, textoTomada(toma))
        EstadoVisivel.NAO_CONFIRMADA -> Triple(Color(0xFFFBE5E1), Color(0xFFB83932), "Não confirmada")
        EstadoVisivel.A_CONFIRMAR -> Triple(Color(0xFFFFF4D6), Color(0xFF6B4A00),
            if (toma.estado == EstadoToma.adiada) "Adiada · por confirmar" else "Por confirmar")
        EstadoVisivel.POR_TOMAR -> Triple(Color(0xFFEFF3F1), UlsTextSecondary, "Por tomar")
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(20.dp))
            .padding(14.dp)
            .semantics(mergeDescendants = true) { contentDescription = "$h, $nome, $texto" }
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            // a hora nunca parte em duas linhas (letra grande)
            Text(h,
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 22.sp),
                color = UlsGreenDark,
                softWrap = false,
                modifier = Modifier.widthIn(min = 72.dp).padding(end = 8.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(nome, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black))
                Row(
                    modifier = Modifier
                        .padding(top = 6.dp)
                        .background(fundo, RoundedCornerShape(10.dp))
                        .padding(horizontal = 9.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (estado == EstadoVisivel.TOMADA) {
                        Icon(painter = painterResource(R.drawable.ic_check), contentDescription = null,
                            tint = cor, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                    Text(texto, style = MaterialTheme.typography.titleMedium, color = cor)
                }
            }
        }
        if (estado == EstadoVisivel.A_CONFIRMAR) {
            Button(
                modifier = Modifier.padding(top = 10.dp).fillMaxWidth().heightIn(min = 54.dp)
                    // TalkBack: cada «Tomei» diz de que toma é (ROADMAP M1.4)
                    .semantics { contentDescription = "Tomei $nome das $h" },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = UlsGreen, contentColor = Color.White),
                onClick = onTomei
            ) {
                Icon(painter = painterResource(R.drawable.ic_check), contentDescription = null, modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Tomei", style = MaterialTheme.typography.titleLarge, color = Color.White)
            }
        }
    }
}

// ROADMAP M8.2: o utente decide avisar um cuidador; a ULS+ não envia nada sozinha
@Composable
fun AvisoCuidador(
    temCuidadores : Boolean,
    onAvisar : () -> Unit,
    onGuardarCuidador : () -> Unit
){
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFFFF4D6), RoundedCornerShape(22.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Hoje ficou uma toma por confirmar", style = MaterialTheme.typography.titleLarge)
        Text(if (temCuidadores) "Se precisar de ajuda, pode avisar um cuidador. A mensagem não diz o nome do medicamento e é você que a envia."
            else "Pode guardar o contacto de alguém que o ajude, para o avisar quando precisar.",
            style = MaterialTheme.typography.bodyLarge)
        Button(
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = UlsGreen, contentColor = Color.White),
            onClick = if (temCuidadores) onAvisar else onGuardarCuidador
        ) {
            Icon(painter = painterResource(R.drawable.ic_heart), contentDescription = null, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(if (temCuidadores) "Avisar um cuidador" else "Guardar um cuidador",
                style = MaterialTheme.typography.titleLarge, color = Color.White)
        }
    }
}

private fun textoTomada(t : Toma) : String {
    val c = t.confirmadaEm?.toDate() ?: return "Tomada"
    val cal = Calendar.getInstance().apply { time = c }
    return "Tomada às ${hora(cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE))}"
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun HistoricoViewPreview(){
    val agora = Date()
    fun aDiferenca(horas : Int) = Timestamp(Date(agora.time - horas * 3_600_000L))
    ULSPLUSTheme {
        HistoricoContent(
            agora = agora,
            uiState = HistoricoViewState(
                medicacoes = mapOf("a" to Medicacao(id = "a", nome = "Medicamento A", dose = "1 comprimido")),
                tomas = listOf(
                    Toma(id = "1", idMedicacao = "a", dataHora = aDiferenca(26), estado = EstadoToma.tomada),
                    Toma(id = "2", idMedicacao = "a", dataHora = aDiferenca(14), estado = EstadoToma.naoConfirmada),
                    Toma(id = "3", idMedicacao = "a", dataHora = aDiferenca(0))
                )
            )
        )
    }
}
