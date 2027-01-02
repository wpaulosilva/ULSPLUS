package upca.example.healthsolutions.ulsplus

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import upca.example.healthsolutions.ulsplus.models.Cuidador
import upca.example.healthsolutions.ulsplus.ui.contactos.contactos
import upca.example.healthsolutions.ulsplus.ui.contactos.textoOuvirContactos
import upca.example.healthsolutions.ulsplus.ui.cuidadores.textoOuvirCuidadores
import upca.example.healthsolutions.ulsplus.ui.cuidadores.textoPrivacidadeCuidadores
import upca.example.healthsolutions.ulsplus.ui.perfil.TEXTO_APAGAR_CONTA
import upca.example.healthsolutions.ulsplus.ui.perfil.textoOuvirPerfil
import upca.example.healthsolutions.ulsplus.ui.pontos.textoOuvirPontos

// ROADMAP M1.4: o «Ouvir» diz o mesmo que está escrito no ecrã
class TextoOuvirTest {

    @Test
    fun contactos_dizTodosOsNumeros() {
        val texto = textoOuvirContactos()
        contactos.forEach { assertTrue(it.nome, texto.contains("${it.nome}: ${it.numero}.")) }
        assertFalse(texto.contains(".."))
    }

    @Test
    fun cuidadores_dizNomesEPrivacidade_semTelefone() {
        val texto = textoOuvirCuidadores(listOf(Cuidador(id = "a", nome = "Cuidador A", telefone = "900 000 000")), false)
        assertTrue(texto.contains("Cuidador A"))
        assertTrue(texto.contains(textoPrivacidadeCuidadores(false)))
        assertFalse(texto.contains("900"))
        assertTrue(textoOuvirCuidadores(emptyList(), false).contains("Ainda não adicionou"))
    }

    @Test
    fun pontos_dizSaldoNivelERegras() {
        val texto = textoOuvirPontos(saldo = 1, acumulados = 15)
        assertTrue(texto.startsWith("Tem 1 ponto. Nível 2: Aprendiz."))
        assertTrue(texto.contains("Cada resposta certa num quiz: 5 pontos."))
        assertTrue(texto.contains("Tomar a medicação não dá pontos."))
    }

    @Test
    fun perfil_dizPrazoEApagarConta() {
        val texto = textoOuvirPerfil(30, "2 lembretes · 100% tocaram até 1 minuto depois da hora.")
        assertTrue(texto.contains("30 minutos"))
        assertTrue(texto.contains(TEXTO_APAGAR_CONTA))
        assertFalse(texto.contains("·"))
    }
}
