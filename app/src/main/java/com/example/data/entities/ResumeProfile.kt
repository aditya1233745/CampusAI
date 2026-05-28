package com.example.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.squareup.moshi.JsonClass

@Entity(tableName = "resume_profiles")
@JsonClass(generateAdapter = true)
data class ResumeProfile(
    @PrimaryKey val id: Int = 1, // Only 1 profile in this implementation
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val website: String = "",
    val github: String = "",
    val linkedin: String = "",
    
    // Education Section
    val collegeName: String = "",
    val major: String = "",
    val degree: String = "",
    val gpa: String = "",
    val graduationDate: String = "",
    
    // Professional Summary / Objective
    val summary: String = "",
    
    // Technical Skills
    val skills: String = "", // Comma-separated or serialized
    
    // Complex nested data
    val workExperiences: List<WorkExperience> = emptyList(),
    val projects: List<ProjectExperience> = emptyList()
)

@JsonClass(generateAdapter = true)
data class WorkExperience(
    val title: String = "",
    val company: String = "",
    val location: String = "",
    val duration: String = "", // e.g. "Summer 2025" or "May 2025 - Present"
    val description: String = "" // AI bullet-polish-friendly text block
)

@JsonClass(generateAdapter = true)
data class ProjectExperience(
    val title: String = "",
    val role: String = "",
    val technologies: String = "", // e.g. "Kotlin, Compose, Room"
    val description: String = "",
    val link: String = ""
)
