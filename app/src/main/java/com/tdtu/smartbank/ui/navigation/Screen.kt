package com.tdtu.smartbank.ui.navigation

sealed class Screen(val route: String, val title: String) {
    data object Login : Screen("login", "Sign In")
    data object Home : Screen("home", "Home")
    data object Accounts : Screen("accounts", "Accounts")
    data object Utilities : Screen("utilities", "Utilities")
    data object Map : Screen("map", "Branches")
    data object AiChat : Screen("ai_chat", "Assistant")
    data object Officer : Screen("officer", "Officer Portal")
}
