package upca.example.healthsolutions.ulsplus.ui.register

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import upca.example.healthsolutions.ulsplus.ui.components.UlsPasswordField
import upca.example.healthsolutions.ulsplus.ui.components.UlsPrimaryButton
import upca.example.healthsolutions.ulsplus.ui.components.UlsScreenHeader
import upca.example.healthsolutions.ulsplus.ui.components.UlsTextField
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme
import upca.example.healthsolutions.ulsplus.ui.theme.UlsRed
import upca.example.healthsolutions.ulsplus.ui.theme.UlsTextSecondary

@Composable
fun RegisterView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController(),
    onRegisterSuccess: () -> Unit = {}
) {
    val viewModel: RegisterViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()

    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
    ) {
        UlsScreenHeader(
            title = "Criar conta",
            onBack = { navController.popBackStack() }
        )
        UlsTextField(
            label = "Nome completo",
            value = uiState.nome,
            onValueChange = { viewModel.updateNome(it) },
            placeholder = "Escreva o seu nome"
        )
        UlsTextField(
            label = "Data de nascimento",
            value = uiState.dataNascimento,
            onValueChange = { viewModel.updateDataNascimento(it) },
            placeholder = "dd/mm/aaaa",
            keyboardType = KeyboardType.Number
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
            placeholder = "Crie uma palavra-passe"
        )
        uiState.error?.let {
            Text(it, color = UlsRed, style = MaterialTheme.typography.bodyLarge)
        }
        Spacer(Modifier.height(4.dp))
        UlsPrimaryButton(
            text = "Criar conta",
            isLoading = uiState.isLoading,
            onClick = { viewModel.register(onSuccess = onRegisterSuccess) }
        )
        Text(
            "Os seus dados são só seus.",
            style = MaterialTheme.typography.bodyLarge,
            color = UlsTextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp)
        )
    }
}

@Preview(showBackground = true, heightDp = 900)
@Composable
fun RegisterViewPreview() {
    ULSPLUSTheme {
        RegisterView()
    }
}
