package dev.afdroid.domain.model

data class FDroidRepo(
    val id: Long = 0,
    val address: String,
    val name: String,
    val description: String,
    val icon: String?,
    val fingerprint: String?,
    val enabled: Boolean = true,
    val official: Boolean = false,
    val lastSynced: Long = 0L,
    val appCount: Int = 0
)

val DefaultRepos = listOf(
    FDroidRepo(
        address = "https://f-droid.org/repo",
        name = "F-Droid",
        description = "The official F-Droid Free Software repository.",
        icon = "https://f-droid.org/repo/icons/fdroid-icon.png",
        fingerprint = "43238D512C1E5EB2D6569F4A3AFBF5523418B82E0A3ED1552770ABB9A9C9CCAB",
        enabled = true,
        official = true
    ),
    FDroidRepo(
        address = "https://f-droid.org/archive",
        name = "F-Droid Archive",
        description = "Older versions of apps from the main F-Droid repository.",
        icon = null,
        fingerprint = "43238D512C1E5EB2D6569F4A3AFBF5523418B82E0A3ED1552770ABB9A9C9CCAB",
        enabled = false,
        official = true
    ),
    FDroidRepo(
        address = "https://apt.izzysoft.de/fdroid/repo",
        name = "IzzyOnDroid",
        description = "Additional apps vetted by IzzyOnDroid.",
        icon = "https://apt.izzysoft.de/fdroid/repo/icons/IzzyOnDroid.png",
        fingerprint = "3BF0D6ABFEAE2F401707B6D966BE743BF0EEE49C2561B9BA39073711F628937A",
        enabled = true,
        official = false
    )
)
