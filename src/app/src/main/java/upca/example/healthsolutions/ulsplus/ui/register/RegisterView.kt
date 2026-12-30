package upca.example.healthsolutions.ulsplus.ui.register

import androidx.compose.foundation.background
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import upca.example.healthsolutions.ulsplus.ui.components.rememberSpeaker
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import upca.example.healthsolutions.ulsplus.R
import upca.example.healthsolutions.ulsplus.Screen
import upca.example.healthsolutions.ulsplus.ui.components.MyTextField
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme
import upca.example.healthsolutions.ulsplus.ui.theme.UlsGreen
import upca.example.healthsolutions.ulsplus.ui.theme.UlsRed
import upca.example.healthsolutions.ulsplus.ui.theme.UlsRegisterBackground
import upca.example.healthsolutions.ulsplus.ui.theme.UlsText

@Composable
fun RegisterView (
    modifier: Modifier = Modifier,
    navController : NavController = rememberNavController()
){

    val viewModel : RegisterViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()

    val fieldStyle = MaterialTheme.typography.titleMedium
    val focusManager = LocalFocusManager.current
    val speaker = rememberSpeaker()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(UlsRegisterBackground)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 28.dp, bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ){
        MyTextField(
            label = "Email",
            value = uiState.email,
            placeholder = "exemplo@email.pt",
            height = 58.dp,
            textStyle = fieldStyle,
            keyboardType = KeyboardType.Email,
            imeAction = ImeAction.Next,
            onImeAction = { focusManager.moveFocus(FocusDirection.Down) },
            onValueChange = {
                viewModel.updateEmail(it)
            }
        )
        Spacer(modifier = Modifier.height(16.dp))
        MyTextField(
            label = "Palavra-passe",
            value = uiState.password,
            placeholder = "Crie uma palavra-passe",
            height = 58.dp,
            textStyle = fieldStyle,
            isPassword = true,
            passwordVisible = uiState.passwordVisible,
            eyeSize = 28.dp,
            imeAction = ImeAction.Done,
            onImeAction = { focusManager.clearFocus() },
            onTogglePassword = {
                viewModel.togglePasswordVisible()
            },
            onValueChange = {
                viewModel.updatePassword(it)
            }
        )
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                // ROADMAP M1.4: linha toda é uma caixa de seleção (um só toque, uma só leitura)
                .toggleable(
                    value = uiState.privacyAccepted,
                    role = Role.Checkbox,
                    onValueChange = { viewModel.updatePrivacyAccepted(it) }
                ),
            verticalAlignment = Alignment.Top
        ) {
            Checkbox(
                checked = uiState.privacyAccepted,
                onCheckedChange = null,
                colors = CheckboxDefaults.colors(
                    checkedColor = UlsGreen
                )
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                buildAnnotatedString {
                    append("Li e aceito a ")
                    withStyle(SpanStyle(
                        color = UlsGreen,
                        fontWeight = FontWeight.Bold,
                        textDecoration = TextDecoration.Underline
                    )) {
                        append("política de privacidade")
                    }
                    append(". O meu email fica oculto e só serve para entrar.")
                },
                style = MaterialTheme.typography.bodyLarge,
                color = UlsText,
                modifier = Modifier.padding(top = 12.dp)
            )
        }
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
            onClick = {
                viewModel.register {
                    navController.navigate(Screen.Inicio.route) {
                        popUpTo(Screen.Welcome.route) { inclusive = true }
                    }
                }
            },
            enabled = !uiState.isLoading
        ) {
            Text("Criar conta",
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
        Spacer(modifier = Modifier.height(20.dp))
        Text("Os seus dados são só seus.",
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(9.dp))
        TextButton(
            modifier = Modifier.height(56.dp),
            shape = RoundedCornerShape(16.dp),
            onClick = {
                speaker.speak("Criar conta. Escreva o seu email e crie uma palavra-passe. " +
                    "Depois leia e aceite a política de privacidade e carregue em Criar conta. " +
                    "O seu email fica oculto e só serve para entrar. Os seus dados são só seus.")
            }
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_speaker),
                contentDescription = null,
                tint = UlsText,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text("Ouvir",
                style = MaterialTheme.typography.titleLarge,
                color = UlsText
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun RegisterViewPreview(){
    ULSPLUSTheme {
        RegisterView()
    }
}
