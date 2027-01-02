package upca.example.healthsolutions.ulsplus

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import upca.example.healthsolutions.ulsplus.ui.aprender.quizDoFirestore
import upca.example.healthsolutions.ulsplus.ui.aprender.quizIncluido
import upca.example.healthsolutions.ulsplus.ui.components.CONTEUDO_DEMONSTRACAO
import upca.example.healthsolutions.ulsplus.ui.seguranca.Ilustracao

// ROADMAP M9.1: quizzes escritos pela ULS no portal (dados inventados, só para o teste)
class QuizDoPortalTest {

    private fun pergunta(certa : Any = 1, respostas : List<String> = listOf("A", "B", "C")) =
        mapOf("pergunta" to "Pergunta?", "respostas" to respostas, "certa" to certa, "explicacao" to "Porque sim.")

    @Test
    fun lerQuizDoPortal() {
        val quiz = quizDoFirestore("teste", mapOf(
            "titulo" to " Quiz de teste ", "ativo" to true, "ilustracao" to "NOITE", "guia" to "quedas",
            "perguntas" to listOf(pergunta(), pergunta(certa = 0L))
        ))!!
        assertEquals("Quiz de teste", quiz.titulo)
        assertEquals(Ilustracao.NOITE, quiz.ilustracao)
        assertEquals(listOf(1, 0), quiz.perguntas.map { it.certa })
        assertEquals("Porque sim.", quiz.perguntas.first().explicacao)
    }

    @Test
    fun perguntasComErros_ficamDeFora() {
        val quiz = quizDoFirestore("teste", mapOf("titulo" to "Q", "ativo" to true, "perguntas" to listOf(
            pergunta(), pergunta(certa = 7), pergunta(respostas = listOf("só uma")), "não é mapa", pergunta(certa = "1")
        )))!!
        assertEquals(1, quiz.perguntas.size)
        assertEquals(Ilustracao.CASA, quiz.ilustracao)
    }

    @Test
    fun inativoOuVazio_naoAparece() {
        assertNull(quizDoFirestore("a", mapOf("titulo" to "Q", "ativo" to false, "perguntas" to listOf(pergunta()))))
        assertNull(quizDoFirestore("a", mapOf("titulo" to "", "ativo" to true, "perguntas" to listOf(pergunta()))))
        assertNull(quizDoFirestore("a", mapOf("titulo" to "Q", "ativo" to true, "perguntas" to emptyList<Any>())))
        assertNull(quizDoFirestore("a", null))
    }

    @Test
    fun fonteDoQuiz_semFonteDizQueEDemonstracao() {
        val dados = mapOf("titulo" to "Q", "ativo" to true, "perguntas" to listOf(pergunta()))
        assertEquals("Fonte: ULSBE", quizDoFirestore("teste", dados + ("fonte" to " Fonte: ULSBE "))!!.fonte)
        assertEquals(CONTEUDO_DEMONSTRACAO, quizDoFirestore("teste", dados)!!.fonte)
        assertEquals(CONTEUDO_DEMONSTRACAO, quizDoFirestore("teste", dados + ("fonte" to " "))!!.fonte)
    }

    @Test
    fun semInternet_ficamOsDaApp() {
        assertEquals("Quiz: Evitar quedas", quizIncluido("quedas")?.titulo)
        assertNull(quizIncluido("nao-existe"))
    }
}
