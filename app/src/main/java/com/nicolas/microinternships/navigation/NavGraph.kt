package com.nicolas.microinternships.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.nicolas.microinternships.core.domain.repository.AuthRepository
import com.nicolas.microinternships.feature.add.AddTareaScreen
import com.nicolas.microinternships.feature.auth.login.LoginScreen
import com.nicolas.microinternships.feature.auth.register.RegisterScreen
import com.nicolas.microinternships.feature.auth.welcome.WelcomeScreen
import com.nicolas.microinternships.feature.detail.DetailScreen
import com.nicolas.microinternships.feature.home.HomeScreen
import com.nicolas.microinternships.feature.profile.ProfileScreen
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import androidx.lifecycle.viewModelScope
import javax.inject.Inject

@HiltViewModel
class SessionGateViewModel @Inject constructor(
    auth: AuthRepository
) : ViewModel() {
    val startRoute = auth.observeCurrentUser()
        .map { if (it == null) Destinations.Welcome.route else Destinations.Home.route }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)
}

@Composable
fun MicroInternshipsNavGraph(
    viewModel: SessionGateViewModel = hiltViewModel()
) {
    val navController = rememberNavController()
    val start by viewModel.startRoute.collectAsState()

    // Wait until we know whether there's a session
    val resolved = start ?: return

    NavHost(navController = navController, startDestination = resolved) {
        composable(Destinations.Welcome.route) {
            WelcomeScreen(
                onLogin = { navController.navigate(Destinations.Login.route) },
                onRegister = { navController.navigate(Destinations.Register.route) }
            )
        }
        composable(Destinations.Login.route) {
            LoginScreen(
                onBack = { navController.popBackStack() },
                onSuccess = {
                    navController.navigate(Destinations.Home.route) {
                        popUpTo(Destinations.Welcome.route) { inclusive = true }
                    }
                },
                onGoRegister = { navController.navigate(Destinations.Register.route) }
            )
        }
        composable(Destinations.Register.route) {
            RegisterScreen(
                onBack = { navController.popBackStack() },
                onSuccess = {
                    navController.navigate(Destinations.Home.route) {
                        popUpTo(Destinations.Welcome.route) { inclusive = true }
                    }
                },
                onGoLogin = { navController.popBackStack() }
            )
        }
        composable(Destinations.Home.route) {
            HomeScreen(
                onTareaClick = { id -> navController.navigate(Destinations.Detail.build(id)) },
                onAddClick = { navController.navigate(Destinations.Add.route) },
                onProfileClick = { navController.navigate(Destinations.Profile.route) }
            )
        }
        composable(Destinations.Add.route) {
            AddTareaScreen(
                onBack = { navController.popBackStack() },
                onCreated = { navController.popBackStack() }
            )
        }
        composable(
            route = Destinations.Detail.route,
            arguments = listOf(navArgument(Destinations.Detail.ARG_ID) { type = NavType.LongType })
        ) {
            DetailScreen(onBack = { navController.popBackStack() })
        }
        composable(Destinations.Profile.route) {
            ProfileScreen(
                onBack = { navController.popBackStack() },
                onLoggedOut = {
                    navController.navigate(Destinations.Welcome.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
    }
}
