package upca.example.healthsolutions.ulsplus.ui.perguntas

import upca.example.healthsolutions.ulsplus.ui.components.letraGrande
import androidx.compose.foundation.layout.FlowRow
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import upca.example.healthsolutions.ulsplus.R
import upca.example.healthsolutions.ulsplus.models.Pergunta
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme
import upca.example.healthsolutions.ulsplus.ui.theme.UlsGreen
import upca.example.healthsolutions.ulsplus.ui.theme.UlsGreenDark
import upca.example.healthsolutions.ulsplus.ui.theme.UlsPlaceholder
import upca.example.healthsolutions.ulsplus.ui.theme.UlsRed

private val TextoEscuro = Color(0xFF18352A)

@Composable
fun PerguntasView(
    modifier: Modifier = Modifier
){
    val viewModel : PerguntasViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.fetchPerguntas()
    }

    // «Ditar»: usa o reconhecimento de voz do Android (não precisa de permissão na app)
    val ditado = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()?.let {
                viewModel.juntarDitado(it)
            }
        }
    }

    PerguntasContent(
        modifier = modifier,
        uiState = uiState,
        onTexto = { viewModel.updateTexto(it) },
        onDitar = {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
                .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                .putExtra(RecognizerIntent.EXTRA_LANGUAGE, "pt-PT")
                .putExtra(RecognizerIntent.EXTRA_PROMPT, "Diga a sua pergunta")
            try {
                ditado.launch(intent)
            } catch (e: ActivityNotFoundException) {
                viewModel.erroDitado()
            }
        },
        onGuardar = { viewModel.guardar() },
        onApagar = { viewModel.apagar(it) },
        onPerguntei = { viewModel.trocarPerguntei(it) },
        onMostrar = { viewModel.mostrar(it) }
    )
}

@Composable
fun PerguntasContent(
    modifier: Modifier = Modifier,
    uiState : PerguntasViewState = PerguntasViewState(),
    onTexto: (String) -> Unit = {},
    onDitar: () -> Unit = {},
    onGuardar: () -> Unit = {},
    onApagar: (String) -> Unit = {},
    onPerguntei: (String) -> Unit = {},
    onMostrar: (Boolean) -> Unit = {}
){
    if (uiState.aMostrar) {
        MostrarAoProfissional(
            modifier = modifier,
            perguntas = porPerguntar(uiState.perguntas),
            onFechar = { onMostrar(false) }
        )
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp)
            .padding(top = 7.dp, bottom = 36.dp)
    ){
        Text("Escreva o que quer perguntar na próxima consulta.",
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, lineHeight = 26.sp),
            color = Color(0xFF29483C),
            modifier = Modifier.padding(bottom = 16.dp)
        )

        BasicTextField(
            value = uiState.texto,
            onValueChange = onTexto,
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = TextoEscuro),
            cursorBrush = SolidColor(UlsGreen),
            minLines = 6,
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White, RoundedCornerShape(20.dp))
                .border(3.dp, if (uiState.error != null) UlsRed else Color(0xFFA9C6B4), RoundedCornerShape(20.dp))
                .padding(16.dp)
                .semantics { contentDescription = "Nova pergunta" },
            decorationBox = { inner ->
                if (uiState.texto.isEmpty()) {
                    Text("Escreva aqui a sua pergunta",
                        style = MaterialTheme.typography.bodyLarge,
                        color = UlsPlaceholder
                    )
                }
                inner()
            }
        )

        uiState.error?.let {
            Text(it,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Bold),
                color = UlsRed,
                modifier = Modifier
                    .padding(top = 8.dp)
                    .semantics { liveRegion = LiveRegionMode.Assertive }
            )
        }

        FlowRow(
            modifier = Modifier.padding(top = 14.dp),
            maxItemsInEachRow = if (letraGrande()) 1 else Int.MAX_VALUE,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 60.dp),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(2.dp, UlsGreen),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color.White,
                    contentColor = UlsGreenDark
                ),
                onClick = onDitar
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_microphone),
                    contentDescription = null,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Ditar", style = MaterialTheme.typography.titleMedium, color = UlsGreenDark)
            }
            Button(
                modifier = Modifier
                    .weight(1.4f)
                    .heightIn(min = 60.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = UlsGreen,
                    contentColor = Color.White
                ),
                onClick = onGuardar
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_check),
                    contentDescription = null,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Guardar pergunta", style = MaterialTheme.typography.titleMedium, color = Color.White)
            }
        }

        Text("Perguntas guardadas",
            style = MaterialTheme.typography.titleLarge.copy(fontSize = 24.sp, lineHeight = 29.sp),
            color = TextoEscuro,
            modifier = Modifier.padding(top = 28.dp, bottom = 14.dp)
        )

        Column(
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (uiState.perguntas.isEmpty()) {
                Text("Ainda não guardou nenhuma pergunta.",
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFF7FBF8), RoundedCornerShape(20.dp))
                        .drawBehind {
                            drawRoundRect(
                                color = Color(0xFF9DB9AC),
                                cornerRadius = CornerRadius(20.dp.toPx()),
                                style = Stroke(width = 2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f)))
                            )
                        }
                        .padding(horizontal = 16.dp, vertical = 22.dp)
                )
            } else {
                ordenarPerguntas(uiState.perguntas).forEach { pergunta ->
                    PerguntaCard(
                        pergunta = pergunta,
                        onApagar = { onApagar(pergunta.id) },
                        onPerguntei = { onPerguntei(pergunta.id) }
                    )
                }
            }
        }

        OutlinedButton(
            modifier = Modifier
                .padding(top = 20.dp)
                .fillMaxWidth()
                .heightIn(min = 66.dp),
            enabled = porPerguntar(uiState.perguntas).isNotEmpty(),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(2.dp, if (porPerguntar(uiState.perguntas).isNotEmpty()) UlsGreen else Color(0xFFC9DDD3)),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = Color.White,
                contentColor = UlsGreenDark
            ),
            onClick = { onMostrar(true) }
        ) {
            Text("Mostrar ao profissional",
                style = MaterialTheme.typography.titleLarge,
                color = if (porPerguntar(uiState.perguntas).isNotEmpty()) UlsGreenDark else UlsPlaceholder
            )
        }
    }
}

@Composable
fun PerguntaCard(
    pergunta : Pergunta,
    onApagar : () -> Unit = {},
    onPerguntei : () -> Unit = {}
){
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (pergunta.jaPerguntei) 0.7f else 1f)
            .background(if (pergunta.jaPerguntei) Color(0xFFF2F6F4) else Color.White, RoundedCornerShape(20.dp))
            .border(2.dp, Color(0xFFC9DDD3), RoundedCornerShape(20.dp))
            .padding(16.dp)
    ) {
        Text(pergunta.texto,
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 19.sp, lineHeight = 27.sp),
            color = TextoEscuro,
            modifier = Modifier.padding(bottom = 14.dp)
        )
        HorizontalDivider(color = Color(0xFFDBE8E1))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 11.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
        ) {
            Text(if (pergunta.jaPerguntei) "${pergunta.data} · Já perguntada" else pergunta.data,
                style = MaterialTheme.typography.titleMedium,
                color = Color(0xFF526B60),
                modifier = Modifier.weight(1f)
            )
        }
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp),
            maxItemsInEachRow = if (letraGrande()) 1 else Int.MAX_VALUE,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // ROADMAP M3.3: marcar a pergunta como feita na consulta
            OutlinedButton(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 54.dp)
                    .semantics {
                        contentDescription = (if (pergunta.jaPerguntei) "Voltar a perguntar: " else "Já perguntei: ") + pergunta.texto
                    },
                shape = RoundedCornerShape(15.dp),
                border = BorderStroke(2.dp, UlsGreen),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White, contentColor = UlsGreenDark),
                onClick = onPerguntei
            ) {
                Text(if (pergunta.jaPerguntei) "Voltar a perguntar" else "Já perguntei",
                    style = MaterialTheme.typography.titleMedium, color = UlsGreenDark)
            }
            OutlinedButton(
                modifier = Modifier
                    .then(if (letraGrande()) Modifier.fillMaxWidth() else Modifier)
                    .heightIn(min = 54.dp)
                    .semantics { contentDescription = "Apagar pergunta: ${pergunta.texto}" },
                shape = RoundedCornerShape(15.dp),
                border = BorderStroke(2.dp, Color(0xFFB83932)),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color.White,
                    contentColor = Color(0xFF9D2722)
                ),
                onClick = onApagar
            ) {
                Text("Apagar", style = MaterialTheme.typography.titleMedium, color = Color(0xFF9D2722))
            }
        }
    }
}

// letra grande para mostrar o telemóvel ao médico ou ao enfermeiro (no Figma era um PDF)
@Composable
fun MostrarAoProfissional(
    modifier: Modifier = Modifier,
    perguntas : List<Pergunta>,
    onFechar : () -> Unit = {}
){
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Text("As minhas perguntas",
            style = MaterialTheme.typography.headlineMedium,
            color = TextoEscuro
        )
        perguntas.forEachIndexed { i, pergunta ->
            Column {
                Text("${i + 1}. ${pergunta.texto}",
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 24.sp, lineHeight = 32.sp),
                    color = TextoEscuro
                )
                Text(pergunta.data,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color(0xFF526B60)
                )
            }
        }
        Button(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 60.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = UlsGreen,
                contentColor = Color.White
            ),
            onClick = onFechar
        ) {
            Text("Fechar", style = MaterialTheme.typography.titleLarge, color = Color.White)
        }
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun PerguntasViewPreview(){
    ULSPLUSTheme {
        PerguntasContent(
            uiState = PerguntasViewState(
                perguntas = listOf(Pergunta("1", "Posso tomar este medicamento com o pequeno-almoço?", "28/12/2026"))
            )
        )
    }
}
