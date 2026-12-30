package upca.example.healthsolutions.ulsplus.ui.noticias

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import upca.example.healthsolutions.ulsplus.models.Noticia
import upca.example.healthsolutions.ulsplus.toLongDate
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme
import upca.example.healthsolutions.ulsplus.ui.theme.UlsNavSelected
import upca.example.healthsolutions.ulsplus.ui.theme.UlsShadow
import upca.example.healthsolutions.ulsplus.ui.theme.UlsText
import upca.example.healthsolutions.ulsplus.ui.theme.UlsTextSecondary
import java.util.Date

@Composable
fun NoticiaViewRow(
    modifier: Modifier = Modifier,
    noticia : Noticia,
    onClick : () -> Unit = {}
){
    Column(
        modifier = modifier
            .fillMaxWidth()
            .dropShadow(
                shape = RoundedCornerShape(22.dp),
                shadow = Shadow(
                    radius = 22.dp,
                    color = UlsShadow.copy(alpha = 0.08f),
                    offset = DpOffset(0.dp, 8.dp)
                )
            )
            .clip(RoundedCornerShape(22.dp))
            .background(Color.White)
            .clickable(role = Role.Button) { onClick() }
    ) {
        noticia.imagem?.let { imagem ->
            // o título diz o mesmo que a imagem, por isso o TalkBack não a lê
            AsyncImage(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .background(UlsNavSelected),
                model = imagem,
                contentDescription = null,
                contentScale = ContentScale.Crop
            )
        }
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Text(noticia.publicadaEm?.toLongDate() ?: "",
                style = MaterialTheme.typography.bodyMedium,
                color = UlsTextSecondary
            )
            Text(noticia.titulo ?: "",
                style = MaterialTheme.typography.bodyLarge,
                color = UlsText,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun NoticiaViewRowPreview(){
    ULSPLUSTheme {
        NoticiaViewRow(
            noticia = Noticia(
                id = "1",
                titulo = "ULSBE reforça apoio próximo à comunidade",
                imagem = "imagem",
                publicadaEm = Date()
            )
        )
    }
}
