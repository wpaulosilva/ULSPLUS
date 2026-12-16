package upca.example.healthsolutions.ulsplus.ui.medicacao

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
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

// Separador 3: gestão de medicamentos (RF03 a RF10)
@Composable
fun MedicacaoView(modifier: Modifier = Modifier) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
    ) {
        item {
            Text(
                "Os seus medicamentos e as horas das tomas.",
                style = MaterialTheme.typography.bodyLarge,
                color = UlsTextSecondary
            )
        }
        item {
            ComingSoonCard(
                title = "Próxima toma",
                description = "A hora, o medicamento e a dose.",
                icon = R.drawable.ic_pill
            )
        }
        item {
            ComingSoonCard(
                title = "Adicionar medicamento",
                description = "Leia o código da caixa ou tire uma fotografia.",
                icon = R.drawable.ic_search
            )
        }
        item {
            ComingSoonCard(
                title = "Lembretes",
                description = "Um aviso à hora de cada toma.",
                icon = R.drawable.ic_phone
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MedicacaoViewPreview() {
    ULSPLUSTheme {
        MedicacaoView()
    }
}
