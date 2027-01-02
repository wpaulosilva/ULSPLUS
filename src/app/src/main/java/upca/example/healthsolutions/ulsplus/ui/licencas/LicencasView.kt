package upca.example.healthsolutions.ulsplus.ui.licencas

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import upca.example.healthsolutions.ulsplus.R
import upca.example.healthsolutions.ulsplus.Screen
import upca.example.healthsolutions.ulsplus.models.Licenca
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme
import upca.example.healthsolutions.ulsplus.ui.theme.UlsGreen
import upca.example.healthsolutions.ulsplus.ui.theme.UlsTextSecondary

// ROADMAP M10.3: licenças das bibliotecas e da letra usadas na app
@Composable
fun LicencasView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController()
){
    val viewModel : LicencasViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.fetchLicencas()
    }

    LicencasContent(
        modifier = modifier,
        uiState = uiState,
        onLicenca = { licenca ->
            navController.navigate(
                Screen.LicencaDetail.route.replace("{licencaId}", licenca.id)
            )
        }
    )
}

@Composable
fun LicencasContent(
    modifier: Modifier = Modifier,
    uiState: LicencasViewState = LicencasViewState(),
    onLicenca: (Licenca) -> Unit = {}
){
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 7.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Text("A ULS+ usa programas e uma letra feitos por outras pessoas. Estas são as licenças. " +
                    "Os textos legais estão em inglês.",
                style = MaterialTheme.typography.bodyLarge,
                color = UlsTextSecondary
            )
        }
        if (uiState.isLoading && uiState.licencas.isEmpty()) {
            item {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(
                        color = UlsGreen,
                        modifier = Modifier.semantics { contentDescription = "A carregar as licenças" }
                    )
                }
            }
        }
        if (uiState.error != null) {
            item {
                Text("Não foi possível abrir as licenças.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = UlsTextSecondary
                )
            }
        }
        itemsIndexed(
            items = uiState.licencas
        ) { _, licenca ->
            LicencaViewRow(
                licenca = licenca,
                onClick = { onLicenca(licenca) }
            )
        }
    }
}

@Composable
fun LicencaViewRow(
    licenca : Licenca,
    onClick : () -> Unit = {}
){
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .clickable(role = Role.Button) { onClick() }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(licenca.nome,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.weight(1f)
        )
        Icon(
            painter = painterResource(R.drawable.ic_chevron),
            contentDescription = null,
            tint = UlsGreen,
            modifier = Modifier.size(24.dp)
        )
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun LicencasViewPreview(){
    ULSPLUSTheme {
        LicencasContent(
            uiState = LicencasViewState(
                licencas = listOf(
                    Licenca(id = "nunito", nome = "Letra Nunito"),
                    Licenca(id = "0-46", nome = "Activity Compose")
                )
            )
        )
    }
}
