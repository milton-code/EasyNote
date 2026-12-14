package com.miltoncode.easynote.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.miltoncode.easynote.ui.navigation.EasyNoteNavHost

@Composable
fun EasyNoteApp(
    navController: NavHostController = rememberNavController(),
) {
    EasyNoteNavHost(
        navController = navController,
        modifier = Modifier.fillMaxSize()
    )
}
