package upca.example.healthsolutions.ulsplus.ui.welcome

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import upca.example.healthsolutions.ulsplus.R
import upca.example.healthsolutions.ulsplus.Screen
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme
import upca.example.healthsolutions.ulsplus.ui.theme.UlsBadge
import upca.example.healthsolutions.ulsplus.ui.theme.UlsGreen
import upca.example.healthsolutions.ulsplus.ui.theme.UlsGreenDark
import upca.example.healthsolutions.ulsplus.ui.theme.UlsWelcomeBottom
import upca.example.healthsolutions.ulsplus.ui.theme.UlsWelcomeTop

@Composable
fun WelcomeView (
    modifier: Modifier = Modifier,
    navController : NavController = rememberNavController()
){
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    0f to UlsWelcomeTop,
                    0.58f to UlsWelcomeBottom
                )
            )
            .padding(horizontal = 20.dp)
            .padding(top = 16.dp, bottom = 30.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ){
        Image(
            painter = painterResource(R.drawable.uls_logo),
            contentDescription = "ULS+",
            modifier = Modifier
                .padding(vertical = 3.dp)
                .size(width = 160.dp, height = 114.dp)
        )
        Spacer(modifier = Modifier.height(31.dp))
        Text(
            "Bem-vindo! Vamos cuidar da sua saúde.",
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 6.dp)
        )
        Spacer(modifier = Modifier.height(106.dp))
        Button(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .dropShadow(
                    shape = RoundedCornerShape(20.dp),
                    shadow = Shadow(
                        radius = 22.dp,
                        color = UlsGreen.copy(alpha = 0.22f),
                        offset = DpOffset(0.dp, 9.dp)
                    )
                ),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(2.4.dp, UlsGreen),
            colors = ButtonDefaults.buttonColors(
                containerColor = UlsGreen,
                contentColor = Color.White
            ),
            onClick = {
                navController.navigate(Screen.Register.route)
            }
        ) {
            Text("Criar conta",
                style = MaterialTheme.typography.titleLarge
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedButton(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(2.4.dp, UlsGreen),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = Color.White,
                contentColor = UlsGreenDark
            ),
            onClick = {
                navController.navigate(Screen.Login.route)
            }
        ) {
            Text("Entrar",
                style = MaterialTheme.typography.titleLarge
            )
        }
        Spacer(modifier = Modifier.weight(1f))
        Row(
            modifier = Modifier
                .height(52.dp)
                .background(UlsBadge, RoundedCornerShape(24.dp))
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_shield_check),
                contentDescription = null,
                tint = UlsGreenDark,
                modifier = Modifier.size(18.dp)
            )
            Text("Gratuita · ULSBE",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = MaterialTheme.typography.bodyLarge.fontSize
                ),
                color = UlsGreenDark
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun WelcomeViewPreview(){
    ULSPLUSTheme {
        WelcomeView()
    }
}
