package upca.example.healthsolutions.ulsplus.ui.perfil

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import upca.example.healthsolutions.ulsplus.R
import upca.example.healthsolutions.ulsplus.Screen
import upca.example.healthsolutions.ulsplus.ui.components.MyLinkRow
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme
import upca.example.healthsolutions.ulsplus.ui.theme.UlsCardBorder
import upca.example.healthsolutions.ulsplus.ui.theme.UlsGreen
import upca.example.healthsolutions.ulsplus.ui.theme.UlsGreenAvatar
import upca.example.healthsolutions.ulsplus.ui.theme.UlsRed
import upca.example.healthsolutions.ulsplus.ui.theme.UlsTextSecondary

@Composable
fun PerfilView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController()
){
    val viewModel : PerfilViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.fetchPerfil()
    }

    // depois de sair, volta ao ecrã inicial e apaga o histórico (não se pode voltar atrás)
    LaunchedEffect(uiState.saiu) {
        if (uiState.saiu) {
            navController.navigate(Screen.Welcome.route) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    PerfilContent(
        modifier = modifier,
        uiState = uiState,
        onContactos = { navController.navigate(Screen.Contactos.route) },
        onCuidadores = { navController.navigate(Screen.Cuidadores.route) },
        onSair = { viewModel.pedirSair() },
        onConfirmarSair = { viewModel.sair() },
        onCancelarSair = { viewModel.cancelarSair() }
    )
}

@Composable
fun PerfilContent(
    modifier: Modifier = Modifier,
    uiState : PerfilViewState = PerfilViewState(),
    onContactos: () -> Unit = {},
    onCuidadores: () -> Unit = {},
    onSair: () -> Unit = {},
    onConfirmarSair: () -> Unit = {},
    onCancelarSair: () -> Unit = {}
){
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp)
            .padding(top = 7.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ){
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White, RoundedCornerShape(22.dp))
                .border(2.dp, UlsCardBorder, RoundedCornerShape(22.dp))
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .background(UlsGreenAvatar, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_avatar),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(52.dp)
                )
            }
            if (uiState.isLoading) {
                CircularProgressIndicator(
                    color = UlsGreen,
                    modifier = Modifier
                        .padding(top = 14.dp)
                        .size(32.dp)
                )
            } else {
                Text(uiState.nome?.takeIf { it.isNotBlank() } ?: "Utente",
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 12.dp)
                )
            }
            uiState.email?.let {
                Text(it,
                    style = MaterialTheme.typography.bodyLarge,
                    color = UlsTextSecondary,
                    textAlign = TextAlign.Center
                )
            }
            uiState.error?.let {
                Text(it,
                    style = MaterialTheme.typography.bodyLarge,
                    color = UlsRed,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }

        MyLinkRow(
            titulo = "Contactos úteis",
            subtitulo = "112, SNS 24 e ULSBE",
            icon = R.drawable.ic_phone,
            onClick = onContactos
        )
        MyLinkRow(
            modifier = Modifier.padding(top = 12.dp),
            titulo = "Os meus cuidadores",
            subtitulo = "Pessoas que o ajudam",
            icon = R.drawable.ic_heart,
            onClick = onCuidadores
        )

        OutlinedButton(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 60.dp),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(2.dp, UlsRed),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = Color.White,
                contentColor = UlsRed
            ),
            onClick = onSair
        ) {
            Text("Sair da conta",
                style = MaterialTheme.typography.titleLarge,
                color = UlsRed
            )
        }
    }

    if (uiState.confirmarSair) {
        AlertDialog(
            onDismissRequest = onCancelarSair,
            title = { Text("Sair da conta?", style = MaterialTheme.typography.titleLarge) },
            text = { Text("Para voltar a entrar vai precisar do seu email e da palavra-passe.",
                style = MaterialTheme.typography.bodyLarge) },
            confirmButton = {
                TextButton(onClick = onConfirmarSair) {
                    Text("Sair", style = MaterialTheme.typography.titleMedium, color = UlsRed)
                }
            },
            dismissButton = {
                TextButton(onClick = onCancelarSair) {
                    Text("Cancelar", style = MaterialTheme.typography.titleMedium, color = UlsGreen)
                }
            }
        )
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun PerfilViewPreview(){
    ULSPLUSTheme {
        PerfilContent(uiState = PerfilViewState(nome = "Maria", email = "maria@exemplo.pt"))
    }
}
