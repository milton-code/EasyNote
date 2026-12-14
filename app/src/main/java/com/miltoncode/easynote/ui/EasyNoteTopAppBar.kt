package com.miltoncode.easynote.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import com.miltoncode.easynote.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EasyNoteTopAppBar(
    title: String,
    canNavigateBack: Boolean = false,
    navigateUp: () -> Unit = {},
    canSave: Boolean = false,
    canDelete: Boolean = false,
    saveNote: () -> Unit = {},
    deleteNote: () -> Unit = {},
    onBarClickEnabled: Boolean = false,
    onTitleChanged: (String) -> Unit = {},
    scrollBehavior: TopAppBarScrollBehavior? = null
) {

    var showDialog by remember { mutableStateOf(false) }

    TopAppBar(
        title = {
            Text(
                text = title,
                modifier = Modifier.clickable(enabled = onBarClickEnabled) {
                    showDialog = true
                }
            )
        },
        scrollBehavior = scrollBehavior,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
        ),
        navigationIcon = {
            if (canNavigateBack) {
                IconButton(onClick = navigateUp) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.back)
                    )
                }
            }
        },
        actions = {
            if (canSave) {
                IconButton(onClick = saveNote) {
                    Icon(
                        imageVector = Icons.Filled.Save,
                        contentDescription = stringResource(R.string.save_note),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            } else if (canDelete) {
                IconButton(onClick = deleteNote) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = stringResource(R.string.delete_note),
                        tint = Color.White
                    )
                }
            }
        }
    )

    if (showDialog) {
        var editedTitle by remember(title) { mutableStateOf(title) }

        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text(text = "Cambiar título de la nota") },
            text = {
                OutlinedTextField(
                    value = editedTitle,
                    onValueChange = { editedTitle = it },
                    label = { Text(text = "Título") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (editedTitle.isNotBlank()) {
                            onTitleChanged(editedTitle)
                        }
                        showDialog = false
                    }
                ) {
                    Text(text = "Guardar")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDialog = false }
                ) {
                    Text(text = "Cancelar")
                }
            }
        )
    }
}
