package dev.afdroid.domain.model

data class AppVersion(
    val packageName: String,
    val repoId: Long,
    val versionName: String,
    val versionCode: Long,
    val apkName: String,
    val hash: String,
    val hashType: String,
    val size: Long,
    val minSdkVersion: Int,
    val targetSdkVersion: Int,
    val sig: String?,
    val added: Long,
    val changelog: String?,
    val permissions: List<String>
) {
    val downloadUrl: String get() = apkName  // resolved against repo base URL at download time
}
