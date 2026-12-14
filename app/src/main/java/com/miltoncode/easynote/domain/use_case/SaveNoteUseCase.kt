package com.miltoncode.easynote.domain.use_case

import androidx.annotation.StringRes
import com.miltoncode.easynote.R
import com.miltoncode.easynote.domain.entities.Note
import com.miltoncode.easynote.domain.repository.NoteRepository
import javax.inject.Inject

class SaveNoteUseCase @Inject constructor(
    private val repository: NoteRepository
) {
    @Throws(InvalidNoteException::class)
    suspend operator fun invoke(note: Note) {
        if (note.title.isBlank()) {
            throw InvalidNoteException(R.string.empty_title_error)
        }
        val noteToSave = note.copy(
            timestamp = System.currentTimeMillis()
        )
        repository.insertNote(noteToSave)
    }
}

class InvalidNoteException(@StringRes val messageResId: Int) : Exception()
