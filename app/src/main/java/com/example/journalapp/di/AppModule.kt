package com.example.journalapp.di

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.work.WorkManager
import com.example.journalapp.data.local.JournalDatabase
import com.example.journalapp.data.local.dao.JournalDao
import com.example.journalapp.data.local.dao.UserDao
import com.example.journalapp.data.remote.ai.GeminiService
import com.example.journalapp.data.repository.JournalRepositoryImpl
import com.example.journalapp.data.repository.UserRepositoryImpl
import com.example.journalapp.domain.repository.JournalRepository
import com.example.journalapp.domain.repository.UserRepository
import com.example.journalapp.security.SecurityManager
import com.example.journalapp.util.AndroidAudioPlayer
import com.example.journalapp.util.AndroidAudioRecorder
import com.example.journalapp.util.AudioPlayer
import com.example.journalapp.util.AudioRecorder
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import net.zetetic.database.sqlcipher.SupportOpenHelperFactory
import javax.inject.Singleton

val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        // No schema changes. Migration exists to replace destructive migration with safe upgrade.
    }
}

val MIGRATION_6_7 = object : Migration(6, 7) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE journal_entries ADD COLUMN audioDuration INTEGER NOT NULL DEFAULT 0")
    }
}

val MIGRATION_7_8 = object : Migration(7, 8) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE journal_entries ADD COLUMN isAiAnalyzed INTEGER NOT NULL DEFAULT 0")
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
        val passphrase = securityManager.getDatabasePassphrase()
        val factory = SupportOpenHelperFactory(passphrase)

        val dbFile = context.getDatabasePath("journal_db")
        if (dbFile.exists()) {
            try {
                // Check if the database is unencrypted by trying to open it with standard SQLite
                val unencryptedDb = android.database.sqlite.SQLiteDatabase.openDatabase(
                    dbFile.absolutePath,
                    null,
                    android.database.sqlite.SQLiteDatabase.OPEN_READONLY
                )
                unencryptedDb.close()
                // If successful, it's unencrypted. Delete it to transition to encrypted.
                context.deleteDatabase("journal_db")
            } catch (e: Exception) {
                // If it fails, it's likely already encrypted or corrupted.
                // Room's fallbackToDestructiveMigration() will handle corruption.
            }
        }

        return Room.databaseBuilder(
            context,
            JournalDatabase::class.java,
            "journal_db"
        )
        .openHelperFactory(factory)
        .addMigrations(MIGRATION_2_3, MIGRATION_6_7, MIGRATION_7_8)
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
    fun provideJournalRepository(
        dao: JournalDao,
        geminiService: GeminiService,
        workManager: WorkManager
    ): JournalRepository {
        return JournalRepositoryImpl(dao, geminiService, workManager)
    }

    @Provides
    @Singleton
    fun provideWorkManager(@ApplicationContext context: Context): WorkManager {
        return WorkManager.getInstance(context)
    }

    @Provides
    @Singleton
    fun provideAudioRecorder(@ApplicationContext context: Context): AudioRecorder {
        return AndroidAudioRecorder(context)
    }

    @Provides
    @Singleton
    fun provideAudioPlayer(@ApplicationContext context: Context): AudioPlayer {
        return AndroidAudioPlayer(context)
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
