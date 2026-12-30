package upca.example.healthsolutions.ulsplus

import com.google.firebase.Timestamp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import upca.example.healthsolutions.ulsplus.models.EstadoToma
import upca.example.healthsolutions.ulsplus.models.Toma
import upca.example.healthsolutions.ulsplus.ui.medicacao.naoConfirmadasHoje
import upca.example.healthsolutions.ulsplus.ui.medicacao.textoAvisoCuidador
import java.util.Calendar
import java.util.Date

// ROADMAP M8.2: aviso ao cuidador iniciado pelo utente
class AvisoCuidadorTest {

    private val agora : Date = Calendar.getInstance().apply {
        set(2026, Calendar.DECEMBER, 28, 15, 0, 0); set(Calendar.MILLISECOND, 0)
    }.time

    private fun toma(minutosAntes : Long, estado : EstadoToma = EstadoToma.agendada) =
        Toma(id = "$minutosAntes", idMedicacao = "a", dataHora = Timestamp(Date(agora.time - minutosAntes * 60_000L)), estado = estado)

    @Test
    fun contaSoAsDeHojePorConfirmar() {
        val tomas = listOf(
            toma(120),                              // hoje, passou o prazo
            toma(60, EstadoToma.naoConfirmada),     // hoje
            toma(10),                               // ainda dentro do prazo
            toma(180, EstadoToma.tomada),
            toma(24 * 60, EstadoToma.naoConfirmada) // ontem
        )
        assertEquals(2, naoConfirmadasHoje(tomas, agora, 30))
    }

    @Test
    fun mensagem_semNomeDoMedicamento() {
        val texto = textoAvisoCuidador("Maria Silva")
        assertEquals("Olá Maria. Hoje ficou uma toma da minha medicação por confirmar. Podes ligar-me quando puderes?", texto)
        assertFalse(texto.contains("Medicamento A"))
    }
}
