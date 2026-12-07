package upca.example.healthsolutions.ulsplus.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import upca.example.healthsolutions.ulsplus.R
import upca.example.healthsolutions.ulsplus.Screen
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme
import upca.example.healthsolutions.ulsplus.ui.theme.UlsGreen
import upca.example.healthsolutions.ulsplus.ui.theme.UlsGreenContainer
import upca.example.healthsolutions.ulsplus.ui.theme.UlsTextSecondary

data class BottomBarItem(
    val icon: Int,
    val label: String,
    val route: String
)

// Os quatro separadores do Figma: Início, Segurança, Medicação e Aprender
val bottomBarItems = listOf(
    BottomBarItem(R.drawable.ic_home, "Início", Screen.Inicio.route),
    BottomBarItem(R.drawable.ic_shield, "Segurança", Screen.Seguranca.route),
    BottomBarItem(R.drawable.ic_pill, "Medicação", Screen.Medicacao.route),
    BottomBarItem(R.drawable.ic_book, "Aprender", Screen.Aprender.route),
)

@Composable
fun MyBottomBar(
    currentRoute: String? = Screen.Inicio.route,
    onItemClick: (BottomBarItem) -> Unit = {}
) {
    NavigationBar(containerColor = Color.White) {
        bottomBarItems.forEach { item ->
            NavigationBarItem(
                selected = currentRoute == item.route,
                onClick = { onItemClick(item) },
                icon = {
                    Icon(
                        painter = painterResource(item.icon),
                        contentDescription = null,
                        modifier = Modifier.size(28.dp)
                    )
                },
                label = { Text(item.label, style = MaterialTheme.typography.labelMedium) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = UlsGreen,
                    selectedTextColor = UlsGreen,
                    indicatorColor = UlsGreenContainer,
                    unselectedIconColor = UlsTextSecondary,
                    unselectedTextColor = UlsTextSecondary
                )
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MyBottomBarPreview() {
    ULSPLUSTheme {
        MyBottomBar()
    }
}
