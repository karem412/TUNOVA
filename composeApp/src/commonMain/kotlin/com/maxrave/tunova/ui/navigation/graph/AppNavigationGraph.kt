package com.maxrave.tunova.ui.navigation.graph

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.maxrave.tunova.ui.navigation.destination.home.AnalyticsDestination
import com.maxrave.tunova.ui.navigation.destination.home.HomeDestination
import com.maxrave.tunova.ui.navigation.destination.home.WrappedDestination
import com.maxrave.tunova.ui.theme.ForceDarkContent
import com.maxrave.tunova.ui.navigation.destination.library.LibraryDestination
import com.maxrave.tunova.ui.navigation.destination.library.MixForYouDestination
import com.maxrave.tunova.ui.navigation.destination.player.FullscreenDestination
import com.maxrave.tunova.ui.navigation.destination.quiz.QuizArtistDestination
import com.maxrave.tunova.ui.navigation.destination.quiz.QuizDestination
import com.maxrave.tunova.ui.navigation.destination.search.SearchDestination
import com.maxrave.tunova.ui.screen.home.HomeScreen
import com.maxrave.tunova.ui.screen.home.analytics.AnalyticsScreen
import com.maxrave.tunova.ui.screen.home.wrapped.WrappedScreen
import com.maxrave.tunova.ui.screen.library.LibraryScreen
import com.maxrave.tunova.ui.screen.library.MixForYouScreen
import com.maxrave.tunova.ui.screen.other.SearchScreen
import com.maxrave.tunova.ui.screen.player.FullscreenPlayer
import com.maxrave.tunova.ui.screen.quiz.QuizGameScreen
import com.maxrave.tunova.ui.screen.quiz.QuizHubScreen

@Composable
@ExperimentalMaterial3Api
@ExperimentalFoundationApi
fun AppNavigationGraph(
    innerPadding: PaddingValues,
    navController: NavHostController,
    startDestination: Any = HomeDestination,
    hideNavBar: () -> Unit = { },
    showNavBar: (shouldShowNowPlayingSheet: Boolean) -> Unit = { },
    showNowPlayingSheet: () -> Unit = {},
    onScrolling: (onTop: Boolean) -> Unit = {},
) {
    NavHost(
        navController,
        startDestination = startDestination,
        enterTransition = {
            fadeIn() + slideInHorizontally { -it }
        },
        exitTransition = {
            fadeOut() + slideOutHorizontally { it }
        },
        popEnterTransition = {
            fadeIn() + slideInHorizontally { -it }
        },
        popExitTransition = {
            fadeOut() + slideOutHorizontally { it }
        },
    ) {
        // Bottom bar destinations
        composable<HomeDestination> {
            HomeScreen(
                onScrolling = onScrolling,
                navController = navController,
            )
        }
        composable<SearchDestination> {
            SearchScreen(
                navController = navController,
            )
        }
        composable<LibraryDestination> {
            LibraryScreen(
                innerPadding = innerPadding,
                navController = navController,
                onScrolling = onScrolling,
            )
        }
        // Only reachable as a tab while signed in to YouTube
        composable<MixForYouDestination> {
            MixForYouScreen(
                innerPadding = innerPadding,
                navController = navController,
                onScrolling = onScrolling,
            )
        }
        // Only reachable as a tab while local tracking is enabled.
        // ForceDarkContent for the same reason as album/playlist/artist: the page background comes
        // from the artwork via toImmersiveBackground(), which always lands dark, so the light
        // theme's dark-on-light text and icons would be unreadable on it.
        composable<AnalyticsDestination> {
            ForceDarkContent {
                AnalyticsScreen(
                    navController = navController,
                    innerPadding = innerPadding,
                )
            }
        }
        // Reached only from the Analytics screen's entry banner, so it inherits that screen's
        // gate on local tracking. ForceDarkContent for a different reason than Analytics: the reel
        // is drawn on its own near-black ground whatever the user's theme is, because it is an
        // event and because every card is also a share image that has to survive leaving the app.
        composable<WrappedDestination> {
            ForceDarkContent {
                WrappedScreen(
                    navController = navController,
                    hideNavBar = hideNavBar,
                    // Deliberately not the fullscreen player's `showNavBar(true)` + open sheet:
                    // leaving the reel goes back to Analytics, and raising the Now Playing sheet
                    // over it would be a screen the user never asked for.
                    showNavBar = { showNavBar(false) },
                )
            }
        }
        composable<FullscreenDestination> {
            ForceDarkContent {
                FullscreenPlayer(
                    navController,
                    hideNavBar = hideNavBar,
                    showNavBar = {
                        showNavBar.invoke(true)
                        showNowPlayingSheet.invoke()
                    },
                )
            }
        }
        // Music Quiz (EQUALS): hub + artist game
        composable<QuizDestination> {
            ForceDarkContent {
                QuizHubScreen(
                    navController = navController,
                )
            }
        }
        composable<QuizArtistDestination> { entry ->
            val data = entry.toRoute<QuizArtistDestination>()
            ForceDarkContent {
                QuizGameScreen(
                    artistId = data.artistId,
                    artistName = data.artistName,
                    thumbnail = data.thumbnail,
                    navController = navController,
                )
            }
        }
        // Home screen graph
        homeScreenGraph(
            innerPadding = innerPadding,
            navController = navController,
        )
        // Library screen graph
        libraryScreenGraph(
            innerPadding = innerPadding,
            navController = navController,
        )
        // List screen graph
        listScreenGraph(
            innerPadding = innerPadding,
            navController = navController,
        )
        // Login screen graph
        loginScreenGraph(
            innerPadding = innerPadding,
            navController = navController,
            hideBottomBar = hideNavBar,
            showBottomBar = {
                showNavBar(false)
            },
        )
    }
}