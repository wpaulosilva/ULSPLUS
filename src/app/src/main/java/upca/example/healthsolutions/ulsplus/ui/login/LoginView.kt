package upca.example.healthsolutions.ulsplus.ui.login

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import upca.example.healthsolutions.ulsplus.Screen
import upca.example.healthsolutions.ulsplus.ui.components.MyTextField
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme
import upca.example.healthsolutions.ulsplus.ui.theme.UlsGreen
import upca.example.healthsolutions.ulsplus.ui.theme.UlsLoginBackground
import upca.example.healthsolutions.ulsplus.ui.theme.UlsRed
import upca.example.healthsolutions.ulsplus.ui.theme.UlsText

@Composable
fun LoginView (
    modifier: Modifier = Modifier,
    navController : NavController = rememberNavController()
){

    val viewModel : LoginViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()

    val focusManager = LocalFocusManager.current
    val entrar = {
        viewModel.login {
            navController.navigate(Screen.Inicio.route) {
                popUpTo(Screen.Welcome.route) { inclusive = true }
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(UlsLoginBackground)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 48.dp, bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ){
        MyTextField(
            label = "Email",
            value = uiState.email,
            placeholder = "exemplo@email.pt",
            keyboardType = KeyboardType.Email,
            imeAction = ImeAction.Next,
            onImeAction = { focusManager.moveFocus(FocusDirection.Down) },
            onValueChange = {
                viewModel.updateEmail(it)
            }
        )
        Spacer(modifier = Modifier.height(24.dp))
        MyTextField(
            label = "Palavra-passe",
            value = uiState.password,
            placeholder = "Escreva a palavra-passe",
            isPassword = true,
            passwordVisible = uiState.passwordVisible,
            imeAction = ImeAction.Done,
            onImeAction = { focusManager.clearFocus(); entrar() },
            onTogglePassword = {
                viewModel.togglePasswordVisible()
            },
            onValueChange = {
                viewModel.updatePassword(it)
            }
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .dropShadow(
                    shape = RoundedCornerShape(16.dp),
                    shadow = Shadow(
                        radius = 20.dp,
                        color = UlsGreen.copy(alpha = 0.22f),
                        offset = DpOffset(0.dp, 8.dp)
                    )
                ),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = UlsGreen,
                contentColor = Color.White
            ),
            onClick = { entrar() },
            enabled = !uiState.isLoading
        ) {
            Text("Entrar",
                style = MaterialTheme.typography.titleLarge
            )
            if(uiState.isLoading){
                CircularProgressIndicator(
                    color = Color.White,
                    modifier = Modifier
                        .padding(8.dp)
                )
            }
        }
        uiState.error?.let {
            Text(
                uiState.error?:"",
                style = MaterialTheme.typography.bodyMedium,
                color = UlsRed,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .padding(top = 12.dp)
                    // ROADMAP M1.4: o TalkBack lê o erro logo que aparece
                    .semantics { liveRegion = LiveRegionMode.Polite }
            )
        }
        uiState.info?.let {
            Text(
                it,
                style = MaterialTheme.typography.bodyMedium,
                color = UlsGreen,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .padding(top = 12.dp)
                    .semantics { liveRegion = LiveRegionMode.Polite }
            )
        }
        Spacer(modifier = Modifier.height(24.dp))
        TextButton(
            modifier = Modifier.height(56.dp),
            enabled = !uiState.isLoading,
            onClick = {
                viewModel.recuperarPalavraPasse()
            }
        ) {
            Text("Esqueci-me da palavra-passe",
                style = MaterialTheme.typography.titleLarge.copy(
                    textDecoration = TextDecoration.Underline
                ),
                color = UlsText
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Ainda não tem conta? ",
                style = MaterialTheme.typography.bodyMedium
            )
            Text("Criar conta",
                style = MaterialTheme.typography.titleLarge.copy(
                    textDecoration = TextDecoration.Underline
                ),
                color = UlsGreen,
                // ROADMAP M1.4: alvo de toque de 48 dp e lido como botão
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clickable(role = Role.Button) {
                        navController.navigate(Screen.Register.route)
                    }
                    .wrapContentHeight()
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun LoginViewPreview(){
    ULSPLUSTheme {
        LoginView()
    }
}
