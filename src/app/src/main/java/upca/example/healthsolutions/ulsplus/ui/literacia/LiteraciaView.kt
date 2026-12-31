package upca.example.healthsolutions.ulsplus.ui.literacia

import upca.example.healthsolutions.ulsplus.ui.components.letraGrande
import androidx.compose.foundation.layout.FlowRow
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import upca.example.healthsolutions.ulsplus.R
import upca.example.healthsolutions.ulsplus.Screen
import upca.example.healthsolutions.ulsplus.ui.components.MyFonte
import upca.example.healthsolutions.ulsplus.ui.components.MyLinkRow
import upca.example.healthsolutions.ulsplus.ui.components.abrirLink
import upca.example.healthsolutions.ulsplus.ui.components.rememberSpeaker
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme
import upca.example.healthsolutions.ulsplus.ui.theme.UlsCardBorder
import upca.example.healthsolutions.ulsplus.ui.theme.UlsGreen
import upca.example.healthsolutions.ulsplus.ui.theme.UlsGreenDark
import upca.example.healthsolutions.ulsplus.ui.theme.UlsTextSecondary

// abre o capítulo na app
fun abrirGuia(navController: NavController, guia: GuiaLiteracia) {
    navController.navigate(Screen.GuiaDetail.route.replace("{guiaId}", guia.id))
}

@Composable
fun LiteraciaView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController()
){
    val context = LocalContext.current
    val speaker = rememberSpeaker()

    LiteraciaContent(
        modifier = modifier,
        onAbrir = { abrirLink(context, it) },
        onLer = { abrirGuia(navController, it) },
        onOuvir = { speaker.speak(textoParaOuvir(it)) }
    )
}

@Composable
fun LiteraciaContent(
    modifier: Modifier = Modifier,
    onAbrir: (String) -> Unit = {},
    onLer: (GuiaLiteracia) -> Unit = {},
    onOuvir: (GuiaLiteracia) -> Unit = {}
){
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp)
            .padding(top = 7.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ){
        Text("Guia Prático para Melhorar a Sua Saúde",
            style = MaterialTheme.typography.titleLarge.copy(fontSize = 22.sp, lineHeight = 26.sp)
        )
        Text("Capítulos do e-book da ULS de Barcelos/Esposende. Pode ler, ouvir ou abrir o PDF.",
            style = MaterialTheme.typography.bodyLarge,
            color = UlsTextSecondary
        )

        guiasLiteracia.forEach { guia ->
            GuiaLiteraciaCard(
                guia = guia,
                onAbrir = { onLer(guia) },
                onOuvir = { onOuvir(guia) }
            )
        }

        MyLinkRow(
            titulo = "Site da ULSBE",
            subtitulo = "Literacia em Saúde",
            onClick = { onAbrir(PAGINA_LITERACIA_ULSBE) }
        )
        MyFonte(texto = FONTE_LITERACIA)
    }
}

@Composable
fun GuiaLiteraciaCard(
    guia : GuiaLiteracia,
    onAbrir : () -> Unit = {},
    onOuvir : () -> Unit = {}
){
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .dropShadow(
                shape = RoundedCornerShape(22.dp),
                shadow = Shadow(
                    radius = 18.dp,
                    color = Color(0xFF143426).copy(alpha = 0.07f),
                    offset = DpOffset(0.dp, 6.dp)
                )
            )
            .background(Color.White, RoundedCornerShape(22.dp))
            .border(2.dp, UlsCardBorder, RoundedCornerShape(22.dp))
            .padding(16.dp)
    ) {
        Text(guia.titulo,
            style = MaterialTheme.typography.titleLarge
        )
        Text(guia.resumo,
            style = MaterialTheme.typography.bodyLarge,
            color = UlsTextSecondary,
            modifier = Modifier.padding(top = 4.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        FlowRow(
            maxItemsInEachRow = if (letraGrande()) 1 else Int.MAX_VALUE,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 52.dp)
                    .semantics { contentDescription = "Ler guia ${guia.titulo}" },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = UlsGreen,
                    contentColor = Color.White
                ),
                onClick = onAbrir
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_book),
                    contentDescription = null,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Ler guia",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
            }
            OutlinedButton(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 52.dp),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(2.dp, UlsGreen),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color.White,
                    contentColor = UlsGreenDark
                ),
                onClick = onOuvir
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_speaker),
                    contentDescription = null,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Ouvir",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun LiteraciaViewPreview(){
    ULSPLUSTheme {
        LiteraciaContent()
    }
}
