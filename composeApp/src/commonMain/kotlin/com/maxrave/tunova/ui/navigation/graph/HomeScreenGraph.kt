package com.maxrave.tunova.ui.navigation.graph

import androidx.compose.foundation.layout.PaddingValues
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.maxrave.tunova.ui.navigation.destination.home.AppLogDestination
import com.maxrave.tunova.ui.navigation.destination.home.CreditDestination
import com.maxrave.tunova.ui.navigation.destination.home.ListenTogetherDestination
import com.maxrave.tunova.ui.navigation.destination.home.ListenTogetherSettingsDestination
import com.maxrave.tunova.ui.navigation.destination.home.MoodDestination
import com.maxrave.tunova.ui.navigation.destination.home.NotificationDestination
import com.maxrave.tunova.ui.navigation.destination.home.RadioBuilderDestination
import com.maxrave.tunova.ui.navigation.destination.home.SettingsDestination
import com.maxrave.tunova.ui.screen.home.ListenTogetherScreen
import com.maxrave.tunova.ui.screen.home.ListenTogetherSettingsScreen
import com.maxrave.tunova.ui.screen.home.MoodScreen
import com.maxrave.tunova.ui.screen.home.NotificationScreen
import com.maxrave.tunova.ui.screen.home.SettingScreen
import com.maxrave.tunova.ui.screen.other.AppLogScreen
import com.maxrave.tunova.ui.screen.other.CreditScreen
import com.maxrave.tunova.ui.screen.other.RadioBuilderScreen

fun NavGraphBuilder.homeScreenGraph(
    innerPadding: PaddingValues,
    navController: NavController,
) {
    composable<CreditDestination> {
        CreditScreen(
            paddingValues = innerPadding,
            navController = navController,
        )
    }
    composable<AppLogDestination> {
        AppLogScreen(
            paddingValues = innerPadding,
            navController = navController,
        )
    }
    composable<MoodDestination> { entry ->
        val params = entry.toRoute<MoodDestination>().params
        MoodScreen(
            navController = navController,
            params = params,
        )
    }
    composable<ListenTogetherDestination> {
        ListenTogetherScreen(
            navController = navController,
            innerPadding = innerPadding,
        )
    }
    composable<RadioBuilderDestination> {
        RadioBuilderScreen(
            navController = navController,
            innerPadding = innerPadding,
        )
    }
    composable<ListenTogetherSettingsDestination> {
        ListenTogetherSettingsScreen(
            navController = navController,
            innerPadding = innerPadding,
        )
    }
    composable<NotificationDestination> {
        NotificationScreen(
            navController = navController,
        )
    }
    composable<SettingsDestination> {
        SettingScreen(
            navController = navController,
            innerPadding = innerPadding,
        )
    }
}