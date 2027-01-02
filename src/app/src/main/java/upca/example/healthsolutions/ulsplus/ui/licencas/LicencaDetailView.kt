package upca.example.healthsolutions.ulsplus.ui.licencas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import upca.example.healthsolutions.ulsplus.models.Licenca
import upca.example.healthsolutions.ulsplus.ui.components.MyLinkRow
import upca.example.healthsolutions.ulsplus.ui.components.abrirLink
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme
import upca.example.healthsolutions.ulsplus.ui.theme.UlsGreen
import upca.example.healthsolutions.ulsplus.ui.theme.UlsText
import upca.example.healthsolutions.ulsplus.ui.theme.UlsTextSecondary

@Composable
fun LicencaDetailView(
    modifier: Modifier = Modifier,
    licencaId : String
){
    val viewModel : LicencaDetailViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(licencaId) {
        viewModel.fetchLicenca(licencaId)
    }

    LicencaDetailContent(
        modifier = modifier,
        uiState = uiState,
        onAbrir = { abrirLink(context, it) }
    )
}

// muitas bibliotecas só indicam o endereço da licença, em vez do texto
fun linkDaLicenca(texto : String) : String? =
    texto.trim().takeIf { Regex("^https?://[^ \\s]+$").matches(it) }

// os textos são compridos: cada parágrafo é um item, para o ecrã não ficar lento
fun paragrafosDaLicenca(texto : String) : List<String> =
    texto.replace("\r\n", "\n").split(Regex("\n[ \t]*\n")).map { it.trim() }.filter { it.isNotEmpty() }

@Composable
fun LicencaDetailContent(
    modifier: Modifier = Modifier,
    uiState: LicencaDetailViewState = LicencaDetailViewState(),
    onAbrir: (String) -> Unit = {}
){
    val texto = uiState.licenca?.texto
    if (texto == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            if (uiState.error != null) {
                Text("Não foi possível abrir a licença.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = UlsTextSecondary
                )
            } else if (uiState.isLoading) {
                CircularProgressIndicator(
                    color = UlsGreen,
                    modifier = Modifier.semantics { contentDescription = "A carregar a licença" }
                )
            }
        }
    } else {
        val link = linkDaLicenca(texto)
        LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (link != null) {
                item {
                    MyLinkRow(
                        titulo = "Ver a licença",
                        subtitulo = link,
                        onClick = { onAbrir(link) }
                    )
                }
            } else {
                itemsIndexed(
                    items = paragrafosDaLicenca(texto)
                ) { _, paragrafo ->
                    Text(paragrafo,
                        style = MaterialTheme.typography.bodyLarge,
                        color = UlsText
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun LicencaDetailViewPreview(){
    ULSPLUSTheme {
        LicencaDetailContent(
            uiState = LicencaDetailViewState(
                licenca = Licenca(id = "0-46", texto = "https://www.apache.org/licenses/LICENSE-2.0.txt")
            )
        )
    }
}
