package dev.afdroid.ui.screens.updates

import android.content.pm.PackageManager
import android.content.Context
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

data class UpdatesUiState(
    val updates: List<App> = emptyList(),
    val isLoading: Boolean = true
)

@HiltViewModel
class UpdatesViewModel @Inject constructor(
    private val appRepository: AppRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(UpdatesUiState())
    val uiState: StateFlow<UpdatesUiState> = _uiState.asStateFlow()

    private val pm: PackageManager = context.packageManager

    init { loadUpdates() }

    fun loadUpdates() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val installedPackages = pm.getInstalledPackages(0)
                .associate { it.packageName to it.longVersionCode }

            val updates = mutableListOf<App>()
            for ((pkg, installedCode) in installedPackages) {
                val app = appRepository.getApp(pkg, repoId = 0) ?: continue
                if (app.suggestedVersionCode > installedCode) {
                    updates.add(app.copy(installedVersionCode = installedCode))
                }
            }
            _uiState.update { it.copy(updates = updates.sortedByDescending { a -> a.lastUpdated }, isLoading = false) }
        }
    }
}
