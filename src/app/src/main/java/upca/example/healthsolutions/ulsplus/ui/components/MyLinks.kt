package upca.example.healthsolutions.ulsplus.ui.components

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.widget.Toast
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
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import upca.example.healthsolutions.ulsplus.R
import upca.example.healthsolutions.ulsplus.ui.theme.UlsGreen

// abre o marcador com o número já escrito; o utente é que carrega em ligar
fun ligar(context: Context, numero: String) {
    val intent = Intent(Intent.ACTION_DIAL, "tel:${numero.filter { it.isDigit() || it == '+' }}".toUri())
    try {
        context.startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        // tablets sem telefone
        Toast.makeText(context, "Este aparelho não faz chamadas. Ligue para $numero.", Toast.LENGTH_LONG).show()
    }
}

// abre um site ou um PDF no navegador do telemóvel
fun abrirLink(context: Context, url: String) {
    // ROADMAP M3.2/M5.4: os guias e sites precisam de internet; avisa em vez de abrir uma página de erro
    if (!temInternet(context)) {
        Toast.makeText(context, "Sem internet não é possível abrir. Tente quando tiver rede.", Toast.LENGTH_LONG).show()
        return
    }
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(context, "Não há nenhuma aplicação para abrir esta ligação.", Toast.LENGTH_LONG).show()
    }
}

// linha branca com ícone, título, subtítulo e seta (ex.: «Ver cartões», «Guia da ULSBE»)
@Composable
fun MyLinkRow(
    modifier: Modifier = Modifier,
    titulo : String,
    subtitulo : String,
    icon : Int = R.drawable.ic_book,
    onClick : () -> Unit = {}
){
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 76.dp)
            .clip(RoundedCornerShape(21.dp))
            .background(Color.White)
            .border(2.dp, Color(0xFFC8DDD0), RoundedCornerShape(21.dp))
            .clickable(role = Role.Button) { onClick() }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .background(Color(0xFFE1F1E5), RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                tint = UlsGreen,
                modifier = Modifier.size(30.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(titulo,
                style = MaterialTheme.typography.titleLarge
            )
            Text(subtitulo,
                style = MaterialTheme.typography.bodyLarge,
                color = Color(0xFF4B6758)
            )
        }
        Icon(
            painter = painterResource(R.drawable.ic_chevron),
            contentDescription = null,
            tint = UlsGreen,
            modifier = Modifier.size(26.dp)
        )
    }
}
