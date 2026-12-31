package upca.example.healthsolutions.ulsplus

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import upca.example.healthsolutions.ulsplus.models.Medicacao
import upca.example.healthsolutions.ulsplus.ui.medicacao.MedicamentoFormViewState
import upca.example.healthsolutions.ulsplus.ui.medicacao.medicamentoRepetido
import upca.example.healthsolutions.ulsplus.ui.medicacao.nomeParaComparar
import upca.example.healthsolutions.ulsplus.ui.medicacao.repetidoPelaSubstancia
import upca.example.healthsolutions.ulsplus.ui.medicacao.substanciaParaComparar
import upca.example.healthsolutions.ulsplus.ui.medicacao.substanciasEmComum
import upca.example.healthsolutions.ulsplus.ui.medicacao.substanciasRepetidas
import upca.example.healthsolutions.ulsplus.ui.medicacao.textoAvisoRepetido
import upca.example.healthsolutions.ulsplus.ui.medicacao.textoSubstanciasDaLista
import upca.example.healthsolutions.ulsplus.ui.medicacao.tituloSubstancias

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

    // ROADMAP M5.2: marcas diferentes com a mesma substância ativa (dados inventados)
    private val comSubstancia = listOf(
        Medicacao(id = "4", nome = "Marca A 500 mg", codigoMedicamento = "1111111", substanciasAtivas = listOf("Substância X")),
        Medicacao(id = "5", nome = "Marca B", codigoMedicamento = "2222222", substanciasAtivas = listOf("Substância Y"), suspensa = true)
    )

    @Test
    fun outraMarcaComAMesmaSubstancia_eRepetido() {
        val nova = Medicacao(nome = "Marca C 1 g", codigoMedicamento = "3333333", substanciasAtivas = listOf("substancia x"))
        val outra = medicamentoRepetido(nova, comSubstancia)
        assertEquals("4", outra?.id)
        assertTrue(textoAvisoRepetido(outra!!, nova).contains("mesma substância ativa: substância x"))
    }

    @Test
    fun associacaoQueIncluiASubstancia_eRepetido() {
        val nova = Medicacao(nome = "Marca D", substanciasAtivas = listOf("Substância Z", "Substância X"))
        assertEquals("4", medicamentoRepetido(nova, comSubstancia)?.id)
        assertEquals(listOf("Substância X"), substanciasEmComum(nova.substanciasAtivas, comSubstancia[0].substanciasAtivas))
    }

    @Test
    fun substanciasDiferentesOuSuspenso_naoERepetido() {
        assertNull(medicamentoRepetido(Medicacao(nome = "Marca E", substanciasAtivas = listOf("Substância W")), comSubstancia))
        assertNull(medicamentoRepetido(Medicacao(nome = "Marca F", substanciasAtivas = listOf("Substância Y")), comSubstancia))
    }

    @Test
    fun semSubstancias_comparaSoONome() {
        assertNull(medicamentoRepetido(Medicacao(nome = "Marca G"), comSubstancia))
        assertTrue(textoAvisoRepetido(comSubstancia[0], Medicacao(nome = "marca a")).startsWith("Já tem «Marca A 500 mg»"))
    }

    @Test
    fun oSalNaoConta() {
        assertEquals("metformina", substanciaParaComparar("Cloridrato de metformina"))
        assertEquals("acido acetilsalicilico", substanciaParaComparar("Ácido acetilsalicílico"))
        assertEquals(listOf("Metformina"), substanciasEmComum(listOf("Metformina"), listOf("Cloridrato de metformina")))
    }

    @Test
    fun avisoDaSubstancia_soQuandoSaoMedicamentosDiferentes() {
        val outra = comSubstancia[0]
        assertTrue(repetidoPelaSubstancia(outra, Medicacao(nome = "Marca C", substanciasAtivas = listOf("Substância X"))))
        assertTrue(!repetidoPelaSubstancia(outra, Medicacao(nome = "Marca A 1 g", substanciasAtivas = listOf("Substância X"))))
    }

    @Test
    fun lista_mostraOsQueTemAMesmaSubstancia() {
        val lista = comSubstancia + listOf(
            Medicacao(id = "6", nome = "Marca D", substanciasAtivas = listOf("substancia x", "Substância Y")),
            Medicacao(id = "7", nome = "Marca E", substanciasAtivas = listOf("Substância W"))
        )
        // a Marca B está em pausa, por isso a substância Y não conta
        val repetidas = substanciasRepetidas(lista)
        assertEquals(setOf("4", "6"), repetidas.keys)
        assertEquals("Atenção: 2 medicamentos têm a mesma substância", tituloSubstancias(repetidas))
        assertEquals("Marca A 500 mg e Marca D têm a mesma substância ativa: substância x.", textoSubstanciasDaLista(lista, repetidas))
        assertTrue(substanciasRepetidas(listOf(lista[0])).isEmpty())
    }

    @Test
    fun semSubstancias_ficaPorVerificar() {
        assertTrue(MedicamentoFormViewState(nome = "Marca A").substanciaPorVerificar)
        assertTrue(!MedicamentoFormViewState(nome = "").substanciaPorVerificar)
        assertTrue(!MedicamentoFormViewState(nome = "Marca A", substancias = listOf("Substância X")).substanciaPorVerificar)
        assertTrue(!MedicamentoFormViewState(nome = "Marca A", aConsultar = true).substanciaPorVerificar)
    }
}
