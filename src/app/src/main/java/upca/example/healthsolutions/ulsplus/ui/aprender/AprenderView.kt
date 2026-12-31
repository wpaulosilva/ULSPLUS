package upca.example.healthsolutions.ulsplus.ui.aprender

import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import upca.example.healthsolutions.ulsplus.R
import upca.example.healthsolutions.ulsplus.Screen
import upca.example.healthsolutions.ulsplus.ui.seguranca.MyIlustracao
import upca.example.healthsolutions.ulsplus.ui.seguranca.Ilustracao
import upca.example.healthsolutions.ulsplus.ui.seguranca.fundoSeguranca
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme
import upca.example.healthsolutions.ulsplus.ui.theme.UlsGreen
import upca.example.healthsolutions.ulsplus.ui.theme.UlsGreenDark

@Composable
fun AprenderView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController()
){
    // ROADMAP M7.1 / M9.1: quizzes da ULS (ou os da app sem internet)
    val quizzesViewModel : QuizzesViewModel = hiltViewModel()
    val quizzesState by quizzesViewModel.uiState.collectAsState()
    LaunchedEffect(Unit) { quizzesViewModel.fetchQuizzes() }

    AprenderContent(
        modifier = modifier,
        quizzes = quizzesState.quizzes,
        onLiteracia = { navController.navigate(Screen.Literacia.route) },
        onQuiz = { navController.navigate(Screen.Quiz.route.replace("{quizId}", it.id)) },
        onChecklist = { navController.navigate(Screen.Checklist.route) },
        onJogo = { navController.navigate(Screen.Entretenimento.route) }
    )
}

@Composable
fun AprenderContent(
    modifier: Modifier = Modifier,
    quizzes: List<Quiz> = upca.example.healthsolutions.ulsplus.ui.aprender.quizzes,
    onLiteracia: () -> Unit = {},
    onQuiz: (Quiz) -> Unit = {},
    onChecklist: () -> Unit = {},
    onJogo: () -> Unit = {}
){
    Column(
        modifier = modifier
            .fillMaxSize()
            .fundoSeguranca()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp)
            .padding(top = 7.dp, bottom = 28.dp)
    ){
        // guia em destaque (no Figma: «health-literacy-card»)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .dropShadow(
                    shape = RoundedCornerShape(26.dp),
                    shadow = Shadow(radius = 27.dp, color = Color(0xFF085B34).copy(alpha = 0.14f), offset = DpOffset(0.dp, 11.dp))
                )
                .background(Brush.linearGradient(listOf(Color(0xFFFFFDF3), Color(0xFFE7F5EA))), RoundedCornerShape(26.dp))
                .border(3.dp, UlsGreen, RoundedCornerShape(26.dp))
                .padding(20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(66.dp)
                        .background(Color(0xFFF7C62F), RoundedCornerShape(20.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_book),
                        contentDescription = null,
                        tint = Color(0xFF654600),
                        modifier = Modifier.size(40.dp)
                    )
                }
                Spacer(modifier = Modifier.width(15.dp))
                Column {
                    Text("Guia em destaque",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                        color = Color(0xFF08703E)
                    )
                    Text("Literacia em Saúde",
                        style = MaterialTheme.typography.headlineMedium.copy(fontSize = 27.sp, lineHeight = 29.sp)
                    )
                    Text("Guia Prático para Melhorar a Sua Saúde · ULSBE",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color(0xFF365745)
                    )
                }
            }
            Button(
                modifier = Modifier
                    .padding(top = 14.dp)
                    .fillMaxWidth()
                    .heightIn(min = 58.dp),
                shape = RoundedCornerShape(17.dp),
                colors = ButtonDefaults.buttonColors(containerColor = UlsGreen, contentColor = Color.White),
                onClick = onLiteracia
            ) {
                Text("Abrir", style = MaterialTheme.typography.titleLarge, color = Color.White)
            }
        }

        Text("Aprenda ao seu ritmo",
            style = MaterialTheme.typography.titleMedium,
            color = Color(0xFF496759),
            modifier = Modifier.padding(top = 25.dp)
        )
        Text("Quizzes",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(top = 3.dp, bottom = 15.dp)
        )

        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            quizzes.forEach { quiz ->
                QuizCard(quiz = quiz, onClick = { onQuiz(quiz) })
            }
        }

        // ROADMAP M7.1: desafios práticos (os quizzes são a parte teórica)
        Text("Desafios práticos",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(top = 25.dp, bottom = 15.dp)
        )
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            DesafioCard(
                titulo = "A minha casa é segura?",
                etiqueta = "Verificar a casa",
                ilustracao = Ilustracao.CASA,
                onClick = onChecklist
            )
            DesafioCard(
                titulo = "Jogo da memória",
                etiqueta = "Treinar a memória",
                ilustracao = Ilustracao.LEVANTAR,
                onClick = onJogo
            )
        }
    }
}

@Composable
fun QuizCard(
    quiz : Quiz,
    onClick : () -> Unit = {}
){
    DesafioCard(
        titulo = quiz.titulo,
        etiqueta = "${quiz.perguntas.size} perguntas",
        ilustracao = quiz.ilustracao,
        onClick = onClick
    )
}

@Composable
fun DesafioCard(
    titulo : String,
    etiqueta : String,
    ilustracao : Ilustracao,
    onClick : () -> Unit = {}
){
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 126.dp)
            .dropShadow(
                shape = RoundedCornerShape(23.dp),
                shadow = Shadow(radius = 24.dp, color = Color(0xFF10303A).copy(alpha = 0.09f), offset = DpOffset(0.dp, 9.dp))
            )
            .clip(RoundedCornerShape(23.dp))
            .background(Color.White)
            .clickable(role = Role.Button) { onClick() }
            .padding(end = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(128.dp)
                .heightIn(min = 126.dp)
                .background(Color(0xFFE4F3E8)),
            contentAlignment = Alignment.Center
        ) {
            MyIlustracao(
                ilustracao = ilustracao,
                cor = UlsGreen,
                modifier = Modifier.width(104.dp)
            )
        }
        Spacer(modifier = Modifier.width(13.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(titulo,
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 19.sp, fontWeight = FontWeight.Black)
            )
            Text(etiqueta,
                style = MaterialTheme.typography.titleMedium,
                color = Color(0xFF08703E),
                modifier = Modifier
                    .padding(top = 9.dp)
                    .background(Color(0xFFE0F2E5), RoundedCornerShape(10.dp))
                    .padding(horizontal = 9.dp, vertical = 4.dp)
            )
        }
        Icon(
            painter = painterResource(R.drawable.ic_chevron),
            contentDescription = null,
            tint = UlsGreenDark,
            modifier = Modifier.size(28.dp)
        )
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun AprenderViewPreview(){
    ULSPLUSTheme {
        AprenderContent()
    }
}
