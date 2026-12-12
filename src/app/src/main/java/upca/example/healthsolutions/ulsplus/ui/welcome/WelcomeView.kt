package upca.example.healthsolutions.ulsplus.ui.welcome

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import upca.example.healthsolutions.ulsplus.R
import upca.example.healthsolutions.ulsplus.Screen
import upca.example.healthsolutions.ulsplus.ui.components.UlsOutlinedButton
import upca.example.healthsolutions.ulsplus.ui.components.UlsPrimaryButton
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme
import upca.example.healthsolutions.ulsplus.ui.theme.UlsGreen
import upca.example.healthsolutions.ulsplus.ui.theme.UlsMint
import upca.example.healthsolutions.ulsplus.ui.theme.UlsMintTop
import upca.example.healthsolutions.ulsplus.ui.theme.UlsTeal

// Ecrã de boas-vindas: só duas escolhas, "Criar conta" e "Entrar"
@Composable
fun WelcomeView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController()
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(UlsMintTop, UlsMint)))
            .padding(horizontal = 24.dp, vertical = 32.dp)
    ) {
        Image(
            painter = painterResource(R.drawable.logo_uls),
            contentDescription = "ULS+",
            modifier = Modifier.size(width = 160.dp, height = 113.dp)
        )
        Spacer(Modifier.height(24.dp))
        Text(
            "Bem-vindo! Vamos cuidar da sua saúde.",
            style = MaterialTheme.typography.headlineLarge,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.weight(1f))
        UlsPrimaryButton(
            text = "Criar conta",
            onClick = { navController.navigate(Screen.Register.route) }
        )
        Spacer(Modifier.height(16.dp))
        UlsOutlinedButton(
            text = "Entrar",
            onClick = { navController.navigate(Screen.Login.route) }
        )
        Spacer(Modifier.weight(1.5f))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .background(UlsTeal, RoundedCornerShape(50))
                .padding(horizontal = 20.dp, vertical = 10.dp)
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_shield),
                contentDescription = null,
                tint = UlsGreen,
                modifier = Modifier.size(18.dp)
            )
            Text(
                "Gratuita · ULSBE",
                style = MaterialTheme.typography.labelMedium,
                color = UlsGreen
            )
        }
    }
}

@Preview(showBackground = true, heightDp = 760)
@Composable
fun WelcomeViewPreview() {
    ULSPLUSTheme {
        WelcomeView()
    }
}
