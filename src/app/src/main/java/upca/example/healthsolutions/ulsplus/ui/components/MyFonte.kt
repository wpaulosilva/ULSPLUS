package upca.example.healthsolutions.ulsplus.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import upca.example.healthsolutions.ulsplus.ui.theme.UlsTextSecondary

const val CONTEUDO_DEMONSTRACAO = "Conteúdo de demonstração, a validar pela ULSBE."

// ROADMAP M2.4: de onde vem o texto do ecrã
@Composable
fun MyFonte(
    modifier: Modifier = Modifier,
    texto : String = CONTEUDO_DEMONSTRACAO
){
    Text(texto,
        style = MaterialTheme.typography.bodyMedium,
        color = UlsTextSecondary,
        modifier = modifier
    )
}
