package com.example.data.database

import androidx.room.*
import com.example.data.entities.JobPost
import com.example.data.entities.JobApplication
import kotlinx.coroutines.flow.Flow

@Dao
interface JobDao {
    @Query("SELECT * FROM jobs ORDER BY datePosted DESC")
    fun getAllJobsFlow(): Flow<List<JobPost>>

    @Query("SELECT * FROM jobs WHERE id = :id LIMIT 1")
    suspend fun getJobById(id: Int): JobPost?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJob(job: JobPost)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJobs(jobs: List<JobPost>)

    @Update
    suspend fun updateJob(job: JobPost)

    @Query("SELECT COUNT(*) FROM jobs")
    suspend fun getJobsCount(): Int

    // Applications Support
    @Query("SELECT * FROM job_applications ORDER BY appliedDate DESC")
    fun getAllApplicationsFlow(): Flow<List<JobApplication>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertApplication(application: JobApplication)

    @Update
    suspend fun updateApplication(application: JobApplication)

    @Query("DELETE FROM job_applications WHERE id = :id")
    suspend fun deleteApplicationById(id: Int)
}
