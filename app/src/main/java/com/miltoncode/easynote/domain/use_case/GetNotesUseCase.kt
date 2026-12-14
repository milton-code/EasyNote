package com.miltoncode.easynote.domain.use_case

import com.miltoncode.easynote.domain.entities.Note
import com.miltoncode.easynote.domain.repository.NoteRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class GetNotesUseCase @Inject constructor(
    private val repository: NoteRepository
) {
    operator fun invoke(): Flow<List<Note>> {
        return repository.getNotes().map { notes ->
            notes.sortedByDescending { it.timestamp }
        }
    }
}
