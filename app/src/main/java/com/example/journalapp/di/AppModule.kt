package com.example.journalapp.di

import android.content.Context
import androidx.room.Room
import com.example.journalapp.data.local.JournalDatabase
import com.example.journalapp.data.local.dao.JournalDao
import com.example.journalapp.data.remote.ai.GeminiService
import com.example.journalapp.data.repository.JournalRepositoryImpl
import com.example.journalapp.domain.repository.JournalRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideJournalDatabase(@ApplicationContext context: Context): JournalDatabase {
        return Room.databaseBuilder(
            context,
            JournalDatabase::class.java,
            "journal_db"
        )
        .fallbackToDestructiveMigration()
        .build()
    }

    @Provides
    @Singleton
    fun provideJournalDao(database: JournalDatabase): JournalDao {
        return database.journalDao()
    }

    @Provides
    @Singleton
    fun provideJournalRepository(dao: JournalDao, geminiService: GeminiService): JournalRepository {
        return JournalRepositoryImpl(dao, geminiService)
    }
}
