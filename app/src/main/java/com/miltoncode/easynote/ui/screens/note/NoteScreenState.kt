package com.miltoncode.easynote.ui.screens.note

import com.miltoncode.easynote.domain.entities.Note

interface NoteScreenState {
    object Idle : NoteScreenState
    data class NoteLoaded(val note: Note) : NoteScreenState
    data class NoteLoadingError(val message: String?) : NoteScreenState
}