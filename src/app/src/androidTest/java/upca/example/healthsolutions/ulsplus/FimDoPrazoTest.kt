package upca.example.healthsolutions.ulsplus

import android.app.PendingIntent
import android.content.Intent
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.work.NetworkType
import androidx.work.WorkManager
import com.google.firebase.Timestamp
import com.google.firebase.functions.FirebaseFunctionsException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.last
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import upca.example.healthsolutions.ulsplus.models.Cuidador
import upca.example.healthsolutions.ulsplus.models.EstadoCuidador
import upca.example.healthsolutions.ulsplus.models.EstadoToma
import upca.example.healthsolutions.ulsplus.models.Toma
import upca.example.healthsolutions.ulsplus.repositories.CuidadoresRepository
import upca.example.healthsolutions.ulsplus.repositories.ResultWrapper
import upca.example.healthsolutions.ulsplus.repositories.TomaRepository
import upca.example.healthsolutions.ulsplus.ui.medicacao.AvisosCuidador
import upca.example.healthsolutions.ulsplus.ui.medicacao.LembreteReceiver
import upca.example.healthsolutions.ulsplus.ui.medicacao.Lembretes
import upca.example.healthsolutions.ulsplus.ui.medicacao.repetirAviso
import java.util.Date

// ROADMAP M6.2 / M8.1 / M8.2: fim do prazo, fila do aviso e estado do cuidador.
// Firestore de teste, sem internet, com dados inventados.
@RunWith(AndroidJUnit4::class)
class FimDoPrazoTest {

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val db = FirestoreDeTeste.db
    private val repo = TomaRepository(db)
    private val agora = Date()
    private fun ha(minutos : Long) = Date(agora.time - minutos * 60_000L)

    private fun tomas(conta : String) = db.collection("users").document(conta).collection("tomas")
    private fun criar(conta : String, id : String, minutos : Long, estado : EstadoToma = EstadoToma.agendada) =
        tomas(conta).document(id).set(Toma(id = id, idMedicacao = "m-$id", dataHora = Timestamp(ha(minutos)), estado = estado))
    private fun lidas(conta : String) : Map<String?, EstadoToma> = runBlocking {
        repo.fetchTomasDesde(conta, ha(3_000)).first { it is ResultWrapper.Success }.data!!.associate { it.idMedicacao to it.estado }
    }

    @Test
    fun fimDoPrazo_fechaSoAsQueFicaramPorConfirmar() = runBlocking {
        val conta = FirestoreDeTeste.contaNova("prazo")
        db.collection("users").document(conta).set(mapOf("prazoConfirmacao" to 60))
        criar(conta, "expirada", 61); criar(conta, "adiada", 90, EstadoToma.adiada)
        criar(conta, "dentro", 40); criar(conta, "tomada", 90, EstadoToma.tomada)
        val vistos = repo.fecharForaDoPrazo(conta, agora).last().data!!
        assertEquals(setOf("expirada", "adiada"), vistos.naoConfirmadas.map { it.id }.toSet())
        assertEquals("dentro", vistos.proxima?.id)
        assertEquals(EstadoToma.naoConfirmada, lidas(conta)["m-adiada"])
        assertEquals(EstadoToma.tomada, lidas(conta)["m-tomada"])
        assertEquals(EstadoToma.agendada, lidas(conta)["m-dentro"])
        // a segunda vez não volta a pedir o aviso
        assertTrue(repo.fecharForaDoPrazo(conta, agora).last().data!!.naoConfirmadas.isEmpty())
    }

    @Test
    fun tomaPorCriar_eCriadaUmaSoVez() = runBlocking {
        val conta = FirestoreDeTeste.contaNova("criar")
        db.collection("users").document(conta).set(mapOf("prazoConfirmacao" to 30))
        assertEquals(1, repo.fecharForaDoPrazo(conta, agora, "nova", ha(31)).last().data!!.naoConfirmadas.size)
        assertTrue(repo.fecharForaDoPrazo(conta, agora, "nova", ha(31)).last().data!!.naoConfirmadas.isEmpty())
        assertEquals(mapOf("nova" to EstadoToma.naoConfirmada), lidas(conta) as Map<*, *>)
    }

    @Test
    fun semPerfilNoTelemovel_esperaPeloPrazoMaior() = runBlocking {
        val conta = FirestoreDeTeste.contaNova("semperfil")
        criar(conta, "a", 45)
        val vistos = repo.fecharForaDoPrazo(conta, agora).last().data!!
        assertTrue(vistos.naoConfirmadas.isEmpty())
        assertEquals("a", vistos.proxima?.id)
    }

    @Test
    fun cancelarLembrete_cancelaOAlarmeDoPrazo() {
        fun alarme() = PendingIntent.getBroadcast(context, Lembretes.codigo("teste-prazo"),
            Intent(context, LembreteReceiver::class.java).setAction(Lembretes.ACAO_PRAZO),
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE)
        Lembretes.marcarPrazo(context, "teste-prazo", System.currentTimeMillis(), "teste", 30)
        assertNotNull(alarme())
        Lembretes.cancelar(context, "teste-prazo")
        assertNull(alarme())
    }

    @Test
    fun fila_umPedidoPorToma_comRede_eDesligadaNaoPede() {
        val wm = WorkManager.getInstance(context)
        val id = FirestoreDeTeste.contaNova("fila")
        val toma = Toma(id = id, idMedicacao = "m", dataHora = Timestamp(ha(31)), estado = EstadoToma.naoConfirmada)
        fun trabalhos() = wm.getWorkInfosForUniqueWork(AvisosCuidador.nomeDoTrabalho(id)).get()
        AvisosCuidador.pedir(context, "teste", listOf(toma), ligado = false)
        assertTrue(trabalhos().isEmpty())
        AvisosCuidador.pedir(context, "teste", listOf(toma.copy(estado = EstadoToma.tomada)), ligado = true)
        assertTrue(trabalhos().isEmpty())
        AvisosCuidador.pedir(context, "teste", listOf(toma), ligado = true)
        AvisosCuidador.pedir(context, "teste", listOf(toma), ligado = true)
        assertEquals(1, trabalhos().size)
        assertEquals(NetworkType.CONNECTED, trabalhos().first().constraints.requiredNetworkType)
        AvisosCuidador.cancelarTodos(context)
    }

    @Test
    fun soRepete_quandoOProblemaEPassageiro() {
        assertTrue(repetirAviso(FirebaseFunctionsException.Code.UNAVAILABLE))
        assertFalse(repetirAviso(FirebaseFunctionsException.Code.NOT_FOUND))
        assertFalse(repetirAviso(FirebaseFunctionsException.Code.FAILED_PRECONDITION))
    }

    // o servidor pôs «parou»: mudar o nome noutro ecrã não o pode desfazer; mudar o número é outra pessoa
    @Test
    fun estadoDoCuidador_eDoServidor() = runBlocking {
        val conta = FirestoreDeTeste.contaNova("estado")
        val cuidadores = CuidadoresRepository(context, db, { conta }, comFicheiroGeral = false)
        cuidadores.fetchCuidadores().first { it is ResultWrapper.Success }
        cuidadores.guardarCuidadores(listOf(Cuidador("1", "Ana", "912 345 678", EstadoCuidador.ativo))).last()
        val doc = db.collection("users").document(conta).collection("cuidadores").document("1")
        fun lido() = runBlocking { cuidadores.fetchCuidadores().first { it is ResultWrapper.Success }.data!!.single() }
        assertEquals(EstadoCuidador.porContactar, lido().estado)
        doc.update("estado", "parou")
        cuidadores.guardarCuidadores(listOf(Cuidador("1", "Ana Maria", "912 345 678", EstadoCuidador.ativo))).last()
        assertEquals("Ana Maria" to EstadoCuidador.parou, lido().let { it.nome to it.estado })
        cuidadores.guardarCuidadores(listOf(Cuidador("1", "Rui", "913 000 000", EstadoCuidador.parou))).last()
        assertEquals(EstadoCuidador.porContactar, lido().estado)
    }
}
