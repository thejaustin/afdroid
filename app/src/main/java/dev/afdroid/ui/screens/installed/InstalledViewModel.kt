package dev.afdroid.ui.screens.installed

import android.content.Context
import android.content.pm.PackageManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.afdroid.domain.model.App
import dev.afdroid.domain.repository.AppRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class InstalledUiState(
    val apps: List<App> = emptyList(),
    val query: String = "",
    val isLoading: Boolean = true
)

@HiltViewModel
class InstalledViewModel @Inject constructor(
    private val appRepository: AppRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(InstalledUiState())
    val uiState: StateFlow<InstalledUiState> = _uiState.asStateFlow()

    private val pm: PackageManager = context.packageManager

    init { loadInstalled() }

    fun loadInstalled() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val installed = pm.getInstalledPackages(0).mapNotNull { pkg ->
                appRepository.getApp(pkg.packageName, repoId = 0)
                    ?.copy(installedVersionCode = pkg.longVersionCode)
            }.sortedBy { it.name }
            _uiState.update { it.copy(apps = installed, isLoading = false) }
        }
    }

    fun onQueryChange(q: String) = _uiState.update { it.copy(query = q) }

    val filteredApps: List<App>
        get() = if (_uiState.value.query.isBlank()) _uiState.value.apps
        else _uiState.value.apps.filter { app ->
            app.name.contains(_uiState.value.query, ignoreCase = true) ||
                app.packageName.contains(_uiState.value.query, ignoreCase = true)
        }
}
