package upca.example.healthsolutions.ulsplus.ui.consultas

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Brush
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
import upca.example.healthsolutions.ulsplus.R
import upca.example.healthsolutions.ulsplus.ui.components.ligar
import upca.example.healthsolutions.ulsplus.ui.components.rememberSpeaker
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme
import upca.example.healthsolutions.ulsplus.ui.theme.UlsGreen
import upca.example.healthsolutions.ulsplus.ui.theme.UlsGreenDark

// número da unidade de saúde que está no protótipo do Figma (a confirmar com a ULSBE, ROADMAP M2.3)
const val TELEFONE_UNIDADE = "253 809 200"

val UlsCoral = Color(0xFFE34A23)
// coral mais escuro para texto em fundo claro (contraste 5,2:1; o UlsCoral só tem 4:1) — ROADMAP M1.4
val UlsCoralTexto = Color(0xFFB8482D)

data class GuiaConsulta(
    val etiqueta : String,
    val titulo : String,
    val passos : List<String>,
    val icon : Int,
    val cor : Color,
    val fundoIcon : Color,
    val borda : Color,
    val fundoLigar : Color,
    val textoLigar : Color,
    val fundoOuvir : Color
) {
    val textoOuvir : String
        get() = "$titulo. ${passos.joinToString(" ")} Contacto: $TELEFONE_UNIDADE."
}

// conteúdo do protótipo do Figma (ROADMAP M2.2: só guias, a app não marca nem desmarca consultas)
val guiasConsulta = listOf(
    GuiaConsulta(
        etiqueta = "Nova consulta",
        titulo = "Quero marcar uma consulta",
        passos = listOf(
            "Ligue para a sua unidade de saúde.",
            "Diga de que consulta precisa.",
            "Confirme a data, a hora e o local."
        ),
        icon = R.drawable.ic_calendar,
        cor = UlsGreen,
        fundoIcon = Color(0xFFDFF3E5),
        borda = Color(0xFFDCEBDD),
        fundoLigar = Color(0xFFE5F2E8),
        textoLigar = UlsGreenDark,
        fundoOuvir = Color(0xFFF3FAF3)
    ),
    GuiaConsulta(
        etiqueta = "Consulta existente",
        titulo = "Quero desmarcar",
        passos = listOf(
            "Tenha consigo os dados da consulta.",
            "Ligue com antecedência.",
            "Confirme que ficou desmarcada."
        ),
        icon = R.drawable.ic_close,
        cor = UlsCoral,
        fundoIcon = Color(0xFFFFE2D8),
        borda = Color(0xFFF3C6B8),
        fundoLigar = Color(0xFFFFE8DF),
        textoLigar = Color(0xFF8D2D17),
        fundoOuvir = Color(0xFFFFF7F3)
    )
)

@Composable
fun ConsultasView(
    modifier: Modifier = Modifier
){
    val context = LocalContext.current
    val speaker = rememberSpeaker()

    ConsultasContent(
        modifier = modifier,
        onLigar = { ligar(context, TELEFONE_UNIDADE) },
        onOuvir = { speaker.speak(it.textoOuvir) }
    )
}

@Composable
fun ConsultasContent(
    modifier: Modifier = Modifier,
    onLigar: () -> Unit = {},
    onOuvir: (GuiaConsulta) -> Unit = {}
){
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFFF3F9EF), Color(0xFFF8FAF5))))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp)
            .padding(top = 7.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ){
        guiasConsulta.forEach { guia ->
            GuiaCard(
                guia = guia,
                onLigar = onLigar,
                onOuvir = { onOuvir(guia) }
            )
        }
    }
}

@Composable
fun GuiaCard(
    guia : GuiaConsulta,
    onLigar : () -> Unit = {},
    onOuvir : () -> Unit = {}
){
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .dropShadow(
                shape = RoundedCornerShape(24.dp),
                shadow = Shadow(
                    radius = 22.dp,
                    color = Color(0xFF143426).copy(alpha = 0.08f),
                    offset = DpOffset(0.dp, 8.dp)
                )
            )
            .background(Color.White, RoundedCornerShape(24.dp))
            .border(2.dp, guia.borda, RoundedCornerShape(24.dp))
            .padding(18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .background(guia.fundoIcon, RoundedCornerShape(17.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(guia.icon),
                    contentDescription = null,
                    tint = guia.cor,
                    modifier = Modifier.size(30.dp)
                )
            }
            Spacer(modifier = Modifier.width(13.dp))
            Column {
                Text(guia.etiqueta,
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 18.sp),
                    color = if (guia.cor == UlsCoral) UlsCoralTexto else UlsGreen
                )
                Text(guia.titulo,
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 22.sp, lineHeight = 25.sp)
                )
            }
        }

        Column(
            modifier = Modifier.padding(top = 18.dp, bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            guia.passos.forEachIndexed { i, passo ->
                Row(
                    modifier = Modifier.heightIn(min = 42.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .background(guia.cor, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("${i + 1}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                            color = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(passo,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .padding(top = 8.dp)
                .fillMaxWidth()
                .heightIn(min = 60.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(guia.fundoLigar)
                .clickable(role = Role.Button) { onLigar() }
                .semantics(mergeDescendants = true) { contentDescription = "Ligar para $TELEFONE_UNIDADE" },
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_phone),
                contentDescription = null,
                tint = guia.textoLigar,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text("Ligar: ",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = guia.textoLigar
            )
            Text(TELEFONE_UNIDADE,
                style = MaterialTheme.typography.titleLarge,
                color = guia.textoLigar
            )
        }

        OutlinedButton(
            modifier = Modifier
                .padding(top = 10.dp)
                .fillMaxWidth()
                .heightIn(min = 60.dp),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(2.dp, guia.cor),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = guia.fundoOuvir,
                contentColor = if (guia.cor == UlsCoral) UlsCoralTexto else UlsGreenDark
            ),
            onClick = onOuvir
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_speaker),
                contentDescription = null,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text("Ouvir",
                style = MaterialTheme.typography.titleLarge
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun ConsultasViewPreview(){
    ULSPLUSTheme {
        ConsultasContent()
    }
}
