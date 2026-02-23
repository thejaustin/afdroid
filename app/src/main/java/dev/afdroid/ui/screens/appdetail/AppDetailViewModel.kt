package dev.afdroid.ui.screens.appdetail

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.afdroid.data.remote.FDroidApiClient
import dev.afdroid.domain.model.App
import dev.afdroid.domain.model.AppVersion
import dev.afdroid.domain.repository.AppRepository
import dev.afdroid.domain.repository.RepoRepository
import dev.afdroid.installer.InstallEvent
import dev.afdroid.installer.InstallEventBus
import dev.afdroid.installer.InstallState
import dev.afdroid.installer.SessionInstaller
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

data class AppDetailUiState(
    val app: App? = null,
    val versions: List<AppVersion> = emptyList(),
    val installState: InstallState = InstallState.NOT_INSTALLED,
    val downloadProgress: Float = 0f,
    val isLoading: Boolean = true,
    val error: String? = null
)

@HiltViewModel
class AppDetailViewModel @Inject constructor(
    private val appRepository: AppRepository,
    private val repoRepository: RepoRepository,
    private val apiClient: FDroidApiClient,
    private val sessionInstaller: SessionInstaller,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(AppDetailUiState())
    val uiState: StateFlow<AppDetailUiState> = _uiState.asStateFlow()

    fun load(packageName: String, repoId: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val app = appRepository.getApp(packageName, repoId)
            val versions = appRepository.getVersions(packageName, repoId)
            val installState = when {
                app == null -> InstallState.NOT_INSTALLED
                app.hasUpdate -> InstallState.UPDATE_AVAILABLE
                app.isInstalled -> InstallState.INSTALLED
                else -> InstallState.NOT_INSTALLED
            }
            _uiState.update {
                it.copy(
                    app = app,
                    versions = versions,
                    installState = installState,
                    isLoading = false
                )
            }
        }

        viewModelScope.launch {
            InstallEventBus.events.collect { event ->
                if (event.packageName == packageName) {
                    when (event) {
                        is InstallEvent.Success -> {
                            _uiState.update { it.copy(installState = InstallState.INSTALLED) }
                            load(packageName, repoId)
                        }
                        is InstallEvent.Failure -> {
                            _uiState.update {
                                it.copy(
                                    installState = InstallState.NOT_INSTALLED,
                                    error = event.message
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    fun installOrUpdate() {
        val app = _uiState.value.app ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(installState = InstallState.DOWNLOADING, downloadProgress = 0f) }
            runCatching {
                val version = appRepository.getSuggestedVersion(app.packageName, app.repoId)
                    ?: error("No version available")
                val allRepos = repoRepository.observeAll().first()
                val repo = allRepos.find { it.id == app.repoId }
                    ?: error("Repository not found")

                val apkFile = File(context.cacheDir, "${app.packageName}_${version.versionCode}.apk")
                apiClient.downloadApk(
                    repoBaseUrl = repo.address,
                    apkName = version.apkName,
                    out = apkFile.outputStream()
                ) { received, total ->
                    if (total > 0) {
                        _uiState.update { it.copy(downloadProgress = received.toFloat() / total) }
                    }
                }

                _uiState.update { it.copy(installState = InstallState.INSTALLING) }
                sessionInstaller.install(apkFile, app.packageName)
            }.onFailure { err ->
                val currentApp = _uiState.value.app
                _uiState.update {
                    it.copy(
                        installState = if (currentApp?.isInstalled == true) InstallState.INSTALLED
                                       else InstallState.NOT_INSTALLED,
                        error = err.message
                    )
                }
            }
        }
    }

    fun openApp() {
        val pkg = _uiState.value.app?.packageName ?: return
        context.packageManager.getLaunchIntentForPackage(pkg)
            ?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            ?.let { context.startActivity(it) }
    }

    fun uninstall() {
        val pkg = _uiState.value.app?.packageName ?: return
        sessionInstaller.uninstall(pkg)
    }

    fun openUrl(url: String) {
        context.startActivity(
            Intent(Intent.ACTION_VIEW, Uri.parse(url))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }

    fun dismissError() = _uiState.update { it.copy(error = null) }
}
