package upca.example.healthsolutions.ulsplus

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import upca.example.healthsolutions.ulsplus.models.lerPontos
import upca.example.healthsolutions.ulsplus.repositories.ERRO_SEM_PERMISSAO
import upca.example.healthsolutions.ulsplus.repositories.ERRO_TROCA_SEM_REDE
import upca.example.healthsolutions.ulsplus.ui.pontos.PONTOS_ATIVIDADES
import upca.example.healthsolutions.ulsplus.ui.pontos.PONTOS_POR_PERGUNTA
import upca.example.healthsolutions.ulsplus.ui.pontos.atividadePergunta
import upca.example.healthsolutions.ulsplus.ui.pontos.pontosDaAtividade
import upca.example.healthsolutions.ulsplus.ui.pontos.respostasCertas
import upca.example.healthsolutions.ulsplus.ui.pontos.codigoDaTroca
import upca.example.healthsolutions.ulsplus.ui.pontos.medalhas
import upca.example.healthsolutions.ulsplus.ui.pontos.nivelDe
import upca.example.healthsolutions.ulsplus.ui.pontos.novoIdDeTroca
import upca.example.healthsolutions.ulsplus.ui.pontos.proximoNivel
import upca.example.healthsolutions.ulsplus.ui.pontos.textoErroTroca
import upca.example.healthsolutions.ulsplus.ui.pontos.textoPontos
import upca.example.healthsolutions.ulsplus.ui.pontos.textoProximoNivel
import java.io.File
import java.util.Date

// ROADMAP M7.2 / M7.3: pontos, níveis, medalhas e trocas
class PontosTest {

    @Test
    fun pontosDaApp_saoOsMesmosDasRegras() {
        val regras = File("../../firebase/firestore.rules").readText()
        val bloco = regras.substringAfter("function pontosDasAtividades()").substringBefore("}")
        val nasRegras = Regex("'([a-z-]+)': (\\d+)").findAll(bloco)
            .associate { it.groupValues[1] to it.groupValues[2].toLong() }
        assertEquals(PONTOS_ATIVIDADES, nasRegras)
        assertFalse(PONTOS_ATIVIDADES.keys.any { "toma" in it || "medicacao-tomada" in it })
        val porPergunta = regras.substringAfter("function pontosPorPergunta()").substringBefore("}")
        assertEquals("return $PONTOS_POR_PERGUNTA;", porPergunta.trim().removePrefix("{").trim())
        // o formato do id da pergunta é o mesmo nas regras e na app
        assertTrue(regras.contains("'^quiz_[a-z0-9-]+_[0-9]{1,2}$'"))
    }

    @Test
    fun perguntasDosQuizzes() {
        assertEquals("quiz_quedas_2", atividadePergunta("quedas", 2))
        assertEquals(5L, pontosDaAtividade("quiz_quedas_2"))
        assertEquals(20L, pontosDaAtividade("checklist-casa-segura"))
        assertNull(pontosDaAtividade("quiz-quedas"))
        assertNull(pontosDaAtividade("quiz_Quedas_0"))
        assertNull(pontosDaAtividade("tomar-medicacao"))
        assertEquals(2, respostasCertas(setOf("quiz_a_0", "quiz_b_1", "jogo-memoria")))
    }

    @Test
    fun lerPontos_doDocumento() {
        val p = lerPontos(mapOf(
            "pontosAcumulados" to 50L, "pontosGastos" to 30L,
            "atividades" to mapOf("quiz_quedas_0" to Date(1), "jogo-memoria" to Date(2)),
            "trocas" to mapOf(
                "antiga" to mapOf("parceiro" to "a", "pontos" to 10L, "em" to Date(1_000)),
                "nova" to mapOf("parceiro" to "b", "pontos" to 20L, "em" to Date(2_000))
            )
        ))
        assertEquals(20L, p.saldo)
        assertEquals(setOf("quiz_quedas_0", "jogo-memoria"), p.atividades.keys)
        assertEquals(listOf("nova", "antiga"), p.trocas.map { it.id })
        // documento antigo, sem os campos novos
        assertEquals(0L, lerPontos(mapOf("nome" to "Ana", "pontosAcumulados" to 0L)).saldo)
        assertEquals(0L, lerPontos(null).saldo)
    }

    @Test
    fun niveis() {
        assertEquals(1, nivelDe(0).numero)
        assertEquals(2, nivelDe(15).numero)
        assertEquals(3, nivelDe(49).numero)
        assertEquals(4, nivelDe(50).numero)
        assertEquals("Faltam 10 pontos para o nível 2 (Aprendiz).", textoProximoNivel(5))
        assertNull(proximoNivel(50))
        assertEquals("Chegou ao nível mais alto. Parabéns!", textoProximoNivel(80))
    }

    @Test
    fun medalhas_pelasAtividades() {
        assertTrue(medalhas(emptySet()).none { it.ganha })
        assertEquals(listOf("Primeiro passo", "Resposta certa"), medalhas(setOf("quiz_quedas_0"), 5).filter { it.ganha }.map { it.nome })
        val tudo = PONTOS_ATIVIDADES.keys + (0..5).map { atividadePergunta("q", it) }
        assertTrue(medalhas(tudo, 60).all { it.ganha })
    }

    @Test
    fun codigoETextos() {
        val id = novoIdDeTroca()
        assertEquals(12, id.length)
        assertEquals(8, codigoDaTroca(id).length)
        assertEquals("AB12CD34", codigoDaTroca("ab12cd34ef56"))
        assertEquals("1 ponto", textoPontos(1))
        assertEquals("30 pontos", textoPontos(30))
        assertTrue(textoErroTroca(ERRO_TROCA_SEM_REDE).startsWith("Sem internet"))
        assertTrue(textoErroTroca(ERRO_SEM_PERMISSAO).contains("pontos suficientes"))
    }
}
