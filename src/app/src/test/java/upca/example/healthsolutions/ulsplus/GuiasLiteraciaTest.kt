package upca.example.healthsolutions.ulsplus

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import upca.example.healthsolutions.ulsplus.repositories.SUBCOLECOES_DO_UTENTE
import upca.example.healthsolutions.ulsplus.ui.literacia.guiaLiteracia
import upca.example.healthsolutions.ulsplus.ui.literacia.guiasLiteracia
import upca.example.healthsolutions.ulsplus.ui.literacia.partesDosGuias
import upca.example.healthsolutions.ulsplus.ui.literacia.textoFonte
import upca.example.healthsolutions.ulsplus.ui.literacia.textoParaOuvir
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
    fun todosOsCapitulos_temTexto_eCabemNoOuvir() {
        assertEquals(guiasLiteracia.map { it.id }.toSet(), partesDosGuias.keys)
        // o motor de voz do Android não lê textos com mais de 4000 letras
        assertTrue(guiasLiteracia.all { textoParaOuvir(it).length < 4000 })
        assertEquals("Fonte: ULS de Barcelos/Esposende, guia «Testamento Vital», fevereiro de 2024.", textoFonte(guiaLiteracia("testamento-vital")))
    }

    // M10.2: se falhar a meio, ainda é preciso saber que alarmes cancelar
    @Test
    fun apagarConta_deixaAsMedicacoesParaOFim() {
        assertEquals("medicacoes", SUBCOLECOES_DO_UTENTE.last())
    }

    @Test
    fun cadaTemaDeSeguranca_temOSeuGuia() {
        assertEquals(
            listOf("Prevenção de Quedas", "Segurança do Doente", "Segurança do Medicamento", "Doente Cirúrgico"),
            temasSeguranca.map { it.guia.titulo }
        )
    }
}
