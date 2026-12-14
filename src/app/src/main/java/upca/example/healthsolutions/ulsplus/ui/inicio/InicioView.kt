package upca.example.healthsolutions.ulsplus.ui.inicio

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.google.firebase.Timestamp
import upca.example.healthsolutions.ulsplus.R
import upca.example.healthsolutions.ulsplus.models.Medicacao
import upca.example.healthsolutions.ulsplus.models.Medicamento
import upca.example.healthsolutions.ulsplus.models.Toma
import upca.example.healthsolutions.ulsplus.toHour
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme
import upca.example.healthsolutions.ulsplus.ui.theme.UlsCardBorder
import upca.example.healthsolutions.ulsplus.ui.theme.UlsGreen
import upca.example.healthsolutions.ulsplus.ui.theme.UlsGreenAvatar
import upca.example.healthsolutions.ulsplus.ui.theme.UlsGreenDark
import upca.example.healthsolutions.ulsplus.ui.theme.UlsInicioBackground
import upca.example.healthsolutions.ulsplus.ui.theme.UlsOnYellow
import upca.example.healthsolutions.ulsplus.ui.theme.UlsRed
import upca.example.healthsolutions.ulsplus.ui.theme.UlsShadow
import upca.example.healthsolutions.ulsplus.ui.theme.UlsText
import upca.example.healthsolutions.ulsplus.ui.theme.UlsYellow
import java.util.Calendar

data class InfoItem(
    val icon : Int,
    val label : String,
    val iconColor : Color,
    val circleColor : Color
)

@Composable
fun InicioView (
    modifier: Modifier = Modifier,
    navController : NavController = rememberNavController()
){

    val viewModel : InicioViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.fetchProximaToma()
    }

    InicioContent(
        modifier = modifier,
        uiState = uiState,
        onTomei = {
            viewModel.confirmarToma()
        }
    )
}

@Composable
fun InicioContent(
    modifier: Modifier = Modifier,
    uiState: InicioViewState = InicioViewState(),
    onTomei: () -> Unit = {}
){
    val items = listOf(
        InfoItem(R.drawable.ic_book, "Literacia em Saúde", UlsGreen, Color(0xFFDFF3E5)),
        InfoItem(R.drawable.ic_question_message, "Perguntas ao profissional", Color(0xFFA66A00), Color(0xFFFFF0C8)),
        InfoItem(R.drawable.ic_calendar, "Consultas", Color(0xFFE34A23), Color(0xFFFFE3D2)),
        InfoItem(R.drawable.ic_heart, "Cuidadores", UlsRed, Color(0xFFFCE0DA)),
        InfoItem(R.drawable.ic_help, "Ajuda", Color(0xFFE34A23), Color(0xFFFFE9E2)),
        InfoItem(R.drawable.ic_entertainment, "Área de entretenimento", UlsGreen, Color(0xFFDDF1F1))
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(UlsInicioBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 16.dp, bottom = 26.dp)
    ){
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(UlsGreenAvatar, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_avatar),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(36.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(uiState.greeting,
                style = MaterialTheme.typography.headlineMedium
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
        ProximaTomaCard(
            toma = uiState.proximaToma,
            medicacao = uiState.medicacao,
            medicamento = uiState.medicamento,
            onTomei = onTomei
        )

        Spacer(modifier = Modifier.height(19.dp))
        Text("Informações",
            style = MaterialTheme.typography.titleLarge,
            color = UlsText
        )
        Spacer(modifier = Modifier.height(13.dp))
        items.chunked(2).forEach { row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .padding(bottom = 11.dp),
                horizontalArrangement = Arrangement.spacedBy(11.dp)
            ) {
                row.forEach { item ->
                    InfoCard(
                        item = item,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(3.dp))
        Button(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .dropShadow(
                    shape = RoundedCornerShape(18.dp),
                    shadow = Shadow(
                        radius = 24.dp,
                        color = UlsRed.copy(alpha = 0.24f),
                        offset = DpOffset(0.dp, 10.dp)
                    )
                ),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = UlsRed,
                contentColor = Color.White
            ),
            onClick = {
                // TODO
            }
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_help),
                contentDescription = null,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text("Preciso de ajuda",
                style = MaterialTheme.typography.titleLarge
            )
        }
    }
}

@Composable
fun ProximaTomaCard(
    toma : Toma? = null,
    medicacao : Medicacao? = null,
    medicamento : Medicamento? = null,
    onTomei : () -> Unit = {}
){
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .dropShadow(
                shape = RoundedCornerShape(29.dp),
                shadow = Shadow(
                    radius = 25.dp,
                    color = UlsGreenDark.copy(alpha = 0.23f),
                    offset = DpOffset(0.dp, 12.dp)
                )
            )
            .clip(RoundedCornerShape(29.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(UlsGreenDark, UlsGreen),
                    start = Offset(0f, 0f),
                    end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                )
            )
            .padding(21.dp)
    ) {
        Row {
            Text("Próxima toma",
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 16.sp),
                color = Color.White,
                modifier = Modifier.weight(1f)
            )
            if (toma != null) {
                Button(
                    modifier = Modifier.height(56.dp),
                    shape = RoundedCornerShape(22.dp),
                    contentPadding = PaddingValues(horizontal = 13.dp, vertical = 7.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = UlsYellow,
                        contentColor = UlsOnYellow
                    ),
                    onClick = onTomei
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_pill),
                        contentDescription = null,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Tomei",
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            }
        }
        Text(toma?.dataHora?.toDate()?.toHour() ?: "--:--",
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 48.sp,
                lineHeight = 48.sp
            ),
            color = Color.White
        )
        Spacer(modifier = Modifier.height(6.dp))
        val nome = listOfNotNull(medicamento?.nome, medicamento?.dosagem).joinToString(" ")
        Text(if (toma == null) "Sem tomas por agora" else nome,
            style = MaterialTheme.typography.titleLarge,
            color = Color.White
        )
        Text(if (toma == null) "Adicione os seus medicamentos na Medicação." else medicacao?.dose ?: "",
            style = MaterialTheme.typography.bodyLarge,
            color = Color.White
        )
    }
}

@Composable
fun InfoCard(
    item : InfoItem,
    modifier: Modifier = Modifier,
    onClick : () -> Unit = {}
){
    Column(
        modifier = modifier
            .dropShadow(
                shape = RoundedCornerShape(22.dp),
                shadow = Shadow(
                    radius = 24.dp,
                    color = UlsShadow.copy(alpha = 0.07f),
                    offset = DpOffset(0.dp, 8.dp)
                )
            )
            .clip(RoundedCornerShape(22.dp))
            .background(Color.White)
            .border(0.8.dp, UlsCardBorder, RoundedCornerShape(22.dp))
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .background(item.circleColor, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(item.icon),
                contentDescription = null,
                tint = item.iconColor,
                modifier = Modifier.size(24.dp)
            )
        }
        Text(item.label,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Black,
                lineHeight = 20.7.sp
            ),
            textAlign = TextAlign.Center
        )
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun InicioViewPreview(){
    ULSPLUSTheme {
        InicioContent(
            uiState = InicioViewState(
                greeting = "Bom dia!",
                proximaToma = Toma(
                    idMedicacao = "1",
                    dataHora = Timestamp(
                        Calendar.getInstance().apply {
                            set(Calendar.HOUR_OF_DAY, 13)
                            set(Calendar.MINUTE, 0)
                        }.time
                    )
                ),
                medicacao = Medicacao(
                    id = "1",
                    dose = "1 comprimido, com a refeição"
                ),
                medicamento = Medicamento(
                    nome = "Metformina",
                    dosagem = "850 mg"
                )
            )
        )
    }
}
