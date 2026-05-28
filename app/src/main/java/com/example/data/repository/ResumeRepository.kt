package com.example.data.repository

import com.example.data.database.ResumeDao
import com.example.data.entities.ResumeProfile
import kotlinx.coroutines.flow.Flow

class ResumeRepository(private val resumeDao: ResumeDao) {
    val resumeProfile: Flow<ResumeProfile?> = resumeDao.getResumeProfileFlow()

    suspend fun getResumeDirect(): ResumeProfile? {
        return resumeDao.getResumeProfileDirect()
    }

    suspend fun saveResume(profile: ResumeProfile) {
        resumeDao.insertOrUpdateResume(profile)
    }

    suspend fun clearProfile() {
        resumeDao.clearProfile()
    }
}
