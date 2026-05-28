package com.example.data.repository

import com.example.data.database.JobDao
import com.example.data.entities.JobPost
import com.example.data.entities.JobApplication
import kotlinx.coroutines.flow.Flow

class JobRepository(private val jobDao: JobDao) {
    val allJobs: Flow<List<JobPost>> = jobDao.getAllJobsFlow()
    val allApplications: Flow<List<JobApplication>> = jobDao.getAllApplicationsFlow()

    suspend fun getJobById(id: Int): JobPost? {
        return jobDao.getJobById(id)
    }

    suspend fun toggleBookmark(job: JobPost) {
        val updated = job.copy(isBookmarked = !job.isBookmarked)
        jobDao.updateJob(updated)
    }

    suspend fun addApplication(application: JobApplication) {
        jobDao.insertApplication(application)
    }

    suspend fun updateApplication(application: JobApplication) {
        jobDao.updateApplication(application)
    }

    suspend fun deleteApplication(id: Int) {
        jobDao.deleteApplicationById(id)
    }

    suspend fun seedJobsIfEmpty() {
        if (jobDao.getJobsCount() == 0) {
            val seedList = listOf(
                JobPost(
                    title = "Software Engineering Intern",
                    company = "NovaTech Solutions",
                    location = "San Francisco, CA (Hybrid)",
                    jobType = "Internship",
                    category = "Software Engineering",
                    description = "We are seeking a Software Engineering Intern for Fall 2026. You will assist in writing clean, unit-tested Kotlin and TypeScript code, work beside industry veterans, and deploy client-side performance iterations.",
                    requirements = "• Enrolled in BS/MS in Computer Science or related STEM major\n• Knowledge of Kotlin, Java, Python, or TypeScript\n• Understanding of REST APIs and Git collaborative workflows\n• Passion for building accessible, responsive application layouts",
                    salaryRange = "$35 - $48 / hour",
                    contactEmail = "careers@novatech-solutions.fake"
                ),
                JobPost(
                    title = "AI Research Assistant",
                    company = "Campus Intelligent Systems Lab",
                    location = "On-Campus (Science Hall)",
                    jobType = "On-Campus",
                    category = "Research",
                    description = "Assist the graduate computer systems division in optimizing LLM pre-training parameters. You'll run benchmarks on local server clusters, format custom tabular training data sets, and prepare summaries for research papers.",
                    requirements = "• Grade of B+ or higher in Linear Algebra and AI/ML intro course\n• Strong Python programming habits and experience with PyTorch\n• Detail-oriented and comfortable managing shell environments\n• Standard 12-15 hours/week commitment",
                    salaryRange = "$22 - $26 / hour",
                    contactEmail = "systems-lab@campus.fake"
                ),
                JobPost(
                    title = "UX Design Co-op",
                    company = "Sleek Interfaces",
                    location = "Boston, MA (On-Site)",
                    jobType = "Co-op",
                    category = "Design",
                    description = "Join our product design line for a 6-month cooperative cohort. Translate user requirements into beautiful high-fidelity wireframes, conduct direct student-oriented feedback surveys, and build Material 3 component mockups.",
                    requirements = "• Student in UX/UI Design, Human-Computer Interaction, or Graphic Arts\n• A link to a design portfolio exhibiting layout, grid structures, or wireframes\n• Experience with Figma components and design libraries\n• Excellent verbal presentation skills",
                    salaryRange = "$30 - $38 / hour",
                    contactEmail = "coops@sleekinterfaces.fake"
                ),
                JobPost(
                    title = "Marketing & Brand Strategist Intern",
                    company = "Aura Cosmetics",
                    location = "Remote",
                    jobType = "Internship",
                    category = "Marketing",
                    description = "Grow digital enrollment numbers! Brainstorm engaging video scripts, catalog student ambassador postings, analyze monthly SEO trends, and collaborate directly with graphic designers to publish interactive web campaigns.",
                    requirements = "• Enrolled in Marketing, Business Administration, or Communication Sciences\n• Creative storyteller with active experience managing TikTok/Instagram campaigns\n• Analytical mindset with foundatonal knowledge of Google Analytics\n• Excellent writing skills",
                    salaryRange = "$20 - $25 / hour",
                    contactEmail = "recruits@aurabrands.fake"
                ),
                JobPost(
                    title = "IT Support HelpDesk Assistant",
                    company = "University Central IT Services",
                    location = "On-Campus (Library Annex)",
                    jobType = "On-Campus",
                    category = "Software Engineering",
                    description = "Support students, faculty, and administrative staff with standard hardware, network, software, and printing issues. Help configure campus security certificates, troubleshoot presentation adapters, and test backup systems.",
                    requirements = "• Enrolled student with excellent patience and communication\n• General computer troubleshooting competence (macOS, Windows, Linux)\n• Willingness to learn net operations, router firmware, and system diagnostics\n• Shifts available around standard lecture schedules",
                    salaryRange = "$18 - $21 / hour",
                    contactEmail = "helpdesk-recruiting@campus.fake"
                ),
                JobPost(
                    title = "Associate Software Engineer",
                    company = "Macro Systems",
                    location = "Seattle, WA (Hybrid)",
                    jobType = "Full-time",
                    category = "Software Engineering",
                    description = "Kickstart your full-time engineering career! Join our cloud database services team building highly scalable serverless runtimes. Implement concurrent scheduling loops and develop modern REST-ful microservices.",
                    requirements = "• Graduating senior with BS in Computer Science, Software Engineering, or equivalent\n• Proficient in JVM backend setups (Kotlin/Java or Spring) or Node.js\n• Basic exposure to cloud platforms (GCP, AWS) and database structures\n• Motivated to succeed in collaborative sprint planning cycles",
                    salaryRange = "$95,000 - $115,000 / year",
                    contactEmail = "graduates@macrosystems.fake"
                )
            )
            jobDao.insertJobs(seedList)
        }
    }
}
