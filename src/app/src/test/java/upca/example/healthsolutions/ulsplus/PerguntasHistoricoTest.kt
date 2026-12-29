package upca.example.healthsolutions.ulsplus

import com.google.firebase.Timestamp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import upca.example.healthsolutions.ulsplus.models.EstadoToma
import upca.example.healthsolutions.ulsplus.models.Pergunta
import upca.example.healthsolutions.ulsplus.models.Toma
import upca.example.healthsolutions.ulsplus.ui.medicacao.textoPartilhaHistorico
import upca.example.healthsolutions.ulsplus.ui.perguntas.ordenarPerguntas
import upca.example.healthsolutions.ulsplus.ui.perguntas.porPerguntar
import java.util.Calendar
import java.util.Date

// ROADMAP M3.3 («Já perguntei») e M5.3 (partilhar o histórico)
class PerguntasHistoricoTest {

    @Test
    fun perguntasFeitasVaoParaBaixo() {
        val lista = listOf(Pergunta("3", "C", jaPerguntei = true), Pergunta("2", "B"), Pergunta("1", "A"))
        assertEquals(listOf("B", "A", "C"), ordenarPerguntas(lista).map { it.texto })
        assertEquals(listOf("B", "A"), porPerguntar(lista).map { it.texto })
    }

    private val agora : Date = Calendar.getInstance().apply {
        set(2026, Calendar.DECEMBER, 28, 15, 0, 0); set(Calendar.MILLISECOND, 0)
    }.time

    private fun em(h : Int) = Timestamp(Calendar.getInstance().apply {
        time = agora; set(Calendar.HOUR_OF_DAY, h); set(Calendar.MINUTE, 0)
    }.time)

    @Test
    fun historicoPartilhadoSoComTomasPassadas() {
        val tomas = listOf(
            Toma(id = "1", idMedicacao = "a", dataHora = em(8), estado = EstadoToma.tomada),
            Toma(id = "2", idMedicacao = "a", dataHora = em(13), estado = EstadoToma.naoConfirmada),
            Toma(id = "3", idMedicacao = "a", dataHora = em(20))
        )
        val texto = textoPartilhaHistorico(tomas, { "Medicamento A" }, agora, 30)
        assertTrue(texto.contains("1 de 2 tomas confirmadas"))
        assertTrue(texto.contains("• 08:00 Medicamento A — tomada"))
        assertTrue(texto.contains("• 13:00 Medicamento A — não confirmada"))
        assertFalse(texto.contains("20:00"))
        assertTrue(texto.contains("Hoje"))
    }
}
