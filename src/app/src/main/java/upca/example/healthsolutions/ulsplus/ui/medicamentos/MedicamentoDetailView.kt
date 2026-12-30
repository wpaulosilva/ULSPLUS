package upca.example.healthsolutions.ulsplus.ui.medicamentos

import android.speech.tts.TextToSpeech
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.google.firebase.Timestamp
import upca.example.healthsolutions.ulsplus.MEDICAMENTO_ESCOLHIDO
import upca.example.healthsolutions.ulsplus.R
import upca.example.healthsolutions.ulsplus.Screen
import upca.example.healthsolutions.ulsplus.models.Medicamento
import upca.example.healthsolutions.ulsplus.toLongDate
import upca.example.healthsolutions.ulsplus.ui.components.MyLinkRow
import upca.example.healthsolutions.ulsplus.ui.components.abrirLink
import upca.example.healthsolutions.ulsplus.ui.components.rememberSpeaker
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme
import upca.example.healthsolutions.ulsplus.ui.theme.UlsGreen
import upca.example.healthsolutions.ulsplus.ui.theme.UlsGreenDark
import upca.example.healthsolutions.ulsplus.ui.theme.UlsSafetyBackground
import upca.example.healthsolutions.ulsplus.ui.theme.UlsText
import upca.example.healthsolutions.ulsplus.ui.theme.UlsTextSecondary
import java.util.Date

// ROADMAP M4.3: ficha do medicamento. Com «escolher», pergunta se é este antes de voltar ao formulário.
@Composable
fun MedicamentoDetailView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController(),
    codigo : String,
    escolher : Boolean = false
){
    val viewModel : MedicamentoDetailViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val speaker = rememberSpeaker()

    LaunchedEffect(codigo) {
        viewModel.fetchMedicamento(codigo)
    }

    MedicamentoDetailContent(
        modifier = modifier,
        uiState = uiState,
        escolher = escolher,
        onOuvir = { medicamento ->
            // o Android não lê textos acima deste tamanho
            speaker.speak(textoOuvirMedicamento(medicamento).take(TextToSpeech.getMaxSpeechInputLength() - 1))
        },
        onAbrir = { abrirLink(context, it) },
        onEscolher = { medicamento ->
            // devolve o código ao formulário, que ficou aberto por baixo
            navController.getBackStackEntry(Screen.MedicacaoEditar.route)
                .savedStateHandle[MEDICAMENTO_ESCOLHIDO] = medicamento.codigo
            navController.popBackStack(Screen.MedicacaoEditar.route, inclusive = false)
        },
        onNaoEEste = { navController.popBackStack() },
        onTentarOutraVez = { viewModel.fetchMedicamento(codigo) }
    )
}

@Composable
fun MedicamentoDetailContent(
    modifier: Modifier = Modifier,
    uiState: MedicamentoDetailViewState = MedicamentoDetailViewState(),
    escolher : Boolean = false,
    agora : Date = Date(),
    onOuvir: (Medicamento) -> Unit = {},
    onAbrir: (String) -> Unit = {},
    onEscolher: (Medicamento) -> Unit = {},
    onNaoEEste: () -> Unit = {},
    onTentarOutraVez: () -> Unit = {}
){
    val medicamento = uiState.medicamento
    if (medicamento == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(UlsSafetyBackground)
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            when {
                uiState.error != null || uiState.naoEncontrado -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            if (uiState.error != null) "Não foi possível abrir a ficha. Veja se tem internet e tente outra vez."
                            else "Este medicamento ainda não tem ficha na ULS+. Leia o folheto da caixa ou pergunte ao farmacêutico.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = UlsTextSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                        )
                        if (uiState.error != null) {
                            Button(
                                modifier = Modifier.heightIn(min = 56.dp),
                                shape = RoundedCornerShape(16.dp),
                                onClick = onTentarOutraVez
                            ) {
                                Text("Tentar outra vez", style = MaterialTheme.typography.titleLarge, color = Color.White)
                            }
                        }
                    }
                }
                uiState.isLoading -> {
                    CircularProgressIndicator(
                        color = UlsGreen,
                        modifier = Modifier.semantics { contentDescription = "A carregar o medicamento" }
                    )
                }
            }
        }
        return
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
                .padding(horizontal = 20.dp)
                .padding(top = 8.dp, bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Cartao {
                Text(nomeComDosagem(medicamento),
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.semantics { heading() }
                )
                if (medicamento.substanciasAtivas.isNotEmpty()) {
                    Text((if (medicamento.substanciasAtivas.size > 1) "Substâncias ativas: " else "Substância ativa: ") +
                            medicamento.substanciasAtivas.joinToString(" + "),
                        style = MaterialTheme.typography.bodyLarge,
                        color = UlsText
                    )
                }
                medicamento.forma?.let {
                    Text(it, style = MaterialTheme.typography.bodyLarge, color = UlsTextSecondary)
                }
                medicamento.laboratorio?.let {
                    Text("Laboratório: $it", style = MaterialTheme.typography.bodyMedium, color = UlsTextSecondary)
                }
                if (!medicamento.apresentacaoPt) {
                    Aviso("Confirme se o nome e a dosagem são iguais aos da sua caixa. Esta ficha é europeia e a caixa em Portugal pode ser diferente.")
                }
            }

            OutlinedButton(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(2.dp, UlsGreen),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White, contentColor = UlsGreenDark),
                onClick = { onOuvir(medicamento) }
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_speaker),
                    contentDescription = null,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Ouvir", style = MaterialTheme.typography.titleLarge, color = UlsGreenDark)
            }

            // o aviso vem antes do texto, para ser lido primeiro
            val data = medicamento.atualizadoEm?.toDate()
            avisoInformacaoAntiga(data, agora)?.let { Aviso(it) }

            Seccao(titulo = "Para que serve", texto = paraQueServe(medicamento))
            Seccao(
                titulo = "Como se toma",
                texto = medicamento.comoTomar,
                aviso = "Estas são as doses habituais, não a sua. $AVISO_DOSE"
            )
            Seccao(titulo = "Cuidados a ter", texto = medicamento.precaucoes)

            val fonte = listOfNotNull(medicamento.fonte?.let { "Fonte: $it" }, data?.let { "Dados de ${it.toLongDate()}" })
            medicamento.fonteUrl?.let { url ->
                MyLinkRow(
                    titulo = "Ver na fonte",
                    subtitulo = fonte.joinToString(". "),
                    onClick = { onAbrir(url) }
                )
            } ?: Text(fonte.joinToString(". "),
                style = MaterialTheme.typography.bodyMedium,
                color = UlsTextSecondary
            )
        }

        if (escolher) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    modifier = Modifier.weight(1f).heightIn(min = 60.dp),
                    shape = RoundedCornerShape(19.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = UlsGreen, contentColor = Color.White),
                    onClick = { onEscolher(medicamento) }
                ) {
                    Text("Sim, é este", style = MaterialTheme.typography.titleLarge, color = Color.White, textAlign = TextAlign.Center)
                }
                OutlinedButton(
                    modifier = Modifier.weight(1f).heightIn(min = 60.dp),
                    shape = RoundedCornerShape(19.dp),
                    border = BorderStroke(2.dp, UlsGreen),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White, contentColor = UlsGreenDark),
                    onClick = onNaoEEste
                ) {
                    Text("Não é este", style = MaterialTheme.typography.titleLarge, color = UlsGreenDark, textAlign = TextAlign.Center)
                }
            }
        }
    }
}

@Composable
private fun Cartao(
    content : @Composable ColumnScope.() -> Unit
){
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(23.dp))
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        content = content
    )
}

@Composable
private fun Seccao(
    titulo : String,
    texto : String?,
    aviso : String? = null
){
    Cartao {
        Text(titulo,
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.semantics { heading() }
        )
        if (texto.isNullOrBlank()) {
            Text("Ainda não temos esta informação. Leia o folheto da caixa ou pergunte ao farmacêutico.",
                style = MaterialTheme.typography.bodyLarge,
                color = UlsTextSecondary
            )
        } else {
            aviso?.let { Aviso(it) }
            Text(texto,
                style = MaterialTheme.typography.bodyLarge,
                color = UlsText
            )
        }
    }
}

@Composable
private fun Aviso(
    texto : String
){
    Text(texto,
        style = MaterialTheme.typography.bodyLarge,
        color = UlsText,
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFFFF0D5), RoundedCornerShape(14.dp))
            .padding(12.dp)
    )
}

@Preview(showBackground = true, widthDp = 393, heightDp = 1400)
@Composable
fun MedicamentoDetailViewPreview(){
    ULSPLUSTheme {
        MedicamentoDetailContent(
            uiState = MedicamentoDetailViewState(
                medicamento = Medicamento(
                    codigo = "1",
                    nome = "Medicamento A",
                    dosagem = "500 mg",
                    forma = "Comprimido",
                    substanciasAtivas = listOf("Substância X"),
                    indicacoes = "Texto de demonstração.",
                    comoTomar = "Texto de demonstração.",
                    fonte = "Demonstração",
                    fonteUrl = "https://exemplo.pt",
                    atualizadoEm = Timestamp(Date())
                )
            ),
            escolher = true
        )
    }
}
