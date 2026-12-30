package upca.example.healthsolutions.ulsplus

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import upca.example.healthsolutions.ulsplus.models.Medicamento
import upca.example.healthsolutions.ulsplus.ui.medicamentos.agruparMedicamentos
import upca.example.healthsolutions.ulsplus.ui.medicamentos.informacaoAntiga
import upca.example.healthsolutions.ulsplus.ui.medicamentos.nomeComDosagem
import upca.example.healthsolutions.ulsplus.ui.medicamentos.paraQueServe
import upca.example.healthsolutions.ulsplus.ui.medicamentos.pesquisarMedicamentos
import upca.example.healthsolutions.ulsplus.ui.medicamentos.podePesquisar
import upca.example.healthsolutions.ulsplus.ui.medicamentos.textoOuvirMedicamento
import upca.example.healthsolutions.ulsplus.ui.medicamentos.textoParaPesquisar
import java.util.Calendar
import java.util.Date

// ROADMAP M4.3: pesquisa de medicamentos (dados inventados)
class PesquisaMedicamentosTest {

    private fun med(codigo : String, nome : String, dosagem : String, forma : String = "Comprimido",
                    laboratorio : String = "Lab 1", pt : Boolean = false, substancia : String = "Substância X") =
        Medicamento(codigo = codigo, nome = nome, dosagem = dosagem, forma = forma, laboratorio = laboratorio,
            apresentacaoPt = pt, substanciasAtivas = listOf(substancia))

    private val lista = agruparMedicamentos(listOf(
        med("1", "Zeta", "10 mg"),
        med("2", "Zeta", "2,5 mg"),
        med("3", "Zeta", "5 mg"),
        med("4", "Ação-Forte", "500 mg", forma = "Cápsula", substancia = "Ácido Y"),
        med("5", "Zeta", "50 mg")
    ))

    private fun nomes(pesquisa : String) = pesquisarMedicamentos(lista, pesquisa).map { nomeComDosagem(it.medicamento) }

    @Test
    fun ordenaPeloNomeEPelaDosagem() {
        assertEquals(listOf("Ação-Forte 500 mg", "Zeta 2,5 mg", "Zeta 5 mg", "Zeta 10 mg", "Zeta 50 mg"), nomes(""))
    }

    @Test
    fun procuraSemAcentosNemHifen_ePelaSubstancia() {
        assertEquals(listOf("Ação-Forte 500 mg"), nomes("acaofor"))
        assertEquals(listOf("Ação-Forte 500 mg"), nomes(" ação-forte "))
        assertEquals(listOf("Ação-Forte 500 mg"), nomes("acido"))
        assertEquals(listOf("Ação-Forte 500 mg"), nomes("capsula"))
    }

    @Test
    fun aDosagemNaoSeConfunde() {
        assertEquals(listOf("Zeta 2,5 mg"), nomes("zeta 2.5mg"))
        assertEquals(listOf("Zeta 5 mg", "Zeta 50 mg"), nomes("zeta 5"))   // e não o 2,5 mg
        assertEquals(emptyList<String>(), nomes("zeta 20"))
        assertEquals(emptyList<String>(), nomes("não existe"))
    }

    @Test
    fun caixasDoMesmoMedicamento_ficamNumaLinha_eGanhaAPortuguesa() {
        val linhas = agruparMedicamentos(listOf(med("EU-1", "Zeta", "5 mg"), med("9", "Zeta", "5 mg", pt = true), med("EU-2", "Zeta", "5 mg")))
        assertEquals(listOf("9"), linhas.map { it.medicamento.codigo })
        assertFalse(linhas[0].mostrarLaboratorio)
    }

    @Test
    fun nomesIguaisDeLaboratoriosDiferentes_ficamSeparados() {
        val linhas = agruparMedicamentos(listOf(med("1", "Zeta", "5 mg", laboratorio = "Lab 2"), med("2", "Zeta", "5 mg"), med("3", "Zeta", "10 mg")))
        assertEquals(listOf("Lab 1" to true, "Lab 2" to true, "Lab 1" to false), linhas.map { it.medicamento.laboratorio to it.mostrarLaboratorio })
    }

    @Test
    fun fichaIncompleta_naoFalha() {
        assertEquals(emptyList<Any>(), agruparMedicamentos(listOf(Medicamento(codigo = "1"))))
        assertEquals("Zeta", nomeComDosagem(agruparMedicamentos(listOf(Medicamento(codigo = "1", nome = "Zeta")))[0].medicamento))
    }

    @Test
    fun explicacaoSimples_soDepoisDeRevista() {
        val m = Medicamento(nome = "Zeta", explicacaoSimples = "simples", indicacoes = "oficial")
        assertEquals("oficial", paraQueServe(m))
        assertEquals("simples", paraQueServe(m.copy(verificado = true)))
        assertNull(paraQueServe(Medicamento(explicacaoSimples = "simples")))
        assertFalse(textoOuvirMedicamento(m).contains("simples"))
    }

    @Test
    fun ouvir_dizOsAvisosAntesDosTextosLongos() {
        val texto = textoOuvirMedicamento(Medicamento(nome = "Zeta", indicacoes = "x".repeat(5000)))
        assertTrue(texto.indexOf("Não sabemos de quando") in 0..200)
        assertTrue(texto.indexOf("Tome sempre a dose") in 0..300)
        assertFalse(texto.contains(".."))
    }

    @Test
    fun informacaoComMaisDeCincoAnos_levaAviso() {
        val agora = Date()
        fun haAnos(anos : Int, dias : Int) = Calendar.getInstance().apply { time = agora; add(Calendar.YEAR, -anos); add(Calendar.DAY_OF_YEAR, -dias) }.time
        assertFalse(informacaoAntiga(haAnos(4, 0), agora))
        assertTrue(informacaoAntiga(haAnos(5, 1), agora))
        assertTrue(informacaoAntiga(null, agora))
    }

    // os mesmos exemplos estão em dados/medicamentos/test_infomed.py: o importador tem de escrever igual
    @Test
    fun textoParaPesquisar_igualAoImportador() {
        assertEquals("benuron 500 mg", textoParaPesquisar("Ben-u-ron 500mg"))
        assertEquals("acido acetilsalicilico 2,5 mg", textoParaPesquisar("Ácido  Acetilsalicílico 2.5 mg"))
        assertEquals("amoxicilina acido clavulanico", textoParaPesquisar("Amoxicilina + Ácido clavulânico"))
        assertEquals("comprimido revestido por pelicula", textoParaPesquisar("Comprimido revestido por película"))
    }

    @Test
    fun podePesquisar_soComDuasLetras() {
        assertFalse(podePesquisar(""))
        assertFalse(podePesquisar("  b "))
        assertTrue(podePesquisar("be"))
        assertTrue(podePesquisar("Ben-u-ron"))
    }
}
