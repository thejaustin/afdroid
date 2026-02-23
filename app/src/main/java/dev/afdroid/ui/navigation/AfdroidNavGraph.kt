package dev.afdroid.ui.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.InstallMobile
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.InstallMobile
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import dev.afdroid.R
import dev.afdroid.ui.screens.appdetail.AppDetailScreen
import dev.afdroid.ui.screens.explore.ExploreScreen
import dev.afdroid.ui.screens.home.HomeScreen
import dev.afdroid.ui.screens.installed.InstalledScreen
import dev.afdroid.ui.screens.repos.ReposScreen
import dev.afdroid.ui.screens.updates.UpdatesScreen

private data class BottomNavItem(
    val screen: Screen,
    val label: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val bottomNavItems = listOf(
    BottomNavItem(Screen.Home, R.string.nav_home, Icons.Filled.Home, Icons.Outlined.Home),
    BottomNavItem(Screen.Explore, R.string.nav_explore, Icons.Filled.Explore, Icons.Outlined.Explore),
    BottomNavItem(Screen.Updates, R.string.nav_updates, Icons.Filled.SystemUpdate, Icons.Outlined.SystemUpdate),
    BottomNavItem(Screen.Installed, R.string.nav_installed, Icons.Filled.InstallMobile, Icons.Outlined.InstallMobile),
)

// Expressive spring spec for enter/exit
private val springSpec = spring<Float>(
    dampingRatio = Spring.DampingRatioMediumBouncy,
    stiffness = Spring.StiffnessMedium
)

private val enterTransition: EnterTransition = fadeIn(spring(stiffness = Spring.StiffnessMediumLow)) +
    scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy), initialScale = 0.92f)

private val exitTransition: ExitTransition = fadeOut(spring(stiffness = Spring.StiffnessMediumLow)) +
    scaleOut(spring(dampingRatio = Spring.DampingRatioMediumBouncy), targetScale = 0.92f)

private val detailEnter: EnterTransition =
    slideInHorizontally(spring(stiffness = Spring.StiffnessMediumLow)) { it / 4 } +
    fadeIn(spring(stiffness = Spring.StiffnessMediumLow))

private val detailExit: ExitTransition =
    slideOutHorizontally(spring(stiffness = Spring.StiffnessMediumLow)) { it / 4 } +
    fadeOut(spring(stiffness = Spring.StiffnessMediumLow))

@Composable
fun AfdroidNavGraph() {
    val navController = rememberNavController()
    val navBackStack by navController.currentBackStackEntryAsState()
    val currentDest = navBackStack?.destination

    val isTopLevel = bottomNavItems.any { it.screen.route == currentDest?.route }

    Scaffold(
        bottomBar = {
            if (isTopLevel) {
                NavigationBar {
                    bottomNavItems.forEach { item ->
                        val selected = currentDest?.hierarchy?.any {
                            it.route == item.screen.route
                        } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(item.screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = stringResource(item.label)
                                )
                            },
                            label = { Text(stringResource(item.label)) }
                        )
                    }
                }
            }
        },
        contentWindowInsets = WindowInsets(0)
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding),
            enterTransition = { enterTransition },
            exitTransition = { exitTransition },
            popEnterTransition = { enterTransition },
            popExitTransition = { exitTransition }
        ) {
            composable(Screen.Home.route) {
                HomeScreen(
                    onAppClick = { pkg, repoId ->
                        navController.navigate(Screen.AppDetail().createRoute(pkg, repoId))
                    },
                    onReposClick = { navController.navigate(Screen.Repos.route) }
                )
            }
            composable(Screen.Explore.route) {
                ExploreScreen(
                    onAppClick = { pkg, repoId ->
                        navController.navigate(Screen.AppDetail().createRoute(pkg, repoId))
                    }
                )
            }
            composable(Screen.Updates.route) {
                UpdatesScreen(
                    onAppClick = { pkg, repoId ->
                        navController.navigate(Screen.AppDetail().createRoute(pkg, repoId))
                    }
                )
            }
            composable(Screen.Installed.route) {
                InstalledScreen(
                    onAppClick = { pkg, repoId ->
                        navController.navigate(Screen.AppDetail().createRoute(pkg, repoId))
                    }
                )
            }
            composable(Screen.Repos.route) {
                ReposScreen(onBack = { navController.popBackStack() })
            }
            composable(
                route = Screen.AppDetail().route,
                arguments = listOf(
                    navArgument("packageName") {},
                    navArgument("repoId") {}
                ),
                enterTransition = { detailEnter },
                exitTransition = { detailExit },
                popEnterTransition = { detailEnter },
                popExitTransition = { detailExit }
            ) { backStack ->
                val pkg = backStack.arguments?.getString("packageName") ?: return@composable
                val repoId = backStack.arguments?.getString("repoId")?.toLongOrNull() ?: 0L
                AppDetailScreen(
                    packageName = pkg,
                    repoId = repoId,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
