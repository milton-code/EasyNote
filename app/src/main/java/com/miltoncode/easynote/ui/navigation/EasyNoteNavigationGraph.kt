package com.miltoncode.easynote.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.miltoncode.easynote.ui.screens.home.HomeScreen
import com.miltoncode.easynote.ui.screens.home.HomeViewModel
import com.miltoncode.easynote.ui.screens.new_note.NewNoteScreen
import com.miltoncode.easynote.ui.screens.new_note.NewNoteViewModel
import com.miltoncode.easynote.ui.screens.note.NoteScreen
import com.miltoncode.easynote.ui.screens.note.NoteViewModel

@Composable
fun EasyNoteNavHost(
    modifier: Modifier,
    navController: NavHostController
) {
    NavHost(
        navController = navController,
        startDestination = NavigationDestination.Home.route
    ) {
        composable(route = NavigationDestination.Home.route) {
            val viewModel: HomeViewModel = hiltViewModel()
            HomeScreen(
                navController = navController,
                viewModel = viewModel,
                modifier = modifier
            )
        }
        composable(route = NavigationDestination.NewNote.route) {
            val viewModel: NewNoteViewModel = hiltViewModel()
            NewNoteScreen(
                modifier = modifier,
                navController = navController,
                viewModel = viewModel
            )
        }
        composable(
            route = NavigationDestination.Note.route,
            arguments = listOf(
                navArgument("noteId") {
                    type = NavType.IntType
                    nullable = false
                }
            )
        ) {
            val viewModel: NoteViewModel = hiltViewModel()
            NoteScreen(
                modifier = modifier,
                navController = navController,
                viewModel = viewModel
            )
        }
    }
}
