package upca.example.healthsolutions.ulsplus.ui.seguranca

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import upca.example.healthsolutions.ulsplus.R
import upca.example.healthsolutions.ulsplus.ui.components.rememberSpeaker
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme
import upca.example.healthsolutions.ulsplus.ui.theme.UlsGreen
import upca.example.healthsolutions.ulsplus.ui.theme.UlsGreenDark
import upca.example.healthsolutions.ulsplus.ui.theme.UlsSafetyGreenText
import upca.example.healthsolutions.ulsplus.ui.theme.UlsSafetyInk
import upca.example.healthsolutions.ulsplus.ui.theme.UlsShadow
import upca.example.healthsolutions.ulsplus.ui.theme.UlsText

@Composable
fun CartoesView(
    modifier: Modifier = Modifier,
    temaId : String,
    cartao : Int = 0
){
    val viewModel : CartoesViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()
    val speaker = rememberSpeaker()

    LaunchedEffect(temaId) {
        viewModel.abrir(temaId, cartao)
    }

    CartoesContent(
        modifier = modifier,
        uiState = uiState,
        onVirar = { viewModel.virar() },
        onAnterior = { viewModel.anterior() },
        onSeguinte = { viewModel.seguinte() },
        onOuvir = { speaker.speak(uiState.texto) }
    )
}

@Composable
fun CartoesContent(
    modifier: Modifier = Modifier,
    uiState: CartoesViewState = CartoesViewState(),
    onVirar: () -> Unit = {},
    onAnterior: () -> Unit = {},
    onSeguinte: () -> Unit = {},
    onOuvir: () -> Unit = {}
){
    // «Evitar quedas» tem um cartão diferente no Figma (pergunta / resposta, amarelo ao virar)
    val quedas = uiState.tema.id == TEMA_QUEDAS
    val contador = "Cartão ${uiState.indice + 1} de ${uiState.tema.cartoes.size}"

    Column(
        modifier = modifier
            .fillMaxSize()
            .fundoSeguranca()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp)
            .padding(top = 7.dp, bottom = 32.dp)
    ){
        if (!quedas) {
            Text(contador,
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 19.sp, fontWeight = FontWeight.Black),
                color = UlsSafetyGreenText,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            )
        }

        val forma = RoundedCornerShape(if (quedas) 30.dp else 29.dp)
        val fundo = when {
            quedas && uiState.virado -> Brush.linearGradient(listOf(Color(0xFFFFF9E7), Color(0xFFFFF1BD)))
            quedas -> Brush.linearGradient(listOf(Color.White, Color(0xFFEDF8F1)))
            uiState.virado -> Brush.linearGradient(listOf(Color(0xFFEDF8F0), Color(0xFFEDF8F0)))
            else -> Brush.linearGradient(listOf(Color.White, Color.White))
        }
        val borda = when {
            quedas && uiState.virado -> Color(0xFFBD8500)
            quedas -> UlsGreen
            else -> Color(0xFF9BC9AB)
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = if (quedas) 430.dp else 420.dp)
                .dropShadow(
                    shape = forma,
                    shadow = Shadow(
                        radius = 28.dp,
                        color = UlsShadow.copy(alpha = 0.10f),
                        offset = DpOffset(0.dp, 12.dp)
                    )
                )
                .background(fundo, forma)
                .border(3.dp, borda, forma)
                .padding(horizontal = 22.dp, vertical = 25.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (quedas) {
                Text(if (uiState.virado) "Resposta" else "Pergunta",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                    color = UlsGreenDark,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
                if (uiState.virado) {
                    Box(
                        modifier = Modifier
                            .padding(bottom = 10.dp)
                            .size(width = 170.dp, height = 128.dp)
                            .background(Color.White.copy(alpha = 0.72f), RoundedCornerShape(24.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        MyIlustracao(
                            ilustracao = uiState.cartao.ilustracao,
                            cor = UlsSafetyInk,
                            modifier = Modifier.width(150.dp)
                        )
                    }
                }
            } else {
                MyIlustracao(
                    ilustracao = uiState.cartao.ilustracao,
                    cor = UlsText,
                    modifier = Modifier
                        .width(186.dp)
                        .padding(bottom = 14.dp)
                )
                Text(if (uiState.virado) "Resposta" else uiState.tema.titulo,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                    color = UlsSafetyGreenText
                )
            }
            Text(uiState.texto,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = if (quedas) 30.sp else 29.sp,
                    lineHeight = 36.sp
                ),
                color = UlsSafetyInk,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .padding(top = 7.dp, bottom = if (quedas) 30.dp else 18.dp)
                    // o TalkBack lê o texto novo quando o cartão vira
                    .semantics { liveRegion = LiveRegionMode.Polite }
            )
            Button(
                modifier = Modifier.heightIn(min = if (quedas) 64.dp else 58.dp),
                shape = RoundedCornerShape(19.dp),
                contentPadding = PaddingValues(horizontal = 22.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = UlsGreen,
                    contentColor = Color.White
                ),
                onClick = onVirar
            ) {
                Text(if (!quedas && uiState.virado) "Ver pergunta" else "Virar cartão",
                    style = MaterialTheme.typography.titleLarge
                )
            }
        }

        if (quedas) {
            Text(contador,
                style = MaterialTheme.typography.titleLarge,
                color = Color(0xFF29483C),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 18.dp, bottom = 12.dp)
            )
        } else {
            Spacer(modifier = Modifier.height(12.dp))
            OuvirButton(height = 58.dp, onClick = onOuvir)
            Spacer(modifier = Modifier.height(11.dp))
        }

        Row(horizontalArrangement = Arrangement.spacedBy(if (quedas) 12.dp else 10.dp)) {
            NavegacaoButton(
                modifier = Modifier.weight(1f),
                text = "Anterior",
                enabled = uiState.temAnterior,
                quedas = quedas,
                onClick = onAnterior
            )
            NavegacaoButton(
                modifier = Modifier.weight(1f),
                text = "Seguinte",
                enabled = uiState.temSeguinte,
                quedas = quedas,
                seguinte = true,
                onClick = onSeguinte
            )
        }

        if (quedas) {
            Spacer(modifier = Modifier.height(12.dp))
            OuvirButton(height = 62.dp, onClick = onOuvir)
        }
    }
}

@Composable
fun NavegacaoButton(
    modifier: Modifier = Modifier,
    text : String,
    enabled : Boolean,
    quedas : Boolean,
    seguinte : Boolean = false,
    onClick : () -> Unit = {}
){
    val cor = if (quedas) UlsGreen else Color(0xFFBCD4C5)
    OutlinedButton(
        modifier = modifier.height(if (quedas) 62.dp else 58.dp),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(2.dp, if (enabled || !quedas) cor else Color(0xFFAABBB2)),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color.White,
            contentColor = UlsGreenDark,
            disabledContainerColor = if (quedas) Color(0xFFEDF1EF) else Color.White.copy(alpha = 0.45f),
            disabledContentColor = if (quedas) Color(0xFF687B72) else UlsGreenDark.copy(alpha = 0.45f)
        ),
        contentPadding = PaddingValues(horizontal = 8.dp),
        enabled = enabled,
        onClick = onClick
    ) {
        if (!seguinte) {
            Icon(
                painter = painterResource(R.drawable.ic_chevron),
                contentDescription = null,
                modifier = Modifier
                    .size(24.dp)
                    .rotate(180f)
            )
            Spacer(modifier = Modifier.width(7.dp))
        }
        Text(text,
            style = MaterialTheme.typography.titleLarge.copy(fontSize = if (quedas) 20.sp else 18.sp)
        )
        if (seguinte) {
            Spacer(modifier = Modifier.width(7.dp))
            Icon(
                painter = painterResource(R.drawable.ic_chevron),
                contentDescription = null,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun CartoesViewPreview(){
    ULSPLUSTheme {
        CartoesContent(uiState = CartoesViewState(tema = temasSeguranca[1]))
    }
}
