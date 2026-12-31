package upca.example.healthsolutions.ulsplus.ui.aprender

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

data class QuizViewState(
    val quiz : Quiz = quizzes.first(),
    val indice : Int = 0,
    val escolha : Int? = null,
    val acertos : Int = 0,
    val terminado : Boolean = false
) {
    val pergunta : PerguntaQuiz
        get() = quiz.perguntas[indice]
    val respondeu : Boolean
        get() = escolha != null
    val acertou : Boolean
        get() = escolha == pergunta.certa
    val ultima : Boolean
        get() = indice == quiz.perguntas.lastIndex
}

// ROADMAP M7.1: uma pergunta de cada vez, com a resposta certa logo a seguir.
// ROADMAP M7.2: cada resposta certa dá pontos (no QuizView, com o PontosViewModel).
@HiltViewModel
class QuizViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(QuizViewState())
    val uiState : StateFlow<QuizViewState> = _uiState

    private var aberto = false

    fun abrir(quizId : String){
        abrir(quiz(quizId))
    }

    // ROADMAP M9.1: o quiz pode vir do portal da ULS
    fun abrir(quiz : Quiz){
        if (aberto) return
        aberto = true
        _uiState.value = QuizViewState(quiz = quiz)
    }

    // só conta a primeira escolha de cada pergunta
    fun escolher(resposta : Int){
        val estado = _uiState.value
        if (estado.respondeu) return
        _uiState.value = estado.copy(
            escolha = resposta,
            acertos = estado.acertos + if (resposta == estado.pergunta.certa) 1 else 0
        )
    }

    fun seguinte(){
        val estado = _uiState.value
        if (!estado.respondeu) return
        _uiState.value = if (estado.ultima) {
            estado.copy(terminado = true)
        } else {
            estado.copy(indice = estado.indice + 1, escolha = null)
        }
    }

    fun repetir(){
        _uiState.value = QuizViewState(quiz = _uiState.value.quiz)
    }
}
