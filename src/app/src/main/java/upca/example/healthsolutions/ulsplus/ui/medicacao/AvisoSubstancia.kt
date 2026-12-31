package upca.example.healthsolutions.ulsplus.ui.medicacao

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import upca.example.healthsolutions.ulsplus.R
import upca.example.healthsolutions.ulsplus.ui.components.letraGrande
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme
import upca.example.healthsolutions.ulsplus.ui.theme.UlsGreen
import upca.example.healthsolutions.ulsplus.ui.theme.UlsGreenDark
import upca.example.healthsolutions.ulsplus.ui.theme.UlsRed
import upca.example.healthsolutions.ulsplus.ui.theme.UlsTextSecondary

private val FundoAviso = Color(0xFFFFE1DA)
private val TextoAviso = Color(0xFF8A2415)

// fiz o aviso de substância repetida igual ao do Figma
@Composable
fun AvisoSubstanciaDialog(
    texto : String,
    onOuvir : (String) -> Unit = {},
    onCancelar : () -> Unit = {},
    onContinuar : (() -> Unit)? = null
){
    Dialog(onDismissRequest = onCancelar) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White, RoundedCornerShape(28.dp))
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier.size(72.dp).background(FundoAviso, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(painter = painterResource(R.drawable.ic_warning), contentDescription = null,
                    tint = UlsRed, modifier = Modifier.size(38.dp))
            }
            Text("Atenção!\nMesma substância",
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center
            )
            Text(texto,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                textAlign = TextAlign.Center
            )
            Text(CONSELHO_SUBSTANCIA,
                style = MaterialTheme.typography.bodyLarge,
                color = UlsTextSecondary,
                textAlign = TextAlign.Center
            )
            BotaoAviso(
                modifier = Modifier.fillMaxWidth(),
                texto = "Ouvir o aviso",
                icon = R.drawable.ic_speaker,
                onClick = { onOuvir("Atenção! $texto $CONSELHO_SUBSTANCIA") }
            )
            if (onContinuar == null) {
                BotaoAviso(modifier = Modifier.fillMaxWidth(), texto = "Fechar", onClick = onCancelar)
            } else if (letraGrande()) {
                BotaoAviso(modifier = Modifier.fillMaxWidth(), texto = "Cancelar", onClick = onCancelar)
                BotaoContinuar(modifier = Modifier.fillMaxWidth(), onClick = onContinuar)
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BotaoAviso(modifier = Modifier.weight(1f), texto = "Cancelar", onClick = onCancelar)
                    BotaoContinuar(modifier = Modifier.weight(1f), onClick = onContinuar)
                }
            }
        }
    }
}

@Composable
private fun BotaoAviso(
    modifier : Modifier = Modifier,
    texto : String,
    icon : Int? = null,
    onClick : () -> Unit
){
    OutlinedButton(
        modifier = modifier.heightIn(min = 56.dp),
        shape = RoundedCornerShape(17.dp),
        border = BorderStroke(2.dp, UlsGreen),
        colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White, contentColor = UlsGreenDark),
        onClick = onClick
    ) {
        icon?.let {
            Icon(painter = painterResource(it), contentDescription = null, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(texto, style = MaterialTheme.typography.titleMedium, color = UlsGreenDark)
    }
}

@Composable
private fun BotaoContinuar(
    modifier : Modifier = Modifier,
    onClick : () -> Unit
){
    Button(
        modifier = modifier.heightIn(min = 56.dp),
        shape = RoundedCornerShape(17.dp),
        colors = ButtonDefaults.buttonColors(containerColor = UlsGreen, contentColor = Color.White),
        onClick = onClick
    ) {
        Text("Continuar", style = MaterialTheme.typography.titleMedium, color = Color.White)
    }
}

// aviso no topo da lista
@Composable
fun AvisoSubstanciaCard(
    texto : String,
    onClick : () -> Unit = {}
){
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 72.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(FundoAviso)
            .border(2.dp, UlsRed, RoundedCornerShape(22.dp))
            .clickable(role = Role.Button, onClickLabel = "ver o aviso") { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(painter = painterResource(R.drawable.ic_warning), contentDescription = null,
            tint = TextoAviso, modifier = Modifier.size(28.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Text(texto,
            style = MaterialTheme.typography.titleMedium,
            color = TextoAviso,
            modifier = Modifier.weight(1f)
        )
        Icon(painter = painterResource(R.drawable.ic_chevron), contentDescription = null,
            tint = UlsRed, modifier = Modifier.size(24.dp))
    }
}

@Composable
fun EtiquetaSubstancia(
    texto : String
){
    Row(
        modifier = Modifier.padding(top = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(painter = painterResource(R.drawable.ic_warning), contentDescription = null,
            tint = UlsRed, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(5.dp))
        Text(texto,
            style = MaterialTheme.typography.titleMedium,
            color = UlsRed,
            modifier = Modifier.semantics { contentDescription = "Substância repetida: $texto" }
        )
    }
}

@Preview(showBackground = true, widthDp = 393)
@Composable
fun AvisoSubstanciaPreview(){
    ULSPLUSTheme {
        Column {
            AvisoSubstanciaCard(texto = "Atenção: 2 medicamentos têm a mesma substância")
            EtiquetaSubstancia(texto = "Paracetamol")
        }
    }
}
