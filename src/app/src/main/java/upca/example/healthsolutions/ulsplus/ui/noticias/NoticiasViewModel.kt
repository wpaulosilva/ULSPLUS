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

data class NoticiasViewState (
    val noticias : List<Noticia> = emptyList(),
    val error : String? = null,
    val isLoading : Boolean = false
)

@HiltViewModel
class NoticiasViewModel @Inject constructor(
    private val noticiaRepository: NoticiaRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(NoticiasViewState())
    val uiState : StateFlow<NoticiasViewState> = _uiState.asStateFlow()

    fun fetchNoticias(){
        noticiaRepository.fetchNoticias().onEach { result ->
            when (result) {
                is ResultWrapper.Loading -> {
                    _uiState.value = _uiState.value.copy(isLoading = true, error = null)
                }
                is ResultWrapper.Success -> {
                    _uiState.value = _uiState.value.copy(
                        noticias = result.data ?: emptyList(),
                        isLoading = false,
                        error = null
                    )
                }
                is ResultWrapper.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = result.message
                    )
                }
            }
        }.launchIn(viewModelScope)
    }
}
