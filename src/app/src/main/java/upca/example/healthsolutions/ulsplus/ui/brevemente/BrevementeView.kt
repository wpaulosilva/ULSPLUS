package upca.example.healthsolutions.ulsplus.ui.brevemente

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import upca.example.healthsolutions.ulsplus.R
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme
import upca.example.healthsolutions.ulsplus.ui.theme.UlsGreen
import upca.example.healthsolutions.ulsplus.ui.theme.UlsGreenDark
import upca.example.healthsolutions.ulsplus.ui.theme.UlsInicioBackground
import upca.example.healthsolutions.ulsplus.ui.theme.UlsTextSecondary

// Ecrã para o que ainda não está feito: ilustração, «Brevemente» e, se houver, uma alternativa
@Composable
fun BrevementeView (
    modifier: Modifier = Modifier,
    title : String = "Segurança",
    texto : String? = null,
    botao : String? = null,
    onBotao : () -> Unit = {}
){
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(UlsInicioBackground)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(180.dp)
                .background(Color(0xFFDFF3E6), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(R.drawable.ill_brevemente),
                contentDescription = null,
                modifier = Modifier.size(width = 150.dp, height = 112.dp)
            )
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text("Brevemente",
            style = MaterialTheme.typography.titleMedium,
            color = UlsGreenDark,
            modifier = Modifier
                .background(Color(0xFFDFF3E6), RoundedCornerShape(12.dp))
                .padding(horizontal = 14.dp, vertical = 6.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(title,
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center
        )
        texto?.let {
            Spacer(modifier = Modifier.height(10.dp))
            Text(it,
                style = MaterialTheme.typography.bodyLarge,
                color = UlsTextSecondary,
                textAlign = TextAlign.Center
            )
        }
        botao?.let {
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                modifier = Modifier.fillMaxWidth().heightIn(min = 58.dp),
                shape = RoundedCornerShape(17.dp),
                colors = ButtonDefaults.buttonColors(containerColor = UlsGreen, contentColor = Color.White),
                onClick = onBotao
            ) {
                Text(it, style = MaterialTheme.typography.titleLarge, color = Color.White)
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun BrevementeViewPreview(){
    ULSPLUSTheme {
        BrevementeView(
            title = "Área de entretenimento",
            texto = "Estamos a preparar jogos e desafios sobre saúde. Enquanto isso, pode experimentar os quizzes.",
            botao = "Experimentar os quizzes"
        )
    }
}
