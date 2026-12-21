package com.miltoncode.easynote.ui.screens.note.utils

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.miltoncode.easynote.R
import com.miltoncode.easynote.domain.entities.Note
import com.miltoncode.easynote.ui.EasyNoteTopAppBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteLoadedScreen(
    modifier: Modifier,
    note: Note,
    navigateUp: () -> Unit,
    snackbarHostState: SnackbarHostState,
    saveNote: (Note) -> Unit,
    onDeleteNote: (Note) -> Unit

) {
    var editedTitle by remember(note) { mutableStateOf(note.title) }
    var editedContent by remember(note) { mutableStateOf(note.content) }
    var canSaveState by remember { mutableStateOf(false) }
    var canDeleteState by remember { mutableStateOf(true) }
    var showDiscardDialog by remember { mutableStateOf(false) }

    val hasUnsavedChanges = canSaveState && (editedTitle != note.title || editedContent != note.content)
    val focusRequester = remember { FocusRequester() }

    BackHandler(enabled = hasUnsavedChanges) {
        showDiscardDialog = true
    }

    LaunchedEffect(canSaveState) {
        if (canSaveState) {
            focusRequester.requestFocus()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            EasyNoteTopAppBar(
                title = editedTitle,
                canNavigateBack = true,
                navigateUp = {
                    if (hasUnsavedChanges) {
                        showDiscardDialog = true
                    } else {
                        navigateUp()
                    }
                },
                canSave = canSaveState,
                canDelete = canDeleteState,
                saveNote = {
                    saveNote(
                        note.copy(
                            title = editedTitle,
                            content = editedContent,
                            timestamp = System.currentTimeMillis()
                        )
                    )
                    canSaveState = false
                },
                deleteNote = { onDeleteNote(note) },
                onBarClickEnabled = canSaveState,
                onTitleChanged = { newTitle ->
                    editedTitle = newTitle
                }
            )
        },
        floatingActionButton = {
            if (!canSaveState) {
                FloatingActionButton(
                    onClick = {
                        canSaveState = true
                        canDeleteState = false
                    },
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = stringResource(R.string.edit_note)
                    )
                }
            }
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
                    bottom = if (canSaveState) 0.dp else innerPadding.calculateBottomPadding()
                )
        ) {
            if (canSaveState) {
                TextField(
                    value = editedContent,
                    onValueChange = { editedContent = it },
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    modifier = modifier
                        .focusRequester(focusRequester)
                        .verticalScroll(rememberScrollState())
                        .imePadding(),
                    textStyle = MaterialTheme.typography.bodyLarge,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        disabledContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    )
                )
            } else {
                Text(
                    text = editedContent,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = modifier
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState())
                )
            }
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