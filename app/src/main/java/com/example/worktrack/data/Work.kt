package com.example.worktrack.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    indices = [Index(value = ["name"], unique = true)],
)
data class Work(
    @PrimaryKey(autoGenerate = true)
    val id: Int,
    val name: String,
    val hourlyRate: Float,
    val color: Int
)