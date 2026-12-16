package upca.example.healthsolutions.ulsplus.ui.aprender

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import upca.example.healthsolutions.ulsplus.R
import upca.example.healthsolutions.ulsplus.ui.components.ComingSoonCard
import upca.example.healthsolutions.ulsplus.ui.components.UlsShape
import upca.example.healthsolutions.ulsplus.ui.profile.ProfileViewModel
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme
import upca.example.healthsolutions.ulsplus.ui.theme.UlsGreen
import upca.example.healthsolutions.ulsplus.ui.theme.UlsLilac
import upca.example.healthsolutions.ulsplus.ui.theme.UlsTextSecondary
import upca.example.healthsolutions.ulsplus.ui.theme.UlsYellow

// Separador 4: aprendizagem interativa, quizzes, desafios e pontos (RF14, RF15, RF24, RF25)
@Composable
fun AprenderView(modifier: Modifier = Modifier) {
    val viewModel: ProfileViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
    ) {
        item {
            // Os pontos vêm do documento do utente no Firestore
            Card(
                shape = UlsShape,
                colors = CardDefaults.cardColors(containerColor = UlsYellow),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.padding(20.dp)
                ) {
                    Icon(
                        painterResource(R.drawable.ic_star),
                        contentDescription = null,
                        tint = UlsGreen,
                        modifier = Modifier.size(40.dp)
                    )
                    Column {
                        Text("Os seus pontos", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "${uiState.utente?.pontos ?: 0}",
                            style = MaterialTheme.typography.headlineLarge,
                            color = UlsGreen
                        )
                    }
                }
            }
        }
        item {
            Text(
                "Aprenda e ganhe pontos.",
                style = MaterialTheme.typography.bodyLarge,
                color = UlsTextSecondary
            )
        }
        item {
            ComingSoonCard(
                title = "Quizzes",
                description = "Perguntas sobre segurança e medicação.",
                icon = R.drawable.ic_book
            )
        }
        item {
            ComingSoonCard(
                title = "Desafios",
                description = "Desafios teóricos e práticos.",
                icon = R.drawable.ic_shield
            )
        }
        item {
            ComingSoonCard(
                title = "Prémios",
                description = "Troque os pontos por prémios dos parceiros.",
                icon = R.drawable.ic_star,
                containerColor = UlsLilac
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AprenderViewPreview() {
    ULSPLUSTheme {
        AprenderView()
    }
}
