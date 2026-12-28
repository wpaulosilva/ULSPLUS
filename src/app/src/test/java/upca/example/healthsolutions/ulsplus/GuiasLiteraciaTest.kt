package upca.example.healthsolutions.ulsplus

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import upca.example.healthsolutions.ulsplus.ui.literacia.guiasLiteracia
import upca.example.healthsolutions.ulsplus.ui.seguranca.temasSeguranca

// Literacia em Saúde: capítulos do e-book da ULSBE
class GuiasLiteraciaTest {

    @Test
    fun osCatorzeCapitulos_apontamParaOSiteDaULSBE() {
        assertEquals(14, guiasLiteracia.size)
        assertEquals(guiasLiteracia.size, guiasLiteracia.map { it.id }.toSet().size)
        assertTrue(guiasLiteracia.all {
            it.pdf.startsWith("https://www.ulsbe.min-saude.pt/wp-content/uploads/") && it.pdf.endsWith(".pdf")
        })
        // os endereços já vêm codificados (sem espaços nem acentos)
        assertTrue(guiasLiteracia.all { url -> url.pdf.none { it == ' ' || it.code > 127 } })
    }

    @Test
    fun cadaTemaDeSeguranca_temOSeuGuia() {
        assertEquals(
            listOf("Prevenção de Quedas", "Segurança do Doente", "Segurança do Medicamento", "Doente Cirúrgico"),
            temasSeguranca.map { it.guia.titulo }
        )
    }
}
