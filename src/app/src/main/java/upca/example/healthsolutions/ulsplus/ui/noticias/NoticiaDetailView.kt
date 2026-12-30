package upca.example.healthsolutions.ulsplus.ui.noticias

import android.speech.tts.TextToSpeech
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil3.compose.AsyncImage
import upca.example.healthsolutions.ulsplus.R
import upca.example.healthsolutions.ulsplus.models.Noticia
import upca.example.healthsolutions.ulsplus.toLongDate
import upca.example.healthsolutions.ulsplus.ui.components.MyLinkRow
import upca.example.healthsolutions.ulsplus.ui.components.abrirLink
import upca.example.healthsolutions.ulsplus.ui.components.rememberSpeaker
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme
import upca.example.healthsolutions.ulsplus.ui.theme.UlsGreen
import upca.example.healthsolutions.ulsplus.ui.theme.UlsGreenDark
import upca.example.healthsolutions.ulsplus.ui.theme.UlsNavSelected
import upca.example.healthsolutions.ulsplus.ui.theme.UlsText
import upca.example.healthsolutions.ulsplus.ui.theme.UlsTextSecondary
import java.util.Date

@Composable
fun NoticiaDetailView(
    modifier: Modifier = Modifier,
    noticiaId : String
){
    val viewModel : NoticiaDetailViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val speaker = rememberSpeaker()

    LaunchedEffect(noticiaId) {
        viewModel.fetchNoticia(noticiaId)
    }

    NoticiaDetailContent(
        modifier = modifier,
        uiState = uiState,
        onOuvir = { noticia ->
            // o Android não lê textos acima deste tamanho
            speaker.speak("${noticia.titulo}. ${noticia.texto}".take(TextToSpeech.getMaxSpeechInputLength() - 1))
        },
        onAbrir = { abrirLink(context, it) },
        onTentarOutraVez = { viewModel.fetchNoticia(noticiaId) }
    )
}

@Composable
fun NoticiaDetailContent(
    modifier: Modifier = Modifier,
    uiState: NoticiaDetailViewState = NoticiaDetailViewState(),
    onOuvir: (Noticia) -> Unit = {},
    onAbrir: (String) -> Unit = {},
    onTentarOutraVez: () -> Unit = {}
){
    val noticia = uiState.noticia
    if (noticia == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            if (uiState.error != null) {
                NoticiaErro(
                    texto = "Não foi possível abrir a notícia. Veja se tem internet e tente outra vez.",
                    onTentarOutraVez = onTentarOutraVez
                )
            } else if (uiState.isLoading) {
                CircularProgressIndicator(
                    color = UlsGreen,
                    modifier = Modifier.semantics { contentDescription = "A carregar a notícia" }
                )
            }
        }
    } else {
        Column(
            modifier = modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 16.dp, bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            noticia.imagem?.let { imagem ->
                AsyncImage(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(UlsNavSelected),
                    model = imagem,
                    contentDescription = null,
                    contentScale = ContentScale.Crop
                )
            }
            Text(noticia.publicadaEm?.toLongDate() ?: "",
                style = MaterialTheme.typography.bodyMedium,
                color = UlsTextSecondary
            )
            Text(noticia.titulo ?: "",
                style = MaterialTheme.typography.headlineMedium
            )
            OutlinedButton(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(2.dp, UlsGreen),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color.White,
                    contentColor = UlsGreenDark
                ),
                onClick = { onOuvir(noticia) }
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_speaker),
                    contentDescription = null,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Ouvir",
                    style = MaterialTheme.typography.titleLarge
                )
            }
            Text(noticia.texto ?: "",
                style = MaterialTheme.typography.bodyLarge,
                color = UlsText
            )
            noticia.link?.let { link ->
                MyLinkRow(
                    titulo = "Ver no site da ULSBE",
                    subtitulo = "Fonte: ULS de Barcelos/Esposende",
                    onClick = { onAbrir(link) }
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun NoticiaDetailViewPreview(){
    ULSPLUSTheme {
        NoticiaDetailContent(
            uiState = NoticiaDetailViewState(
                noticia = Noticia(
                    id = "1",
                    titulo = "ULSBE reforça apoio próximo à comunidade",
                    texto = "Texto da notícia.",
                    imagem = "imagem",
                    link = "https://www.ulsbe.min-saude.pt/",
                    publicadaEm = Date()
                )
            )
        )
    }
}
