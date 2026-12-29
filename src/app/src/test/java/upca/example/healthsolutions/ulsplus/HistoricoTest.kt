package upca.example.healthsolutions.ulsplus

import com.google.firebase.Timestamp
import org.junit.Assert.assertEquals
import org.junit.Test
import upca.example.healthsolutions.ulsplus.models.EstadoToma
import upca.example.healthsolutions.ulsplus.models.Toma
import upca.example.healthsolutions.ulsplus.ui.medicacao.EstadoVisivel
import upca.example.healthsolutions.ulsplus.ui.medicacao.agruparPorDia
import upca.example.healthsolutions.ulsplus.ui.medicacao.estadoVisivel
import upca.example.healthsolutions.ulsplus.ui.medicacao.resumoSemana
import upca.example.healthsolutions.ulsplus.ui.medicacao.tomasExpiradas
import java.util.Calendar
import java.util.Date

// ROADMAP M5.3: histórico e tomas não confirmadas
class HistoricoTest {

    // segunda-feira, 28/12/2026 às 15:00
    private val agora : Date = Calendar.getInstance().apply {
        set(2026, Calendar.DECEMBER, 28, 15, 0, 0); set(Calendar.MILLISECOND, 0)
    }.time

    private fun toma(id : String, minutosAntes : Long, estado : EstadoToma = EstadoToma.agendada) =
        Toma(id = id, idMedicacao = "a", dataHora = Timestamp(Date(agora.time - minutosAntes * 60_000L)), estado = estado)

    @Test
    fun estados_conformeOPrazoDe30Minutos() {
        assertEquals(EstadoVisivel.TOMADA, estadoVisivel(toma("1", 120, EstadoToma.tomada), agora, 30))
        assertEquals(EstadoVisivel.A_CONFIRMAR, estadoVisivel(toma("2", 10), agora, 30))
        assertEquals(EstadoVisivel.NAO_CONFIRMADA, estadoVisivel(toma("3", 45), agora, 30))
        assertEquals(EstadoVisivel.NAO_CONFIRMADA, estadoVisivel(toma("4", 45, EstadoToma.adiada), agora, 30))
        assertEquals(EstadoVisivel.POR_TOMAR, estadoVisivel(toma("5", -60), agora, 30))
    }

    @Test
    fun expiradas_soAsPendentesForaDoPrazo() {
        val tomas = listOf(
            toma("1", 45), toma("2", 10), toma("3", 45, EstadoToma.tomada),
            toma("4", 60, EstadoToma.naoConfirmada), toma("5", 90, EstadoToma.notificada)
        )
        assertEquals(listOf("1", "5"), tomasExpiradas(tomas, agora, 30).map { it.id })
        // com um prazo maior, a de há 45 minutos ainda pode ser confirmada
        assertEquals(listOf("5"), tomasExpiradas(tomas, agora, 60).map { it.id })
    }

    @Test
    fun agrupar_hojeOntemEDeixaDeForaOsProximosDias() {
        val tomas = listOf(
            toma("hoje", 60, EstadoToma.tomada),
            toma("ontem", 24 * 60, EstadoToma.tomada),
            toma("ha2dias", 2 * 24 * 60, EstadoToma.naoConfirmada),
            toma("amanha", -24 * 60)
        )
        val dias = agruparPorDia(tomas, agora)
        assertEquals(listOf("Hoje", "Ontem", "Sábado, 26/12"), dias.map { it.first })
        assertEquals(2 to 3, resumoSemana(tomas, agora))
    }
}
