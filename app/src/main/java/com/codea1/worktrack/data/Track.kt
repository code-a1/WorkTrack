package com.codea1.worktrack.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    foreignKeys = [
        ForeignKey(
            entity = Work::class,
            parentColumns = ["id"],
            childColumns = ["workId"],
            onDelete = ForeignKey.CASCADE
        )],
    indices = [Index(value = ["workId"], unique = false)],
)
open class Track(
    @PrimaryKey(autoGenerate = true) val id: Int,
    val workId: Int,
    val startTime: Int,
    val endTime: Int,
    val date: Long,
    val note: String? = null,
)