package upca.example.healthsolutions.ulsplus

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import upca.example.healthsolutions.ulsplus.repositories.lerIndiceLicencas
import upca.example.healthsolutions.ulsplus.ui.licencas.linkDaLicenca
import upca.example.healthsolutions.ulsplus.ui.licencas.paragrafosDaLicenca

// ROADMAP M10.3: índice das licenças escrito pelo plugin da Google
class LicencasTest {

    @Test
    fun indice_ordenado_semRepetidosNemLinhasEstragadas() {
        val licencas = lerIndiceLicencas("47:10 okio\n0:46 Activity Compose\n0:46 Activity Compose\n\nlinha má\n9:9 \n")
        assertEquals(listOf("Activity Compose", "okio"), licencas.map { it.nome })
        assertEquals("0-46", licencas.first().id)
    }

    @Test
    fun indiceDeDesenvolvimento_ficaVazio() {
        assertTrue(lerIndiceLicencas("0:126 Debug License Info\n").isEmpty())
    }

    @Test
    fun texto_soEnderecoOuParagrafos() {
        assertEquals("http://www.apache.org/licenses/LICENSE-2.0.txt", linkDaLicenca(" http://www.apache.org/licenses/LICENSE-2.0.txt\n"))
        assertNull(linkDaLicenca("Copyright https://exemplo.pt"))
        assertEquals(listOf("Um\ndois", "Três"), paragrafosDaLicenca("Um\r\ndois\r\n  \r\n\r\nTrês\n"))
    }
}
