package com.miltoncode.easynote.domain.use_case

import com.miltoncode.easynote.domain.entities.Note
import com.miltoncode.easynote.domain.repository.NoteRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class GetNoteByIdUseCase @Inject constructor(
    private val repository: NoteRepository
) {
    operator fun invoke(id: Int): Flow<Note?> {
        return repository.getNoteById(id)
    }
}
