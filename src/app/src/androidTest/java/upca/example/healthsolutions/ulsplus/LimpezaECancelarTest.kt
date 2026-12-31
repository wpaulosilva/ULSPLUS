package upca.example.healthsolutions.ulsplus

import android.app.PendingIntent
import android.content.Intent
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import upca.example.healthsolutions.ulsplus.models.Medicacao
import upca.example.healthsolutions.ulsplus.ui.medicacao.LembreteReceiver
import upca.example.healthsolutions.ulsplus.ui.medicacao.Lembretes
import upca.example.healthsolutions.ulsplus.ui.medicacao.lerPontualidade
import upca.example.healthsolutions.ulsplus.ui.medicacao.registarPontualidade
import upca.example.healthsolutions.ulsplus.ui.perfil.PASTAS_PRIVADAS
import upca.example.healthsolutions.ulsplus.ui.perfil.limparDadosLocais
import java.io.File

// ROADMAP M10.2 e M5.1 (dados inventados)
@RunWith(AndroidJUnit4::class)
class LimpezaECancelarTest {

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    private fun alarme(codigo : Int) : PendingIntent? = PendingIntent.getBroadcast(context, codigo,
        Intent(context, LembreteReceiver::class.java).setAction(Lembretes.ACAO_TOCAR),
        PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE)

    // M10.2: ao sair ou apagar a conta, a foto da caixa e o PDF deixam de estar no telemóvel
    @Test
    fun limpar_apagaFotoEPdf() {
        val ficheiros = PASTAS_PRIVADAS.map { File(context.cacheDir, "$it/teste.txt") }
        ficheiros.forEach { it.parentFile?.mkdirs(); it.writeText("teste") }
        val outro = File(context.cacheDir, "outro-teste.txt").apply { writeText("fica") }

        limparDadosLocais(context)

        ficheiros.forEach { assertFalse(it.exists()) }
        assertTrue(outro.exists())
        outro.delete()
    }

    // M5.1: remover ou pausar cancela o alarme seguinte e também o alarme adiado
    @Test
    fun cancelar_tiraOAlarmeEOAdiado() {
        val m = Medicacao(id = "teste-cancelar", nome = "Medicamento A", horarios = listOf("09:00"), diasSemana = "1111111")
        val codigo = Lembretes.codigo(m.id!!)
        Lembretes.agendar(context, m)
        Lembretes.adiar(context, Lembretes.intentDaMedicacao(context, m, System.currentTimeMillis()))
        assertNotNull(alarme(codigo))
        assertNotNull(alarme(codigo + 1))

        Lembretes.cancelar(context, m.id!!)

        assertNull(alarme(codigo))
        assertNull(alarme(codigo + 1))
    }

    // M6.2: abrir a app volta a marcar os alarmes, mas o adiado continua
    @Test
    fun reagendar_naoTiraOAdiado() {
        val m = Medicacao(id = "teste-adiado", nome = "Medicamento A", horarios = listOf("09:00"), diasSemana = "1111111")
        val codigo = Lembretes.codigo(m.id!!)
        Lembretes.adiar(context, Lembretes.intentDaMedicacao(context, m, System.currentTimeMillis()))
        Lembretes.agendar(context, m)
        assertNotNull(alarme(codigo))
        assertNotNull(alarme(codigo + 1))

        // em pausa tira os dois
        Lembretes.agendar(context, m.copy(suspensa = true))
        assertNull(alarme(codigo))
        assertNull(alarme(codigo + 1))
    }

    // M6.3: o atraso fica registado no telemóvel e sai ao sair da conta
    @Test
    fun pontualidade_registaELimpa() {
        limparDadosLocais(context)
        val agora = System.currentTimeMillis()
        registarPontualidade(context, agora - 10_000, agora)
        registarPontualidade(context, agora - 120_000, agora)
        val r = lerPontualidade(context)
        assertEquals(2, r.total)
        assertEquals(1, r.aTempo)

        limparDadosLocais(context)
        assertEquals(0, lerPontualidade(context).total)
    }
}
