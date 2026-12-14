package com.miltoncode.easynote.ui.screens.note.utils

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.miltoncode.easynote.R
import com.miltoncode.easynote.ui.EasyNoteTopAppBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteLoadingErrorScreen(
    modifier: Modifier,
    message: String?
) {
    Scaffold(
        topBar = {
            EasyNoteTopAppBar(
                title = stringResource(R.string.app_name),
                canNavigateBack = true
            )
        }
    ) {
        innerPadding ->
        Box(
            modifier = modifier.padding(innerPadding),
            contentAlignment = Alignment.Center
        ) {
            Text(text = message ?: stringResource(R.string.load_notes_error))
        }
    }
}