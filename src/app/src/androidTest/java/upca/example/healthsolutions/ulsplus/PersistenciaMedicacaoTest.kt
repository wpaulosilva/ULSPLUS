package upca.example.healthsolutions.ulsplus

import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.last
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import upca.example.healthsolutions.ulsplus.models.EstadoToma
import upca.example.healthsolutions.ulsplus.models.Medicacao
import upca.example.healthsolutions.ulsplus.models.Pergunta
import upca.example.healthsolutions.ulsplus.repositories.PerguntasRepository
import upca.example.healthsolutions.ulsplus.repositories.MedicacaoRepository
import upca.example.healthsolutions.ulsplus.repositories.ResultWrapper
import upca.example.healthsolutions.ulsplus.repositories.TomaRepository
import java.util.Date

// ROADMAP M10.1 / M5.4: a medicação e as tomas ficam na conta de cada utente
// (Firestore de teste, sem internet: é o caminho «offline» da app)
@RunWith(AndroidJUnit4::class)
class PersistenciaMedicacaoTest {

    private val db = FirestoreDeTeste.db
    private val medicacoes = MedicacaoRepository(db)
    private val tomas = TomaRepository(db)

    private fun <T> primeiro(flow : Flow<ResultWrapper<T>>, condicao : (T?) -> Boolean = { true }) : T? = runBlocking {
        withTimeout(10_000) {
            (flow.first { it is ResultWrapper.Success && condicao(it.data) } as ResultWrapper.Success).data
        }
    }

    @Test
    fun guardarMedicacao_voltaALerComOsMesmosDados() = runBlocking {
        val conta = FirestoreDeTeste.contaNova("med")
        val guardada = medicacoes.guardarMedicacao(conta, Medicacao(nome = "Medicamento A", dose = "1 comprimido",
            horarios = listOf("08:00", "20:00"), diasSemana = "1111100", suspensa = true)).last().data!!

        val lida = primeiro(medicacoes.fetchMedicacao(conta, guardada.id!!)) { it != null }!!
        assertEquals("Medicamento A", lida.nome)
        assertEquals(listOf("08:00", "20:00"), lida.horarios)
        assertEquals("1111100", lida.diasSemana)
        assertTrue(lida.suspensa)
    }

    // ROADMAP M5.2: as substâncias da ficha ficam guardadas para o aviso de repetido
    @Test
    fun guardarMedicacao_guardaAsSubstancias() = runBlocking {
        val conta = FirestoreDeTeste.contaNova("medSubst")
        val guardada = medicacoes.guardarMedicacao(conta, Medicacao(nome = "Medicamento A", codigoMedicamento = "1234567",
            substanciasAtivas = listOf("Substância X", "Substância Y"))).last().data!!

        val lida = primeiro(medicacoes.fetchMedicacao(conta, guardada.id!!)) { it != null }!!
        assertEquals(listOf("Substância X", "Substância Y"), lida.substanciasAtivas)
    }

    @Test
    fun outraConta_naoVeAMedicacao() = runBlocking {
        val contaA = FirestoreDeTeste.contaNova("medA")
        val contaB = FirestoreDeTeste.contaNova("medB")
        medicacoes.guardarMedicacao(contaA, Medicacao(nome = "Medicamento A")).last()

        assertEquals(listOf("Medicamento A"), primeiro(medicacoes.fetchMedicacoes(contaA)) { !it.isNullOrEmpty() }?.map { it.nome })
        assertTrue(primeiro(medicacoes.fetchMedicacoes(contaB))!!.isEmpty())
    }

    @Test
    fun apagarMedicacao_saiDaLista() = runBlocking {
        val conta = FirestoreDeTeste.contaNova("apagarMed")
        val a = medicacoes.guardarMedicacao(conta, Medicacao(nome = "A")).last().data!!
        medicacoes.guardarMedicacao(conta, Medicacao(nome = "B")).last()
        medicacoes.apagarMedicacao(conta, a.id!!).last()

        assertEquals(listOf("B"), primeiro(medicacoes.fetchMedicacoes(conta)) { it?.size == 1 }?.map { it.nome })
    }

    @Test
    fun perguntaJaFeita_ficaGuardada() = runBlocking {
        val conta = FirestoreDeTeste.contaNova("perg")
        val context = androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().targetContext
        val repo = PerguntasRepository(context, db, { conta }, comFicheiroGeral = false)
        primeiro(repo.fetchPerguntas())
        repo.guardarPerguntas(listOf(Pergunta("1", "Pergunta A", "28/12/2026", jaPerguntei = true))).last()

        val lidas = primeiro(PerguntasRepository(context, db, { conta }, comFicheiroGeral = false).fetchPerguntas()) { !it.isNullOrEmpty() }!!
        assertTrue(lidas.single().jaPerguntei)
    }

    @Test
    fun agendarTomas_trocaAsFuturasQuandoOHorarioMuda() = runBlocking {
        val conta = FirestoreDeTeste.contaNova("tomas")
        val daquiUmaHora = Date(System.currentTimeMillis() + 3_600_000L)
        val daquiDuasHoras = Date(System.currentTimeMillis() + 7_200_000L)
        tomas.agendarTomas(conta, "m1", listOf(daquiUmaHora, daquiDuasHoras)).last()
        assertEquals(2, primeiro(tomas.fetchTomasPorTomar(conta)) { it?.size == 2 }?.size)

        // horário mudou: fica só uma toma
        tomas.agendarTomas(conta, "m1", listOf(daquiDuasHoras)).last()
        val ficaram = primeiro(tomas.fetchTomasPorTomar(conta)) { it?.size == 1 }!!
        assertEquals(daquiDuasHoras.time, ficaram.single().dataHora!!.toDate().time)
    }

    // ROADMAP M5.3: confirmar duas vezes não muda a hora da primeira confirmação
    @Test
    fun confirmarDuasVezes_ficaAPrimeira() = runBlocking {
        val conta = FirestoreDeTeste.contaNova("confirmar")
        tomas.agendarTomas(conta, "m1", listOf(Date(System.currentTimeMillis() + 3_600_000L))).last()
        val toma = primeiro(tomas.fetchTomasPorTomar(conta)) { it?.size == 1 }!!.single()
        tomas.confirmar(conta, toma.id!!).last()
        val primeira = primeiro(tomas.fetchTomasDesde(conta, Date(0))) { it?.singleOrNull()?.confirmadaEm != null }!!.single().confirmadaEm
        Thread.sleep(20)
        tomas.confirmar(conta, toma.id!!).last()
        val depois = primeiro(tomas.fetchTomasDesde(conta, Date(0)))!!.single()
        assertEquals(EstadoToma.tomada, depois.estado)
        assertEquals(primeira, depois.confirmadaEm)
    }
}
