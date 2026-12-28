package upca.example.healthsolutions.ulsplus.ui.components

import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme
import upca.example.healthsolutions.ulsplus.ui.theme.UlsGreen
import upca.example.healthsolutions.ulsplus.ui.theme.UlsShadow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyTopBar(
    title : String = "Entrar na conta",
    navController: NavController = rememberNavController(),
    isBaseScreen : Boolean = false,
    actions : @Composable () -> Unit = {}
){
    // títulos compridos (ex.: «Marcar e desmarcar consultas») ficam em 2 linhas, como no Figma
    val tituloLongo = title.length > 22
    CenterAlignedTopAppBar(
        modifier = Modifier.padding(top = 16.dp),
        expandedHeight = if (tituloLongo) 76.dp else 56.dp,
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = Color.Transparent
        ),
        title = {
            Text(title,
                style = MaterialTheme.typography.headlineMedium.copy(lineHeight = 30.sp),
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        },
        navigationIcon = {
            if (!isBaseScreen) {
                Box(
                    modifier = Modifier
                        .padding(start = 16.dp)
                        .size(56.dp)
                        .dropShadow(
                            shape = RoundedCornerShape(16.dp),
                            shadow = Shadow(
                                radius = 14.dp,
                                color = UlsShadow.copy(alpha = 0.08f),
                                offset = DpOffset(0.dp, 4.dp)
                            )
                        )
                        .background(Color.White, RoundedCornerShape(16.dp))
                        .clickable(role = Role.Button) {
                            navController.popBackStack()
                        }
                        // o TalkBack diz «Voltar» em vez de ler a seta
                        .clearAndSetSemantics { contentDescription = "Voltar" },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "←",
                        style = MaterialTheme.typography.titleLarge,
                        color = UlsGreen
                    )
                }
            }
        },
        actions = {
            actions()
        }
    )
}

@Preview(showBackground = true)
@Composable
fun MyTopBarPreview(){
    ULSPLUSTheme  {
        MyTopBar()
    }
}
