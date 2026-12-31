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
            listOf("112", "808 24 24 24", "253 090 732", "253 090 721", "253 809 200", "253 808 307"),
            contactos.map { it.numero }
        )
        // números portugueses de 9 algarismos (exceto o 112)
        assertTrue(contactos.drop(1).all { c -> c.numero.count { it.isDigit() } == 9 })
    }

    // M2.3: morada da sede e do Gabinete do Cidadão, como estão no site da ULSBE
    @Test
    fun gabineteDoCidadao_comMoradaEHorario() {
        val gabinete = contactos.first { it.nome == "Gabinete do Cidadão" }
        assertEquals("Rua Dr. Abel Varzim, 4750-253 Barcelos", gabinete.morada)
        assertTrue(gabinete.horario.contains("09:00") && gabinete.horario.contains("17:00"))
        assertEquals("Campo da República, Apartado 181, 4754-909 Barcelos",
            contactos.first { it.numero == "253 809 200" }.morada)
    }
}
