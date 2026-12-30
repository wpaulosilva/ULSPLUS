package upca.example.healthsolutions.ulsplus

import androidx.test.platform.app.InstrumentationRegistry
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore

// Firestore só para os testes: outra instância, sem internet (fica tudo na cache local).
// Não toca na conta de quem usa o emulador nem na base de dados verdadeira.
object FirestoreDeTeste {
    val db : FirebaseFirestore by lazy {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val app = FirebaseApp.getApps(context).firstOrNull { it.name == "testes" }
            ?: FirebaseApp.initializeApp(context, FirebaseApp.getInstance().options, "testes")
        FirebaseFirestore.getInstance(app).also { it.disableNetwork() }
    }

    // uma conta nova em cada execução, para começar sempre vazia
    fun contaNova(nome : String) = "teste-$nome-${System.nanoTime()}"
}
