package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.annotation.DrawableRes
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.LocalizedContent
import com.example.ui.components.SeasonalOverlay
import com.example.ui.screens.BookingScreen
import com.example.ui.screens.ContactScreen
import com.example.ui.screens.GalleryScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.RoomDetailScreen
import com.example.ui.screens.RoomsScreen
import com.example.ui.theme.ChianHomesTheme
import com.example.ui.viewmodel.ChianViewModel

const val ROUTE_HOME = "home"
const val ROUTE_ROOMS = "rooms"
const val ROUTE_GALLERY = "gallery"
const val ROUTE_BOOKING = "booking"
const val ROUTE_HISTORY = "history"
const val ROUTE_CONTACT = "contact"
const val ROUTE_ROOM_DETAIL = "room_detail/{roomId}"

private data class TopLevelDestination(
    val route: String,
    val labelProvider: (LocalizedContent) -> String,
    @DrawableRes val iconRes: Int,
    val testTag: String,
)

private val topLevelDestinations = listOf(
    TopLevelDestination(ROUTE_HOME, { it.navHome }, R.drawable.ic_nav_explore, "nav_home"),
    TopLevelDestination(ROUTE_ROOMS, { it.navRooms }, R.drawable.ic_nav_rooms, "nav_rooms"),
    TopLevelDestination(ROUTE_GALLERY, { it.navGallery }, R.drawable.ic_nav_gallery, "nav_gallery"),
    TopLevelDestination(ROUTE_BOOKING, { it.navBooking }, R.drawable.ic_nav_booking, "nav_booking"),
    TopLevelDestination(ROUTE_HISTORY, { it.navHistory }, R.drawable.ic_nav_history, "nav_history"),
    TopLevelDestination(ROUTE_CONTACT, { it.navContact }, R.drawable.ic_nav_contact, "nav_contact"),
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: ChianViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val isDarkMode = uiState.isDarkModeOverride ?: false
            val view = LocalView.current

            if (!view.isInEditMode) {
                SideEffect {
                    val insetsController = WindowCompat.getInsetsController(window, view)
                    insetsController.isAppearanceLightStatusBars = !isDarkMode
                    insetsController.isAppearanceLightNavigationBars = !isDarkMode
                }
            }

            ChianHomesTheme(darkTheme = isDarkMode) {
                ChianHomesApp(
                    viewModel = viewModel,
                    isDarkMode = isDarkMode,
                    onToggleTheme = { viewModel.toggleTheme(isDarkMode) },
                )
            }
        }
    }
}

@Composable
fun ChianHomesApp(
    viewModel: ChianViewModel,
    isDarkMode: Boolean,
    onToggleTheme: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val l10n = uiState.l10n
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val isTopLevelRoute = topLevelDestinations.any { dest ->
        currentDestination?.hierarchy?.any { it.route == dest.route } == true
    }

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                if (!useRail && isTopLevelRoute) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    ) {
                        topLevelDestinations.forEach { dest ->
                            val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                            val label = dest.labelProvider(l10n)
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTopLevel(dest.route) },
                                icon = {
                                    Icon(
                                        painter = painterResource(id = dest.iconRes),
                                        contentDescription = label,
                                    )
                                },
                                label = {
                                    Text(
                                        text = label,
                                        maxLines = 1,
                                        softWrap = false,
                                        fontSize = 9.5.sp,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                },
                                modifier = Modifier.testTag(dest.testTag),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useRail && isTopLevelRoute) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    ) {
                        topLevelDestinations.forEach { dest ->
                            val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                            val label = dest.labelProvider(l10n)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopLevel(dest.route) },
                                icon = {
                                    Icon(
                                        painter = painterResource(id = dest.iconRes),
                                        contentDescription = label,
                                    )
                                },
                                label = { Text(label, maxLines = 1) },
                                modifier = Modifier.testTag(dest.testTag),
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    fun tabOrder(route: String?): Int = topLevelDestinations
                        .indexOfFirst { it.route == route }
                        .takeIf { it >= 0 } ?: 99

                    NavHost(
                        navController = navController,
                        startDestination = ROUTE_HOME,
                        enterTransition = {
                            val from = tabOrder(initialState.destination.route)
                            val to = tabOrder(targetState.destination.route)
                            val dir = if (to >= from) {
                                AnimatedContentTransitionScope.SlideDirection.Left
                            } else {
                                AnimatedContentTransitionScope.SlideDirection.Right
                            }
                            slideIntoContainer(
                                towards = dir,
                                animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
                                initialOffset = { (it * 0.14f).toInt() },
                            ) + fadeIn(animationSpec = tween(durationMillis = 220))
                        },
                        exitTransition = {
                            val from = tabOrder(initialState.destination.route)
                            val to = tabOrder(targetState.destination.route)
                            val dir = if (to >= from) {
                                AnimatedContentTransitionScope.SlideDirection.Left
                            } else {
                                AnimatedContentTransitionScope.SlideDirection.Right
                            }
                            slideOutOfContainer(
                                towards = dir,
                                animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing),
                                targetOffset = { (it * 0.10f).toInt() },
                            ) + fadeOut(animationSpec = tween(durationMillis = 160))
                        },
                        popEnterTransition = {
                            slideIntoContainer(
                                towards = AnimatedContentTransitionScope.SlideDirection.Right,
                                animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
                                initialOffset = { (it * 0.14f).toInt() },
                            ) + fadeIn(animationSpec = tween(durationMillis = 220))
                        },
                        popExitTransition = {
                            slideOutOfContainer(
                                towards = AnimatedContentTransitionScope.SlideDirection.Right,
                                animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing),
                                targetOffset = { (it * 0.10f).toInt() },
                            ) + fadeOut(animationSpec = tween(durationMillis = 160))
                        },
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 860.dp),
                    ) {
                        composable(ROUTE_HOME) {
                            HomeScreen(
                                uiState = uiState,
                                isDarkMode = isDarkMode,
                                onQuickSearchRooms = { branchFilter, nights, adults ->
                                    viewModel.updateQuickSearch(branchFilter, nights, adults)
                                    navigateTopLevel(ROUTE_ROOMS)
                                },
                                onOpenRoomDetail = { roomId ->
                                    navController.navigate("room_detail/$roomId")
                                },
                                onBookRoom = { roomId ->
                                    viewModel.selectRoomForBooking(roomId)
                                    navigateTopLevel(ROUTE_BOOKING)
                                },
                                onNavigateToDining = { navigateTopLevel(ROUTE_GALLERY) },
                                onNavigateToContact = { navigateTopLevel(ROUTE_CONTACT) },
                                onOpenHotelBooking = {
                                    viewModel.setBookingTabIndex(1)
                                    navigateTopLevel(ROUTE_BOOKING)
                                },
                                onToggleLanguage = viewModel::toggleLanguage,
                                onToggleTheme = onToggleTheme,
                            )
                        }

                        composable(ROUTE_ROOMS) {
                            RoomsScreen(
                                uiState = uiState,
                                isDarkMode = isDarkMode,
                                onSelectBranchFilter = viewModel::setBranchFilter,
                                onSelectCapacityFilter = viewModel::setCapacityFilter,
                                onToggleCompareTable = viewModel::toggleCompareTable,
                                onToggleFavorite = viewModel::toggleFavoriteRoom,
                                onOpenRoomDetail = { roomId ->
                                    navController.navigate("room_detail/$roomId")
                                },
                                onBookRoom = { roomId ->
                                    viewModel.selectRoomForBooking(roomId)
                                    navigateTopLevel(ROUTE_BOOKING)
                                },
                                onToggleLanguage = viewModel::toggleLanguage,
                                onToggleTheme = onToggleTheme,
                            )
                        }

                        composable(
                            route = ROUTE_ROOM_DETAIL,
                            arguments = listOf(navArgument("roomId") { type = NavType.StringType }),
                        ) { backStackEntry ->
                            val roomId = backStackEntry.arguments?.getString("roomId").orEmpty()
                            val room = viewModel.getRoomById(roomId) ?: uiState.allRooms.first()
                            RoomDetailScreen(
                                room = room,
                                l10n = l10n,
                                nights = uiState.bookingDraft.nights,
                                isFavorite = room.id in uiState.favoriteRoomIds,
                                onBack = { navController.popBackStack() },
                                onToggleFavorite = { viewModel.toggleFavoriteRoom(room.id) },
                                onBookRoom = {
                                    viewModel.selectRoomForBooking(room.id)
                                    navigateTopLevel(ROUTE_BOOKING)
                                },
                            )
                        }

                        composable(ROUTE_GALLERY) {
                            GalleryScreen(
                                uiState = uiState,
                                isDarkMode = isDarkMode,
                                onSelectBranchFilter = viewModel::setGalleryBranchFilter,
                                onSelectAlbumFilter = viewModel::setGalleryAlbumFilter,
                                onOpenHotelBooking = {
                                    viewModel.setBookingTabIndex(1)
                                    navigateTopLevel(ROUTE_BOOKING)
                                },
                                onToggleLanguage = viewModel::toggleLanguage,
                                onToggleTheme = onToggleTheme,
                            )
                        }

                        composable(ROUTE_BOOKING) {
                            BookingScreen(
                                uiState = uiState,
                                isDarkMode = isDarkMode,
                                onSelectBookingTab = viewModel::setBookingTabIndex,
                                onSelectRoom = viewModel::selectRoomForBooking,
                                onUpdateCheckInDate = viewModel::updateCheckInDate,
                                onUpdateNights = viewModel::updateNights,
                                onUpdateAdults = viewModel::updateAdults,
                                onUpdateChildren = viewModel::updateChildren,
                                onToggleAddOn = viewModel::toggleAddOn,
                                onUpdateGuestName = viewModel::updateGuestName,
                                onUpdateGuestPhone = viewModel::updateGuestPhone,
                                onUpdateGuestEmail = viewModel::updateGuestEmail,
                                onUpdateSpecialRequest = viewModel::updateSpecialRequest,
                                onSubmitBooking = viewModel::submitBooking,
                                onDismissConfirmation = viewModel::dismissConfirmation,
                                onDeleteBooking = viewModel::deleteBooking,
                                onToggleLanguage = viewModel::toggleLanguage,
                                onToggleTheme = onToggleTheme,
                            )
                        }

                        composable(ROUTE_HISTORY) {
                            HistoryScreen(
                                uiState = uiState,
                                isDarkMode = isDarkMode,
                                onToggleLanguage = viewModel::toggleLanguage,
                                onToggleTheme = onToggleTheme,
                                onToggleHeritageStamp = viewModel::toggleHeritageStamp,
                            )
                        }

                        composable(ROUTE_CONTACT) {
                            ContactScreen(
                                uiState = uiState,
                                isDarkMode = isDarkMode,
                                onCheckWebsite = viewModel::checkWebsiteStatus,
                                onToggleLanguage = viewModel::toggleLanguage,
                                onToggleTheme = onToggleTheme,
                            )
                        }
                    }
                }
            }
        }

        SeasonalOverlay(
            isDarkMode = isDarkMode,
            modifier = Modifier.fillMaxSize(),
        )
    }
}


