package com.miltoncode.easynote.ui.screens.new_note

import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.miltoncode.easynote.R
import com.miltoncode.easynote.domain.entities.Note
import com.miltoncode.easynote.domain.use_case.InvalidNoteException
import com.miltoncode.easynote.domain.use_case.SaveNoteUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NewNoteViewModel @Inject constructor(
    private val saveNoteUseCase: SaveNoteUseCase
) : ViewModel() {

    private val _noteState = MutableStateFlow(Note())
    val noteState = _noteState.asStateFlow()

    private val _eventFlow = MutableSharedFlow<UiEvent>()
    val eventFlow = _eventFlow.asSharedFlow()

    sealed interface UiEvent {
        data class ShowSnackbar(val messageResId: Int) : UiEvent
        data object SaveNoteSuccess : UiEvent
    }

    fun saveNote(note: Note) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                saveNoteUseCase(note)
                _eventFlow.emit(UiEvent.SaveNoteSuccess)
            } catch (e: Exception) {
                if (e is InvalidNoteException){
                    _eventFlow.emit(UiEvent.ShowSnackbar(e.messageResId))
                } else {
                    _eventFlow.emit(UiEvent.ShowSnackbar(R.string.save_note_error))
                }

            }
        }
    }

    fun setTitle(title: String) {
        _noteState.value = _noteState.value.copy(title = title)
    }

    fun setContent(content: String) {
        _noteState.value = _noteState.value.copy(content = content)
    }
}

