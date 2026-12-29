package upca.example.healthsolutions.ulsplus

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import upca.example.healthsolutions.ulsplus.models.Medicacao
import upca.example.healthsolutions.ulsplus.ui.medicacao.medicamentoRepetido
import upca.example.healthsolutions.ulsplus.ui.medicacao.nomeParaComparar
import upca.example.healthsolutions.ulsplus.ui.medicacao.textoAvisoRepetido

// ROADMAP M5.2 (primeira parte): o mesmo medicamento duas vezes na lista
class RepetidosTest {

    private val lista = listOf(
        Medicacao(id = "1", nome = "Medicamento A 500 mg"),
        Medicacao(id = "2", nome = "Vitamina D", codigoMedicamento = "1234567"),
        Medicacao(id = "3", nome = "Medicamento C", suspensa = true)
    )

    @Test
    fun nomeSemDosagemNemAcentos() {
        assertEquals("medicamento a", nomeParaComparar("  Medicamento A 1 g "))
        assertEquals("pomada calmante", nomeParaComparar("Pómada Calmante 2%"))
        assertEquals("", nomeParaComparar(null))
    }

    @Test
    fun mesmoNomeComOutraDose_eRepetido() {
        assertEquals("1", medicamentoRepetido(Medicacao(nome = "medicamento a 1 g"), lista)?.id)
    }

    @Test
    fun mesmoCodigo_eRepetido() {
        assertEquals("2", medicamentoRepetido(Medicacao(nome = "Outro nome", codigoMedicamento = "1234567"), lista)?.id)
    }

    @Test
    fun nomesParecidosMasDiferentes_naoERepetido() {
        assertNull(medicamentoRepetido(Medicacao(nome = "Vitamina B12"), lista))
    }

    @Test
    fun aoEditarOProprio_naoERepetido() {
        assertNull(medicamentoRepetido(Medicacao(id = "1", nome = "Medicamento A"), lista))
    }

    @Test
    fun suspensosNaoContam() {
        assertNull(medicamentoRepetido(Medicacao(nome = "Medicamento C"), lista))
    }

    @Test
    fun avisoDizONomeEPedeParaConfirmar() {
        val texto = textoAvisoRepetido(lista[0])
        assertTrue(texto.contains("«Medicamento A 500 mg»"))
        assertTrue(texto.contains("médico ou o farmacêutico"))
    }
}
