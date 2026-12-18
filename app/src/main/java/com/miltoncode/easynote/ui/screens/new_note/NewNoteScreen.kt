package com.miltoncode.easynote.ui.screens.new_note

import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.miltoncode.easynote.R
import com.miltoncode.easynote.ui.EasyNoteTopAppBar
import com.miltoncode.easynote.ui.theme.EasyNoteTheme
import kotlinx.coroutines.flow.collectLatest

@Composable
fun NewNoteScreen(
    modifier: Modifier,
    navController: NavController,
    viewModel: NewNoteViewModel
) {
    val noteState = viewModel.noteState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    var isFocused by remember { mutableStateOf(false) }

    LaunchedEffect(key1 = true) {
        viewModel.setTitle(context.resources.getString(R.string.new_note_title))
        viewModel.eventFlow.collectLatest { event ->
            when (event) {
                is NewNoteViewModel.UiEvent.ShowSnackbar -> {
                    snackbarHostState.showSnackbar(
                        message = context.resources.getString(event.messageResId)
                    )
                }
                is NewNoteViewModel.UiEvent.SaveNoteSuccess -> {
                    navController.navigateUp()
                }
            }
        }
    }

    NewNoteScreenContent(
        modifier = modifier,
        title = noteState.value.title,
        content = noteState.value.content,
        onContentChange = { newContent -> viewModel.setContent(newContent) },
        onFocusChanged = { focused -> isFocused = focused },
        navigateUp = { navController.navigateUp() },
        saveNote = { viewModel.saveNote(noteState.value) },
        onTitleChanged = { newTitle -> viewModel.setTitle(newTitle) },
        snackbarHostState = snackbarHostState,
        isFocused = isFocused
    )

}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewNoteScreenContent(
    modifier: Modifier,
    title: String,
    content: String,
    onContentChange: (String) -> Unit,
    isFocused: Boolean,
    onFocusChanged: (Boolean) -> Unit = {},
    saveNote: () -> Unit = {},
    onTitleChanged: (String) -> Unit = {},
    navigateUp: () -> Unit = {},
    snackbarHostState: SnackbarHostState
) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val defaultTitle = stringResource(R.string.new_note_title)
    val hasUnsavedChanges = content.isNotBlank() || title != defaultTitle
    var showDiscardDialog by remember { mutableStateOf(false) }

    BackHandler(enabled = hasUnsavedChanges) {
        showDiscardDialog = true
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            EasyNoteTopAppBar(
                title = title,
                canNavigateBack = true,
                navigateUp = {
                    if (hasUnsavedChanges) {
                        showDiscardDialog = true
                    } else {
                        navigateUp()
                    }
                },
                canSave = true,
                saveNote = { saveNote() },
                onBarClickEnabled = true,
                onTitleChanged = { newTitle ->
                    onTitleChanged(newTitle)
                },
                scrollBehavior = scrollBehavior
            )
        }
    ) { innerPadding ->
        Box(
            modifier = modifier
                .padding(
                    top = innerPadding.calculateTopPadding(),
                    start = innerPadding.calculateStartPadding(
                        layoutDirection = LayoutDirection.Ltr
                    ),
                    end = innerPadding.calculateStartPadding(
                        layoutDirection = LayoutDirection.Rtl
                    ),
                    bottom = if (isFocused) 0.dp else innerPadding.calculateBottomPadding()
                ),
        ) {
            TextField(
                value = content,
                onValueChange = onContentChange,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                placeholder = {
                    Text(
                        text = stringResource(R.string.new_note_placeholder),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                },
                modifier = modifier
                    .verticalScroll(rememberScrollState())
                    .imePadding()
                    .onFocusChanged { focusState ->
                        onFocusChanged(focusState.isFocused)
                    },
                textStyle = MaterialTheme.typography.bodyLarge,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    disabledContainerColor = MaterialTheme.colorScheme.surface,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    disabledIndicatorColor = Color.Transparent,
                )
            )
        }
    }

    if (showDiscardDialog) {
        AlertDialog(
            onDismissRequest = { showDiscardDialog = false },
            title = { Text(text = stringResource(R.string.discard_changes_dialog_title)) },
            text = { Text(text = stringResource(R.string.discard_changes_dialog_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDiscardDialog = false
                        navigateUp()
                    }
                ) {
                    Text(
                        text = stringResource(R.string.discard),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDiscardDialog = false }
                ) {
                    Text(text = stringResource(R.string.cancel))
                }
            }
        )
    }
}

@Preview(
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    showBackground = true
)
@Composable
fun NewNoteScreenContentPreview() {
    EasyNoteTheme(darkTheme = false) {
        NewNoteScreenContent(
            modifier = Modifier.fillMaxSize(),
            title = "Título de la nota",
            content = "Contenido de la nota",
            onContentChange = {},
            onTitleChanged = {},
            snackbarHostState = SnackbarHostState(),
            isFocused = false
        )
    }
}