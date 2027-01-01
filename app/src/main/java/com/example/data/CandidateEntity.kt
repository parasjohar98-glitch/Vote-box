package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "candidates")
data class CandidateEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val subtitle: String = "",
    val symbol: String = "⭐",
    val colorHex: Long = 0xFF2563EB,
    val photoUrl: String = "",
    val voteCount: Int = 0,
    val displayOrder: Int = 0,
)
