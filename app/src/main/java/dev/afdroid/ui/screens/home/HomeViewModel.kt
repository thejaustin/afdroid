package dev.afdroid.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.afdroid.domain.model.App
import dev.afdroid.domain.model.FDroidRepo
import dev.afdroid.domain.repository.AppRepository
import dev.afdroid.domain.repository.RepoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val featured: List<App> = emptyList(),
    val categories: List<String> = emptyList(),
    val recentlyUpdated: List<App> = emptyList(),
    val repos: List<FDroidRepo> = emptyList(),
    val isSyncing: Boolean = false,
    val syncError: String? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val appRepository: AppRepository,
    private val repoRepository: RepoRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        observeRepos()
        loadContent()
    }

    private fun observeRepos() {
        viewModelScope.launch {
            repoRepository.observeEnabled().collect { repos ->
                _uiState.update { it.copy(repos = repos) }
            }
        }
    }

    private fun loadContent() {
        viewModelScope.launch {
            appRepository.observeCategories().collect { cats ->
                _uiState.update { it.copy(categories = cats.take(12)) }
            }
        }
        viewModelScope.launch {
            val recent = appRepository.getRecentlyUpdated(limit = 20)
            _uiState.update { it.copy(featured = recent.take(5), recentlyUpdated = recent) }
        }
    }

    fun syncAll() {
        viewModelScope.launch {
            _uiState.update { it.copy(isSyncing = true, syncError = null) }
            repoRepository.syncAll()
                .onSuccess {
                    loadContent()
                    _uiState.update { it.copy(isSyncing = false) }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isSyncing = false, syncError = err.message) }
                }
        }
    }

    fun dismissError() = _uiState.update { it.copy(syncError = null) }
}
