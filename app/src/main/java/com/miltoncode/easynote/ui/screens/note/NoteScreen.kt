package com.miltoncode.easynote.ui.screens.note

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.miltoncode.easynote.R
import com.miltoncode.easynote.domain.entities.Note
import com.miltoncode.easynote.ui.screens.home.ErrorScreen
import com.miltoncode.easynote.ui.screens.home.HomeScreenState
import com.miltoncode.easynote.ui.screens.home.SuccessScreen
import com.miltoncode.easynote.ui.screens.note.utils.NoteLoadedScreen
import com.miltoncode.easynote.ui.screens.note.utils.NoteLoadingErrorScreen
import kotlinx.coroutines.flow.collectLatest

@Composable
fun NoteScreen(
    modifier: Modifier,
    navController: NavController,
    viewModel: NoteViewModel
) {
    val noteState = viewModel.noteState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current


    LaunchedEffect(Unit) {
        viewModel.eventFlow.collectLatest { event ->
            when (event) {
                is NoteViewModel.UiEvent.ShowSnackbar -> {
                    snackbarHostState.showSnackbar(
                        message = context.resources.getString(event.messageResId)
                    )
                }
                is NoteViewModel.UiEvent.SaveNoteSuccess,
                is NoteViewModel.UiEvent.DeleteNoteSuccess -> {
                    navController.navigateUp()
                }
            }
        }
    }

    NoteScreenContent(
        modifier = modifier,
        noteScreenState = noteState.value,
        saveNote = { note -> viewModel.saveNote(note) },
        navigateUp = { navController.navigateUp() },
        snackbarHostState = snackbarHostState,
        deleteNote = { note -> viewModel.deleteNote(note) }
    )

}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteScreenContent(
    modifier: Modifier,
    noteScreenState: NoteScreenState,
    saveNote: (Note) -> Unit,
    deleteNote: (Note) -> Unit,
    navigateUp: () -> Unit,
    snackbarHostState: SnackbarHostState
){
    when (noteScreenState) {
        is NoteScreenState.NoteLoaded -> {
            NoteLoadedScreen(
                modifier = modifier,
                note = noteScreenState.note,
                saveNote = saveNote,
                navigateUp = navigateUp,
                onDeleteNote = deleteNote,
                snackbarHostState = snackbarHostState
            )
        }
        is NoteScreenState.NoteLoadingError -> {
            NoteLoadingErrorScreen(
                modifier = modifier,
                message = noteScreenState.message
            )
        }
        else -> {}
    }

}
