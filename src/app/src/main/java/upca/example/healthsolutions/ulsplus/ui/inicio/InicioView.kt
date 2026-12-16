package upca.example.healthsolutions.ulsplus.ui.inicio

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import upca.example.healthsolutions.ulsplus.R
import upca.example.healthsolutions.ulsplus.ui.components.ComingSoonCard
import upca.example.healthsolutions.ulsplus.ui.components.UlsShape
import upca.example.healthsolutions.ulsplus.ui.profile.ProfileViewModel
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme
import upca.example.healthsolutions.ulsplus.ui.theme.UlsBorder
import upca.example.healthsolutions.ulsplus.ui.theme.UlsGreen
import upca.example.healthsolutions.ulsplus.ui.theme.UlsRed
import upca.example.healthsolutions.ulsplus.ui.theme.UlsTextSecondary

// Linha SNS 24
private const val HELP_PHONE = "808242424"

// Separador 1: dúvidas (perguntas e respostas com pesquisa) e notícias da ULS
@Composable
fun InicioView(modifier: Modifier = Modifier) {
    val viewModel: ProfileViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    var search by rememberSaveable { mutableStateOf("") }

    val firstName = uiState.utente?.nome?.substringBefore(' ')

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
    ) {
        item {
            Text(
                if (firstName.isNullOrBlank()) "Olá!" else "Olá, $firstName!",
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                "Tem alguma dúvida? Procure aqui.",
                style = MaterialTheme.typography.bodyLarge,
                color = UlsTextSecondary
            )
        }
        item {
            // RF23: pesquisa de tópicos (a ligar ao Firestore quando houver conteúdos)
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Pesquisar uma dúvida", color = UlsTextSecondary) },
                leadingIcon = {
                    Icon(painterResource(R.drawable.ic_search), contentDescription = null)
                },
                singleLine = true,
                shape = UlsShape,
                textStyle = MaterialTheme.typography.bodyLarge,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = UlsGreen,
                    unfocusedBorderColor = UlsBorder,
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            ComingSoonCard(
                title = "Dúvidas frequentes",
                description = "Perguntas e respostas sobre consultas, exames e a ULS.",
                icon = R.drawable.ic_search
            )
        }
        item {
            ComingSoonCard(
                title = "Notícias da ULS",
                description = "As notícias mais recentes da ULSBE.",
                icon = R.drawable.ic_book
            )
        }
        item {
            // "Preciso de ajuda" sempre à vista (relatório, 4.4)
            Button(
                onClick = {
                    val intent = Intent(Intent.ACTION_DIAL, "tel:$HELP_PHONE".toUri())
                    context.startActivity(intent)
                },
                shape = UlsShape,
                colors = ButtonDefaults.buttonColors(containerColor = UlsRed),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
            ) {
                Icon(
                    painterResource(R.drawable.ic_phone),
                    contentDescription = null,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(Modifier.size(12.dp))
                Text("Preciso de ajuda", style = MaterialTheme.typography.labelLarge)
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun InicioViewPreview() {
    ULSPLUSTheme {
        InicioView()
    }
}
