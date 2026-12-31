package upca.example.healthsolutions.ulsplus.ui.noticias

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import upca.example.healthsolutions.ulsplus.models.Noticia
import upca.example.healthsolutions.ulsplus.repositories.NoticiaRepository
import upca.example.healthsolutions.ulsplus.repositories.ResultWrapper
import javax.inject.Inject

data class NoticiaDetailViewState (
    val noticia : Noticia? = null,
    val error : String? = null,
    val isLoading : Boolean = false
)

@HiltViewModel
class NoticiaDetailViewModel @Inject constructor(
    private val noticiaRepository: NoticiaRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(NoticiaDetailViewState())
    val uiState : StateFlow<NoticiaDetailViewState> = _uiState.asStateFlow()

    fun fetchNoticia(noticiaId : String){
        noticiaRepository.fetchNoticia(noticiaId).onEach { result ->
            when (result) {
                is ResultWrapper.Loading -> {
                    _uiState.value = _uiState.value.copy(isLoading = true, error = null)
                }
                is ResultWrapper.Success -> {
                    _uiState.value = _uiState.value.copy(
                        noticia = result.data,
                        isLoading = false,
                        error = null
                    )
                }
                is ResultWrapper.Error -> {
                    // ROADMAP M2.5: sem internet, abre a notícia guardada, se houver
                    _uiState.value = result.data?.let {
                        _uiState.value.copy(noticia = it, isLoading = false, error = null)
                    } ?: _uiState.value.copy(isLoading = false, error = result.message)
                }
            }
        }.launchIn(viewModelScope)
    }
}
