package upca.example.healthsolutions.ulsplus.ui.aprender

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import upca.example.healthsolutions.ulsplus.repositories.QuizRepository
import upca.example.healthsolutions.ulsplus.repositories.ResultWrapper
import javax.inject.Inject

data class QuizzesViewState(
    val quizzes : List<Quiz> = upca.example.healthsolutions.ulsplus.ui.aprender.quizzes,
    val isLoading : Boolean = false
)

// ROADMAP M7.1 / M9.1: lista de quizzes (da ULS, ou os da app sem internet)
@HiltViewModel
class QuizzesViewModel @Inject constructor(
    private val quizRepository: QuizRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(QuizzesViewState(isLoading = true))
    val uiState : StateFlow<QuizzesViewState> = _uiState

    fun fetchQuizzes() {
        quizRepository.fetchQuizzes().onEach { result ->
            _uiState.value = when (result) {
                is ResultWrapper.Loading -> _uiState.value.copy(isLoading = true)
                is ResultWrapper.Success -> QuizzesViewState(quizzes = result.data.orEmpty(), isLoading = false)
                is ResultWrapper.Error -> _uiState.value.copy(isLoading = false)
            }
        }.launchIn(viewModelScope)
    }
}
