package upca.example.healthsolutions.ulsplus

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import upca.example.healthsolutions.ulsplus.models.Medicacao
import upca.example.healthsolutions.ulsplus.ui.medicacao.linhasPdfMedicacao
import upca.example.healthsolutions.ulsplus.ui.medicacao.textoPartilha

// ROADMAP M5.1: texto que o utente partilha (Figma «Partilhar PDF»)
class PartilhaTest {

    @Test
    fun partilha_listaComDoseHorarioEAviso() {
        val texto = textoPartilha(listOf(
            Medicacao(id = "a", nome = "Medicamento A", dose = "1 comprimido",
                horarios = listOf("08:00", "20:00"), diasSemana = "1111111"),
            Medicacao(id = "b", nome = "Medicamento B", seNecessario = true)
        ))
        val linhas = texto.lines()
        assertEquals("A minha medicação", linhas.first())
        assertTrue(linhas.any { it.startsWith("• Medicamento A · 1 comprimido — ") && "08:00" in it && "20:00" in it })
        assertTrue(linhas.any { it.startsWith("• Medicamento B — ") && "Só se precisar" in it })
        assertTrue(texto.endsWith("Confirme sempre com o médico ou farmacêutico."))
    }

    @Test
    fun partilha_comNomeDoUtente() {
        assertEquals("Medicação de Maria", textoPartilha(emptyList(), "Maria").lines().first())
    }

    // ROADMAP M5.5: o que vai no PDF (dados inventados)
    @Test
    fun pdf_temTituloMedicamentosESubstancias() {
        val linhas = linhasPdfMedicacao(listOf(
            Medicacao(nome = "Medicamento A", dose = "1 comprimido", horarios = listOf("08:00"), diasSemana = "1111111",
                substanciasAtivas = listOf("Substância X", "Substância Y")),
            Medicacao(nome = "Medicamento B", seNecessario = true, suspensa = true)
        ), nome = "Ana")
        assertEquals("Medicação de Ana", linhas.first().texto)
        assertTrue(linhas.first().titulo)
        val textos = linhas.map { it.texto }
        assertTrue("Medicamento A" in textos)
        assertTrue("Dose: 1 comprimido" in textos)
        assertTrue("Substância ativa: Substância X e Substância Y" in textos)
        assertTrue("Medicamento B (em pausa)" in textos)
        assertTrue(textos.last().startsWith("Lista escrita pelo utente"))
    }
}
