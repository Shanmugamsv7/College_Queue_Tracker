package com.example.collegequeue.navigation

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object PlaceDetail : Screen("detail/{placeId}") {
        fun createRoute(placeId: String) = "detail/$placeId"
    }
    object AddPlace : Screen("add_place")
    object UpdateQueue : Screen("update_queue/{placeId}") {
        fun createRoute(placeId: String) = "update_queue/$placeId"
    }
    object Profile : Screen("profile")
    object Auth : Screen("auth")
}
