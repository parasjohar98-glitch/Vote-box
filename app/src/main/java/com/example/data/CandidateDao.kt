package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CandidateDao {
    @Query("SELECT * FROM candidates ORDER BY displayOrder ASC, id ASC")
    fun observeAll(): Flow<List<CandidateEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(candidate: CandidateEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(candidates: List<CandidateEntity>)

    @Update
    suspend fun update(candidate: CandidateEntity)

    @Update
    suspend fun updateAll(candidates: List<CandidateEntity>)

    @Query("DELETE FROM candidates WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM candidates")
    suspend fun deleteAll()

    @Query("UPDATE candidates SET voteCount = voteCount + 1 WHERE id = :id")
    suspend fun incrementVote(id: Long)

    @Query("UPDATE candidates SET voteCount = 0")
    suspend fun resetAllVotes()

    @Query("SELECT COALESCE(MAX(displayOrder), -1) FROM candidates")
    suspend fun getMaxDisplayOrder(): Int
}
