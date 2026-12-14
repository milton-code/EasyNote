package com.miltoncode.easynote.ui.screens.home

import com.miltoncode.easynote.domain.entities.Note

sealed interface HomeScreenState {
    object Idle : HomeScreenState
    data class Success(val data: List<Note>) : HomeScreenState
    data class Error(val message: String?) : HomeScreenState
}

