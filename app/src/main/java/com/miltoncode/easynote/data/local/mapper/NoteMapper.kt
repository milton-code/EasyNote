package com.miltoncode.easynote.data.local.mapper

import com.miltoncode.easynote.data.local.entity.NoteEntity
import com.miltoncode.easynote.domain.entities.Note

fun NoteEntity.toDomain(): Note {
    return Note(
        id =  id,
        title = title,
        content = content,
        timestamp = timestamp
    )
}

fun Note.toEntity(): NoteEntity {
    return NoteEntity(
        id = id,
        title = title,
        content = content,
        timestamp = timestamp
    )
}
