package upca.example.healthsolutions.ulsplus

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.google.firebase.Timestamp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import upca.example.healthsolutions.ulsplus.models.Medicacao
import upca.example.healthsolutions.ulsplus.ui.medicacao.Lembretes
import upca.example.healthsolutions.ulsplus.ui.medicacao.proximaToma
import java.util.Calendar
import java.util.Date

// ROADMAP M6.1: o alarme leva a data final; o alarme seguinte, marcado a partir dele, não passa desse dia.
// Só cria o Intent (não marca alarmes nem mostra notificações).
@RunWith(AndroidJUnit4::class)
class LembretesFimTest {

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun alarme_guardaADataFinal() {
        val fim = Date(1_798_000_000_000L)
        val m = Medicacao(id = "teste-fim", nome = "Medicamento A", horarios = listOf("09:00"), diasSemana = "1111111",
            dataFim = Timestamp(fim))
        val lida = Lembretes.medicacaoDoIntent(Lembretes.intentDaMedicacao(context, m, 0L))
        assertEquals(fim.time, lida.dataFim?.toDate()?.time)
        val depoisDoFim = Calendar.getInstance().apply { time = fim; add(Calendar.DAY_OF_YEAR, 1) }
        assertNull(proximaToma(lida, depoisDoFim))
    }

    @Test
    fun semDataFinal_ficaSemFim() {
        val m = Medicacao(id = "teste-fim", nome = "Medicamento A", horarios = listOf("09:00"))
        assertNull(Lembretes.medicacaoDoIntent(Lembretes.intentDaMedicacao(context, m, 0L)).dataFim)
    }
}
