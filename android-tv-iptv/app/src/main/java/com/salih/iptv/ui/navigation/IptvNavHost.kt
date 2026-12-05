package com.salih.iptv.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.salih.iptv.data.repository.XtreamRepository
import com.salih.iptv.ui.channels.ChannelListScreen
import com.salih.iptv.ui.login.LoginScreen
import com.salih.iptv.ui.player.PlayerScreen

object Routes {
    const val Login = "login"
    const val Channels = "channels"
    const val Player = "player/{streamId}"

    fun player(streamId: Int) = "player/$streamId"
}

@Composable
fun IptvNavHost(repository: XtreamRepository) {
    val navController = rememberNavController()
    val startDestination = remember {
        if (repository.hasSavedCredentials()) Routes.Channels else Routes.Login
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
    ) {
        composable(Routes.Login) {
            LoginScreen(
                repository = repository,
                onLoginSuccess = {
                    navController.navigate(Routes.Channels) {
                        popUpTo(Routes.Login) { inclusive = true }
                    }
                },
            )
        }
        composable(Routes.Channels) {
            ChannelListScreen(
                repository = repository,
                onChannelSelected = { channel ->
                    navController.navigate(Routes.player(channel.streamId))
                },
                onLogout = {
                    navController.navigate(Routes.Login) {
                        popUpTo(Routes.Channels) { inclusive = true }
                    }
                },
            )
        }
        composable(
            route = Routes.Player,
            arguments = listOf(navArgument("streamId") { type = NavType.IntType }),
        ) { entry ->
            val streamId = entry.arguments?.getInt("streamId") ?: return@composable
            PlayerScreen(
                repository = repository,
                streamId = streamId,
                onBack = { navController.popBackStack() },
            )
        }
    }
}
