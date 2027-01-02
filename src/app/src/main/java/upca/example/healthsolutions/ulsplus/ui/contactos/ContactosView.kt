package upca.example.healthsolutions.ulsplus.ui.contactos

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import upca.example.healthsolutions.ulsplus.R
import upca.example.healthsolutions.ulsplus.ui.components.MyLinkRow
import upca.example.healthsolutions.ulsplus.ui.components.abrirLink
import upca.example.healthsolutions.ulsplus.ui.components.ligar
import upca.example.healthsolutions.ulsplus.ui.components.rememberSpeaker
import upca.example.healthsolutions.ulsplus.ui.seguranca.OuvirButton
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme
import upca.example.healthsolutions.ulsplus.ui.theme.UlsCardBorder
import upca.example.healthsolutions.ulsplus.ui.theme.UlsGreenDark
import upca.example.healthsolutions.ulsplus.ui.theme.UlsRed
import upca.example.healthsolutions.ulsplus.ui.theme.UlsTextSecondary

@Composable
fun ContactosView(
    modifier: Modifier = Modifier
){
    val context = LocalContext.current
    // ROADMAP M1.4: «Ouvir»
    val speaker = rememberSpeaker()

    ContactosContent(
        modifier = modifier,
        onLigar = { ligar(context, it.numero) },
        onOuvir = { speaker.speak(textoOuvirContactos()) },
        onFonte = { abrirLink(context, FONTE_CONTACTOS_ULSBE) }
    )
}

@Composable
fun ContactosContent(
    modifier: Modifier = Modifier,
    onLigar: (Contacto) -> Unit = {},
    onOuvir: () -> Unit = {},
    onFonte: () -> Unit = {}
){
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp)
            .padding(top = 7.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ){
        Text(TEXTO_CONTACTOS,
            style = MaterialTheme.typography.bodyLarge,
            color = UlsTextSecondary
        )
        OuvirButton(onClick = onOuvir)
        contactos.forEach { contacto ->
            ContactoCard(
                contacto = contacto,
                onLigar = { onLigar(contacto) }
            )
        }
        MyLinkRow(
            titulo = "Ver no site da ULSBE",
            subtitulo = "Contactos gerais",
            onClick = onFonte
        )
    }
}

@Composable
fun ContactoCard(
    contacto : Contacto,
    onLigar : () -> Unit = {}
){
    val cor = if (contacto.emergencia) UlsRed else UlsGreenDark
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(22.dp))
            .border(2.dp, if (contacto.emergencia) Color(0xFFF3C6B8) else UlsCardBorder, RoundedCornerShape(22.dp))
            .padding(16.dp)
    ) {
        Text(contacto.nome,
            style = MaterialTheme.typography.titleLarge,
            color = if (contacto.emergencia) UlsRed else Color.Unspecified
        )
        Text(contacto.quando,
            style = MaterialTheme.typography.bodyLarge,
            color = UlsTextSecondary,
            modifier = Modifier.padding(top = 4.dp)
        )
        Text(contacto.horario,
            style = MaterialTheme.typography.bodyMedium,
            color = UlsTextSecondary,
            modifier = Modifier.padding(top = 6.dp)
        )
        contacto.morada?.let {
            Text("Morada: $it",
                style = MaterialTheme.typography.bodyMedium,
                color = UlsTextSecondary,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
        Row(
            modifier = Modifier
                .padding(top = 12.dp)
                .fillMaxWidth()
                .heightIn(min = 60.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(if (contacto.emergencia) UlsRed else Color(0xFFE5F2E8))
                .clickable(role = Role.Button) { onLigar() }
                .semantics(mergeDescendants = true) { contentDescription = "Ligar para ${contacto.nome}, ${contacto.numero}" },
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_phone),
                contentDescription = null,
                tint = if (contacto.emergencia) Color.White else cor,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text("Ligar ${contacto.numero}",
                style = MaterialTheme.typography.titleLarge,
                color = if (contacto.emergencia) Color.White else cor
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun ContactosViewPreview(){
    ULSPLUSTheme {
        ContactosContent()
    }
}
