package upca.example.healthsolutions.ulsplus

import com.google.firebase.Timestamp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import upca.example.healthsolutions.ulsplus.models.Cuidador
import upca.example.healthsolutions.ulsplus.models.EstadoToma
import upca.example.healthsolutions.ulsplus.models.Toma
import upca.example.healthsolutions.ulsplus.ui.cuidadores.juntarOuTrocar
import upca.example.healthsolutions.ulsplus.ui.medicacao.textoUltimaVez
import upca.example.healthsolutions.ulsplus.ui.medicacao.ultimasTomadas
import java.util.Calendar
import java.util.Date

// ROADMAP M5.3 («Tomei agora» nos medicamentos «Só se precisar») e M8.1 (editar cuidador)
class SoSePrecisarCuidadorTest {

    private val agora : Date = Calendar.getInstance().apply {
        set(2026, Calendar.DECEMBER, 28, 15, 0, 0); set(Calendar.MILLISECOND, 0)
    }.time

    private fun em(diasAntes : Int, h : Int, m : Int = 0) = Calendar.getInstance().apply {
        time = agora; add(Calendar.DAY_OF_YEAR, -diasAntes); set(Calendar.HOUR_OF_DAY, h); set(Calendar.MINUTE, m)
    }.time

    @Test
    fun ultimaTomadaDeCadaMedicamento() {
        val tomas = listOf(
            Toma(id = "1", idMedicacao = "a", dataHora = Timestamp(em(1, 9)), estado = EstadoToma.tomada),
            Toma(id = "2", idMedicacao = "a", dataHora = Timestamp(em(0, 14, 20)), estado = EstadoToma.tomada),
            Toma(id = "3", idMedicacao = "a", dataHora = Timestamp(em(0, 14, 50)), estado = EstadoToma.agendada),
            Toma(id = "4", idMedicacao = "b", dataHora = Timestamp(em(0, 8)), estado = EstadoToma.naoConfirmada)
        )
        val ultimas = ultimasTomadas(tomas)
        assertEquals(em(0, 14, 20), ultimas["a"])
        assertTrue("b" !in ultimas)
    }

    @Test
    fun textoDaUltimaVez() {
        assertEquals("Última vez: hoje às 14:20", textoUltimaVez(em(0, 14, 20), agora))
        assertEquals("Última vez: ontem às 09:00", textoUltimaVez(em(1, 9), agora))
        assertEquals("Última vez: 25/12 às 21:05", textoUltimaVez(em(3, 21, 5), agora))
    }

    @Test
    fun editarCuidador_trocaSemMudarAOrdem() {
        val lista = listOf(Cuidador("1", "Ana", "912 345 678", true), Cuidador("2", "Rui", "913 000 000", true))
        val editada = juntarOuTrocar(lista, Cuidador("1", "Ana Maria", "914 000 000", true))
        assertEquals(listOf("Ana Maria", "Rui"), editada.map { it.nome })
        assertEquals(3, juntarOuTrocar(lista, Cuidador("3", "Eva", "915 000 000", true)).size)
    }
}
