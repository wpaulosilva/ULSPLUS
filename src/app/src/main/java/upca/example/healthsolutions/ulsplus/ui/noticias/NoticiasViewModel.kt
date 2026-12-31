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
    val isLoading : Boolean = false,
    // ROADMAP M2.5: sem internet, mostra as últimas notícias guardadas (hora em milissegundos)
    val guardadasEm : Long? = null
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
                    val guardadas = result.data.orEmpty()
                    _uiState.value = if (_uiState.value.noticias.isEmpty() && guardadas.isNotEmpty())
                        _uiState.value.copy(isLoading = true, error = null, noticias = guardadas)
                    else _uiState.value.copy(isLoading = true, error = null)
                }
                is ResultWrapper.Success -> {
                    _uiState.value = _uiState.value.copy(
                        noticias = result.data ?: emptyList(),
                        isLoading = false,
                        error = null,
                        guardadasEm = null
                    )
                }
                is ResultWrapper.Error -> {
                    val guardadas = result.data.orEmpty()
                    _uiState.value = if (guardadas.isNotEmpty()) {
                        _uiState.value.copy(noticias = guardadas, isLoading = false, error = null,
                            guardadasEm = noticiaRepository.guardadasEm())
                    } else {
                        _uiState.value.copy(isLoading = false, error = result.message)
                    }
                }
            }
        }.launchIn(viewModelScope)
    }
}
