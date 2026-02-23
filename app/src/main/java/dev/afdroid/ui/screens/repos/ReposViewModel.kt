package dev.afdroid.ui.screens.repos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.afdroid.domain.model.FDroidRepo
import dev.afdroid.domain.repository.RepoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ReposUiState(
    val repos: List<FDroidRepo> = emptyList(),
    val showAddSheet: Boolean = false,
    val newRepoUrl: String = "",
    val syncingRepoId: Long? = null,
    val error: String? = null
)

@HiltViewModel
class ReposViewModel @Inject constructor(
    private val repoRepository: RepoRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReposUiState())
    val uiState: StateFlow<ReposUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repoRepository.observeAll().collect { repos ->
                _uiState.update { it.copy(repos = repos) }
            }
        }
    }

    fun onUrlChange(url: String) = _uiState.update { it.copy(newRepoUrl = url) }
    fun showAdd() = _uiState.update { it.copy(showAddSheet = true, newRepoUrl = "") }
    fun hideAdd() = _uiState.update { it.copy(showAddSheet = false) }

    fun addRepo() {
        val url = _uiState.value.newRepoUrl.trim()
        if (url.isEmpty() || !url.startsWith("http")) {
            _uiState.update { it.copy(error = "Invalid repository URL") }
            return
        }
        viewModelScope.launch {
            runCatching {
                val id = repoRepository.add(
                    FDroidRepo(
                        address = url,
                        name = url.substringAfterLast("/").ifEmpty { "Custom Repo" },
                        description = "",
                        icon = null,
                        fingerprint = null,
                        enabled = true
                    )
                )
                hideAdd()
                syncRepo(id)
            }.onFailure { err ->
                _uiState.update { it.copy(error = err.message) }
            }
        }
    }

    fun syncRepo(id: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(syncingRepoId = id) }
            repoRepository.sync(id)
                .onFailure { err -> _uiState.update { it.copy(error = err.message) } }
            _uiState.update { it.copy(syncingRepoId = null) }
        }
    }

    fun toggleEnabled(repo: FDroidRepo) {
        viewModelScope.launch {
            repoRepository.setEnabled(repo.id, !repo.enabled)
        }
    }

    fun removeRepo(repo: FDroidRepo) {
        viewModelScope.launch {
            repoRepository.remove(repo)
        }
    }

    fun dismissError() = _uiState.update { it.copy(error = null) }
}
