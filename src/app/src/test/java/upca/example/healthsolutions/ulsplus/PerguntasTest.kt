package upca.example.healthsolutions.ulsplus

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import upca.example.healthsolutions.ulsplus.models.Pergunta
import upca.example.healthsolutions.ulsplus.ui.perguntas.juntarPergunta
import java.util.Calendar

// ROADMAP M3.3: perguntas guardadas no telemóvel
class PerguntasTest {

    private fun dia(ano: Int, mes: Int, dia: Int) =
        Calendar.getInstance().apply { set(ano, mes - 1, dia, 10, 0, 0) }.time

    @Test
    fun perguntaVazia_naoSeGuarda() {
        assertNull(juntarPergunta(emptyList(), "   "))
    }

    @Test
    fun perguntaNova_ficaEmPrimeiro_semEspacos_eComData() {
        val antiga = Pergunta("1", "Antiga", "01/12/2026")
        val lista = juntarPergunta(listOf(antiga), "  Posso conduzir?  ", dia(2026, 12, 28))!!
        assertEquals(2, lista.size)
        assertEquals("Posso conduzir?", lista[0].texto)
        assertEquals("28/12/2026", lista[0].data)
        assertEquals(antiga, lista[1])
    }
}
