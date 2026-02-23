package dev.afdroid.ui.navigation

sealed class Screen(val route: String) {
    data object Home : Screen("home")
    data object Explore : Screen("explore")
    data object Updates : Screen("updates")
    data object Installed : Screen("installed")
    data object Repos : Screen("repos")
    data object Settings : Screen("settings")

    data class AppDetail(val packageName: String = "{packageName}", val repoId: Long = 0L) :
        Screen("app/{packageName}/{repoId}") {
        fun createRoute(pkg: String, repoId: Long) = "app/$pkg/$repoId"
    }
}
