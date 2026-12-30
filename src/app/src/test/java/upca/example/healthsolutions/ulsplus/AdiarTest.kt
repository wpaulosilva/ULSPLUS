package upca.example.healthsolutions.ulsplus

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import upca.example.healthsolutions.ulsplus.ui.medicacao.MAX_ADIAMENTOS
import upca.example.healthsolutions.ulsplus.ui.medicacao.podeAdiar
import upca.example.healthsolutions.ulsplus.ui.medicacao.textoLembrete

// ROADMAP M6.2: limite de adiamentos do lembrete
class AdiarTest {

    @Test
    fun adiaAteAoLimite() {
        assertTrue(podeAdiar(0))
        assertTrue(podeAdiar(MAX_ADIAMENTOS - 1))
        assertFalse(podeAdiar(MAX_ADIAMENTOS))
    }

    @Test
    fun textoDaNotificacao() {
        assertEquals("Medicamento A · 1 comprimido", textoLembrete("Medicamento A", "1 comprimido", 0))
        assertEquals("Medicamento A · adiado 1 vez", textoLembrete("Medicamento A", "", 1))
        assertEquals("Medicamento A · adiado 2 vezes", textoLembrete("Medicamento A", "", 2))
        assertTrue(textoLembrete("Medicamento A", "", MAX_ADIAMENTOS).contains("último aviso"))
    }
}
