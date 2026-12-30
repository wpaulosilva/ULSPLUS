package upca.example.healthsolutions.ulsplus.ui.medicamentos

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import upca.example.healthsolutions.ulsplus.R
import upca.example.healthsolutions.ulsplus.models.Medicamento
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme
import upca.example.healthsolutions.ulsplus.ui.theme.UlsGreen
import upca.example.healthsolutions.ulsplus.ui.theme.UlsText
import upca.example.healthsolutions.ulsplus.ui.theme.UlsTextSecondary

@Composable
fun MedicamentoViewRow(
    modifier: Modifier = Modifier,
    resultado : ResultadoPesquisa,
    onClick : () -> Unit = {}
){
    val medicamento = resultado.medicamento
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 84.dp)
            .clip(RoundedCornerShape(21.dp))
            .background(Color.White)
            .border(2.dp, Color(0xFFD7E7DF), RoundedCornerShape(21.dp))
            .clickable(role = Role.Button) { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .background(Color(0xFFE1F1E5), RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_pill),
                contentDescription = null,
                tint = UlsGreen,
                modifier = Modifier.size(28.dp)
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(nomeComDosagem(medicamento),
                style = MaterialTheme.typography.titleLarge
            )
            if (medicamento.substanciasAtivas.isNotEmpty()) {
                Text(medicamento.substanciasAtivas.joinToString(" + "),
                    style = MaterialTheme.typography.bodyLarge,
                    color = UlsText
                )
            }
            val detalhe = listOfNotNull(
                medicamento.forma,
                medicamento.laboratorio.takeIf { resultado.mostrarLaboratorio }
            ).joinToString(" · ")
            if (detalhe.isNotEmpty()) {
                Text(detalhe,
                    style = MaterialTheme.typography.bodyMedium,
                    color = UlsTextSecondary
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MedicamentoViewRowPreview(){
    ULSPLUSTheme {
        MedicamentoViewRow(
            resultado = ResultadoPesquisa(
                Medicamento(
                    nome = "Medicamento A",
                    dosagem = "500 mg",
                    forma = "Comprimido",
                    substanciasAtivas = listOf("Substância X")
                )
            )
        )
    }
}
