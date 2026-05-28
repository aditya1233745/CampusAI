package com.example.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.squareup.moshi.JsonClass

@Entity(tableName = "jobs")
@JsonClass(generateAdapter = true)
data class JobPost(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val company: String,
    val logoUrl: String = "",
    val location: String, // e.g. "San Francisco, CA" or "Remote"
    val jobType: String, // e.g. "Internship", "Full-time", "Co-op", "On-Campus"
    val category: String, // e.g. "Software Engineering", "Product", "Marketing", "Research"
    val description: String,
    val requirements: String, // Bullet points or markdown text
    val salaryRange: String, // e.g. "$40 - $55 / hour"
    val contactEmail: String,
    val isPartTime: Boolean = false,
    val isBookmarked: Boolean = false,
    val datePosted: Long = System.currentTimeMillis()
)

@Entity(tableName = "job_applications")
@JsonClass(generateAdapter = true)
data class JobApplication(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val jobId: Int,
    val jobTitle: String,
    val companyName: String,
    val appliedDate: Long = System.currentTimeMillis(),
    val status: String = "Applied", // "Applied", "Under Review", "Interviewing", "Offer", "Rejected"
    val customNotes: String = "",
    val tailoredResume: String = "" // Generated AI custom content / resume specifically customized for this post
)
