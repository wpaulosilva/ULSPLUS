package upca.example.healthsolutions.ulsplus.ui.seguranca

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import upca.example.healthsolutions.ulsplus.R
import upca.example.healthsolutions.ulsplus.Screen
import upca.example.healthsolutions.ulsplus.ui.components.rememberSpeaker
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme
import upca.example.healthsolutions.ulsplus.ui.theme.UlsGreen
import upca.example.healthsolutions.ulsplus.ui.theme.UlsSafetyGreenText
import upca.example.healthsolutions.ulsplus.ui.theme.UlsSafetyInk
import upca.example.healthsolutions.ulsplus.ui.theme.UlsSafetyMuted
import upca.example.healthsolutions.ulsplus.ui.theme.UlsShadow

@Composable
fun SegurancaView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController()
){
    val speaker = rememberSpeaker()

    SegurancaContent(
        modifier = modifier,
        onOuvir = { speaker.speak(it) },
        onTema = { tema ->
            navController.navigate(Screen.Tema.route.replace("{temaId}", tema.id))
        }
    )
}

@Composable
fun SegurancaContent(
    modifier: Modifier = Modifier,
    onOuvir: (String) -> Unit = {},
    onTema: (TemaSeguranca) -> Unit = {}
){
    val textoOuvir = "Segurança. " + temasSeguranca.joinToString(" ") { "${it.titulo}. ${it.descricao}." }

    Column(
        modifier = modifier
            .fillMaxSize()
            .fundoSeguranca()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp)
            .padding(top = 7.dp, bottom = 26.dp)
    ){
        Text("O que quer aprender?",
            style = MaterialTheme.typography.headlineMedium.copy(fontSize = 30.sp, lineHeight = 34.sp),
            modifier = Modifier.padding(top = 3.dp, bottom = 7.dp)
        )
        Text("Conselhos simples para estar mais seguro em casa e no hospital.",
            style = MaterialTheme.typography.bodyLarge,
            color = Color(0xFF3F5E4D),
            modifier = Modifier.padding(bottom = 11.dp)
        )
        OuvirButton(
            onClick = { onOuvir(textoOuvir) }
        )
        Spacer(modifier = Modifier.height(20.dp))
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            temasSeguranca.forEach { tema ->
                TemaCard(
                    tema = tema,
                    onClick = { onTema(tema) }
                )
            }
        }
    }
}

@Composable
fun TemaCard(
    tema : TemaSeguranca,
    onClick : () -> Unit = {}
){
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 137.dp)
            .dropShadow(
                shape = RoundedCornerShape(25.dp),
                shadow = Shadow(
                    radius = 24.dp,
                    color = UlsShadow.copy(alpha = 0.09f),
                    offset = DpOffset(0.dp, 9.dp)
                )
            )
            .clip(RoundedCornerShape(25.dp))
            .background(Color.White)
            .clickable(role = Role.Button) { onClick() }
            .padding(start = 8.dp, end = 14.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // com letra grande a ilustração fica mais pequena, para o título não partir a meio
        val grande = letraGrande()
        Box(
            modifier = Modifier
                .size(if (grande) 64.dp else 112.dp)
                .background(tema.fundo, RoundedCornerShape(if (grande) 16.dp else 22.dp)),
            contentAlignment = Alignment.Center
        ) {
            MyIlustracao(
                ilustracao = tema.ilustracao,
                cor = tema.cor,
                modifier = Modifier.width(if (grande) 60.dp else 106.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(tema.titulo,
                style = MaterialTheme.typography.titleLarge.copy(lineHeight = 24.sp),
                color = UlsSafetyInk
            )
            Text(tema.descricao,
                style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 23.sp),
                color = UlsSafetyMuted,
                modifier = Modifier.padding(top = 6.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Icon(
            painter = painterResource(R.drawable.ic_chevron),
            contentDescription = null,
            tint = UlsGreen,
            modifier = Modifier.size(28.dp)
        )
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun SegurancaViewPreview(){
    ULSPLUSTheme {
        SegurancaContent()
    }
}
