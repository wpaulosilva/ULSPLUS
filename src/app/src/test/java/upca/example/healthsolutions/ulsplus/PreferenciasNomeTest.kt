package upca.example.healthsolutions.ulsplus

import org.junit.Assert.assertEquals
import org.junit.Test
import upca.example.healthsolutions.ulsplus.repositories.nomePreferencias

class PreferenciasNomeTest {
    @Test
    fun nome_porContaOuSemSessao() {
        assertEquals("perguntas_abc123", nomePreferencias("perguntas", "abc123"))
        assertEquals("perguntas_sem_sessao", nomePreferencias("perguntas", null))
        assertEquals("perguntas_sem_sessao", nomePreferencias("perguntas", " "))
    }
}
