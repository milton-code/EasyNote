package com.miltoncode.easynote.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.miltoncode.easynote.domain.use_case.GetNotesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class HomeViewModel @Inject constructor(
    getNotesUseCase: GetNotesUseCase
): ViewModel() {
    val homeScreenState: StateFlow<HomeScreenState> = getNotesUseCase()
        .map { notes ->
            HomeScreenState.Success(notes) as HomeScreenState
        }
        .catch { exception ->
            emit(HomeScreenState.Error(exception.message))
        }
        .stateIn(
            initialValue = HomeScreenState.Idle,
            started = SharingStarted.WhileSubscribed(5000),
            scope = viewModelScope
        )
}