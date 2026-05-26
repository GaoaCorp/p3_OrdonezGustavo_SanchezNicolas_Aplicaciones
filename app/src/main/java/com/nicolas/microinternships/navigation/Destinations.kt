package com.nicolas.microinternships.navigation

sealed class Destinations(val route: String) {
    data object Welcome : Destinations("welcome")
    data object Login : Destinations("login")
    data object Register : Destinations("register")
    data object Home : Destinations("home")
    data object Add : Destinations("add")
    data object Profile : Destinations("profile")
    data object Detail : Destinations("detail/{id}") {
        fun build(id: Long) = "detail/$id"
        const val ARG_ID = "id"
    }
}
