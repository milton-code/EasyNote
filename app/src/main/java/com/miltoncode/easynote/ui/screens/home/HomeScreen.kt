package com.miltoncode.easynote.ui.screens.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.miltoncode.easynote.R
import com.miltoncode.easynote.domain.entities.Note
import com.miltoncode.easynote.ui.EasyNoteTopAppBar
import com.miltoncode.easynote.ui.navigation.NavigationDestination
import com.miltoncode.easynote.ui.screens.home.utils.NoteItem
import com.miltoncode.easynote.ui.theme.EasyNoteTheme

@Composable
fun HomeScreen(
    modifier: Modifier,
    navController: NavController,
    viewModel: HomeViewModel
) {
    val homeScreenState = viewModel.homeScreenState.collectAsStateWithLifecycle()
    HomeScreenContent(
        modifier = modifier,
        homeScreenState = homeScreenState.value,
        onNewNoteClick = {
            navController.navigate(NavigationDestination.NewNote.route)
        },
        onNoteClick = { noteId ->
            navController.navigate("${NavigationDestination.Note.route.substringBefore("/")}/${noteId}")
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreenContent(
    modifier: Modifier,
    homeScreenState: HomeScreenState,
    onNewNoteClick: () -> Unit,
    onNoteClick: (Int) -> Unit
) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
        EasyNoteTopAppBar(
            title = stringResource(id = R.string.app_name),
            canNavigateBack = false,
            scrollBehavior = scrollBehavior)
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNewNoteClick,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(id = R.string.create_new_note)
                )
            }
        }
    ) { innerPadding ->
        when (homeScreenState) {
            is HomeScreenState.Success -> SuccessScreen(
                onNoteClick = onNoteClick,
                notes = homeScreenState.data,
                modifier = modifier.padding(innerPadding)
            )

            is HomeScreenState.Error -> ErrorScreen(
                modifier = modifier.padding(innerPadding),
                message = homeScreenState.message
            )
            else -> {}
        }
    }
}

@Composable
fun SuccessScreen(
    modifier: Modifier,
    onNoteClick: (Int) -> Unit,
    notes: List<Note> = emptyList()
) {
    if (notes.isEmpty()) {
        Box(
            modifier = modifier,
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.create_new_note),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    } else {
        LazyColumn(
            modifier = modifier,
            contentPadding = PaddingValues(16.dp)
        ) {
            items(notes, key = {note -> note.id}) { note ->
                NoteItem(
                    note = note,
                    onClick = { onNoteClick(note.id) }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
fun ErrorScreen(
    modifier: Modifier,
    message: String? = null) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = message ?: stringResource(id = R.string.load_notes_error),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}


val notes = listOf(
    Note(
        id = 1,
        title = "Nota 1",
        content = "Contenido de la nota 1",
        timestamp = System.currentTimeMillis()
    ),
    Note(
        id = 2,
        title = "Nota 2",
        content = "Contenido de la nota 2",
        timestamp = System.currentTimeMillis()
    )
)

@Preview(showBackground = true)
@Composable
fun HomeScreenContentPreview() {
    EasyNoteTheme(darkTheme = true){
        HomeScreenContent(
            modifier = Modifier.fillMaxSize(),
            onNewNoteClick = {},
            onNoteClick = {},
            homeScreenState = HomeScreenState.Error(null)
        )
    }
}
