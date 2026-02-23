package dev.afdroid.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class IndexV1Dto(
    val repo: RepoDto,
    val apps: List<AppDto> = emptyList(),
    val packages: Map<String, List<PackageDto>> = emptyMap()
)

@Serializable
data class RepoDto(
    val timestamp: Long = 0,
    val version: Int = 0,
    val name: String = "",
    val description: String = "",
    val icon: String? = null,
    val mirrors: List<String> = emptyList()
)

@Serializable
data class AppDto(
    val packageName: String,
    val name: String = "",
    val summary: String = "",
    val description: String = "",
    val icon: String? = null,
    @SerialName("featureGraphic") val featureGraphic: String? = null,
    val categories: List<String> = emptyList(),
    val license: String = "",
    @SerialName("webSite") val webSite: String? = null,
    @SerialName("sourceCode") val sourceCode: String? = null,
    @SerialName("issueTracker") val issueTracker: String? = null,
    val donate: String? = null,
    val authorName: String? = null,
    val added: Long = 0,
    val lastUpdated: Long = 0,
    val suggestedVersionCode: Long = 0,
    val screenshots: ScreenshotsDto? = null
)

@Serializable
data class ScreenshotsDto(
    val phone: List<ScreenshotDto> = emptyList(),
    val sevenInch: List<ScreenshotDto> = emptyList(),
    val tenInch: List<ScreenshotDto> = emptyList()
)

@Serializable
data class ScreenshotDto(
    val name: String = "",
    val locale: String = "en-US"
)

@Serializable
data class PackageDto(
    val packageName: String = "",
    val versionName: String = "",
    val versionCode: Long = 0,
    val apkName: String = "",
    val hash: String = "",
    val hashType: String = "sha256",
    val size: Long = 0,
    @SerialName("minSdkVersion") val minSdkVersion: Int = 1,
    @SerialName("targetSdkVersion") val targetSdkVersion: Int = 0,
    val sig: String? = null,
    val signer: String? = null,
    val added: Long = 0,
    @SerialName("whatsNew") val changelog: String? = null,
    @SerialName("uses-permission") val permissions: List<List<String>> = emptyList()
)
