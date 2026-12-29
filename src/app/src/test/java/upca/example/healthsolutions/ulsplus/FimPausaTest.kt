package upca.example.healthsolutions.ulsplus

import com.google.firebase.Timestamp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import upca.example.healthsolutions.ulsplus.models.Medicacao
import upca.example.healthsolutions.ulsplus.ui.medicacao.ERRO_FIM_PASSOU
import upca.example.healthsolutions.ulsplus.ui.medicacao.proximasTomas
import upca.example.healthsolutions.ulsplus.ui.medicacao.textoData
import upca.example.healthsolutions.ulsplus.ui.medicacao.textoHorario
import upca.example.healthsolutions.ulsplus.ui.medicacao.textoPartilha
import upca.example.healthsolutions.ulsplus.ui.medicacao.textoProximaToma
import upca.example.healthsolutions.ulsplus.ui.medicacao.validarFim
import java.util.Calendar
import java.util.Date

// ROADMAP M5.1: fim do tratamento e medicamento em pausa
class FimPausaTest {

    // segunda-feira, 28/12/2026, 10:00
    private val agora : Calendar = Calendar.getInstance().apply {
        set(2026, Calendar.DECEMBER, 28, 10, 0, 0); set(Calendar.MILLISECOND, 0)
    }

    private fun dia(ano : Int, mes : Int, d : Int, h : Int = 12) : Date =
        Calendar.getInstance().apply { set(ano, mes, d, h, 0, 0); set(Calendar.MILLISECOND, 0) }.time

    private val base = Medicacao(id = "a", nome = "Medicamento A", horarios = listOf("13:00", "20:00"), diasSemana = "1111111")

    @Test
    fun semFim_seteDiasDeTomas() {
        assertEquals(16, proximasTomas(base, agora).size)
    }

    @Test
    fun comFim_paraNoUltimoDiaContandoODiaTodo() {
        val m = base.copy(dataFim = Timestamp(dia(2026, Calendar.DECEMBER, 29, 8)))
        val tomas = proximasTomas(m, agora)
        // 28 às 13h e 20h, 29 às 13h e 20h
        assertEquals(4, tomas.size)
        assertEquals(29, tomas.last().get(Calendar.DAY_OF_MONTH))
        assertEquals(20, tomas.last().get(Calendar.HOUR_OF_DAY))
    }

    @Test
    fun inicioNoFuturo_soComecaNesseDia() {
        val m = base.copy(dataInicio = Timestamp(dia(2026, Calendar.DECEMBER, 31, 0)))
        assertEquals(31, proximasTomas(m, agora).first().get(Calendar.DAY_OF_MONTH))
    }

    @Test
    fun emPausa_semTomasNemLembretes() {
        val m = base.copy(suspensa = true)
        assertTrue(proximasTomas(m, agora).isEmpty())
        assertEquals("Em pausa · sem lembretes", textoProximaToma(m, agora))
        assertTrue(textoPartilha(listOf(m)).contains("(em pausa)"))
    }

    @Test
    fun fimPassado_tratamentoTerminado() {
        val m = base.copy(dataFim = Timestamp(dia(2026, Calendar.DECEMBER, 27)))
        assertEquals("Tratamento terminado", textoProximaToma(m, agora))
        assertEquals(ERRO_FIM_PASSOU, validarFim(m.dataFim!!.toDate(), agora))
    }

    @Test
    fun fimHojeOuDepois_eValido() {
        assertNull(validarFim(dia(2026, Calendar.DECEMBER, 28, 0), agora))
        assertNull(validarFim(null, agora))
    }

    @Test
    fun horarioMostraAte() {
        assertEquals("5 de janeiro de 2027", textoData(dia(2027, Calendar.JANUARY, 5)))
        val m = base.copy(dataFim = Timestamp(dia(2027, Calendar.JANUARY, 5)))
        assertEquals("Todos os dias · 13:00, 20:00 · até 5 de janeiro de 2027", textoHorario(m))
    }
}
