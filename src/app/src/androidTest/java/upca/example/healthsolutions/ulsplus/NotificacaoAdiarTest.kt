package upca.example.healthsolutions.ulsplus

import android.app.NotificationManager
import android.content.Intent
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.google.firebase.Timestamp
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import upca.example.healthsolutions.ulsplus.models.Medicacao
import upca.example.healthsolutions.ulsplus.models.Toma
import upca.example.healthsolutions.ulsplus.ui.medicacao.Lembretes
import upca.example.healthsolutions.ulsplus.ui.medicacao.MAX_ADIAMENTOS
import java.util.Date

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
    fun limpar() = Lembretes.cancelar(context, id)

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

    private fun estaVisivel() : Boolean = nm.activeNotifications.any { it.id == Lembretes.codigo(id) }

    @Test
    fun reagendar_naoApagaANotificacao() {
        mostrar(0)
        Lembretes.agendar(context, Medicacao(id = id, nome = "Medicamento A", horarios = listOf("13:00")))
        Thread.sleep(2000)
        assertTrue("a notificação desapareceu", estaVisivel())
    }

    @Test
    fun confirmarNaApp_fechaSoANotificacaoDessaHora() {
        mostrar(0)
        val quando = nm.activeNotifications.first { it.id == Lembretes.codigo(id) }
            .notification.extras.getLong(Lembretes.EXTRA_QUANDO)
        Lembretes.fecharNotificacao(context, Toma(idMedicacao = id, dataHora = Timestamp(Date(quando - 3_600_000L))))
        Thread.sleep(1000)
        assertTrue(estaVisivel())
        Lembretes.fecharNotificacao(context, Toma(idMedicacao = id, dataHora = Timestamp(Date(quando))))
        Thread.sleep(1000)
        assertFalse(estaVisivel())
    }

    @Test
    fun cancelar_apagaANotificacao() {
        mostrar(0)
        Lembretes.cancelar(context, id)
        Thread.sleep(2000)
        assertFalse(estaVisivel())
    }

    @Test
    fun depoisDoLimite_soTomei() {
        assertEquals(listOf("Tomei"), mostrar(MAX_ADIAMENTOS))
        val texto = nm.activeNotifications.first { it.id == Lembretes.codigo(id) }
            .notification.extras.getCharSequence("android.text").toString()
        assertTrue(texto, texto.contains("último aviso"))
    }

    // RNF07: no Android 7 não há definições de notificações por app; abre os detalhes da app
    @Test
    fun definicoes_noAndroid7AbreOsDetalhesDaApp() {
        assertEquals(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Lembretes.definicoesDeNotificacoes(context, 24).action)
        assertEquals(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS,
            Lembretes.definicoesDeNotificacoes(context, 26).action)
        assertNotNull(Lembretes.definicoesDeNotificacoes(context, 24).resolveActivity(context.packageManager))
    }
}
