package upca.example.healthsolutions.ulsplus

import org.junit.Assert.assertEquals
import org.junit.Test
import upca.example.healthsolutions.ulsplus.models.Medicamento
import upca.example.healthsolutions.ulsplus.ui.medicacao.TextoCaixa
import upca.example.healthsolutions.ulsplus.ui.medicacao.lerTextoCaixa
import upca.example.healthsolutions.ulsplus.ui.medicacao.ordenarCandidatos

class TextoCaixaTest {
    @Test
    fun reconheceNumeroIdentificadoEFormaNoPlural() {
        val texto = lerTextoCaixa("Sodolac 400 mg\nCápsulas\nN.º de registo: 5998190")
        assertEquals(TextoCaixa("5998190", "Sodolac", "400 mg", "Cápsula"), texto)
    }

    @Test
    fun naoConfundeLoteOuSerieComNumeroNacional() {
        val texto = lerTextoCaixa("Ben-U-Ron\n500 mg\nComprimidos\nLote 3854585\nSN 5397435")
        assertEquals(TextoCaixa("", "Ben-U-Ron", "500 mg", "Comprimido"), texto)
        assertEquals("", lerTextoCaixa("NN 3854585\nNN 5397435").numero)
    }

    @Test
    fun ordenaPorDoseEFormaSemEliminarAlternativas() {
        val texto = lerTextoCaixa("Ben-U-Ron 500mg\nComprimidos")
        val capsula = Medicamento(nome = "Ben-U-Ron", forma = "Cápsula", dosagem = "500 mg")
        val comprimido = Medicamento(nome = "Ben-U-Ron", forma = "Comprimido", dosagem = "500 mg")
        val outraDose = Medicamento(nome = "Ben-U-Ron", forma = "Comprimido", dosagem = "1000 mg")
        val fichas = ordenarCandidatos(texto, listOf(outraDose, capsula, comprimido))
        assertEquals(listOf(comprimido, capsula, outraDose), fichas)
    }
}
