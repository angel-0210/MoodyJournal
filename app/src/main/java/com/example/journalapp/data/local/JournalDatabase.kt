package com.example.journalapp.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.journalapp.data.local.dao.JournalDao
import com.example.journalapp.data.local.entity.JournalEntry

@Database(entities = [JournalEntry::class], version = 2, exportSchema = false)
abstract class JournalDatabase : RoomDatabase() {
    abstract fun journalDao(): JournalDao
}
