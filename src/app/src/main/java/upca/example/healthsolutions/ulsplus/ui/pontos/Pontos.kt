package upca.example.healthsolutions.ulsplus.ui.pontos

import java.util.UUID

// ROADMAP M7.2: pontos de cada atividade. Tem de ser igual a pontosDasAtividades() em firebase/firestore.rules.
// Cada atividade só conta uma vez. Tomar medicação não dá pontos.
val PONTOS_ATIVIDADES : Map<String, Long> = linkedMapOf(
    "checklist-casa-segura" to 20L,
    "jogo-memoria" to 10L
)

// cada resposta certa num quiz (uma vez por pergunta); igual a pontosPorPergunta() nas regras
const val PONTOS_POR_PERGUNTA = 5L

val NOMES_ATIVIDADES : Map<String, String> = mapOf(
    "checklist-casa-segura" to "A minha casa é segura?",
    "jogo-memoria" to "Jogo da memória"
)

const val ATIVIDADE_CHECKLIST = "checklist-casa-segura"
const val ATIVIDADE_JOGO = "jogo-memoria"

// quiz_{quizId}_{n}: a pergunta n do quiz (o id do quiz só tem letras minúsculas, números e «-»)
fun atividadePergunta(quizId : String, indice : Int) = "quiz_${quizId}_$indice"
fun ePergunta(atividade : String) = Regex("^quiz_[a-z0-9-]+_[0-9]{1,2}$").matches(atividade)

fun pontosDaAtividade(atividade : String) : Long? =
    PONTOS_ATIVIDADES[atividade] ?: if (ePergunta(atividade)) PONTOS_POR_PERGUNTA else null

fun respostasCertas(feitas : Set<String>) : Int = feitas.count { ePergunta(it) }

data class Nivel(val numero : Int, val nome : String, val desde : Long)

val NIVEIS = listOf(
    Nivel(1, "Iniciante", 0),
    Nivel(2, "Aprendiz", 15),
    Nivel(3, "Conhecedor", 30),
    Nivel(4, "Mestre da saúde", 50)
)

// o nível vem dos pontos ganhos (trocar pontos não faz descer de nível)
fun nivelDe(acumulados : Long) : Nivel = NIVEIS.last { acumulados >= it.desde }
fun proximoNivel(acumulados : Long) : Nivel? = NIVEIS.firstOrNull { it.desde > acumulados }

fun textoProximoNivel(acumulados : Long) : String =
    proximoNivel(acumulados)?.let { "Faltam ${it.desde - acumulados} pontos para o nível ${it.numero} (${it.nome})." }
        ?: "Chegou ao nível mais alto. Parabéns!"

data class Medalha(val nome : String, val descricao : String, val ganha : Boolean)

// ROADMAP M7.3: medalhas pelas atividades feitas
fun medalhas(feitas : Set<String>, acumulados : Long = 0) : List<Medalha> = listOf(
    Medalha("Primeiro passo", "Fazer a primeira atividade", feitas.isNotEmpty()),
    Medalha("Resposta certa", "Acertar uma pergunta de um quiz", respostasCertas(feitas) >= 1),
    Medalha("Bom aluno", "Acertar 6 perguntas", respostasCertas(feitas) >= 6),
    Medalha("Casa segura", "Verificar a casa toda", ATIVIDADE_CHECKLIST in feitas),
    Medalha("Boa memória", "Acabar o jogo da memória", ATIVIDADE_JOGO in feitas),
    Medalha("Mestre da saúde", "Chegar ao nível 4", acumulados >= NIVEIS.last().desde)
)

fun novoIdDeTroca() : String = UUID.randomUUID().toString().replace("-", "").take(12)

// código curto para mostrar no parceiro
fun codigoDaTroca(id : String) : String = id.filter { it.isLetterOrDigit() }.take(8).uppercase()

fun textoPontos(pontos : Long) : String = if (pontos == 1L) "1 ponto" else "$pontos pontos"

const val TEXTO_REGRAS_PONTOS = "Cada atividade só dá pontos uma vez. Tomar a medicação não dá pontos."
const val TEXTO_PARCEIROS = "Descontos de parceiros escolhidos pela ULS."

// ROADMAP M1.4: texto do «Ouvir»: saldo, nível e como se ganham e trocam pontos
fun textoOuvirPontos(saldo : Long, acumulados : Long) : String {
    val nivel = nivelDe(acumulados)
    val atividades = PONTOS_ATIVIDADES.map { (id, valor) -> "${NOMES_ATIVIDADES[id]}: ${textoPontos(valor)}." }
    return "Tem ${textoPontos(saldo)}. Nível ${nivel.numero}: ${nivel.nome}. ${textoProximoNivel(acumulados)} " +
        "Como ganhar pontos. Cada resposta certa num quiz: ${textoPontos(PONTOS_POR_PERGUNTA)}. " +
        atividades.joinToString(" ") + " $TEXTO_REGRAS_PONTOS " +
        "Trocar pontos. $TEXTO_PARCEIROS Uma troca não se pode desfazer."
}
