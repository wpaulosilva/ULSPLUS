package upca.example.healthsolutions.ulsplus.ui.seguranca

import upca.example.healthsolutions.ulsplus.ui.components.MyLinkRow
import upca.example.healthsolutions.ulsplus.ui.components.MyFonte
import upca.example.healthsolutions.ulsplus.ui.literacia.abrirGuia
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

// tema «Evitar quedas»: mosaico com 6 ilustrações
@Composable
fun QuedasView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController()
){
    QuedasContent(
        modifier = modifier,
        onGuia = { abrirGuia(navController, temaSeguranca(TEMA_QUEDAS).guia) },
        onChecklist = { navController.navigate(Screen.Checklist.route) },
        onQuadrado = { indice ->
            navController.navigate(
                Screen.Cartoes.route
                    .replace("{temaId}", TEMA_QUEDAS)
                    .replace("{cartao}", indice.toString())
            )
        }
    )
}

// texto lido pelo botão «Ouvir» da barra de cima
val textoOuvirQuedas = "Evitar quedas. " + quadradosQuedas.joinToString(". ") { it.titulo } + "."

@Composable
fun QuedasContent(
    modifier: Modifier = Modifier,
    onQuadrado: (Int) -> Unit = {},
    onChecklist: () -> Unit = {},
    onGuia: () -> Unit = {}
){
    Column(
        modifier = modifier
            .fillMaxSize()
            .fundoSeguranca()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp)
            .padding(top = 7.dp, bottom = 26.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ){
        quadradosQuedas.withIndex().chunked(2).forEach { linha ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                linha.forEach { (indice, quadrado) ->
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 174.dp)
                            .dropShadow(
                                shape = RoundedCornerShape(24.dp),
                                shadow = Shadow(
                                    radius = 20.dp,
                                    color = Color(0xFF1F4A39).copy(alpha = 0.08f),
                                    offset = DpOffset(0.dp, 8.dp)
                                )
                            )
                            .clip(RoundedCornerShape(24.dp))
                            .background(Color.White)
                            .border(2.dp, Color(0xFFCCDED5), RoundedCornerShape(24.dp))
                            .clickable(role = Role.Button) { onQuadrado(indice) }
                            .padding(start = 10.dp, end = 10.dp, top = 12.dp, bottom = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(112.dp)
                                .background(quadrado.fundo, RoundedCornerShape(18.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            MyIlustracao(
                                ilustracao = quadrado.ilustracao,
                                cor = quadrado.cor,
                                modifier = Modifier.height(88.dp)
                            )
                        }
                        Box(
                            modifier = Modifier.heightIn(min = 44.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(quadrado.titulo,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = androidx.compose.ui.text.font.FontWeight.Black,
                                    lineHeight = 22.sp
                                ),
                                color = UlsSafetyInk,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
        androidx.compose.material3.Button(
            modifier = Modifier
                .padding(top = 6.dp)
                .fillMaxWidth()
                .heightIn(min = 62.dp),
            shape = RoundedCornerShape(19.dp),
            colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                containerColor = upca.example.healthsolutions.ulsplus.ui.theme.UlsGreen,
                contentColor = Color.White
            ),
            onClick = onChecklist
        ) {
            androidx.compose.material3.Icon(
                painter = androidx.compose.ui.res.painterResource(upca.example.healthsolutions.ulsplus.R.drawable.ic_check),
                contentDescription = null,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text("A minha casa é segura?", style = MaterialTheme.typography.titleLarge, color = Color.White)
        }
        MyLinkRow(
            modifier = Modifier.padding(top = 6.dp),
            titulo = "Guia da ULSBE",
            subtitulo = temaSeguranca(TEMA_QUEDAS).guia.titulo,
            onClick = onGuia
        )
        MyFonte(modifier = Modifier.padding(top = 16.dp))
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun QuedasViewPreview(){
    ULSPLUSTheme {
        QuedasContent()
    }
}
