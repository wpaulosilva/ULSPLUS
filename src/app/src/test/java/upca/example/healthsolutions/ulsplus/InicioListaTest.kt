package upca.example.healthsolutions.ulsplus

import com.google.firebase.Timestamp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import upca.example.healthsolutions.ulsplus.models.EstadoToma
import upca.example.healthsolutions.ulsplus.models.Medicacao
import upca.example.healthsolutions.ulsplus.models.Toma
import upca.example.healthsolutions.ulsplus.ui.medicacao.ordenarParaLista
import upca.example.healthsolutions.ulsplus.ui.medicacao.podeConfirmarJa
import upca.example.healthsolutions.ulsplus.ui.medicacao.proximaPorConfirmar
import java.util.Calendar
import java.util.Date

// Saudação com nome, próxima toma do Início e ordem da lista da medicação
class InicioListaTest {

    private val agora : Calendar = Calendar.getInstance().apply {
        set(2026, Calendar.DECEMBER, 28, 15, 0, 0); set(Calendar.MILLISECOND, 0)
    }

    private fun toma(id : String, minutos : Long, estado : EstadoToma = EstadoToma.agendada) =
        Toma(id = id, idMedicacao = "a", dataHora = Timestamp(Date(agora.timeInMillis + minutos * 60_000L)), estado = estado)

    @Test
    fun saudacaoUsaSoOPrimeiroNome() {
        assertEquals("Boa tarde, Maria!", saudacaoComNome("Boa tarde!", "  Maria da Silva "))
        assertEquals("Boa tarde!", saudacaoComNome("Boa tarde!", null))
        assertEquals("Boa tarde!", saudacaoComNome("Boa tarde!", "   "))
    }

    @Test
    fun tomaDeOntemPorConfirmar_naoEAProxima() {
        val tomas = listOf(toma("ontem", -24 * 60), toma("ha10min", -10), toma("logo", 120))
        assertEquals("ha10min", proximaPorConfirmar(tomas, agora.time, 30)?.id)
        // com 5 minutos de prazo, a de há 10 minutos também já passou
        assertEquals("logo", proximaPorConfirmar(tomas, agora.time, 5)?.id)
    }

    @Test
    fun tomeiSoAPartirDeUmaHoraAntes() {
        assertTrue(podeConfirmarJa(toma("ja", -10), agora.time))
        assertTrue(podeConfirmarJa(toma("daqui50", 50), agora.time))
        assertFalse(podeConfirmarJa(toma("daqui2h", 120), agora.time))
    }

    @Test
    fun tomasJaConfirmadas_naoContam() {
        assertNull(proximaPorConfirmar(listOf(toma("t", 60, EstadoToma.tomada)), agora.time, 30))
    }

    @Test
    fun pausadosETerminadosVaoParaOFim() {
        val ontem = Timestamp(Date(agora.timeInMillis - 2 * 24 * 3_600_000L))
        val lista = listOf(
            Medicacao(id = "pausa", suspensa = true),
            Medicacao(id = "a"),
            Medicacao(id = "fim", dataFim = ontem),
            Medicacao(id = "b")
        )
        assertEquals(listOf("a", "b", "pausa", "fim"), ordenarParaLista(lista, agora).map { it.id })
    }
}
