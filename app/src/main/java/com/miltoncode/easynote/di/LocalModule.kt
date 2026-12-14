package com.miltoncode.easynote.di

import android.app.Application
import androidx.room.Room
import com.miltoncode.easynote.data.local.NoteDatabase
import com.miltoncode.easynote.data.repository.NoteRepositoryImpl
import com.miltoncode.easynote.domain.repository.NoteRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object LocalModule {

    @Provides
    @Singleton
    fun provideNoteDatabase(app: Application): NoteDatabase {
        return Room.databaseBuilder(
            app,
            NoteDatabase::class.java,
            NoteDatabase.DATABASE_NAME
        ).build()
    }

}
