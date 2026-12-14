package upca.example.healthsolutions.ulsplus.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import upca.example.healthsolutions.ulsplus.R
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme
import upca.example.healthsolutions.ulsplus.ui.theme.UlsGreen
import upca.example.healthsolutions.ulsplus.ui.theme.UlsInputBorder
import upca.example.healthsolutions.ulsplus.ui.theme.UlsPlaceholder
import upca.example.healthsolutions.ulsplus.ui.theme.UlsText

@Composable
fun MyTextField(
    modifier: Modifier = Modifier,
    label : String = "Número de telemóvel",
    value : String = "",
    placeholder : String = "900 000 000",
    onValueChange : (String) -> Unit = {},
    height : Dp = 64.dp,
    textStyle : TextStyle = MaterialTheme.typography.bodyLarge,
    keyboardType : KeyboardType = KeyboardType.Text,
    isPassword : Boolean = false,
    passwordVisible : Boolean = false,
    eyeSize : Dp = 24.dp,
    onTogglePassword : () -> Unit = {}
){
    var isFocused by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            label,
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .background(Color.White, RoundedCornerShape(16.dp))
                .border(
                    width = 1.6.dp,
                    color = if (isFocused) UlsGreen else UlsInputBorder,
                    shape = RoundedCornerShape(16.dp)
                ),
            contentAlignment = Alignment.CenterStart
        ) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = textStyle.copy(color = UlsText),
                cursorBrush = SolidColor(UlsGreen),
                keyboardOptions = KeyboardOptions(
                    keyboardType = if (isPassword) KeyboardType.Password else keyboardType
                ),
                visualTransformation = if (isPassword && !passwordVisible)
                    PasswordVisualTransformation() else VisualTransformation.None,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = if (isPassword) 64.dp else 16.dp)
                    .onFocusChanged { isFocused = it.isFocused },
                decorationBox = { innerTextField ->
                    if (value.isEmpty()) {
                        Text(
                            placeholder,
                            style = textStyle,
                            color = UlsPlaceholder
                        )
                    }
                    innerTextField()
                }
            )
            if (isPassword) {
                IconButton(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 4.dp)
                        .size(56.dp),
                    onClick = onTogglePassword
                ) {
                    Icon(
                        painter = painterResource(
                            if (passwordVisible) R.drawable.ic_eye_off else R.drawable.ic_eye
                        ),
                        contentDescription = "mostrar palavra-passe",
                        tint = UlsText,
                        modifier = Modifier.size(eyeSize)
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MyTextFieldPreview(){
    ULSPLUSTheme {
        MyTextField()
    }
}
