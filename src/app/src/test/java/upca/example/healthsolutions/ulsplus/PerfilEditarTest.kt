package upca.example.healthsolutions.ulsplus

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import upca.example.healthsolutions.ulsplus.ui.perfil.textoPrazo
import upca.example.healthsolutions.ulsplus.ui.perfil.validarNome

// ROADMAP M1.3 / M6.2: editar o nome e o tempo para confirmar a toma
class PerfilEditarTest {

    @Test
    fun nomeVazioOuComprido_eErro() {
        assertEquals("Escreva o seu nome.", validarNome("   "))
        assertEquals("O nome é demasiado comprido.", validarNome("a".repeat(61)))
        assertNull(validarNome(" Maria "))
    }

    @Test
    fun prazoEmTextoSimples() {
        assertEquals("30 minutos", textoPrazo(30))
        assertEquals("1 hora", textoPrazo(60))
        assertEquals("2 horas", textoPrazo(120))
        // valor antigo que não está na lista
        assertEquals("45 minutos", textoPrazo(45))
    }
}
