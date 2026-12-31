package upca.example.healthsolutions.ulsplus.repositories

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.tasks.await
import upca.example.healthsolutions.ulsplus.ui.aprender.Quiz
import upca.example.healthsolutions.ulsplus.ui.aprender.quizDoFirestore
import upca.example.healthsolutions.ulsplus.ui.aprender.quizzes
import javax.inject.Inject

// ROADMAP M7.1 / M9.1: quizzes que a ULS escreve no portal. Sem internet (e sem cache)
// ou sem quizzes no Firestore, ficam os quizzes incluídos na app.
class QuizRepository @Inject constructor(
    private val db: FirebaseFirestore
) {
    fun fetchQuizzes(): Flow<ResultWrapper<List<Quiz>>> = flow {
        emit(ResultWrapper.Loading(quizzes))
        val lidos = try {
            db.collection("quizzes").whereEqualTo("ativo", true).get().await().documents
                .sortedWith(compareBy({ (it.get("ordem") as? Number)?.toLong() ?: Long.MAX_VALUE }, { it.id }))
                .mapNotNull { quizDoFirestore(it.id, it.data) }
        } catch (e: Exception) {
            emptyList()
        }
        emit(ResultWrapper.Success(lidos.ifEmpty { quizzes }))
    }.flowOn(Dispatchers.IO)
}
