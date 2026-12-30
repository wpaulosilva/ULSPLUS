package upca.example.healthsolutions.ulsplus

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.last
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import upca.example.healthsolutions.ulsplus.models.Cuidador
import upca.example.healthsolutions.ulsplus.repositories.ChecklistRepository
import upca.example.healthsolutions.ulsplus.repositories.CuidadoresRepository
import upca.example.healthsolutions.ulsplus.repositories.ResultWrapper
import upca.example.healthsolutions.ulsplus.repositories.nomePreferencias

// Cuidadores e checklist na conta de cada utente (Firestore de teste, sem internet)
@RunWith(AndroidJUnit4::class)
class PreferenciasUtenteTest {

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val db = FirestoreDeTeste.db

    private fun cuidadores(conta : String) = CuidadoresRepository(context, db, { conta }, comFicheiroGeral = false)

    private fun <T> primeiro(flow : kotlinx.coroutines.flow.Flow<ResultWrapper<T>>) : T? = runBlocking {
        withTimeout(10_000) { (flow.first { it is ResultWrapper.Success } as ResultWrapper.Success).data }
    }

    @Test
    fun outraConta_naoVeOsCuidadores() = runBlocking {
        val contaA = FirestoreDeTeste.contaNova("a")
        val contaB = FirestoreDeTeste.contaNova("b")
        val repoA = cuidadores(contaA)
        primeiro(repoA.fetchCuidadores())
        repoA.guardarCuidadores(listOf(Cuidador("1", "Ana", "912 345 678", true))).last()

        assertEquals(listOf("Ana"), primeiro(cuidadores(contaA).fetchCuidadores())?.map { it.nome })
        assertTrue(primeiro(cuidadores(contaB).fetchCuidadores())!!.isEmpty())
    }

    @Test
    fun apagarCuidador_saiDaConta() = runBlocking {
        val conta = FirestoreDeTeste.contaNova("apagar")
        val repo = cuidadores(conta)
        primeiro(repo.fetchCuidadores())
        repo.guardarCuidadores(listOf(Cuidador("1", "Ana", "912 345 678", true), Cuidador("2", "Rui", "913 000 000", true))).last()
        repo.guardarCuidadores(listOf(Cuidador("2", "Rui", "913 000 000", true))).last()

        assertEquals(listOf("Rui"), primeiro(cuidadores(conta).fetchCuidadores())?.map { it.nome })
    }

    @Test
    fun dadosDoTelemovel_passamParaAConta() {
        val conta = FirestoreDeTeste.contaNova("migrar")
        context.getSharedPreferences(nomePreferencias("cuidadores", conta), 0).edit()
            .putString("lista", CuidadoresRepository.escreverCuidadores(listOf(Cuidador("7", "Maria", "912 345 678", true))))
            .commit()
        context.getSharedPreferences(nomePreferencias("checklist", conta), 0).edit()
            .putString("casa-segura", "0,2").commit()

        assertEquals(listOf("Maria"), primeiro(cuidadores(conta).fetchCuidadores())?.map { it.nome })
        assertEquals(setOf(0, 2), primeiro(ChecklistRepository(context, db, { conta }, comFicheiroGeral = false).fetchVerificados("casa-segura")))
        // e saíram do telemóvel
        assertTrue(context.getSharedPreferences(nomePreferencias("cuidadores", conta), 0).all.isEmpty())
        context.deleteSharedPreferences(nomePreferencias("cuidadores", conta))
        context.deleteSharedPreferences(nomePreferencias("checklist", conta))
    }
}
