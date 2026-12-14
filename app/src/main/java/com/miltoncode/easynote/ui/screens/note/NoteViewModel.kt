package com.miltoncode.easynote.ui.screens.note

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.miltoncode.easynote.R
import com.miltoncode.easynote.domain.entities.Note
import com.miltoncode.easynote.domain.use_case.DeleteNoteUseCase
import com.miltoncode.easynote.domain.use_case.GetNoteByIdUseCase
import com.miltoncode.easynote.domain.use_case.SaveNoteUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NoteViewModel @Inject constructor(
    getNoteByIdUseCase: GetNoteByIdUseCase,
    val saveNoteUseCase: SaveNoteUseCase,
    private val deleteNoteUseCase: DeleteNoteUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    val noteId: Int = checkNotNull(savedStateHandle["noteId"])
    private val _eventFlow = MutableSharedFlow<UiEvent>()
    val eventFlow = _eventFlow.asSharedFlow()

    sealed interface UiEvent {
        data class ShowSnackbar(val messageResId: Int) : UiEvent
        data object SaveNoteSuccess : UiEvent
        data object DeleteNoteSuccess : UiEvent
    }

    val noteState: StateFlow<NoteScreenState> = getNoteByIdUseCase(noteId)
        .map { note ->
            if (note != null) {
                NoteScreenState.NoteLoaded(note)
            } else {
                NoteScreenState.Idle
            }
        }.catch { exception ->
            emit(NoteScreenState.NoteLoadingError(exception.message))
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = NoteScreenState.Idle
        )

    fun saveNote(note: Note) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                saveNoteUseCase(note)
                _eventFlow.emit(UiEvent.SaveNoteSuccess)
            } catch (_: Exception) {
                _eventFlow.emit(UiEvent.ShowSnackbar(R.string.save_note_error))
            }
        }
    }

    fun deleteNote(note: Note) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                deleteNoteUseCase(note)
                _eventFlow.emit(UiEvent.DeleteNoteSuccess)
            } catch (_: Exception) {
                _eventFlow.emit(UiEvent.ShowSnackbar(R.string.delete_note_error))
            }
        }
    }
}
