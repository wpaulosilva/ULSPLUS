package upca.example.healthsolutions.ulsplus.ui.inicio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import upca.example.healthsolutions.ulsplus.currentGreeting
import upca.example.healthsolutions.ulsplus.models.Toma
import upca.example.healthsolutions.ulsplus.repositories.ResultWrapper
import upca.example.healthsolutions.ulsplus.repositories.TomaRepository
import javax.inject.Inject

data class InicioViewState(
    val greeting: String = currentGreeting(),
    val proximaToma: Toma? = null,
    val isLoading : Boolean = false,
    val error : String? = null
)

@HiltViewModel
class InicioViewModel @Inject constructor(
    private val tomaRepository: TomaRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(InicioViewState())
    val uiState : StateFlow<InicioViewState> = _uiState

    fun fetchProximaToma(){
        val currentUser = Firebase.auth.currentUser
        val uid = currentUser?.uid ?: return
        tomaRepository.fetchProximaToma(uid).onEach { resultWrapper ->
            when(resultWrapper){
                is ResultWrapper.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = resultWrapper.message
                    )
                }
                is ResultWrapper.Loading -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = true
                    )
                }
                is ResultWrapper.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = null,
                        proximaToma = resultWrapper.data
                    )
                }
            }
        }.launchIn(viewModelScope)
    }

    fun marcarTomada(){
        val currentUser = Firebase.auth.currentUser
        val uid = currentUser?.uid ?: return
        val tomaId = _uiState.value.proximaToma?.id ?: return
        tomaRepository.marcarTomada(uid, tomaId).onEach { resultWrapper ->
            if (resultWrapper is ResultWrapper.Error) {
                _uiState.value = _uiState.value.copy(
                    error = resultWrapper.message
                )
            }
        }.launchIn(viewModelScope)
    }
}
