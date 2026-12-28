package upca.example.healthsolutions.ulsplus

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import upca.example.healthsolutions.ulsplus.ui.contactos.contactos

// ROADMAP M2.3: contactos confirmados em fonte oficial
class ContactosTest {

    @Test
    fun emergenciaPrimeiro_eNumerosDaFonteOficial() {
        assertEquals("112", contactos.first().numero)
        assertTrue(contactos.first().emergencia)
        assertEquals(1, contactos.count { it.emergencia })
        assertEquals(
            listOf("112", "808 24 24 24", "253 090 732", "253 090 721", "253 809 200"),
            contactos.map { it.numero }
        )
        // números portugueses de 9 algarismos (exceto o 112)
        assertTrue(contactos.drop(1).all { c -> c.numero.count { it.isDigit() } == 9 })
    }
}
