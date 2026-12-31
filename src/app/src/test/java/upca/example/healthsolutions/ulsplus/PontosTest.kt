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
    }

    @Test
    fun lerPontos_doDocumento() {
        val p = lerPontos(mapOf(
            "pontosAcumulados" to 50L, "pontosGastos" to 30L,
            "atividades" to mapOf("quiz-quedas" to Date(1), "jogo-memoria" to Date(2)),
            "trocas" to mapOf(
                "antiga" to mapOf("parceiro" to "a", "pontos" to 10L, "em" to Date(1_000)),
                "nova" to mapOf("parceiro" to "b", "pontos" to 20L, "em" to Date(2_000))
            )
        ))
        assertEquals(20L, p.saldo)
        assertEquals(setOf("quiz-quedas", "jogo-memoria"), p.atividades.keys)
        assertEquals(listOf("nova", "antiga"), p.trocas.map { it.id })
        // documento antigo, sem os campos novos
        assertEquals(0L, lerPontos(mapOf("nome" to "Ana", "pontosAcumulados" to 0L)).saldo)
        assertEquals(0L, lerPontos(null).saldo)
    }

    @Test
    fun niveis() {
        assertEquals(1, nivelDe(0).numero)
        assertEquals(2, nivelDe(20).numero)
        assertEquals(3, nivelDe(59).numero)
        assertEquals(4, nivelDe(70).numero)
        assertEquals("Faltam 15 pontos para o nível 2 (Aprendiz).", textoProximoNivel(5))
        assertNull(proximoNivel(PONTOS_ATIVIDADES.values.sum()))
        assertEquals("Chegou ao nível mais alto. Parabéns!", textoProximoNivel(70))
    }

    @Test
    fun medalhas_pelasAtividades() {
        assertTrue(medalhas(emptySet()).none { it.ganha })
        val algumas = medalhas(setOf("quiz-quedas"))
        assertEquals(listOf("Primeiro passo", "Sem quedas"), algumas.filter { it.ganha }.map { it.nome })
        assertTrue(medalhas(PONTOS_ATIVIDADES.keys).all { it.ganha })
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
