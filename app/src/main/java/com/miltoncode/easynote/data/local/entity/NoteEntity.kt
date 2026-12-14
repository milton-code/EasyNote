package com.miltoncode.easynote.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.miltoncode.easynote.domain.entities.Note

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int,
    val title: String,
    val content: String,
    val timestamp: Long
)
