package upca.example.healthsolutions.ulsplus.ui.pontos

import java.util.UUID

// ROADMAP M7.2: pontos de cada atividade. Tem de ser igual a pontosDasAtividades() em firebase/firestore.rules.
// Cada atividade só conta uma vez. Tomar medicação não dá pontos.
val PONTOS_ATIVIDADES : Map<String, Long> = linkedMapOf(
    "quiz-medicacao" to 20L,
    "quiz-quedas" to 20L,
    "checklist-casa-segura" to 20L,
    "jogo-memoria" to 10L
)

val NOMES_ATIVIDADES : Map<String, String> = mapOf(
    "quiz-medicacao" to "Quiz: Medicação",
    "quiz-quedas" to "Quiz: Evitar quedas",
    "checklist-casa-segura" to "A minha casa é segura?",
    "jogo-memoria" to "Jogo da memória"
)

const val ATIVIDADE_CHECKLIST = "checklist-casa-segura"
const val ATIVIDADE_JOGO = "jogo-memoria"
fun atividadeDoQuiz(quizId : String) = "quiz-$quizId"

data class Nivel(val numero : Int, val nome : String, val desde : Long)

val NIVEIS = listOf(
    Nivel(1, "Iniciante", 0),
    Nivel(2, "Aprendiz", 20),
    Nivel(3, "Conhecedor", 40),
    Nivel(4, "Mestre da saúde", 70)
)

// o nível vem dos pontos ganhos (trocar pontos não faz descer de nível)
fun nivelDe(acumulados : Long) : Nivel = NIVEIS.last { acumulados >= it.desde }
fun proximoNivel(acumulados : Long) : Nivel? = NIVEIS.firstOrNull { it.desde > acumulados }

fun textoProximoNivel(acumulados : Long) : String =
    proximoNivel(acumulados)?.let { "Faltam ${it.desde - acumulados} pontos para o nível ${it.numero} (${it.nome})." }
        ?: "Chegou ao nível mais alto. Parabéns!"

data class Medalha(val nome : String, val descricao : String, val ganha : Boolean)

// ROADMAP M7.3: medalhas pelas atividades feitas
fun medalhas(feitas : Set<String>) : List<Medalha> = listOf(
    Medalha("Primeiro passo", "Fazer a primeira atividade", feitas.isNotEmpty()),
    Medalha("Medicação segura", "Fazer o quiz da medicação", atividadeDoQuiz("medicacao") in feitas),
    Medalha("Sem quedas", "Fazer o quiz das quedas", atividadeDoQuiz("quedas") in feitas),
    Medalha("Casa segura", "Verificar a casa toda", ATIVIDADE_CHECKLIST in feitas),
    Medalha("Boa memória", "Acabar o jogo da memória", ATIVIDADE_JOGO in feitas),
    Medalha("Tudo feito", "Fazer todas as atividades", feitas.containsAll(PONTOS_ATIVIDADES.keys))
)

fun novoIdDeTroca() : String = UUID.randomUUID().toString().replace("-", "").take(12)

// código curto para mostrar no parceiro
fun codigoDaTroca(id : String) : String = id.filter { it.isLetterOrDigit() }.take(8).uppercase()

fun textoPontos(pontos : Long) : String = if (pontos == 1L) "1 ponto" else "$pontos pontos"
