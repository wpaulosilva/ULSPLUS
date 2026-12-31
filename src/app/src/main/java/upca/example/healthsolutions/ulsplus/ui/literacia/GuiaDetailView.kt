package upca.example.healthsolutions.ulsplus.ui.literacia

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import upca.example.healthsolutions.ulsplus.ui.components.MyFonte
import upca.example.healthsolutions.ulsplus.ui.components.MyLinkRow
import upca.example.healthsolutions.ulsplus.ui.components.abrirLink
import upca.example.healthsolutions.ulsplus.ui.components.rememberSpeaker
import upca.example.healthsolutions.ulsplus.ui.seguranca.OuvirButton
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme
import upca.example.healthsolutions.ulsplus.ui.theme.UlsCardBorder
import upca.example.healthsolutions.ulsplus.ui.theme.UlsText
import upca.example.healthsolutions.ulsplus.ui.theme.UlsTextSecondary

// ROADMAP M3.2: um capítulo do e-book para ler ou ouvir na app
@Composable
fun GuiaDetailView(
    modifier: Modifier = Modifier,
    guiaId : String
){
    val context = LocalContext.current
    val speaker = rememberSpeaker()
    val guia = guiaLiteracia(guiaId)

    GuiaDetailContent(
        modifier = modifier,
        guia = guia,
        onOuvir = { speaker.speak(textoParaOuvir(guia)) },
        onAbrir = { abrirLink(context, it) }
    )
}

@Composable
fun GuiaDetailContent(
    modifier: Modifier = Modifier,
    guia : GuiaLiteracia,
    onOuvir: () -> Unit = {},
    onAbrir: (String) -> Unit = {}
){
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp)
            .padding(top = 7.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ){
        Text(guia.titulo,
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.semantics { heading() }
        )
        Text(guia.resumo,
            style = MaterialTheme.typography.bodyLarge,
            color = UlsTextSecondary
        )
        OuvirButton(onClick = onOuvir)

        partesDoGuia(guia.id).forEach { parte ->
            ParteGuiaCard(parte = parte)
        }

        MyLinkRow(
            titulo = "Abrir o PDF",
            subtitulo = "Documento PDF · ULSBE",
            onClick = { onAbrir(guia.pdf) }
        )
        MyFonte(texto = textoFonte(guia))
        MyFonte(texto = AVISO_RESUMO)
    }
}

@Composable
fun ParteGuiaCard(
    parte : ParteGuia
){
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(22.dp))
            .border(2.dp, UlsCardBorder, RoundedCornerShape(22.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(parte.titulo,
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.semantics { heading() }
        )
        parte.frases.forEach { frase ->
            Text(frase,
                style = MaterialTheme.typography.bodyLarge,
                color = UlsText
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun GuiaDetailViewPreview(){
    ULSPLUSTheme {
        GuiaDetailContent(guia = guiaLiteracia("primeiros-socorros"))
    }
}
