package upca.example.healthsolutions.ulsplus.ui.seguranca

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import upca.example.healthsolutions.ulsplus.R
import upca.example.healthsolutions.ulsplus.Screen
import upca.example.healthsolutions.ulsplus.ui.components.MyFonte
import upca.example.healthsolutions.ulsplus.ui.components.rememberSpeaker
import upca.example.healthsolutions.ulsplus.ui.theme.ULSPLUSTheme
import upca.example.healthsolutions.ulsplus.ui.theme.UlsGreen
import upca.example.healthsolutions.ulsplus.ui.theme.UlsSafetyMuted

data class PassoPreparar(
    val titulo : String,
    val texto : String,
    val icon : Int
)

data class Preparar(
    val id : String,
    val titulo : String,
    val etiqueta : String,
    val resumo : String,
    val icon : Int,
    val passos : List<PassoPreparar>,
    val alerta : String
) {
    val textoOuvir : String
        get() = "$titulo. $resumo " + passos.joinToString(" ") { "${it.titulo}. ${it.texto}" } + " Atenção. $alerta"
}

// ROADMAP M3.2: «Vou ser operado» e «Vou ter alta», com os textos do Figma
val preparar = listOf(
    Preparar(
        id = "operacao",
        titulo = "Vou ser operado",
        etiqueta = "Preparar a operação",
        resumo = "Saber o que vai acontecer ajuda a sentir-se mais seguro e a participar nos seus cuidados.",
        icon = R.drawable.ic_check,
        passos = listOf(
            PassoPreparar("Antes da operação", "Confirme as regras de jejum, os exames necessários e quais os medicamentos que deve ou não tomar.", R.drawable.ic_clock),
            PassoPreparar("Partilhe informação importante", "Diga se tem alergias, próteses, doenças ou se toma medicamentos, vitaminas e produtos naturais.", R.drawable.ic_pill),
            PassoPreparar("Confirme com a equipa", "Antes do procedimento, confirme o seu nome, a operação prevista e o local do corpo a tratar.", R.drawable.ic_question_message),
            PassoPreparar("Depois da operação", "Pergunte como cuidar da ferida, controlar a dor, movimentar-se e retomar a alimentação.", R.drawable.ic_heart)
        ),
        alerta = "Peça ajuda se tiver febre, falta de ar, hemorragia, dor que piora ou alterações na ferida."
    ),
    Preparar(
        id = "alta",
        titulo = "Vou ter alta",
        etiqueta = "Regresso seguro a casa",
        resumo = "A alta começa antes de sair. Confirme que percebeu o tratamento e sabe o que fazer em casa.",
        icon = R.drawable.ic_home,
        passos = listOf(
            PassoPreparar("Perceba o que aconteceu", "Pergunte qual foi o diagnóstico, que cuidados recebeu e se existem resultados ainda pendentes.", R.drawable.ic_book),
            PassoPreparar("Reveja a medicação", "Peça uma lista atualizada com o nome, a dose, o horário e a duração de cada medicamento.", R.drawable.ic_pill),
            PassoPreparar("Prepare os cuidados em casa", "Confirme alimentação, higiene, atividade física, tratamento de feridas e equipamentos necessários.", R.drawable.ic_home),
            PassoPreparar("Saiba o que acontece depois", "Anote consultas, exames, contactos úteis e sinais de alarme que exigem ajuda.", R.drawable.ic_calendar)
        ),
        alerta = "Não saia sem saber quem contactar e quando procurar ajuda se surgir um problema."
    )
)

fun prepararPorId(id : String) : Preparar = preparar.firstOrNull { it.id == id } ?: preparar.first()

@Composable
fun PrepararView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController(),
    prepararId : String
){
    val speaker = rememberSpeaker()

    PrepararContent(
        modifier = modifier,
        preparar = prepararPorId(prepararId),
        onOuvir = { speaker.speak(it) },
        onPerguntas = { navController.navigate(Screen.Perguntas.route) }
    )
}

@Composable
fun PrepararContent(
    modifier: Modifier = Modifier,
    preparar : Preparar = prepararPorId("operacao"),
    onOuvir: (String) -> Unit = {},
    onPerguntas: () -> Unit = {}
){
    Column(
        modifier = modifier
            .fillMaxSize()
            .fundoSeguranca()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp)
            .padding(top = 7.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ){
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFEDF8F0), RoundedCornerShape(25.dp))
                .border(2.dp, Color(0xFFB9D7C4), RoundedCornerShape(25.dp))
                .padding(18.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(58.dp).background(UlsGreen, RoundedCornerShape(18.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(painter = painterResource(preparar.icon), contentDescription = null,
                        tint = Color.White, modifier = Modifier.size(32.dp))
                }
                Spacer(modifier = Modifier.width(14.dp))
                Text(preparar.etiqueta, style = MaterialTheme.typography.headlineMedium)
            }
            Text(preparar.resumo,
                style = MaterialTheme.typography.bodyLarge,
                color = Color(0xFF365745),
                modifier = Modifier.padding(top = 12.dp)
            )
        }
        OuvirButton(onClick = { onOuvir(preparar.textoOuvir) })

        preparar.passos.forEachIndexed { i, passo ->
            PassoCard(numero = i + 1, passo = passo)
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFFFE4DA), RoundedCornerShape(20.dp))
                .padding(16.dp)
                .semantics(mergeDescendants = true) {},
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(painter = painterResource(R.drawable.ic_warning), contentDescription = "Atenção",
                tint = Color(0xFF8D2D17), modifier = Modifier.size(30.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Text(preparar.alerta, style = MaterialTheme.typography.titleMedium, color = Color(0xFF8D2D17))
        }

        Button(
            modifier = Modifier.fillMaxWidth().heightIn(min = 62.dp),
            shape = RoundedCornerShape(19.dp),
            colors = ButtonDefaults.buttonColors(containerColor = UlsGreen, contentColor = Color.White),
            onClick = onPerguntas
        ) {
            Icon(painter = painterResource(R.drawable.ic_question_message), contentDescription = null, modifier = Modifier.size(28.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Text("Preparar perguntas para o profissional",
                style = MaterialTheme.typography.titleLarge, color = Color.White, textAlign = TextAlign.Center)
        }
        MyFonte()
    }
}

@Composable
fun PassoCard(
    numero : Int,
    passo : PassoPreparar
){
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(22.dp))
            .padding(16.dp)
            .semantics(mergeDescendants = true) {}
    ) {
        Box(
            modifier = Modifier.size(46.dp).background(Color(0xFFE1F1E5), RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(painter = painterResource(passo.icon), contentDescription = null,
                tint = UlsGreen, modifier = Modifier.size(28.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text("$numero. ${passo.titulo}", style = MaterialTheme.typography.titleLarge)
            Text(passo.texto,
                style = MaterialTheme.typography.bodyLarge,
                color = UlsSafetyMuted,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun PrepararViewPreview(){
    ULSPLUSTheme {
        PrepararContent()
    }
}
