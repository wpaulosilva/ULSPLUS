package upca.example.healthsolutions.ulsplus

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import upca.example.healthsolutions.ulsplus.repositories.ChecklistRepository
import upca.example.healthsolutions.ulsplus.ui.cuidadores.ERRO_CUIDADOR_NOME
import upca.example.healthsolutions.ulsplus.ui.cuidadores.ERRO_CUIDADOR_TELEFONE
import upca.example.healthsolutions.ulsplus.ui.cuidadores.formatarTelefone
import upca.example.healthsolutions.ulsplus.ui.cuidadores.limparTelefone
import upca.example.healthsolutions.ulsplus.ui.cuidadores.validarCuidador
import upca.example.healthsolutions.ulsplus.ui.cuidadores.ERRO_NOME_UTENTE
import upca.example.healthsolutions.ulsplus.ui.cuidadores.pedirNomeDoUtente
import upca.example.healthsolutions.ulsplus.models.Cuidador
import upca.example.healthsolutions.ulsplus.ui.seguranca.ChecklistViewState

// ROADMAP M8.1 (cuidadores) e checklist «A minha casa é segura?»
class CuidadoresChecklistTest {

    @Test
    fun telefone_aceitaEspacosEIndicativo() {
        assertEquals("912345678", limparTelefone("912 345 678"))
        assertEquals("912345678", limparTelefone("+351 912 345 678"))
        assertEquals("912345678", limparTelefone("00351912345678"))
        assertEquals("912 345 678", formatarTelefone("+351912345678"))
    }

    @Test
    fun validar_mostraOsTresErrosDoFigma() {
        val erros = validarCuidador("  ", "12345")
        assertEquals(ERRO_CUIDADOR_NOME, erros.nome)
        assertEquals(ERRO_CUIDADOR_TELEFONE, erros.telefone)
        assertFalse(validarCuidador("Maria", "912 345 678").algum)
    }

    @Test
    fun checklist_guardaEContaOsVerificados() {
        val texto = ChecklistRepository.escreverVerificados(setOf(4, 0, 2))
        assertEquals("0,2,4", texto)
        assertEquals(setOf(0, 2, 4), ChecklistRepository.lerVerificados(texto))
        assertTrue(ChecklistRepository.lerVerificados(null).isEmpty())
        // índices que já não existem na lista não contam
        assertEquals(2, ChecklistViewState(verificados = setOf(0, 5, 9)).feitos)
    }

    // ROADMAP M8.1: o primeiro cuidador exige o nome do utente (dados inventados)
    @Test
    fun primeiroCuidador_semNomeDoUtente_pedeONome() {
        assertTrue(pedirNomeDoUtente(emptyList(), null, null))
        assertTrue(pedirNomeDoUtente(emptyList(), null, "  "))
        assertFalse(pedirNomeDoUtente(emptyList(), null, "Ana"))
        assertFalse(pedirNomeDoUtente(listOf(Cuidador("1", "Maria", "912 345 678", true)), null, null))
        assertEquals(ERRO_NOME_UTENTE, validarCuidador("Maria", "912 345 678", "").nomeUtente)
        assertFalse(validarCuidador("Maria", "912 345 678", "Ana").algum)
        assertFalse(validarCuidador("Maria", "912 345 678", null).algum)
    }
}
