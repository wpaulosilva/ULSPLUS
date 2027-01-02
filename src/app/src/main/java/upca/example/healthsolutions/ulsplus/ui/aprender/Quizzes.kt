package upca.example.healthsolutions.ulsplus.ui.aprender

import upca.example.healthsolutions.ulsplus.ui.components.CONTEUDO_DEMONSTRACAO
import upca.example.healthsolutions.ulsplus.ui.literacia.GuiaLiteracia
import upca.example.healthsolutions.ulsplus.ui.literacia.guiaLiteracia
import upca.example.healthsolutions.ulsplus.ui.seguranca.Ilustracao

data class PerguntaQuiz(
    val pergunta : String,
    val respostas : List<String>,
    val certa : Int,
    val explicacao : String
)

data class Quiz(
    val id : String,
    val titulo : String,
    val ilustracao : Ilustracao,
    val guia : GuiaLiteracia,
    val perguntas : List<PerguntaQuiz>,
    // ROADMAP M2.4: de onde vêm as perguntas
    val fonte : String = CONTEUDO_DEMONSTRACAO
)

// ROADMAP M7.1: perguntas e respostas do protótipo do Figma (página «Aprender»).
// Cada quiz indica o capítulo do e-book da ULSBE onde se pode ler mais.
// Conteúdo de demonstração: as perguntas têm de ser validadas pela ULSBE.
val quizzes = listOf(
    Quiz(
        id = "medicacao",
        titulo = "Quiz: Medicação",
        ilustracao = Ilustracao.MEDICAMENTO,
        guia = guiaLiteracia("medicamento"),
        perguntas = listOf(
            PerguntaQuiz(
                "O que deve fazer se tiver dúvidas sobre um medicamento?",
                listOf("Tomar uma dose maior", "Perguntar a um profissional de saúde", "Parar todos os medicamentos"),
                1,
                "Perguntar ajuda a prevenir erros. Não altere a medicação sem orientação."
            ),
            PerguntaQuiz(
                "O que deve fazer antes de alterar um medicamento?",
                listOf("Falar com um profissional de saúde", "Alterar a dose sozinho", "Tomar duas doses ao mesmo tempo"),
                0,
                "Qualquer mudança na medicação deve ser falada antes com o médico, o enfermeiro ou o farmacêutico."
            ),
            PerguntaQuiz(
                "Onde deve guardar a sua lista de medicação?",
                listOf("Num local fácil de encontrar", "Escondida numa gaveta", "Apenas na memória"),
                0,
                "Assim pode mostrá-la na consulta, na farmácia ou numa urgência."
            )
        )
    ),
    Quiz(
        id = "quedas",
        titulo = "Quiz: Evitar quedas",
        ilustracao = Ilustracao.CASA,
        guia = guiaLiteracia("quedas"),
        perguntas = listOf(
            PerguntaQuiz(
                "O que ajuda a evitar quedas durante a noite?",
                listOf("Andar depressa", "Usar uma luz de presença", "Deixar objetos no corredor"),
                1,
                "Com boa luz vê melhor o caminho e os obstáculos."
            ),
            PerguntaQuiz(
                "Como se deve levantar da cama?",
                listOf("Muito depressa", "Sem apoiar os pés", "Sentar-se primeiro e levantar-se devagar"),
                2,
                "Levantar-se devagar dá tempo ao corpo e evita tonturas."
            ),
            PerguntaQuiz(
                "O que deve fazer se sentir tonturas?",
                listOf("Sentar-se e pedir ajuda", "Continuar a andar", "Subir escadas"),
                0,
                "Sentado corre menos risco de cair. Se as tonturas continuarem, fale com um profissional de saúde."
            )
        )
    )
)

fun quiz(id : String) : Quiz = quizzes.firstOrNull { it.id == id } ?: quizzes.first()

// ROADMAP M7.1 / M9.1: quiz escrito pela ULS no portal (coleção «quizzes» do Firestore).
// Devolve null se faltar alguma coisa; perguntas com erros ficam de fora.
fun quizDoFirestore(id : String, dados : Map<String, Any?>?) : Quiz? {
    if (dados == null || dados["ativo"] != true) return null
    val titulo = (dados["titulo"] as? String)?.trim().takeUnless { it.isNullOrEmpty() } ?: return null
    val perguntas = (dados["perguntas"] as? List<*>).orEmpty().mapNotNull { p ->
        val m = p as? Map<*, *> ?: return@mapNotNull null
        val pergunta = (m["pergunta"] as? String)?.trim().takeUnless { it.isNullOrEmpty() } ?: return@mapNotNull null
        val respostas = (m["respostas"] as? List<*>).orEmpty().mapNotNull { (it as? String)?.trim()?.takeIf { r -> r.isNotEmpty() } }
        val certa = (m["certa"] as? Number)?.toInt() ?: return@mapNotNull null
        if (respostas.size !in 2..4 || certa !in respostas.indices) return@mapNotNull null
        PerguntaQuiz(pergunta, respostas, certa, (m["explicacao"] as? String)?.trim().orEmpty())
    }
    if (perguntas.isEmpty()) return null
    return Quiz(
        id = id,
        titulo = titulo,
        ilustracao = Ilustracao.entries.firstOrNull { it.name == dados["ilustracao"] } ?: Ilustracao.CASA,
        guia = guiaLiteracia(dados["guia"] as? String ?: ""),
        perguntas = perguntas,
        fonte = (dados["fonte"] as? String)?.trim()?.takeIf { it.isNotEmpty() } ?: CONTEUDO_DEMONSTRACAO
    )
}

// o quiz incluído na app com este id (para quando não há internet)
fun quizIncluido(id : String) : Quiz? = quizzes.firstOrNull { it.id == id }
