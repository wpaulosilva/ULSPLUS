package upca.example.healthsolutions.ulsplus

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import upca.example.healthsolutions.ulsplus.repositories.utenteRecuperado

// ROADMAP M1.1: documento do utente criado ao entrar, quando o registo ficou a meio (dados inventados)
class RegistoInterrompidoTest {

    @Test
    fun recuperado_temOsCamposQueAsRegrasAceitam() {
        val utente = utenteRecuperado("uid-teste", 1_798_000_000_000L)
        assertEquals("uid-teste", utente.id)
        assertEquals(30L, utente.prazoConfirmacao)
        assertEquals(0L, utente.pontosAcumulados)
        assertNull(utente.nome)
        // o consentimento foi dado ao criar a conta
        assertEquals(1_798_000_000_000L, utente.consentimentoEm!!.toDate().time)
    }

    @Test
    fun semDataDaConta_usaAgora() {
        val antes = System.currentTimeMillis()
        val quando = utenteRecuperado("uid-teste", null).consentimentoEm!!.toDate().time
        assertTrue(quando >= antes)
    }
}
