package upca.example.healthsolutions.ulsplus.ui.login

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import upca.example.healthsolutions.ulsplus.Screen
import upca.example.healthsolutions.ulsplus.ui.components.UlsPasswordField
import upca.example.healthsolutions.ulsplus.ui.components.UlsPrimaryButton
import upca.example.healthsolutions.ulsplus.ui.components.UlsScreenHeader
import upca.example.healthsolutions.ulsplus.ui.components.UlsTextField
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme
import upca.example.healthsolutions.ulsplus.ui.theme.UlsGreen
import upca.example.healthsolutions.ulsplus.ui.theme.UlsRed

@Composable
fun LoginView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController(),
    onLoginSuccess: () -> Unit = {}
) {
    val viewModel: LoginViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()
    var showForgotDialog by rememberSaveable { mutableStateOf(false) }

    Column(
        verticalArrangement = Arrangement.spacedBy(20.dp),
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
    ) {
        UlsScreenHeader(
            title = "Entrar na conta",
            onBack = { navController.popBackStack() }
        )
        UlsTextField(
            label = "Número de telemóvel",
            value = uiState.phone,
            onValueChange = { viewModel.updatePhone(it) },
            placeholder = "900 000 000",
            keyboardType = KeyboardType.Phone
        )
        UlsPasswordField(
            label = "Palavra-passe",
            value = uiState.password,
            onValueChange = { viewModel.updatePassword(it) },
            placeholder = "Escreva a palavra-passe"
        )
        uiState.error?.let {
            Text(it, color = UlsRed, style = MaterialTheme.typography.bodyLarge)
        }
        UlsPrimaryButton(
            text = "Entrar",
            isLoading = uiState.isLoading,
            onClick = { viewModel.login(onSuccess = onLoginSuccess) }
        )
        Spacer(Modifier.height(4.dp))
        Text(
            "Esqueci-me da palavra-passe",
            style = MaterialTheme.typography.titleMedium,
            textDecoration = TextDecoration.Underline,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .clickable { showForgotDialog = true }
                .padding(8.dp)
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text("Ainda não tem conta? ", style = MaterialTheme.typography.bodyLarge)
            Text(
                "Criar conta",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                color = UlsGreen,
                textDecoration = TextDecoration.Underline,
                modifier = Modifier
                    .clickable {
                        navController.navigate(Screen.Register.route) {
                            popUpTo(Screen.Welcome.route)
                        }
                    }
                    .padding(vertical = 8.dp)
            )
        }
    }

    // TODO: recuperar a palavra-passe. Como a conta usa o número de telemóvel
    // (e não um email real), a recuperação tem de ser feita por SMS ou pela ULS.
    if (showForgotDialog) {
        AlertDialog(
            onDismissRequest = { showForgotDialog = false },
            confirmButton = {
                TextButton(onClick = { showForgotDialog = false }) { Text("Percebi") }
            },
            title = { Text("Esqueceu-se da palavra-passe?") },
            text = {
                Text(
                    "Por agora, peça ajuda no balcão da sua unidade de saúde. " +
                        "Em breve vai poder recuperá-la aqui.",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun LoginViewPreview() {
    ULSPLUSTheme {
        LoginView()
    }
}
