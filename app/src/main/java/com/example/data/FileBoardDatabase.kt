package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [BoardProject::class, FileBoardCard::class], version = 1, exportSchema = false)
abstract class FileBoardDatabase : RoomDatabase() {
    abstract fun dao(): FileBoardDao

    companion object {
        @Volatile
        private var INSTANCE: FileBoardDatabase? = null

        fun getDatabase(context: Context): FileBoardDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    FileBoardDatabase::class.java,
                    "fileboard_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
