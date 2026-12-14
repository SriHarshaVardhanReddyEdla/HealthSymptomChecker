package s3592561.healthsymptomchecker.harsha.appscreens


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
data class HealthInfoUiState(
    val topics: List<MedlinePlusTopic> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val searched: Boolean = false,
)

class HealthInfoViewModel : ViewModel() {
    private val repository = MedlinePlusRepository()
    private val _uiState = MutableStateFlow(HealthInfoUiState())
    val uiState: StateFlow<HealthInfoUiState> = _uiState.asStateFlow()
    private var searchJob: Job? = null

    fun search(query: String) {
        val term = query.trim()
        if (term.isBlank()) {
            _uiState.value = HealthInfoUiState(error = "Enter a health topic to search.")
            return
        }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            _uiState.value = HealthInfoUiState(isLoading = true, searched = true)
            try {
                val topics = repository.search(term)
                _uiState.value = HealthInfoUiState(topics = topics, searched = true)
            } catch (cancelled: kotlinx.coroutines.CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                _uiState.value = HealthInfoUiState(
                    error = "We couldn’t reach MedlinePlus. Check your connection and try again.",
                    searched = true,
                )
            }
        }
    }

    fun resetSearch() {
        searchJob?.cancel()
        searchJob = null
        _uiState.value = HealthInfoUiState()
    }
}