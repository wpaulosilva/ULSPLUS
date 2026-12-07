package upca.example.healthsolutions.ulsplus.ui.seguranca

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import upca.example.healthsolutions.ulsplus.R
import upca.example.healthsolutions.ulsplus.ui.components.ComingSoonCard
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme
import upca.example.healthsolutions.ulsplus.ui.theme.UlsTextSecondary

private data class SafetyTopic(val title: String, val description: String)

// Temas de segurança do utente (RF21). Os conteúdos (texto, imagens, vídeo e
// áudio) vêm depois da ULS; por agora só mostramos os temas.
private val topics = listOf(
    SafetyTopic("Evitar quedas", "Como tornar a casa mais segura."),
    SafetyTopic("Identificação correta", "Dizer sempre o nome completo e a data de nascimento."),
    SafetyTopic("Tomar bem os medicamentos", "A dose certa, à hora certa."),
    SafetyTopic("Vou fazer um exame", "Como me preparar."),
    SafetyTopic("Vou ser operado", "O que fazer antes e depois da cirurgia."),
)

// Separador 2: conceitos e informação de segurança do utente
@Composable
fun SegurancaView(modifier: Modifier = Modifier) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
    ) {
        item {
            Text(
                "Conselhos para se proteger.",
                style = MaterialTheme.typography.bodyLarge,
                color = UlsTextSecondary
            )
        }
        items(topics) { topic ->
            ComingSoonCard(
                title = topic.title,
                description = topic.description,
                icon = R.drawable.ic_shield
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SegurancaViewPreview() {
    ULSPLUSTheme {
        SegurancaView()
    }
}
