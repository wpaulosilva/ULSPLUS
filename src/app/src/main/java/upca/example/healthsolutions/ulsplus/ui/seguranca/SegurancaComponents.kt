package upca.example.healthsolutions.ulsplus.ui.seguranca

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import upca.example.healthsolutions.ulsplus.R
import upca.example.healthsolutions.ulsplus.ui.theme.UlsGreen
import upca.example.healthsolutions.ulsplus.ui.theme.UlsGreenDark
import upca.example.healthsolutions.ulsplus.ui.theme.UlsSafetyBackground

// fundo das páginas de Segurança: cor clara com um brilho amarelo no canto de cima
fun Modifier.fundoSeguranca() : Modifier = this.drawBehind {
    drawRect(UlsSafetyBackground)
    drawRect(
        Brush.radialGradient(
            colors = listOf(Color(0x2EF7C62F), Color.Transparent),
            center = Offset(size.width, 0f),
            radius = 230.dp.toPx()
        )
    )
}

// ilustração 120x90 com o círculo de fundo da cor do tema (como no Figma)
@Composable
fun MyIlustracao(
    ilustracao : Ilustracao,
    cor : Color,
    modifier: Modifier = Modifier
){
    Box(
        modifier = modifier
            .aspectRatio(120f / 90f)
            .drawBehind {
                drawCircle(
                    color = cor.copy(alpha = 0.1f),
                    radius = size.height * 42f / 90f
                )
            }
    ) {
        Image(
            painter = painterResource(ilustracao.res),
            contentDescription = null,
            modifier = Modifier.fillMaxSize()
        )
    }
}

// botão «Ouvir» branco com borda verde
@Composable
fun OuvirButton(
    modifier: Modifier = Modifier,
    text : String = "Ouvir",
    height : Dp = 56.dp,
    onClick : () -> Unit = {}
){
    OutlinedButton(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = height),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(2.dp, UlsGreen),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color.White,
            contentColor = UlsGreenDark
        ),
        onClick = onClick
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_speaker),
            contentDescription = null,
            modifier = Modifier.size(28.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(text,
            style = MaterialTheme.typography.titleLarge
        )
    }
}

// «Ouvir» pequeno na barra de cima (tema «Evitar quedas» no Figma)
@Composable
fun OuvirTopo(
    texto : String
){
    val speaker = upca.example.healthsolutions.ulsplus.ui.components.rememberSpeaker()
    OutlinedButton(
        modifier = Modifier
            .padding(end = 16.dp)
            .heightIn(min = 56.dp),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(2.dp, UlsGreen),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color.White,
            contentColor = UlsGreenDark
        ),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp),
        onClick = { speaker.speak(texto) }
    ) {
        androidx.compose.foundation.layout.Column(
            horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_speaker),
                contentDescription = null,
                modifier = Modifier.size(22.dp)
            )
            Text("Ouvir",
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 18.sp, lineHeight = 20.sp)
            )
        }
    }
}
