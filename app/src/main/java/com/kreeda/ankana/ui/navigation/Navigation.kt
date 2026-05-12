package com.kreeda.ankana.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import com.kreeda.ankana.data.model.Language
import com.kreeda.ankana.ui.screens.*
import com.kreeda.ankana.viewmodel.KreedaViewModel

sealed class Screen(val route: String) {
    object Home       : Screen("home")
    object Booking    : Screen("booking")
    object Challenges : Screen("challenges")
    object Scores     : Screen("scores")
    object Profile    : Screen("profile")
    object AiAssist   : Screen("ai_assist")
    object MyBookings : Screen("my_bookings")
}

data class NavItem(
    val screen: Screen,
    val labelEn: String,
    val labelKn: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector = icon
)

val navItems = listOf(
    NavItem(Screen.Home,       "Home",       "ಮನೆ",       Icons.Outlined.GridView,       Icons.Filled.GridView),
    NavItem(Screen.Booking,    "Booking",    "ಬುಕಿಂಗ್",   Icons.Outlined.EventAvailable, Icons.Filled.EventAvailable),
    NavItem(Screen.Challenges, "Challenges", "ಸ್ಪರ್ಧೆ",   Icons.Outlined.SportsKabaddi,  Icons.Filled.SportsKabaddi),
    NavItem(Screen.Scores,     "Scores",     "ಸ್ಕೋರ್",    Icons.Outlined.EmojiEvents,    Icons.Filled.EmojiEvents),
    NavItem(Screen.Profile,    "Profile",    "ಪ್ರೊಫೈಲ್",  Icons.Outlined.Person,         Icons.Filled.Person)
)

@Composable
fun KreedaNavHost(viewModel: KreedaViewModel) {
    val navController = rememberNavController()
    val language by viewModel.language.collectAsState()
    val isKannada = language == Language.KANNADA

    // Track current route to hide bottom bar on AI screen
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showBottomBar = currentRoute != Screen.AiAssist.route

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                KreedaBottomBar(navController = navController, isKannada = isKannada)
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        NavHost(
            navController    = navController,
            startDestination = Screen.Home.route,
            // Pass scaffold padding so content isn't hidden behind bottom bar
            modifier         = Modifier.padding(paddingValues),
            enterTransition  = { fadeIn(tween(280)) + slideInHorizontally { it / 5 } },
            exitTransition   = { fadeOut(tween(200)) + slideOutHorizontally { -it / 5 } },
            popEnterTransition  = { fadeIn(tween(280)) + slideInHorizontally { -it / 5 } },
            popExitTransition   = { fadeOut(tween(200)) + slideOutHorizontally { it / 5 } }
        ) {
            composable(Screen.Home.route) {
                HomeScreen(
                    viewModel = viewModel, 
                    onBookSlot = { navController.navigate(Screen.Booking.route) },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Screen.Booking.route) {
                BookingScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
            }
            composable(Screen.Challenges.route) {
                ChallengeBoardScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
            }
            composable(Screen.Scores.route) {
                ScoreWallScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
            }
            composable(Screen.Profile.route) {
                ProfileScreen(
                    viewModel      = viewModel,
                    onBack         = { navController.popBackStack() },
                    onMyBookings   = {
                        navController.navigate(Screen.MyBookings.route) {
                            launchSingleTop = true; restoreState = true
                        }
                    },
                    onMyChallenges = {
                        navController.navigate(Screen.Challenges.route) {
                            launchSingleTop = true; restoreState = true
                        }
                    },
                    onAiAssist     = { navController.navigate(Screen.AiAssist.route) }
                )
            }
            composable(Screen.MyBookings.route) {
                MyBookingsScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    onAddBooking = { navController.navigate(Screen.Booking.route) }
                )
            }
            composable(Screen.AiAssist.route) {
                AiAssistScreen(
                    viewModel = viewModel,
                    onBack    = { navController.popBackStack() },
                    onBook    = {
                        navController.navigate(Screen.Booking.route) {
                            popUpTo(Screen.AiAssist.route) { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun KreedaBottomBar(
    navController: androidx.navigation.NavHostController,
    isKannada: Boolean
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp,
        modifier = Modifier
            .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
            // Ensure nav bar doesn't overlap phone's navigation gesture bar
            .navigationBarsPadding()
    ) {
        navItems.forEach { item ->
            val selected = currentDestination?.hierarchy?.any { it.route == item.screen.route } == true
            val label = if (isKannada) item.labelKn else item.labelEn

            NavigationBarItem(
                selected = selected,
                onClick  = {
                    navController.navigate(item.screen.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState    = true
                    }
                },
                icon = {
                    Icon(
                        imageVector = if (selected) item.selectedIcon else item.icon,
                        contentDescription = label
                    )
                },
                label = {
                    Text(
                        text  = label.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                            fontSize   = 9.sp
                        )
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor   = MaterialTheme.colorScheme.primary,
                    selectedTextColor   = MaterialTheme.colorScheme.primary,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    indicatorColor      = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                )
            )
        }
    }
}
