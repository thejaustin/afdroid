package dev.afdroid.domain.model

data class App(
    val packageName: String,
    val repoId: Long,
    val name: String,
    val summary: String,
    val description: String,
    val icon: String?,
    val featureGraphic: String?,
    val screenshots: List<String>,
    val categories: List<String>,
    val license: String,
    val webSite: String?,
    val sourceCode: String?,
    val issueTracker: String?,
    val donate: String?,
    val author: String?,
    val added: Long,
    val lastUpdated: Long,
    val suggestedVersionCode: Long,
    val installedVersionCode: Long = 0L
) {
    val isInstalled: Boolean get() = installedVersionCode > 0
    val hasUpdate: Boolean get() = isInstalled && suggestedVersionCode > installedVersionCode
}
