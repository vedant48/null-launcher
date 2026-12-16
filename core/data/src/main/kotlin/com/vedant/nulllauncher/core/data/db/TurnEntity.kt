package com.vedant.nulllauncher.core.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "turns")
data class TurnEntity(
    @PrimaryKey val id: String,
    val prompt: String,
    val cardJson: String?,
    val createdAt: Long,
    val status: String,
    val source: String,
)
