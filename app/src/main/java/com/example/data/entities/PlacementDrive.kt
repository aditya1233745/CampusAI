package com.example.data.entities

data class PlacementDrive(
    val id: Int,
    val companyName: String,
    val logoResource: String, // Company initial or short name
    val roleName: String,
    val eligibilityStreams: List<String>,
    val cgpaCutoff: Double, // Cutoff value
    val drivesDate: String, // e.g. "Oct 12, 2026"
    val interviewRounds: List<String>,
    val previousExperiences: List<String>,
    val registrationLink: String = "",
    val status: String = "Eligible" // "Eligible", "Registered", "Preparing", "Selected", "Ineligible"
)
