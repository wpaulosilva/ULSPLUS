package upca.example.healthsolutions.ulsplus

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import upca.example.healthsolutions.ulsplus.ui.entretenimento.JogoMemoria
import upca.example.healthsolutions.ulsplus.ui.entretenimento.PARES_JOGO
import upca.example.healthsolutions.ulsplus.ui.entretenimento.esconderAbertas
import upca.example.healthsolutions.ulsplus.ui.entretenimento.novoJogo
import upca.example.healthsolutions.ulsplus.ui.entretenimento.textoFimDoJogo
import upca.example.healthsolutions.ulsplus.ui.entretenimento.virar
import kotlin.random.Random

// ROADMAP M3.4: regras do jogo da memória
class JogoMemoriaTest {

    private val jogo = novoJogo(random = Random(7))

    private fun parDe(jogo : JogoMemoria, i : Int) =
        jogo.cartas.indices.first { it != i && jogo.cartas[it].figura == jogo.cartas[i].figura }

    private fun diferenteDe(jogo : JogoMemoria, i : Int) =
        jogo.cartas.indices.first { jogo.cartas[it].figura != jogo.cartas[i].figura }

    @Test
    fun novoJogo_temCadaFiguraDuasVezes() {
        assertEquals(PARES_JOGO * 2, jogo.cartas.size)
        assertTrue(jogo.cartas.groupBy { it.figura }.values.all { it.size == 2 })
        assertTrue(jogo.cartas.none { it.virada || it.encontrada })
        assertEquals(0, jogo.jogadas)
    }

    @Test
    fun duasIguais_ficamEncontradas() {
        val j = jogo.virar(0).virar(parDe(jogo, 0))
        assertEquals(1, j.pares)
        assertEquals(1, j.jogadas)
        assertFalse(j.aEsperar)
    }

    @Test
    fun duasDiferentes_esperamEDepoisEscondem() {
        val j = jogo.virar(0).virar(diferenteDe(jogo, 0))
        assertTrue(j.aEsperar)
        assertEquals(1, j.jogadas)
        // enquanto espera, não deixa virar uma terceira
        val outra = j.cartas.indices.first { !j.cartas[it].virada }
        assertSame(j, j.virar(outra))
        val escondidas = j.esconderAbertas()
        assertTrue(escondidas.cartas.none { it.virada })
        assertEquals(0, escondidas.pares)
    }

    @Test
    fun mesmaCartaDuasVezes_naoContaJogada() {
        val j = jogo.virar(3)
        assertSame(j, j.virar(3))
        assertEquals(0, j.jogadas)
        assertSame(j, j.virar(99))
    }

    @Test
    fun encontrarTudo_terminaOJogo() {
        var j = jogo
        while (!j.terminado) {
            val i = j.cartas.indices.first { !j.cartas[it].encontrada }
            j = j.virar(i).virar(parDe(j, i))
        }
        assertEquals(PARES_JOGO, j.pares)
        assertEquals(PARES_JOGO, j.jogadas)
        assertEquals("Encontrou todos os pares em 6 jogadas.", textoFimDoJogo(j.jogadas))
        assertEquals("Encontrou todos os pares em 1 jogada.", textoFimDoJogo(1))
    }
}
