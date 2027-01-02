package upca.example.healthsolutions.ulsplus.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import upca.example.healthsolutions.ulsplus.R
import upca.example.healthsolutions.ulsplus.Screen
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme
import upca.example.healthsolutions.ulsplus.ui.theme.UlsGreenDark
import upca.example.healthsolutions.ulsplus.ui.theme.UlsNavBorder
import upca.example.healthsolutions.ulsplus.ui.theme.UlsNavSelected
import upca.example.healthsolutions.ulsplus.ui.theme.UlsNavUnselected

data class BottomBarItem(
    val icon : Int,
    val label : String,
    val route : String
)

@Composable
fun MyBottomBar (
    navController: NavController = rememberNavController(),
) {

    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route

    val items = listOf(
        BottomBarItem(
            icon = R.drawable.ic_home,
            label = "Início",
            route = Screen.Inicio.route
        ),
        BottomBarItem(
            icon = R.drawable.ic_shield_check,
            label = "Segurança",
            route = Screen.Seguranca.route
        ),
        BottomBarItem(
            icon = R.drawable.ic_pill,
            label = "Medicação",
            route = Screen.Medicacao.route
        ),
        BottomBarItem(
            icon = R.drawable.ic_book,
            label = "Aprender",
            route = Screen.Aprender.route
        )
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White.copy(alpha = 0.96f))
            .navigationBarsPadding()
    ) {
        HorizontalDivider(
            thickness = 0.8.dp,
            color = UlsNavBorder
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 6.dp, end = 6.dp, top = 8.dp, bottom = 14.dp)
        ) {
            items.forEach { item ->
                // o ecrã Ajuda abre a partir do Início (como no Figma)
                val selected = currentRoute == item.route ||
                        (item.route == Screen.Inicio.route && (currentRoute in listOf(Screen.Ajuda.route, Screen.Consultas.route, Screen.Literacia.route, Screen.GuiaDetail.route, Screen.Noticias.route, Screen.NoticiaDetail.route, Screen.Contactos.route, Screen.Perfil.route, Screen.Perguntas.route, Screen.Cuidadores.route, Screen.Entretenimento.route))) ||
                        // «Os meus pontos» e as licenças abrem a partir do Perfil
                        (item.route == Screen.Inicio.route && currentRoute?.startsWith("perfil/") == true) ||
                        // os temas e os cartões ficam dentro de «Segurança» (como no Figma)
                        (item.route == Screen.Seguranca.route && currentRoute?.startsWith("tema/") == true) ||
                        (item.route == Screen.Aprender.route && currentRoute?.startsWith("aprender/") == true) ||
                        (item.route == Screen.Medicacao.route && currentRoute?.startsWith("medicacao/") == true)
                val color = if (selected) UlsGreenDark else UlsNavUnselected
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .height(69.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (selected) UlsNavSelected else Color.Transparent)
                        .clickable {
                            navController.navigate(item.route) {
                                popUpTo(Screen.Inicio.route)
                                launchSingleTop = true
                            }
                        },
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        painter = painterResource(item.icon),
                        // o texto por baixo já diz o nome (o TalkBack não o lê duas vezes)
                        contentDescription = null,
                        tint = color,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    // com letra muito grande, «Segurança» e «Medicação» não cabem:
                    // o texto da barra cresce só até 125% (os outros ecrãs crescem à vontade)
                    val escala = LocalDensity.current.fontScale
                    Text(
                        item.label,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 14.sp * (minOf(escala, 1.25f) / escala)
                        ),
                        maxLines = 1,
                        color = color
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MyBottomBarPreview() {
    ULSPLUSTheme() {
        MyBottomBar()
    }
}
