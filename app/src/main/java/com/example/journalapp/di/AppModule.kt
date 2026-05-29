package com.example.journalapp.di

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import net.zetetic.database.sqlcipher.SupportOpenHelperFactory
import com.example.journalapp.data.local.JournalDatabase
import com.example.journalapp.data.local.dao.JournalDao
import com.example.journalapp.data.local.dao.UserDao
import com.example.journalapp.data.remote.ai.GeminiService
import com.example.journalapp.data.repository.JournalRepositoryImpl
import com.example.journalapp.data.repository.UserRepositoryImpl
import com.example.journalapp.domain.repository.JournalRepository
import com.example.journalapp.domain.repository.UserRepository
import com.example.journalapp.security.SecurityManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import javax.inject.Singleton

val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        // No schema changes. Migration exists to replace destructive migration with safe upgrade.
    }
}

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideJournalDatabase(
        @ApplicationContext context: Context,
        securityManager: SecurityManager
    ): JournalDatabase {
        val factory = SupportOpenHelperFactory(securityManager.getDatabasePassphrase())
        return Room.databaseBuilder(
            context,
            JournalDatabase::class.java,
            "journal_db"
        )
        .openHelperFactory(factory)
        .addMigrations(MIGRATION_2_3)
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
    fun provideUserDao(database: JournalDatabase): UserDao {
        return database.userDao()
    }

    @Provides
    @Singleton
    fun provideUserRepository(userDao: UserDao): UserRepository {
        return UserRepositoryImpl(userDao)
    }

    @Provides
    @Singleton
    fun provideJournalRepository(dao: JournalDao, geminiService: GeminiService): JournalRepository {
        return JournalRepositoryImpl(dao, geminiService)
    }

    @Provides
    @Singleton
    fun provideJson(): Json {
        return Json {
            ignoreUnknownKeys = true
            coerceInputValues = true
        }
    }
}
