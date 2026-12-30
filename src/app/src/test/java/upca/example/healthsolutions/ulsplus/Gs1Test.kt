package upca.example.healthsolutions.ulsplus

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import upca.example.healthsolutions.ulsplus.ui.medicacao.MedicamentoFormViewState
import upca.example.healthsolutions.ulsplus.ui.medicacao.codigoBarras
import upca.example.healthsolutions.ulsplus.ui.medicacao.lerCodigoCaixa
import upca.example.healthsolutions.ulsplus.ui.medicacao.textoValidade
import upca.example.healthsolutions.ulsplus.ui.medicacao.validadePassou
import java.util.Calendar

// ROADMAP M4.4: códigos de demonstração (não são de medicamentos reais)
class Gs1Test {
    @Test
    fun codigoBarras_normalizaEanEValidaDigito() {
        val codigo = codigoBarras("4006381333931")
        assertEquals("04006381333931", lerCodigoCaixa(codigo)?.gtin)
        assertNull(codigoBarras("4006381333932"))
        assertNull(codigoBarras("123"))
    }

    private val gs = '\u001D'

    @Test
    fun camara_camposFixosEVariaveis() {
        val c = lerCodigoCaixa("]d20105601234567890172712311" + "0AB12${gs}21XYZ987${gs}7141234567")!!
        assertEquals("05601234567890", c.gtin)
        assertEquals("271231", c.validade)
        assertEquals("AB12", c.lote)
        assertEquals("XYZ987", c.serie)
        assertEquals("1234567", c.nacional)
        // procura primeiro pelo número nacional
        assertEquals(listOf("1234567", "05601234567890"), c.codigos)
    }

    @Test
    fun semNacional_eComParenteses() {
        val semNacional = lerCodigoCaixa("010560123456789017270600")!!
        assertNull(semNacional.nacional)
        assertEquals(listOf("05601234567890"), semNacional.codigos)

        val legivel = lerCodigoCaixa("(01)05601234567890(17)271231(10)L-7")!!
        assertEquals("05601234567890", legivel.gtin)
        assertEquals("L-7", legivel.lote)
    }

    @Test
    fun camposDesconhecidos_eParentesesNaSerie() {
        // o 712 é o número nacional de outro país: salta-se, sem perder o que vem depois
        val c = lerCodigoCaixa("${gs}0105601234567890" + "712999$gs" + "240X$gs" + "21A(1)B$gs" + "7141234567$gs" + "17271231")!!
        assertEquals("05601234567890", c.gtin)
        assertEquals("A(1)B", c.serie)
        assertEquals("1234567", c.nacional)
        assertEquals("271231", c.validade)
    }

    @Test
    fun lerOutraCaixa_naoFicaComONomeDaAnterior() {
        val a = lerCodigoCaixa("0105601234567890")!!
        val b = lerCodigoCaixa("0105601234567883")!!
        val escrito = MedicamentoFormViewState(nome = "Medicamento A").comCaixa(a)
        assertEquals("Medicamento A", escrito.nome)               // o que o utente já tinha escrito fica
        assertEquals("Medicamento A", escrito.comCaixa(a).nome)   // a mesma caixa outra vez
        // o catálogo trocou o GTIN pelo número nacional, mas a caixa é a mesma
        assertEquals("Medicamento A", escrito.copy(codigo = "1234567").comCaixa(a).nome)
        assertEquals("", escrito.comCaixa(b).nome)
        assertEquals("05601234567883", escrito.comCaixa(b).codigo)
    }

    @Test
    fun codigoQueNaoEDeMedicamento() {
        assertNull(lerCodigoCaixa(null))
        assertNull(lerCodigoCaixa("https://exemplo.pt"))
        assertNull(lerCodigoCaixa("0112"))
    }

    @Test
    fun validade() {
        assertEquals("12/2027", textoValidade("271231"))
        assertEquals("06/2027", textoValidade("270600"))
        assertNull(textoValidade("271331"))
        val hoje = Calendar.getInstance().apply { set(2026, Calendar.DECEMBER, 29) }.time
        assertTrue(validadePassou("261130", hoje))
        assertFalse(validadePassou("261200", hoje))   // dia 00: vale até ao fim de dezembro
        assertFalse(validadePassou("271231", hoje))
    }
}
