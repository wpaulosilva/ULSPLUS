package upca.example.healthsolutions.ulsplus

import android.app.NotificationManager
import android.content.Intent
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import upca.example.healthsolutions.ulsplus.ui.medicacao.Lembretes
import upca.example.healthsolutions.ulsplus.ui.medicacao.MAX_ADIAMENTOS

// ROADMAP M6.2/M6.3: a notificação verdadeira tem «Tomei» e «Adiar» e, depois do limite, só «Tomei».
// Dados de demonstração; a notificação é apagada no fim.
@RunWith(AndroidJUnit4::class)
class NotificacaoAdiarTest {

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val nm = context.getSystemService(NotificationManager::class.java)
    private val id = "teste-notificacao-adiar"

    @Before
    fun permitir() {
        InstrumentationRegistry.getInstrumentation().uiAutomation
            .grantRuntimePermission(context.packageName, android.Manifest.permission.POST_NOTIFICATIONS)
    }

    @After
    fun limpar() = nm.cancel(Lembretes.codigo(id))

    private fun mostrar(adiamentos : Int) : List<String> {
        Lembretes.mostrarNotificacao(context, Intent()
            .putExtra(Lembretes.EXTRA_ID, id)
            .putExtra(Lembretes.EXTRA_NOME, "Medicamento A")
            .putExtra(Lembretes.EXTRA_QUANDO, System.currentTimeMillis())
            .putExtra(Lembretes.EXTRA_ADIAMENTOS, adiamentos))
        // o Android mostra a notificação com um pequeno atraso: espera até 3 segundos
        var n = nm.activeNotifications.firstOrNull { it.id == Lembretes.codigo(id) }
        var espera = 0
        while (n == null && espera < 30) {
            Thread.sleep(100); espera++
            n = nm.activeNotifications.firstOrNull { it.id == Lembretes.codigo(id) }
        }
        assertNotNull("a notificação não apareceu", n)
        return n!!.notification.actions.orEmpty().map { it.title.toString() }
    }

    @Test
    fun primeiraVez_tomeiEAdiar() {
        assertEquals(listOf("Tomei", "Adiar ${Lembretes.MINUTOS_ADIAR} minutos"), mostrar(0))
    }

    @Test
    fun depoisDoLimite_soTomei() {
        assertEquals(listOf("Tomei"), mostrar(MAX_ADIAMENTOS))
        val texto = nm.activeNotifications.first { it.id == Lembretes.codigo(id) }
            .notification.extras.getCharSequence("android.text").toString()
        assertTrue(texto, texto.contains("último aviso"))
    }
}
