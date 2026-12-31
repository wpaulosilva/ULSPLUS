package upca.example.healthsolutions.ulsplus.ui.noticias

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import upca.example.healthsolutions.ulsplus.Screen
import upca.example.healthsolutions.ulsplus.models.Noticia
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme
import upca.example.healthsolutions.ulsplus.ui.theme.UlsGreen
import upca.example.healthsolutions.ulsplus.ui.theme.UlsTextSecondary
import java.util.Date

@Composable
fun NoticiasView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController()
){
    val viewModel : NoticiasViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.fetchNoticias()
    }

    NoticiasContent(
        modifier = modifier,
        uiState = uiState,
        onNoticia = { noticia ->
            navController.navigate(
                Screen.NoticiaDetail.route.replace("{noticiaId}", noticia.id)
            )
        },
        onTentarOutraVez = { viewModel.fetchNoticias() }
    )
}

@Composable
fun NoticiasContent(
    modifier: Modifier = Modifier,
    uiState: NoticiasViewState = NoticiasViewState(),
    onNoticia: (Noticia) -> Unit = {},
    onTentarOutraVez: () -> Unit = {}
){
    if (uiState.noticias.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            NoticiasEstado(
                uiState = uiState,
                onTentarOutraVez = onTentarOutraVez
            )
        }
    } else {
        LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            uiState.guardadasEm?.let { quando ->
                item {
                    NoticiaErro(
                        texto = textoNoticiasGuardadas(quando),
                        onTentarOutraVez = onTentarOutraVez
                    )
                }
            }
            itemsIndexed(
                items = uiState.noticias
            ) { _, noticia ->
                NoticiaViewRow(
                    noticia = noticia,
                    onClick = { onNoticia(noticia) }
                )
            }
            item {
                Text("Fonte: site da ULS de Barcelos/Esposende",
                    style = MaterialTheme.typography.labelMedium,
                    color = UlsTextSecondary
                )
            }
        }
    }
}

// ROADMAP M2.5: aviso por cima das notícias guardadas
fun textoNoticiasGuardadas(quando : Long) : String {
    val data = java.text.SimpleDateFormat("d/M 'às' HH:mm", java.util.Locale("pt", "PT")).format(java.util.Date(quando))
    return "Estas são as notícias guardadas em $data."
}

// a carregar, erro ou sem notícias (usado na lista e no ecrã Ajuda)
@Composable
fun NoticiasEstado(
    uiState : NoticiasViewState,
    onTentarOutraVez : () -> Unit = {}
){
    when {
        uiState.error != null -> {
            NoticiaErro(
                texto = "Não foi possível abrir as notícias. Veja se tem internet e tente outra vez.",
                onTentarOutraVez = onTentarOutraVez
            )
        }
        uiState.isLoading -> {
            CircularProgressIndicator(
                color = UlsGreen,
                modifier = Modifier.semantics { contentDescription = "A carregar as notícias" }
            )
        }
        else -> {
            Text("Ainda não há notícias.",
                style = MaterialTheme.typography.bodyLarge,
                color = UlsTextSecondary
            )
        }
    }
}

@Composable
fun NoticiaErro(
    texto : String,
    onTentarOutraVez : () -> Unit = {}
){
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(texto,
            style = MaterialTheme.typography.bodyLarge,
            color = UlsTextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
        )
        Button(
            modifier = Modifier.heightIn(min = 56.dp),
            shape = RoundedCornerShape(16.dp),
            onClick = onTentarOutraVez
        ) {
            Text("Tentar outra vez",
                style = MaterialTheme.typography.titleLarge
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun NoticiasViewPreview(){
    ULSPLUSTheme {
        NoticiasContent(
            uiState = NoticiasViewState(
                noticias = listOf(
                    Noticia(
                        id = "1",
                        titulo = "ULSBE reforça apoio próximo à comunidade",
                        imagem = "imagem",
                        publicadaEm = Date()
                    ),
                    Noticia(
                        id = "2",
                        titulo = "Novas sessões para aprender a cuidar melhor da saúde",
                        publicadaEm = Date()
                    )
                )
            )
        )
    }
}
