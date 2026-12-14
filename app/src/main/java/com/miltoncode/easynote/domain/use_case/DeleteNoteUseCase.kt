package com.miltoncode.easynote.domain.use_case

import com.miltoncode.easynote.domain.entities.Note
import com.miltoncode.easynote.domain.repository.NoteRepository
import javax.inject.Inject

class DeleteNoteUseCase @Inject constructor(
    private val repository: NoteRepository
) {
    suspend operator fun invoke(note: Note) {
        repository.deleteNote(note)
    }
}
