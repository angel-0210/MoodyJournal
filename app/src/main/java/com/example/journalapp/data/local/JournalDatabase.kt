package com.example.journalapp.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.journalapp.data.local.dao.JournalDao
import com.example.journalapp.data.local.dao.UserDao
import com.example.journalapp.data.local.entity.JournalEntry
import com.example.journalapp.data.local.entity.Users

@Database(entities = [JournalEntry::class, Users::class], version = 7, exportSchema = false)
abstract class JournalDatabase : RoomDatabase() {
    abstract fun journalDao(): JournalDao
    abstract fun userDao(): UserDao
}
