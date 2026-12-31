package upca.example.healthsolutions.ulsplus

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import upca.example.healthsolutions.ulsplus.ui.medicacao.ResumoPontualidade
import upca.example.healthsolutions.ulsplus.ui.medicacao.atrasoDoLembrete
import upca.example.healthsolutions.ulsplus.ui.medicacao.resumirPontualidade
import upca.example.healthsolutions.ulsplus.ui.medicacao.textoPontualidade

// ROADMAP M6.3: pelo menos 99% dos lembretes até um minuto depois da hora (dados inventados)
class PontualidadeTest {

    @Test
    fun atraso_antesDaHoraContaComoZero() {
        assertEquals(0L, atrasoDoLembrete(previsto = 10_000, tocou = 9_000))
        assertEquals(5_000L, atrasoDoLembrete(previsto = 10_000, tocou = 15_000))
    }

    @Test
    fun umMinutoExatoAindaEstaATempo() {
        val r = resumirPontualidade(listOf(0, 60_000, 60_001))
        assertEquals(3, r.total)
        assertEquals(2, r.aTempo)
        assertEquals(60_001L, r.maiorAtrasoMs)
    }

    @Test
    fun cumpre_soCom99PorCento() {
        assertTrue(resumirPontualidade(List(99) { 0L } + 120_000L).cumpre)
        assertFalse(resumirPontualidade(List(98) { 0L } + 120_000L + 120_000L).cumpre)
        assertFalse(ResumoPontualidade().cumpre)
    }

    @Test
    fun texto() {
        assertEquals("Ainda não tocou nenhum lembrete neste telemóvel.", textoPontualidade(ResumoPontualidade()))
        assertEquals("1 lembrete · 100% tocaram até 1 minuto depois da hora.",
            textoPontualidade(resumirPontualidade(listOf(1_000))))
        // 999 de 1000 = 99,9%
        assertEquals("1000 lembretes · 99,9% tocaram até 1 minuto depois da hora.",
            textoPontualidade(resumirPontualidade(List(999) { 0L } + 300_000L)))
    }
}
