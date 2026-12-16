package com.vedant.nulllauncher.core.data.db

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [TurnEntity::class], version = 1, exportSchema = true)
abstract class NullDatabase : RoomDatabase() {
    abstract fun turnDao(): TurnDao
}
