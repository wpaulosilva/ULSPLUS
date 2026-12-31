package upca.example.healthsolutions.ulsplus

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import upca.example.healthsolutions.ulsplus.models.Medicacao
import upca.example.healthsolutions.ulsplus.ui.medicacao.ERRO_SEM_DIAS
import upca.example.healthsolutions.ulsplus.ui.medicacao.ERRO_SEM_HORAS
import upca.example.healthsolutions.ulsplus.ui.medicacao.ERRO_SEM_NOME
import upca.example.healthsolutions.ulsplus.ui.medicacao.MedicamentoFormViewState
import upca.example.healthsolutions.ulsplus.ui.medicacao.datasDasTomas
import upca.example.healthsolutions.ulsplus.ui.medicacao.diasParaTexto
import upca.example.healthsolutions.ulsplus.ui.medicacao.proximaToma
import upca.example.healthsolutions.ulsplus.ui.medicacao.proximasTomas
import upca.example.healthsolutions.ulsplus.ui.medicacao.textoDias
import upca.example.healthsolutions.ulsplus.ui.medicacao.textoParaDias
import upca.example.healthsolutions.ulsplus.ui.medicacao.textoProximaToma
import upca.example.healthsolutions.ulsplus.ui.medicacao.validarMedicacao
import com.google.firebase.Timestamp
import java.util.Calendar

// ROADMAP M5.1 / M5.3 / M6.1: horário das tomas
class TomasTest {

    // segunda-feira, 28/12/2026 às 10:00
    private fun segunda10h() = Calendar.getInstance().apply {
        set(2026, Calendar.DECEMBER, 28, 10, 0, 0); set(Calendar.MILLISECOND, 0)
    }

    private fun hm(c : Calendar) = "%02d:%02d".format(c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE))

    @Test
    fun proximaToma_hojeOuAmanha() {
        val m = Medicacao(id = "1", nome = "A", horarios = listOf("20:00", "08:00"))
        assertEquals("Próxima toma hoje às 20:00", textoProximaToma(m, segunda10h()))

        val tarde = segunda10h().apply { set(Calendar.HOUR_OF_DAY, 21) }
        assertEquals("Próxima toma amanhã às 08:00", textoProximaToma(m, tarde))
    }

    @Test
    fun proximaToma_respeitaOsDiasDaSemana() {
        // só ao sábado e domingo
        val m = Medicacao(id = "1", nome = "A", horarios = listOf("09:00"), diasSemana = "0000011")
        val c = proximaToma(m, segunda10h())!!
        assertEquals(Calendar.SATURDAY, c.get(Calendar.DAY_OF_WEEK))
        assertEquals("09:00", hm(c))
        assertEquals("Próxima toma sábado às 09:00", textoProximaToma(m, segunda10h()))
    }

    @Test
    fun proximasTomas_umaSemana_eSoSePrecisarNaoTemTomas() {
        val m = Medicacao(id = "1", nome = "A", horarios = listOf("08:00", "20:00"))
        val tomas = proximasTomas(m, segunda10h(), dias = 7)
        // hoje só falta a das 20:00; depois 7 dias com 2 tomas
        assertEquals(15, tomas.size)
        assertTrue(tomas.zipWithNext().all { (a, b) -> a.before(b) })

        assertTrue(proximasTomas(m.copy(seNecessario = true), segunda10h()).isEmpty())
        assertEquals("Só se precisar", textoProximaToma(m.copy(seNecessario = true), segunda10h()))
    }

    @Test
    fun validar_nomeHorasEDias() {
        assertEquals(ERRO_SEM_NOME, validarMedicacao(Medicacao(nome = "  ", horarios = listOf("08:00"))))
        assertEquals(ERRO_SEM_HORAS, validarMedicacao(Medicacao(nome = "A")))
        assertEquals(ERRO_SEM_DIAS, validarMedicacao(Medicacao(nome = "A", horarios = listOf("08:00"), diasSemana = "0000000")))
        assertNull(validarMedicacao(Medicacao(nome = "A", seNecessario = true)))
        assertNull(validarMedicacao(Medicacao(nome = "A", horarios = listOf("08:00"))))
    }

    @Test
    fun dias_textoIdaEVolta() {
        val dias = listOf(true, true, true, true, true, false, false)
        assertEquals("1111100", diasParaTexto(dias))
        assertEquals(dias, textoParaDias("1111100"))
        assertEquals(List(7) { true }, textoParaDias(null))
        assertEquals("Dias úteis", textoDias(dias))
        assertEquals("Todos os dias", textoDias(List(7) { true }))
        assertEquals("Segunda, Quarta", textoDias(listOf(true, false, true, false, false, false, false)))
    }

    @Test
    fun formulario_paraMedicacao_limpaEOrdena() {
        val m = MedicamentoFormViewState(nome = " Medicamento A ", dose = " 1 comprimido ",
            horarios = listOf("20:00", "08:00", "20:00")).paraMedicacao()
        assertEquals("Medicamento A", m.nome)
        assertEquals("1 comprimido", m.dose)
        assertEquals(listOf("08:00", "20:00"), m.horarios)
        assertEquals("1111111", m.diasSemana)
    }

    // ROADMAP M5.3: a passagem da meia-noite
    @Test
    fun meiaNoite_tomaDasZeroHorasEDoDiaSeguinte() {
        val m = Medicacao(id = "1", nome = "A", horarios = listOf("00:00"))
        val quaseMeiaNoite = segunda10h().apply { set(Calendar.HOUR_OF_DAY, 23); set(Calendar.MINUTE, 59) }
        val c = proximaToma(m, quaseMeiaNoite)!!
        assertEquals(29, c.get(Calendar.DAY_OF_MONTH))
        assertEquals("00:00", hm(c))
        assertEquals("Próxima toma amanhã às 00:00", textoProximaToma(m, quaseMeiaNoite))
        // um minuto depois da meia-noite a toma das 00:00 de hoje já passou
        val depois = segunda10h().apply { set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 1) }
        assertEquals(29, proximaToma(m, depois)!!.get(Calendar.DAY_OF_MONTH))
    }

    // ROADMAP M5.3: as tomas renovam-se a partir de «agora», mesmo muitos dias depois do início
    @Test
    fun renovacao_depoisDosSeteDias_continuaACriarTomas() {
        val inicio = segunda10h()
        val m = Medicacao(id = "1", nome = "A", horarios = listOf("09:00"), dataInicio = Timestamp(inicio.time))
        val dezDiasDepois = segunda10h().apply { add(Calendar.DAY_OF_YEAR, 10) }
        val datas = datasDasTomas(m, dezDiasDepois)
        assertEquals(7, datas.size)
        assertTrue(datas.all { it.after(dezDiasDepois.time) })
    }

    // ROADMAP M6.1: depois do último dia do tratamento não há mais tomas
    @Test
    fun dataFinal_paraAsTomas() {
        val fim = segunda10h().apply { add(Calendar.DAY_OF_YEAR, 2) }
        val m = Medicacao(id = "1", nome = "A", horarios = listOf("09:00", "21:00"), dataFim = Timestamp(fim.time))
        // segunda 21:00, terça 09:00 e 21:00, quarta 09:00 e 21:00
        assertEquals(5, proximasTomas(m, segunda10h()).size)
        assertNull(proximaToma(m, segunda10h().apply { add(Calendar.DAY_OF_YEAR, 3) }))
    }
}
