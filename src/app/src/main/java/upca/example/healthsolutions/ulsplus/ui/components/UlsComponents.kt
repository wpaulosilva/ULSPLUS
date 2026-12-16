package upca.example.healthsolutions.ulsplus.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import upca.example.healthsolutions.ulsplus.R
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme
import upca.example.healthsolutions.ulsplus.ui.theme.UlsBorder
import upca.example.healthsolutions.ulsplus.ui.theme.UlsGreen
import upca.example.healthsolutions.ulsplus.ui.theme.UlsGreenContainer
import upca.example.healthsolutions.ulsplus.ui.theme.UlsTextSecondary

// Componentes reutilizáveis com o aspeto do Figma: cantos de 16 dp,
// zonas de toque de pelo menos 56 dp e texto grande.

val UlsShape = RoundedCornerShape(16.dp)

@Composable
fun UlsPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = enabled && !isLoading,
        shape = UlsShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = UlsGreen,
            disabledContainerColor = UlsGreen.copy(alpha = 0.6f),
            disabledContentColor = Color.White
        ),
        modifier = modifier
            .fillMaxWidth()
            .height(60.dp)
            .shadow(6.dp, UlsShape, ambientColor = UlsGreen, spotColor = UlsGreen)
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                color = Color.White,
                strokeWidth = 3.dp,
                modifier = Modifier.size(28.dp)
            )
        } else {
            Text(text, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
fun UlsOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        shape = UlsShape,
        border = BorderStroke(2.dp, UlsGreen),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color.White,
            contentColor = UlsGreen
        ),
        modifier = modifier
            .fillMaxWidth()
            .height(60.dp)
    ) {
        Text(text, style = MaterialTheme.typography.labelLarge)
    }
}

// Botão "voltar" quadrado e branco, como no Figma
@Composable
fun UlsBackButton(onClick: () -> Unit) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(56.dp)
            .shadow(2.dp, UlsShape)
            .background(Color.White, UlsShape)
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_arrow_back),
            contentDescription = "Voltar",
            tint = UlsGreen
        )
    }
}

// Título do ecrã com o botão voltar à esquerda
@Composable
fun UlsScreenHeader(title: String, onBack: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp)
    ) {
        UlsBackButton(onClick = onBack)
        Spacer(Modifier.size(16.dp))
        Text(title, style = MaterialTheme.typography.headlineMedium)
    }
}

@Composable
fun UlsTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            label,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(placeholder, color = UlsTextSecondary) },
            singleLine = true,
            shape = UlsShape,
            textStyle = MaterialTheme.typography.bodyLarge,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            colors = ulsTextFieldColors(),
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
        )
    }
}

@Composable
fun UlsPasswordField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    var visible by rememberSaveable { mutableStateOf(false) }
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            label,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(placeholder, color = UlsTextSecondary) },
            singleLine = true,
            shape = UlsShape,
            textStyle = MaterialTheme.typography.bodyLarge,
            visualTransformation = if (visible) VisualTransformation.None
                else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            trailingIcon = {
                IconButton(onClick = { visible = !visible }) {
                    Icon(
                        painter = painterResource(
                            if (visible) R.drawable.ic_visibility_off else R.drawable.ic_visibility
                        ),
                        contentDescription = if (visible) "Esconder palavra-passe"
                            else "Mostrar palavra-passe"
                    )
                }
            },
            colors = ulsTextFieldColors(),
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
        )
    }
}

@Composable
private fun ulsTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = UlsGreen,
    unfocusedBorderColor = UlsBorder,
    focusedContainerColor = Color.White,
    unfocusedContainerColor = Color.White
)

// Cartão de uma secção que ainda vai ser desenvolvida
@Composable
fun ComingSoonCard(
    title: String,
    description: String,
    icon: Int,
    modifier: Modifier = Modifier,
    containerColor: Color = Color.White
) {
    Card(
        shape = UlsShape,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, UlsBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(56.dp)
                    .background(UlsGreenContainer, UlsShape)
            ) {
                Icon(
                    painter = painterResource(icon),
                    contentDescription = null,
                    tint = UlsGreen,
                    modifier = Modifier.size(30.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(
                    description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = UlsTextSecondary
                )
                Text(
                    "Em breve",
                    style = MaterialTheme.typography.labelMedium,
                    color = UlsGreen,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun UlsComponentsPreview() {
    ULSPLUSTheme {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            UlsScreenHeader(title = "Entrar na conta", onBack = {})
            UlsTextField("Número de telemóvel", "", {}, "900 000 000")
            UlsPasswordField("Palavra-passe", "", {}, "Escreva a palavra-passe")
            UlsPrimaryButton("Entrar", {})
            UlsOutlinedButton("Criar conta", {})
            ComingSoonCard("Notícias da ULS", "As notícias mais recentes.", R.drawable.ic_search)
        }
    }
}
