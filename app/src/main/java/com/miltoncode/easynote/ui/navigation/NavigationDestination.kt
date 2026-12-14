package com.miltoncode.easynote.ui.navigation

sealed class NavigationDestination(internal val route: String) {
    object Home : NavigationDestination(route = "home")
    object Note : NavigationDestination(route = "note/{noteId}")
    object NewNote : NavigationDestination(route = "new_note")
}