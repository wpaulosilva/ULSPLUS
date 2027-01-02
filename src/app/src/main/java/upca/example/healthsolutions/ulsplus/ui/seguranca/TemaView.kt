package upca.example.healthsolutions.ulsplus.ui.seguranca

import androidx.compose.ui.platform.LocalDensity
import upca.example.healthsolutions.ulsplus.ui.components.MyLinkRow
import upca.example.healthsolutions.ulsplus.ui.components.MyFonte
import upca.example.healthsolutions.ulsplus.ui.literacia.abrirGuia
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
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
import upca.example.healthsolutions.ulsplus.ui.theme.UlsText

// página dos temas Identificação, Medicação e Exames e cirurgias
@Composable
fun TemaView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController(),
    temaId : String
){
    val speaker = rememberSpeaker()
    val tema = temaSeguranca(temaId)

    TemaContent(
        modifier = modifier,
        onGuia = { abrirGuia(navController, tema.guia) },
        tema = tema,
        onOuvir = { speaker.speak(it) },
        onCartoes = {
            navController.navigate(
                Screen.Cartoes.route
                    .replace("{temaId}", tema.id)
                    .replace("{cartao}", "0")
            )
        },
        onPreparar = { navController.navigate(Screen.Preparar.route.replace("{prepararId}", it.id)) }
    )
}

@Composable
fun TemaContent(
    modifier: Modifier = Modifier,
    tema : TemaSeguranca = temasSeguranca[1],
    onOuvir: (String) -> Unit = {},
    onCartoes: () -> Unit = {},
    onGuia: () -> Unit = {},
    onPreparar: (Preparar) -> Unit = {}
){
    val textoOuvir = "${tema.titulo}. ${tema.resumo} " +
            tema.cartoes.joinToString(" ") { "${it.pergunta}. ${it.resposta}" }

    Column(
        modifier = modifier
            .fillMaxSize()
            .fundoSeguranca()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp)
            .padding(top = 7.dp, bottom = 32.dp)
    ){
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFEDF8F0), RoundedCornerShape(25.dp))
                .border(2.dp, Color(0xFFB9D7C4), RoundedCornerShape(25.dp))
                .padding(horizontal = 19.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(62.dp)
                    .background(UlsGreen, RoundedCornerShape(20.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_shield_check),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(34.dp)
                )
            }
            Spacer(modifier = Modifier.height(11.dp))
            Text(tema.titulo,
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center
            )
            Text(tema.resumo,
                style = MaterialTheme.typography.bodyLarge,
                color = Color(0xFF365745),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp, bottom = 10.dp)
            )
            OuvirButton(
                onClick = { onOuvir(textoOuvir) }
            )
        }

        // ROADMAP M3.2: atalhos «Vou ser operado» e «Vou ter alta»
        if (tema.id == TEMA_CIRURGIA) {
            Text("Prepare o seu cuidado",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(top = 22.dp)
            )
            preparar.forEach { item ->
                MyLinkRow(
                    modifier = Modifier.padding(top = 12.dp),
                    titulo = item.titulo,
                    subtitulo = item.etiqueta,
                    icon = item.icon,
                    onClick = { onPreparar(item) }
                )
            }
        }

        // com letra grande, os 3 quadrados ficam muito estreitos e as palavras partem-se:
        // nesse caso mostra um por linha (ROADMAP M1.4)
        val letraGrande = LocalDensity.current.fontScale >= 1.2f
        if (letraGrande) {
            Column(
                modifier = Modifier.padding(top = 22.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                tema.cartoes.forEach { cartao ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White, RoundedCornerShape(19.dp))
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MyIlustracao(
                            ilustracao = cartao.ilustracao,
                            cor = UlsText,
                            modifier = Modifier.height(64.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(cartao.pergunta,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = androidx.compose.ui.text.font.FontWeight.Black
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        } else {
            Row(
                modifier = Modifier
                    .padding(top = 22.dp)
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                tema.cartoes.forEach { cartao ->
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .dropShadow(
                                shape = RoundedCornerShape(19.dp),
                                shadow = Shadow(
                                    radius = 16.dp,
                                    color = UlsShadow.copy(alpha = 0.07f),
                                    offset = DpOffset(0.dp, 6.dp)
                                )
                            )
                            .background(Color.White, RoundedCornerShape(19.dp))
                            .padding(start = 7.dp, end = 7.dp, top = 8.dp, bottom = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        MyIlustracao(
                            ilustracao = cartao.ilustracao,
                            cor = UlsText,
                            modifier = Modifier.height(76.dp)
                        )
                        Text(cartao.pergunta,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = androidx.compose.ui.text.font.FontWeight.Black,
                                lineHeight = 21.sp
                            ),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        MyLinkRow(
            modifier = Modifier.padding(top = 18.dp),
            titulo = "Ver cartões",
            subtitulo = "Aprender ao seu ritmo",
            onClick = onCartoes
        )
        MyLinkRow(
            modifier = Modifier.padding(top = 12.dp),
            titulo = "Guia da ULSBE",
            subtitulo = tema.guia.titulo,
            onClick = onGuia
        )
        MyFonte(modifier = Modifier.padding(top = 16.dp))
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun TemaViewPreview(){
    ULSPLUSTheme {
        TemaContent()
    }
}
