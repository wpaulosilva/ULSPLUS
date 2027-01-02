package upca.example.healthsolutions.ulsplus

import android.content.Context
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.tasks.await
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import upca.example.healthsolutions.ulsplus.repositories.CopiaLocalRepository
import upca.example.healthsolutions.ulsplus.repositories.PREFS_POR_ENVIAR
import upca.example.healthsolutions.ulsplus.repositories.ResultWrapper
import upca.example.healthsolutions.ulsplus.repositories.nomePreferencias

// ROADMAP M10.2: a cópia local sai do telemóvel, mas nunca à custa de registos por enviar.
// Firestore próprio deste teste, sem internet e com dados inventados.
@RunWith(AndroidJUnit4::class)
class CopiaLocalTest {

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val prefs = context.getSharedPreferences(PREFS_POR_ENVIAR, Context.MODE_PRIVATE)
    private val app = FirebaseApp.getApps(context).firstOrNull { it.name == "copia" }
        ?: FirebaseApp.initializeApp(context, FirebaseApp.getInstance().options, "copia")
    private fun db() = FirebaseFirestore.getInstance(app).also { it.disableNetwork() }

    @Before @After
    fun limpar() { prefs.edit().clear().commit() }

    private fun repositorio() = CopiaLocalRepository(db(), context)
    private suspend fun resultado(flow : Flow<ResultWrapper<Boolean>>) = flow.toList().last().data == true

    private fun escrever() = db().collection("users").document("a").collection("medicacoes").document("1").set(mapOf("nome" to "Medicamento A"))
    private fun guardados() = runBlocking {
        db().collection("users").document("a").collection("medicacoes").get(Source.CACHE).await().size()
    }

    @Test
    fun registosPorEnviar_naoSePerdem_eContaApagadaLimpa() = runBlocking {
        escrever()
        assertFalse(resultado(repositorio().apagarAoSair("a", esperaMs = 500)))
        assertEquals(1, guardados())
        // outra conta sai ou é apagada a seguir: os registos da primeira continuam lá
        assertFalse(resultado(repositorio().apagarDaConta("b")))
        assertEquals(1, guardados())
        // a própria conta foi apagada: sai tudo, e o Firestore novo funciona
        assertTrue(resultado(repositorio().apagarDaConta("a")))
        assertEquals(0, guardados())
        assertTrue(prefs.all.isEmpty())
    }

    @Test
    fun contaApagada_levaOsDadosAntigosSoDessaConta() = runBlocking {
        listOf("x", "y").forEach {
            context.getSharedPreferences(nomePreferencias("cuidadores", it), 0).edit().putString("lista", "[]").commit()
        }
        resultado(repositorio().apagarDaConta("x"))
        assertTrue(context.getSharedPreferences(nomePreferencias("cuidadores", "x"), 0).all.isEmpty())
        assertFalse(context.getSharedPreferences(nomePreferencias("cuidadores", "y"), 0).all.isEmpty())
        assertTrue(context.deleteSharedPreferences(nomePreferencias("cuidadores", "y")))
    }
}
