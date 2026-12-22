package com.example.collegequeue.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.collegequeue.CollegeQueueApplication
import com.example.collegequeue.ui.screens.add.AddPlaceScreen
import com.example.collegequeue.ui.screens.auth.AuthScreen
import com.example.collegequeue.ui.screens.detail.PlaceDetailScreen
import com.example.collegequeue.ui.screens.home.HomeScreen
import com.example.collegequeue.ui.screens.profile.ProfileScreen
import com.example.collegequeue.ui.screens.update.UpdateQueueScreen
import com.example.collegequeue.viewmodel.AddPlaceViewModel
import com.example.collegequeue.viewmodel.AuthViewModel
import com.example.collegequeue.viewmodel.HomeViewModel
import com.example.collegequeue.viewmodel.PlaceDetailViewModel
import com.example.collegequeue.viewmodel.ProfileViewModel
import com.example.collegequeue.viewmodel.UpdateQueueViewModel

@Composable
fun AppNavigation(
    navController: NavHostController = rememberNavController()
) {
    val application = LocalContext.current.applicationContext as CollegeQueueApplication
    val repository = application.repository

    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
        // Home Screen
        composable(Screen.Home.route) {
            val homeViewModel: HomeViewModel = viewModel(
                factory = HomeViewModel.Factory(repository)
            )
            HomeScreen(
                viewModel = homeViewModel,
                onPlaceClick = { placeId ->
                    navController.navigate(Screen.PlaceDetail.createRoute(placeId))
                },
                onAddPlaceClick = {
                    navController.navigate(Screen.AddPlace.route)
                },
                onProfileClick = {
                    navController.navigate(Screen.Profile.route)
                }
            )
        }

        // Place Detail Screen
        composable(
            route = Screen.PlaceDetail.route,
            arguments = listOf(navArgument("placeId") { type = NavType.StringType })
        ) { backStackEntry ->
            val placeId = backStackEntry.arguments?.getString("placeId") ?: ""
            val detailViewModel: PlaceDetailViewModel = viewModel(
                factory = PlaceDetailViewModel.Factory(repository, placeId)
            )
            PlaceDetailScreen(
                viewModel = detailViewModel,
                onBackClick = { navController.popBackStack() },
                onUpdateQueueClick = { id ->
                    navController.navigate(Screen.UpdateQueue.createRoute(id))
                }
            )
        }

        // Add Place Screen
        composable(Screen.AddPlace.route) {
            val addViewModel: AddPlaceViewModel = viewModel(
                factory = AddPlaceViewModel.Factory(repository)
            )
            AddPlaceScreen(
                viewModel = addViewModel,
                onBackClick = { navController.popBackStack() },
                onSuccess = { navController.popBackStack() }
            )
        }

        // Update Queue Screen
        composable(
            route = Screen.UpdateQueue.route,
            arguments = listOf(navArgument("placeId") { type = NavType.StringType })
        ) { backStackEntry ->
            val placeId = backStackEntry.arguments?.getString("placeId") ?: ""
            val updateViewModel: UpdateQueueViewModel = viewModel(
                factory = UpdateQueueViewModel.Factory(repository, placeId)
            )
            UpdateQueueScreen(
                viewModel = updateViewModel,
                onBackClick = { navController.popBackStack() },
                onSuccess = { navController.popBackStack() }
            )
        }

        // Profile Screen
        composable(Screen.Profile.route) {
            val profileViewModel: ProfileViewModel = viewModel(
                factory = ProfileViewModel.Factory(repository)
            )
            ProfileScreen(
                viewModel = profileViewModel,
                onBackClick = { navController.popBackStack() },
                onNavigateToAuth = {
                    navController.navigate(Screen.Auth.route)
                }
            )
        }

        // Auth Screen
        composable(Screen.Auth.route) {
            val authViewModel: AuthViewModel = viewModel(
                factory = AuthViewModel.Factory(repository)
            )
            AuthScreen(
                viewModel = authViewModel,
                onBackClick = { navController.popBackStack() },
                onSuccess = { navController.popBackStack() }
            )
        }
    }
}
