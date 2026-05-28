package com.example.data.database

import androidx.room.*
import com.example.data.entities.ResumeProfile
import kotlinx.coroutines.flow.Flow

@Dao
interface ResumeDao {
    @Query("SELECT * FROM resume_profiles WHERE id = 1 LIMIT 1")
    fun getResumeProfileFlow(): Flow<ResumeProfile?>

    @Query("SELECT * FROM resume_profiles WHERE id = 1 LIMIT 1")
    suspend fun getResumeProfileDirect(): ResumeProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateResume(profile: ResumeProfile)
    
    @Query("DELETE FROM resume_profiles")
    suspend fun clearProfile()
}
