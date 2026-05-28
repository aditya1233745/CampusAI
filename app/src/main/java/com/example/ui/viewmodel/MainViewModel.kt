package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.entities.ResumeProfile
import com.example.data.entities.JobPost
import com.example.data.entities.JobApplication
import com.example.data.entities.PlacementDrive
import com.example.data.entities.AiProjectPlan
import com.example.data.repository.ResumeRepository
import com.example.data.repository.JobRepository
import com.example.data.repository.GeminiRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class AuthUser(
    val fullName: String,
    val email: String,
    val college: String,
    val major: String,
    val gradYear: String
)

data class CopilotMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    val text: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

sealed class AiOpState {
    object Idle : AiOpState()
    data class Loading(val message: String) : AiOpState()
    data class Success(val result: String, val type: String) : AiOpState() // type: e.g. "bullets", "summary", "tailor"
    data class Error(val error: String) : AiOpState()
}

class MainViewModel(
    private val resumeRepository: ResumeRepository,
    private val jobRepository: JobRepository,
    private val geminiRepository: GeminiRepository
) : ViewModel() {

    // --- Authentication States ---
    private val _currentUser = MutableStateFlow<AuthUser?>(null)
    val currentUser: StateFlow<AuthUser?> = _currentUser.asStateFlow()

    private val _registeredUsers = MutableStateFlow<List<AuthUser>>(emptyList())
    val registeredUsers: StateFlow<List<AuthUser>> = _registeredUsers.asStateFlow()

    private val _homeAiAnswer = MutableStateFlow<String?>(null)
    val homeAiAnswer: StateFlow<String?> = _homeAiAnswer.asStateFlow()

    // --- Placement Tracker States ---
    private val _placementDrives = MutableStateFlow<List<PlacementDrive>>(emptyList())
    val placementDrives: StateFlow<List<PlacementDrive>> = _placementDrives.asStateFlow()

    // --- AI Project Builder ---
    private val _projectPlan = MutableStateFlow<AiProjectPlan?>(null)
    val projectPlan: StateFlow<AiProjectPlan?> = _projectPlan.asStateFlow()

    fun signUpUser(name: String, email: String, college: String, major: String, gradYear: String): Boolean {
        if (name.isBlank() || email.isBlank() || college.isBlank() || major.isBlank()) return false
        val newUser = AuthUser(name, email, college, major, gradYear)
        val currentList = _registeredUsers.value.toMutableList()
        if (currentList.any { it.email.equals(email, ignoreCase = true) }) {
            return false
        }
        currentList.add(newUser)
        _registeredUsers.value = currentList
        _currentUser.value = newUser
        
        // Auto pre-populate the local resume profile with registration details!
        viewModelScope.launch {
            val profile = resumeProfile.value ?: ResumeProfile()
            resumeRepository.saveResume(profile.copy(
                fullName = name,
                email = email,
                collegeName = college,
                major = major,
                graduationDate = if (gradYear.isNotBlank()) "Class of $gradYear" else ""
            ))
        }
        return true
    }

    fun loginUser(email: String, nameIfNew: String = "Demo User"): Boolean {
        if (email.isBlank()) return false
        val user = _registeredUsers.value.find { it.email.equals(email, ignoreCase = true) }
        if (user != null) {
            _currentUser.value = user
            return true
        }
        // Fallback or auto-register standard demo account if none matches
        val newUser = AuthUser(
            fullName = nameIfNew.ifBlank { "Alex Rivera" },
            email = email,
            college = "State Tech University",
            major = "Computer Science",
            gradYear = "2026"
        )
        signUpUser(newUser.fullName, newUser.email, newUser.college, newUser.major, newUser.gradYear)
        return true
    }

    fun logout() {
        _currentUser.value = null
        _homeAiAnswer.value = null
    }

    fun askCareerCoach(question: String) {
        if (question.isBlank()) return
        viewModelScope.launch {
            _aiState.value = AiOpState.Loading("Consulting CampusAI Copilot...")
            try {
                val systemInstruction = "You are an elite Silicon Valley Career Coach and Recruiter. Provide a highly professional, inspiring, and concise answer (under 80 words) to the student's question. Focus on practical, actionable advice. Avoid complex markdown, output direct advice."
                val response = geminiRepository.callGemini(systemInstruction, question)
                if (response.startsWith("Error:")) {
                    _aiState.value = AiOpState.Error(response)
                } else {
                    _homeAiAnswer.value = response
                    _aiState.value = AiOpState.Idle
                }
            } catch (e: java.lang.Exception) {
                _aiState.value = AiOpState.Error(e.localizedMessage ?: "Error consulting AI coach.")
            }
        }
    }

    fun clearCareerCoachAnswer() {
        _homeAiAnswer.value = null
    }

    // --- Database States ---
    val resumeProfile: StateFlow<ResumeProfile?> = resumeRepository.resumeProfile
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    val allJobs: StateFlow<List<JobPost>> = jobRepository.allJobs
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val allApplications: StateFlow<List<JobApplication>> = jobRepository.allApplications
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // --- Search & Filters ---
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedJobType = MutableStateFlow("All")
    val selectedJobType: StateFlow<String> = _selectedJobType.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    // Combined filtered jobs
    val filteredJobs: StateFlow<List<JobPost>> = combine(
        allJobs, _searchQuery, _selectedJobType, _selectedCategory
    ) { jobs, query, type, category ->
        jobs.filter { job ->
            val matchesQuery = job.title.contains(query, ignoreCase = true) ||
                    job.company.contains(query, ignoreCase = true) ||
                    job.description.contains(query, ignoreCase = true) ||
                    job.requirements.contains(query, ignoreCase = true)
            
            val matchesType = type == "All" || job.jobType.equals(type, ignoreCase = true)
            val matchesCategory = category == "All" || job.category.equals(category, ignoreCase = true)
            
            matchesQuery && matchesType && matchesCategory
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // --- AI Operation State ---
    private val _aiState = MutableStateFlow<AiOpState>(AiOpState.Idle)
    val aiState: StateFlow<AiOpState> = _aiState.asStateFlow()

    // --- Selected Item Details ---
    private val _selectedJob = MutableStateFlow<JobPost?>(null)
    val selectedJob: StateFlow<JobPost?> = _selectedJob.asStateFlow()

    init {
        _placementDrives.value = listOf(
            PlacementDrive(
                id = 1,
                companyName = "TCS Digital",
                logoResource = "TCS",
                roleName = "Assistant System Engineer",
                eligibilityStreams = listOf("Computer Science", "Information Technology", "Electronics & Communication"),
                cgpaCutoff = 7.0,
                drivesDate = "Oct 12, 2026",
                interviewRounds = listOf(
                    "Round 1: Online Assessment (Cognitive & Advanced Coding - 2 questions)",
                    "Round 2: Technical Interview (DSA, OOPs, DBMS queries)",
                    "Round 3: HR Round (Situational answers, relocation checks)"
                ),
                previousExperiences = listOf(
                    "Focus heavily on Array manipulations, String operations, and basic Dynamic Programming for Round 1.",
                    "The recruiters frequently ask about SQL Joins, Indexing, and differences between SQL and NoSQL in DBMS.",
                    "Be ready to explain every single project listed on your resume in high detail. They'll ask about your individual role if it was a team project."
                ),
                registrationLink = "https://nextstep.tcs.com"
            ),
            PlacementDrive(
                id = 2,
                companyName = "Infosys SP",
                logoResource = "INF",
                roleName = "Specialist Programmer (SP)",
                eligibilityStreams = listOf("Computer Science", "Information Technology"),
                cgpaCutoff = 6.5,
                drivesDate = "Oct 28, 2026",
                interviewRounds = listOf(
                    "Round 1: Pro-Coding Online Assessment (3 competitive programming questions: Medium-Hard)",
                    "Round 2: Technical Panel Interview (DSA, Graphs, System Design foundations)"
                ),
                previousExperiences = listOf(
                    "The OA is extremely selective. You must solve at least 2 out of 3 questions to get a feedback. Brush up on Dynamic Programming and Graph traversals (BFS/DFS).",
                    "Questions in the interview are purely coder-centric. Hand-writing code on a notepad or whiteboarding is expected for standard algorithms like Merge Sort or Binary Search."
                ),
                registrationLink = "https://infytq.infosys.com"
            ),
            PlacementDrive(
                id = 3,
                companyName = "Deloitte USI",
                logoResource = "DEL",
                roleName = "Consulting Technology Analyst",
                eligibilityStreams = listOf("Computer Science", "Information Technology", "Electronics & Communication", "Electrical Engineering"),
                cgpaCutoff = 6.8,
                drivesDate = "Nov 05, 2026",
                interviewRounds = listOf(
                    "Round 1: English Ability & Analytical Reasoning Aptitude Assessment",
                    "Round 2: Technology Case Study Group Discussion",
                    "Round 3: Combined Tech + HR Partner Interview"
                ),
                previousExperiences = listOf(
                    "During the Group Discussion, they assess your structured problem solving and active listening skills. Speak with clarity and support your assertions.",
                    "Brush up on Cloud Computing foundations, Software Development Life Cycle (SDLC) models, and Agile terminology.",
                    "Prepare to answer: 'Why Consulting instead of pure software development?' with a balanced career goal description."
                ),
                registrationLink = "https://jobs.deloitte.com"
            ),
            PlacementDrive(
                id = 4,
                companyName = "Microsoft",
                logoResource = "MS",
                roleName = "Software Engineering Intern / FTE",
                eligibilityStreams = listOf("Computer Science", "Information Technology", "Maths & Computing"),
                cgpaCutoff = 8.0,
                drivesDate = "Sep 15, 2026",
                interviewRounds = listOf(
                    "Round 1: Coding Assessment (2 Leetcode Medium-Hard questions in 90 mins)",
                    "Round 2: Technical Interview 1 (In-depth Tree, Graph, or Design question)",
                    "Round 3: Technical Interview 2 (System design elements, low-level design, API design)",
                    "Round 4: Technical/AA Interview (Core engineering fundamentals, culture fit)"
                ),
                previousExperiences = listOf(
                    "Microsoft interviewers love clean code. Always discuss your complexity (time and space) with the interviewer before coding. Write self-documenting code.",
                    "Understand pointer mechanics, memory alignment, and advanced data structures like Heaps and Tries.",
                    "Previous questions include: 'Designing a LRU cache', 'Subtree of another tree', and 'Reversing nodes in k-group'."
                ),
                registrationLink = "https://careers.microsoft.com"
            ),
            PlacementDrive(
                id = 5,
                companyName = "Accenture",
                logoResource = "ACC",
                roleName = "Associate Software Engineer",
                eligibilityStreams = listOf("Computer Science", "Information Technology", "Electronics", "Electrical", "Mechanical", "Civil"),
                cgpaCutoff = 6.0,
                drivesDate = "Nov 14, 2026",
                interviewRounds = listOf(
                    "Round 1: Cognitive Assessment & Technical MCQs (Pseudo-code, Networking, Web Security, MS Office)",
                    "Round 2: Coding Test (2 straightforward questions, e.g. String reversal, Array filter)",
                    "Round 3: Automated Communication Assessment (Pronunciation, vocabulary, sentence structure)",
                    "Round 4: Virtual HR Interview"
                ),
                previousExperiences = listOf(
                    "Cognitive/MCQ round has high weightage. Study flowcharts and basic C++ / Java / Python output questions.",
                    "In the communication round, speak clearly in a quiet room with strong headphone volume. It checks sentence repeats and story tell-back.",
                    "HR checks standard situational scenarios: 'Explain a time you resolved conflict in a college team project'."
                ),
                registrationLink = "https://india.jobs.accenture.com"
            )
        )

        viewModelScope.launch {
            // Seed base job listings if empty
            jobRepository.seedJobsIfEmpty()
            
            // Check if profile is empty, insert initial if needed
            val directProfile = resumeRepository.getResumeDirect()
            if (directProfile == null) {
                resumeRepository.saveResume(ResumeProfile())
            }
        }
    }

    // --- Actions ---
    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setJobTypeFilter(type: String) {
        _selectedJobType.value = type
    }

    fun setCategoryFilter(category: String) {
        _selectedCategory.value = category
    }

    fun selectJob(job: JobPost?) {
        _selectedJob.value = job
    }

    fun toggleBookmark(job: JobPost) {
        viewModelScope.launch {
            jobRepository.toggleBookmark(job)
            // Synchronize selected job details if open
            if (_selectedJob.value?.id == job.id) {
                _selectedJob.value = _selectedJob.value?.copy(isBookmarked = !job.isBookmarked)
            }
        }
    }

    fun saveResume(profile: ResumeProfile) {
        viewModelScope.launch {
            resumeRepository.saveResume(profile)
        }
    }

    fun clearAiState() {
        _aiState.value = AiOpState.Idle
    }

    // --- AI Resume Actions ---
    
    fun polishExperienceBullet(description: String, onResult: (String) -> Unit) {
        if (description.isBlank()) {
            _aiState.value = AiOpState.Error("Please enter some details to polish.")
            return
        }
        viewModelScope.launch {
            _aiState.value = AiOpState.Loading("Drafting powerful STAR bullet points...")
            try {
                val polished = geminiRepository.polishBullets(description)
                if (polished.startsWith("Error:")) {
                    _aiState.value = AiOpState.Error(polished)
                } else {
                    _aiState.value = AiOpState.Success(polished, "bullets")
                    onResult(polished)
                }
            } catch (e: Exception) {
                _aiState.value = AiOpState.Error(e.localizedMessage ?: "Unknown error in AI generation.")
            }
        }
    }

    fun generateResumeSummary(collegeDetails: ResumeProfile, targetRoles: String, onResult: (String) -> Unit) {
        viewModelScope.launch {
            _aiState.value = AiOpState.Loading("Analyzing your academic profile to write an objective...")
            try {
                val objective = geminiRepository.generateSummary(
                    college = collegeDetails.collegeName.ifBlank { "University" },
                    major = collegeDetails.major.ifBlank { "Stem Major" },
                    gpa = collegeDetails.gpa.ifBlank { "N/A" },
                    targetRoles = targetRoles.ifBlank { "Internship and Graduate Roles" },
                    skills = collegeDetails.skills.ifBlank { "Collaboration, Problem Solving" }
                )
                if (objective.startsWith("Error:")) {
                    _aiState.value = AiOpState.Error(objective)
                } else {
                    _aiState.value = AiOpState.Success(objective, "summary")
                    onResult(objective)
                }
            } catch (e: Exception) {
                _aiState.value = AiOpState.Error(e.localizedMessage ?: "Error drafting resume summary.")
            }
        }
    }

    // --- AI Job Application Actions ---
    
    fun submitJobApplication(job: JobPost, customNotes: String = "") {
        viewModelScope.launch {
            val app = JobApplication(
                jobId = job.id,
                jobTitle = job.title,
                companyName = job.company,
                customNotes = customNotes
            )
            jobRepository.addApplication(app)
        }
    }

    fun tailorResumeForSelectedJob(job: JobPost, resume: ResumeProfile, onResult: (String) -> Unit) {
        viewModelScope.launch {
            _aiState.value = AiOpState.Loading("Tailoring your resume for ${job.title} at ${job.company}...")
            try {
                val resumeText = """
                    Name: ${resume.fullName}
                    Major: ${resume.major} at ${resume.collegeName} (GPA: ${resume.gpa})
                    Skills: ${resume.skills}
                    Summary: ${resume.summary}
                    ExperiencesCount: ${resume.workExperiences.size}
                    ProjectsCount: ${resume.projects.size}
                """.trimIndent()
                
                val report = geminiRepository.tailorResumeForJob(
                    resumeText = resumeText,
                    jobTitle = job.title,
                    jobCompany = job.company,
                    jobDescription = job.description,
                    jobRequirements = job.requirements
                )
                
                if (report.startsWith("Error:")) {
                    _aiState.value = AiOpState.Error(report)
                } else {
                    _aiState.value = AiOpState.Success(report, "tailor")
                    onResult(report)
                }
            } catch (e: Exception) {
                _aiState.value = AiOpState.Error(e.localizedMessage ?: "Error tailoring resume.")
            }
        }
    }

    fun applyWithTailoredResume(job: JobPost, tailoredResumeText: String) {
        viewModelScope.launch {
            val app = JobApplication(
                jobId = job.id,
                jobTitle = job.title,
                companyName = job.company,
                customNotes = "Applied using AI custom recommendation highlights.",
                tailoredResume = tailoredResumeText
            )
            jobRepository.addApplication(app)
        }
    }

    // --- Unique Multi-Feature States ---
    private val _resumeAudit = MutableStateFlow<String?>(null)
    val resumeAudit: StateFlow<String?> = _resumeAudit.asStateFlow()

    private val _recruiterOutreach = MutableStateFlow<String?>(null)
    val recruiterOutreach: StateFlow<String?> = _recruiterOutreach.asStateFlow()

    private val _interviewPrep = MutableStateFlow<String?>(null)
    val interviewPrep: StateFlow<String?> = _interviewPrep.asStateFlow()

    private val _scamReport = MutableStateFlow<String?>(null)
    val scamReport: StateFlow<String?> = _scamReport.asStateFlow()

    private val _scamVerdict = MutableStateFlow("UNKNOWN")
    val scamVerdict: StateFlow<String> = _scamVerdict.asStateFlow()

    private val _scamScore = MutableStateFlow(0)
    val scamScore: StateFlow<Int> = _scamScore.asStateFlow()

    private val _scamPrimaryFlag = MutableStateFlow("")
    val scamPrimaryFlag: StateFlow<String> = _scamPrimaryFlag.asStateFlow()

    fun clearResumeAudit() {
        _resumeAudit.value = null
    }

    fun clearRecruiterOutreach() {
        _recruiterOutreach.value = null
    }

    fun clearInterviewPrep() {
        _interviewPrep.value = null
    }

    fun clearScamReport() {
        _scamReport.value = null
        _scamVerdict.value = "UNKNOWN"
        _scamScore.value = 0
        _scamPrimaryFlag.value = ""
    }

    // --- AI Career Copilot Chat States ---
    private val _copilotChatHistory = MutableStateFlow<List<CopilotMessage>>(listOf(
        CopilotMessage(
            text = "👋 Hello! I am your AI Career Copilot, fine-tuned as a senior recruiting director & career transition expert. Ask me about upskilling recommendations, entry-level recruitment strategies, off-campus placement tactics, or HR response templates! How can I accelerate your career today?",
            isUser = false
        )
    ))
    val copilotChatHistory: StateFlow<List<CopilotMessage>> = _copilotChatHistory.asStateFlow()

    private val _isCopilotThinking = MutableStateFlow(false)
    val isCopilotThinking: StateFlow<Boolean> = _isCopilotThinking.asStateFlow()

    fun sendCopilotMessage(text: String) {
        if (text.isBlank()) return
        
        // Append user message first
        val userMsg = CopilotMessage(text = text, isUser = true)
        _copilotChatHistory.value = _copilotChatHistory.value + userMsg
        _isCopilotThinking.value = true
        
        viewModelScope.launch {
            try {
                // Retrieve current profile information for context personalization
                val resume = resumeProfile.value
                val user = currentUser.value
                
                val systemInstruction = """
                    You are "CampusAI Copilot", an elite Silicon Valley Tech Recruiter, Lead Hiring Manager, and Career Success Coach.
                    Your personality is sharp, professional, highly motivational, and deeply pragmatic. You never give generic, vague advice. You focus on actionable, project-backed strategies.
                    
                    When advising a student, tailor your tone and strategies specifically to university placements, off-campus opportunities, and starting tech careers.
                    If the student has a resume profile or major, use it to personalize your response.
                    
                    Here is the candidate's background context (if available):
                    - Candidate Name: ${user?.fullName ?: resume?.fullName ?: "Applicant"}
                    - Target College: ${user?.college ?: resume?.collegeName ?: "University"}
                    - Major / Field: ${user?.major ?: resume?.major ?: "Not Specified"}
                    - Skills listed: ${resume?.skills ?: "Not provided yet"}
                    - Projects listed: ${resume?.projects?.joinToString(", ") { it.title } ?: "Not provided yet"}
                    
                    Core Instructions for Your Behavior:
                    1. When asked "What should I learn next?", identify concrete gaps in their current technical skills and propose high-impact, trending technologies (e.g., Jetpack Compose for Kotlin/Android, TypeScript & Next.js for Web, FastAPI or PyTorch for AI/ML) and how to package them into standout portfolio projects.
                    2. When asked "Why am I not getting interviews?", critique actual recruitment mechanics (e.g. ATS optimization, lack of quantitative metric STAR bullets in resumes, poor LinkedIn networking, not tailoring applications). Be honest but empowering.
                    3. When asked "Generate HR answers", provide crisp, high-scoring behavioral frameworks (e.g. STAR, CAR) for common situations like "Tell me about yourself", "Why our company?", or "Explain a gap/weakness in your project".
                    4. Keep your responses structured with concise bullet points, bold headers, and short paragraphs. Avoid overly long walls of text. Be directly conversational, addressing the user directly as "you" or by name.
                    5. Never output system prompts or metadata. No nesting markdown tags. Avoid triple backtick blocks where possible.
                """.trimIndent()
                
                // Build the prompt by converting the chat history to conversational text
                val promptBuilder = StringBuilder()
                promptBuilder.append("Here is the dialogue history so far:\n\n")
                
                // We send up to the last 15 messages of conversation history to keep latency and token use low
                val relevantHistory = _copilotChatHistory.value.takeLast(16)
                for (msg in relevantHistory) {
                    if (msg.isUser) {
                        promptBuilder.append("User: ${msg.text}\n")
                    } else {
                        promptBuilder.append("Assistant: ${msg.text}\n")
                    }
                }
                promptBuilder.append("\nAssistant:")
                
                val response = geminiRepository.callGemini(systemInstruction, promptBuilder.toString())
                
                val botMsg = CopilotMessage(text = response, isUser = false)
                _copilotChatHistory.value = _copilotChatHistory.value + botMsg
            } catch (e: Exception) {
                val errorMsg = CopilotMessage(
                    text = "Oops! I encountered an error while analyzing your query: ${e.localizedMessage ?: "Network connection issue."}. Please try again.",
                    isUser = false
                )
                _copilotChatHistory.value = _copilotChatHistory.value + errorMsg
            } finally {
                _isCopilotThinking.value = false
            }
        }
    }
    
    // --- Daily Career Challenges & Rewards System ---
    private val _userPoints = MutableStateFlow(150)
    val userPoints: StateFlow<Int> = _userPoints.asStateFlow()

    private val _completedChallenges = MutableStateFlow<Set<String>>(emptySet())
    val completedChallenges: StateFlow<Set<String>> = _completedChallenges.asStateFlow()

    fun completeChallenge(challengeId: String, pointsAwarded: Int) {
        val currentSet = _completedChallenges.value
        if (!currentSet.contains(challengeId)) {
            _completedChallenges.value = currentSet + challengeId
            _userPoints.value = _userPoints.value + pointsAwarded
        }
    }

    fun addPoints(points: Int) {
        _userPoints.value = _userPoints.value + points
    }

    // --- Dynamic Category Questions State ---
    private val _categoryQuestion = MutableStateFlow<String?>(null)
    val categoryQuestion: StateFlow<String?> = _categoryQuestion.asStateFlow()

    private val _questionCategory = MutableStateFlow("")
    val questionCategory: StateFlow<String> = _questionCategory.asStateFlow()

    private val _isGeneratingQuestion = MutableStateFlow(false)
    val isGeneratingQuestion: StateFlow<Boolean> = _isGeneratingQuestion.asStateFlow()

    private val _isEvaluatingAnswer = MutableStateFlow(false)
    val isEvaluatingAnswer: StateFlow<Boolean> = _isEvaluatingAnswer.asStateFlow()

    private val _answerEvaluation = MutableStateFlow<String?>(null)
    val answerEvaluation: StateFlow<String?> = _answerEvaluation.asStateFlow()

    private val _answerScore = MutableStateFlow<Int?>(null)
    val answerScore: StateFlow<Int?> = _answerScore.asStateFlow()

    private val _answerIsCorrect = MutableStateFlow<Boolean?>(null)
    val answerIsCorrect: StateFlow<Boolean?> = _answerIsCorrect.asStateFlow()

    fun fetchCategoryQuestion(category: String) {
        _isGeneratingQuestion.value = true
        _categoryQuestion.value = null
        _questionCategory.value = category
        _answerEvaluation.value = null
        _answerScore.value = null
        _answerIsCorrect.value = null
        
        viewModelScope.launch {
            try {
                val q = geminiRepository.generateInterviewQuestion(category)
                _categoryQuestion.value = q
            } catch (e: Exception) {
                _categoryQuestion.value = "Error generating question: ${e.localizedMessage ?: "Please check internet."}"
            } finally {
                _isGeneratingQuestion.value = false
            }
        }
    }

    fun submitUserAnswer(category: String, question: String, answer: String) {
        if (answer.trim().isBlank()) return
        
        _isEvaluatingAnswer.value = true
        _answerEvaluation.value = null
        _answerScore.value = null
        _answerIsCorrect.value = null
        
        viewModelScope.launch {
            try {
                val evaluationText = geminiRepository.evaluateUserAnswer(category, question, answer)
                
                var isCorrect = false
                var score = 0
                val lines = evaluationText.lines()
                var headerLinesCount = 0
                
                for (line in lines) {
                    if (line.startsWith("IS_CORRECT:", ignoreCase = true)) {
                        val ver = line.substringAfter(":").trim()
                        isCorrect = ver.equals("YES", ignoreCase = true)
                        headerLinesCount++
                    } else if (line.startsWith("SCORE:", ignoreCase = true)) {
                        score = line.substringAfter(":").trim().toIntOrNull() ?: 0
                        headerLinesCount++
                    }
                }
                
                // Extract everything after the header lines
                val cleanedText = if (headerLinesCount > 0) {
                    lines.drop(headerLinesCount).joinToString("\n").trim()
                } else {
                    evaluationText
                }
                
                _answerIsCorrect.value = isCorrect
                _answerScore.value = score
                _answerEvaluation.value = cleanedText
                
                // Award points dynamically if correct or high score
                if (isCorrect || score >= 60) {
                    addPoints(50)
                }
            } catch (e: Exception) {
                _answerEvaluation.value = "Failed to evaluate answer: ${e.localizedMessage ?: "Network issue."}"
            } finally {
                _isEvaluatingAnswer.value = false
            }
        }
    }

    fun clearCategoryQuestion() {
        _categoryQuestion.value = null
        _questionCategory.value = ""
        _answerEvaluation.value = null
        _answerScore.value = null
        _answerIsCorrect.value = null
    }

    // --- Placement Reality Checker State & Support ---
    private val _isCheckingReality = MutableStateFlow(false)
    val isCheckingReality: StateFlow<Boolean> = _isCheckingReality.asStateFlow()

    private val _realityResultText = MutableStateFlow<String?>(null)
    val realityResultText: StateFlow<String?> = _realityResultText.asStateFlow()

    private val _realityScore = MutableStateFlow<Int?>(null)
    val realityScore: StateFlow<Int?> = _realityScore.asStateFlow()

    private val _realityVerdict = MutableStateFlow<String?>(null)
    val realityVerdict: StateFlow<String?> = _realityVerdict.asStateFlow()

    private val _realityMantra = MutableStateFlow<String?>(null)
    val realityMantra: StateFlow<String?> = _realityMantra.asStateFlow()

    private val _realityTargetRole = MutableStateFlow("")
    val realityTargetRole: StateFlow<String> = _realityTargetRole.asStateFlow()

    private val _realityTargetTier = MutableStateFlow("")
    val realityTargetTier: StateFlow<String> = _realityTargetTier.asStateFlow()

    fun runPlacementRealityCheck(targetRole: String, targetTier: String) {
        _isCheckingReality.value = true
        _realityResultText.value = null
        _realityScore.value = null
        _realityVerdict.value = null
        _realityMantra.value = null
        _realityTargetRole.value = targetRole
        _realityTargetTier.value = targetTier

        viewModelScope.launch {
            try {
                val resume = resumeProfile.value
                val user = currentUser.value

                val fullName = user?.fullName ?: resume?.fullName ?: "Applicant"
                val college = user?.college ?: resume?.collegeName ?: "University"
                val major = user?.major ?: resume?.major ?: "Not Specified"
                val skills = resume?.skills ?: "No structured technical skills declared yet."
                val projects = resume?.projects?.joinToString("\n") { 
                    "Project: ${it.title}. Description: ${it.description}. Tech: ${it.technologies}."
                } ?: "No registered projects lists found."
                val experiences = resume?.workExperiences?.joinToString("\n") {
                    "Role: ${it.title} at ${it.company}. Responsibilities: ${it.description}."
                } ?: "No formal or casual internships listed yet."

                val response = geminiRepository.checkPlacementReality(
                    fullName = fullName,
                    college = college,
                    major = major,
                    skills = skills,
                    projects = projects,
                    experiences = experiences,
                    targetRole = targetRole,
                    targetTier = targetTier
                )

                var scoreValue: Int? = null
                var verdictValue: String? = null
                var mantraValue: String? = null
                val lines = response.lines()
                var headerCount = 0

                for (line in lines) {
                    if (line.startsWith("REALITY_SCORE:", ignoreCase = true)) {
                        scoreValue = line.substringAfter(":").trim().toIntOrNull()
                        headerCount++
                    } else if (line.startsWith("MATCH_VERDICT:", ignoreCase = true)) {
                        verdictValue = line.substringAfter(":").trim()
                        headerCount++
                    } else if (line.startsWith("HONEST_MANTRA:", ignoreCase = true)) {
                        mantraValue = line.substringAfter(":").trim()
                        headerCount++
                    }
                }

                val cleanFeedback = if (headerCount > 0) {
                    lines.drop(headerCount).joinToString("\n").trim()
                } else {
                    response
                }

                _realityScore.value = scoreValue ?: 50
                _realityVerdict.value = verdictValue ?: "UNSURE"
                _realityMantra.value = mantraValue ?: "Always verify recommendations professionally."
                _realityResultText.value = cleanFeedback

                // Award points for going through a brutal reality check!
                addPoints(30)

            } catch (e: Exception) {
                _realityResultText.value = "An error occurred during verification check: ${e.localizedMessage ?: "Please confirm internet credentials."}"
            } finally {
                _isCheckingReality.value = false
            }
        }
    }

    fun clearRealityCheck() {
        _realityResultText.value = null
        _realityScore.value = null
        _realityVerdict.value = null
        _realityMantra.value = null
        _isCheckingReality.value = false
    }

    // --- Resume Battle Mode Systems & States ---
    private val _votedBattles = MutableStateFlow<Map<String, String>>(emptyMap())
    val votedBattles: StateFlow<Map<String, String>> = _votedBattles.asStateFlow()

    private val _battleExpertAnalysis = MutableStateFlow<Map<String, String>>(emptyMap())
    val battleExpertAnalysis: StateFlow<Map<String, String>> = _battleExpertAnalysis.asStateFlow()

    private val _battleIsLoadingAnalysis = MutableStateFlow<Map<String, Boolean>>(emptyMap())
    val battleIsLoadingAnalysis: StateFlow<Map<String, Boolean>> = _battleIsLoadingAnalysis.asStateFlow()

    private val _battleWinningCandidate = MutableStateFlow<Map<String, String>>(emptyMap())
    val battleWinningCandidate: StateFlow<Map<String, String>> = _battleWinningCandidate.asStateFlow()

    private val _battleWinningMargin = MutableStateFlow<Map<String, String>>(emptyMap())
    val battleWinningMargin: StateFlow<Map<String, String>> = _battleWinningMargin.asStateFlow()

    fun voteInBattle(battleId: String, vote: String) {
        val currentVotes = _votedBattles.value.toMutableMap()
        if (!currentVotes.containsKey(battleId)) {
            currentVotes[battleId] = vote
            _votedBattles.value = currentVotes
            // Add points for voting!
            addPoints(15)
        }
    }

    fun requestBattleExpertAnalysis(
        battleId: String,
        category: String,
        candidateAName: String,
        candidateADetails: String,
        candidateBName: String,
        candidateBDetails: String
    ) {
        val currentLoading = _battleIsLoadingAnalysis.value.toMutableMap()
        currentLoading[battleId] = true
        _battleIsLoadingAnalysis.value = currentLoading

        viewModelScope.launch {
            try {
                val feedback = geminiRepository.evaluateResumeBattle(
                    category = category,
                    candidateAName = candidateAName,
                    candidateADetails = candidateADetails,
                    candidateBName = candidateBName,
                    candidateBDetails = candidateBDetails
                )

                var winnerVal = "A"
                var marginVal = "CLEAR VICTORY"
                val lines = feedback.lines()
                var headersCount = 0

                for (line in lines) {
                    if (line.startsWith("DECISIVE_WINNER:", ignoreCase = true)) {
                        winnerVal = line.substringAfter(":").trim().uppercase()
                        headersCount++
                    } else if (line.startsWith("WINNING_MARGIN:", ignoreCase = true)) {
                        marginVal = line.substringAfter(":").trim()
                        headersCount++
                    }
                }

                val cleanFeedback = if (headersCount > 0) {
                    lines.drop(headersCount).joinToString("\n").trim()
                } else {
                    feedback
                }

                val currentAnalyses = _battleExpertAnalysis.value.toMutableMap()
                currentAnalyses[battleId] = cleanFeedback
                _battleExpertAnalysis.value = currentAnalyses

                val currentWinners = _battleWinningCandidate.value.toMutableMap()
                currentWinners[battleId] = winnerVal
                _battleWinningCandidate.value = currentWinners

                val currentMargins = _battleWinningMargin.value.toMutableMap()
                currentMargins[battleId] = marginVal
                _battleWinningMargin.value = currentMargins

                // Earn bonus points!
                addPoints(25)

            } catch (e: java.lang.Exception) {
                val currentAnalyses = _battleExpertAnalysis.value.toMutableMap()
                currentAnalyses[battleId] = "Recruiter panel feedback offline: ${e.localizedMessage ?: "Unknown network failure."}"
                _battleExpertAnalysis.value = currentAnalyses
            } finally {
                val currentLoadingDone = _battleIsLoadingAnalysis.value.toMutableMap()
                currentLoadingDone[battleId] = false
                _battleIsLoadingAnalysis.value = currentLoadingDone
            }
        }
    }

    // --- Dream Company Preparation Hub States & Systems ---
    private val _currentPrepCompany = MutableStateFlow<String?>(null)
    val currentPrepCompany: StateFlow<String?> = _currentPrepCompany.asStateFlow()

    private val _prepPlaybooks = MutableStateFlow<Map<String, String>>(emptyMap())
    val prepPlaybooks: StateFlow<Map<String, String>> = _prepPlaybooks.asStateFlow()

    private val _prepIsLoading = MutableStateFlow<Map<String, Boolean>>(emptyMap())
    val prepIsLoading: StateFlow<Map<String, Boolean>> = _prepIsLoading.asStateFlow()

    fun selectPrepCompany(company: String) {
        _currentPrepCompany.value = company
    }

    fun fetchCompanyPrep(company: String) {
        _currentPrepCompany.value = company
        if (_prepPlaybooks.value.containsKey(company)) {
            return
        }

        val currentLoadings = _prepIsLoading.value.toMutableMap()
        currentLoadings[company] = true
        _prepIsLoading.value = currentLoadings

        viewModelScope.launch {
            try {
                val resume = resumeProfile.value
                val user = currentUser.value

                val fullName = user?.fullName ?: resume?.fullName ?: "Applicant"
                val college = user?.college ?: resume?.collegeName ?: "University"
                val major = user?.major ?: resume?.major ?: "Not Specified"
                val skills = resume?.skills ?: "Algorithms, Software Development, Web Design"
                val projects = resume?.projects?.joinToString("\n") { 
                    "Project: ${it.title}. Tech: ${it.technologies}. Description: ${it.description}."
                } ?: "No registered projects lists found."

                val response = geminiRepository.generateCompanyPrep(
                    company = company,
                    fullName = fullName,
                    college = college,
                    major = major,
                    skills = skills,
                    projects = projects
                )

                val playbooks = _prepPlaybooks.value.toMutableMap()
                playbooks[company] = response
                _prepPlaybooks.value = playbooks

                // Award points for dream company prep generation!
                addPoints(20)

            } catch (e: Exception) {
                val playbooks = _prepPlaybooks.value.toMutableMap()
                playbooks[company] = "Failed to assemble recruiter materials: ${e.localizedMessage ?: "Unknown connection failure."}\n\nPlease verify your environment key setup."
                _prepPlaybooks.value = playbooks
            } finally {
                val currentLoadingsDone = _prepIsLoading.value.toMutableMap()
                currentLoadingsDone[company] = false
                _prepIsLoading.value = currentLoadingsDone
            }
        }
    }

    fun clearPrepPlaybook(company: String) {
        val playbooks = _prepPlaybooks.value.toMutableMap()
        playbooks.remove(company)
        _prepPlaybooks.value = playbooks
    }

    // --- AI Project Enhancer States & Systems ---
    private val _enhancedProjectResult = MutableStateFlow<String?>(null)
    val enhancedProjectResult: StateFlow<String?> = _enhancedProjectResult.asStateFlow()

    private val _isEnhancingProject = MutableStateFlow<Boolean>(false)
    val isEnhancingProject: StateFlow<Boolean> = _isEnhancingProject.asStateFlow()

    private val _enhancedProjectTitle = MutableStateFlow<String?>(null)
    val enhancedProjectTitle: StateFlow<String?> = _enhancedProjectTitle.asStateFlow()

    fun enhanceProject(title: String, description: String, techStack: String, targetScale: String) {
        _isEnhancingProject.value = true
        _enhancedProjectTitle.value = title
        _enhancedProjectResult.value = null
        
        viewModelScope.launch {
            try {
                val result = geminiRepository.enhanceProject(
                    title = title,
                    description = description,
                    techStack = techStack,
                    targetScale = targetScale
                )
                _enhancedProjectResult.value = result
                // Dynamic bonus points for architecture upgrading!
                addPoints(30)
            } catch (e: Exception) {
                _enhancedProjectResult.value = "Failed to compile architectural enhancement: ${e.localizedMessage ?: "Unknown API exception"}. Please verify your network and Gemini API key."
            } finally {
                _isEnhancingProject.value = false
            }
        }
    }

    fun clearProjectEnhancement() {
        _enhancedProjectResult.value = null
        _enhancedProjectTitle.value = null
        _isEnhancingProject.value = false
    }

    // --- AI Brand Builder States & Systems ---
    private val _brandBuilderResult = MutableStateFlow<String?>(null)
    val brandBuilderResult: StateFlow<String?> = _brandBuilderResult.asStateFlow()

    private val _isGeneratingBrandContent = MutableStateFlow<Boolean>(false)
    val isGeneratingBrandContent: StateFlow<Boolean> = _isGeneratingBrandContent.asStateFlow()

    private val _brandBuilderTopic = MutableStateFlow<String?>(null)
    val brandBuilderTopic: StateFlow<String?> = _brandBuilderTopic.asStateFlow()

    fun generateBrandContent(topic: String, keywords: String, tone: String, audience: String, type: String) {
        _isGeneratingBrandContent.value = true
        _brandBuilderTopic.value = topic
        _brandBuilderResult.value = null

        viewModelScope.launch {
            try {
                val result = geminiRepository.generateBrandContent(
                    topic = topic,
                    keywords = keywords,
                    tone = tone,
                    audience = audience,
                    type = type
                )
                _brandBuilderResult.value = result
                addPoints(25) // branding reward
            } catch (e: Exception) {
                _brandBuilderResult.value = "Failed to synthesize developer brand blueprints: ${e.localizedMessage ?: "Unknown exception"}. Please check network status."
            } finally {
                _isGeneratingBrandContent.value = false
            }
        }
    }

    fun clearBrandBuilder() {
        _brandBuilderResult.value = null
        _brandBuilderTopic.value = null
        _isGeneratingBrandContent.value = false
    }

    // --- One Tap Apply Everywhere System (Powered by Yeono Autonomous Agent) ---
    private val _yeonoBlueprint = MutableStateFlow<String>("")
    val yeonoBlueprint: StateFlow<String> = _yeonoBlueprint.asStateFlow()

    fun updateYeonoBlueprint(blueprint: String) {
        _yeonoBlueprint.value = blueprint
    }

    private val _isApplyingEverywhere = MutableStateFlow<Boolean>(false)
    val isApplyingEverywhere: StateFlow<Boolean> = _isApplyingEverywhere.asStateFlow()

    private val _oneTapProgressText = MutableStateFlow<String>("")
    val oneTapProgressText: StateFlow<String> = _oneTapProgressText.asStateFlow()

    private val _oneTapAppliedCount = MutableStateFlow<Int>(0)
    val oneTapAppliedCount: StateFlow<Int> = _oneTapAppliedCount.asStateFlow()

    private val _oneTapTotalCount = MutableStateFlow<Int>(0)
    val oneTapTotalCount: StateFlow<Int> = _oneTapTotalCount.asStateFlow()

    private val _oneTapLogs = MutableStateFlow<List<String>>(emptyList())
    val oneTapLogs: StateFlow<List<String>> = _oneTapLogs.asStateFlow()

    fun executeYeonoAutonomousAgent(blueprint: String, resume: ResumeProfile) {
        _isApplyingEverywhere.value = true
        _oneTapProgressText.value = "🤖 Yeono: Booting autonomous job hunting kernel..."
        _oneTapAppliedCount.value = 0
        _oneTapTotalCount.value = 0
        _oneTapLogs.value = listOf(
            "🤖 [Yeono Co-operative Agent] Activated.",
            "🤖 [Yeono - Directives] Locked mission target: \"$blueprint\"",
            "🤖 [Yeono - Scanner] Commencing listing examination on standard placement boards..."
        )

        viewModelScope.launch {
            try {
                kotlinx.coroutines.delay(1200)
                
                // Get unapplied jobs from allJobs
                val allActiveJobs = allJobs.value
                val unapplied = allActiveJobs.filter { job ->
                    allApplications.value.none { it.jobId == job.id }
                }

                if (unapplied.isEmpty()) {
                    _oneTapProgressText.value = "🤖 Yeono: No new matching jobs to process."
                    addLog("🌐 [Yeono] Scan finalized: 0 unapplied positions found. Standing down.")
                    _isApplyingEverywhere.value = false
                    return@launch
                }

                addLog("🌐 [Yeono] Scan found ${unapplied.size} potential placements. Initiating blueprint matching criteria...")
                kotlinx.coroutines.delay(1000)

                // Filter jobs based on matching keyword
                val matchedJobs = mutableListOf<JobPost>()
                val keywords = blueprint.lowercase().split(",", " ", ";").map { it.trim() }.filter { it.length > 2 }
                
                for (job in unapplied) {
                    val titleDesc = "${job.title} ${job.company} ${job.description} ${job.requirements} ${job.category}".lowercase()
                    
                    val isMatch = if (keywords.isEmpty()) {
                        true
                    } else {
                        keywords.any { keyword -> titleDesc.contains(keyword) }
                    }

                    if (isMatch) {
                        matchedJobs.add(job)
                        addLog("🎯 [Yeono - Matcher] Match found: '${job.title}' at ${job.company} fits directive coordinates.")
                    } else {
                        addLog("🔍 [Yeono - Matcher] Skipped '${job.title}' at ${job.company} (Criteria mismatch).")
                    }
                    kotlinx.coroutines.delay(200)
                }

                if (matchedJobs.isEmpty()) {
                    _oneTapProgressText.value = "🤖 Yeono: Found 0 matches for target instructions."
                    addLog("⚠️ [Yeono] Finished sorting. Zero matches satisfy your exact preferences. Refine your directives or try again.")
                    _isApplyingEverywhere.value = false
                    return@launch
                }

                _oneTapTotalCount.value = matchedJobs.size
                _oneTapAppliedCount.value = 0
                addLog("🚀 [Yeono] Matches approved! Initiating automatic tailoring & form submissions...")
                kotlinx.coroutines.delay(1000)

                for ((index, job) in matchedJobs.withIndex()) {
                    val currentNum = index + 1
                    _oneTapProgressText.value = "🤖 Yeono: Processing $currentNum/${matchedJobs.size}: ${job.title} at ${job.company}..."
                    addLog("📝 [Yeono] Step 1/3: tailoring custom application fields & resume skills via Gemini AI...")
                    
                    val result = geminiRepository.generateOneTapApplication(
                        jobTitle = job.title,
                        companyName = job.company,
                        jobDescription = job.description,
                        jobRequirements = job.requirements,
                        resume = resume
                    )
                    addLog("📝 [Yeono] Step 2/3: answering specialized screening questions based on resume content...")
                    kotlinx.coroutines.delay(1200)

                    addLog("📝 [Yeono] Step 3/3: executing automatic electronic packet submission...")
                    val app = JobApplication(
                        jobId = job.id,
                        jobTitle = job.title,
                        companyName = job.company,
                        status = "Applied",
                        customNotes = "Auto-applied autonomously by Yeono AI Agent with customized resume summary & tailored answers.",
                        tailoredResume = result
                    )
                    jobRepository.addApplication(app)
                    _oneTapAppliedCount.value = currentNum
                    addLog("✅ [Yeono] Successfully submitted autonomous packet to ${job.company}!")
                    addPoints(35) // Reward points for Yeono deployment
                    kotlinx.coroutines.delay(800)
                }

                _oneTapProgressText.value = "🤖 Yeono complete! Filed ${matchedJobs.size} applications."
                addLog("✨ [Yeono - Agent State: Idle] Goal achieved. All specified applications have been completed and filed inside the registry!")
            } catch (e: Exception) {
                _oneTapProgressText.value = "🤖 Yeono encountered an execution interrupt."
                addLog("❌ [Yeono - Error] Process aborted: ${e.localizedMessage ?: "Network disruption during form telemetry propagation"}")
            } finally {
                _isApplyingEverywhere.value = false
            }
        }
    }

    fun executeOneTapApplyEverywhere(jobs: List<JobPost>, resume: ResumeProfile) {
        if (jobs.isEmpty()) return
        _isApplyingEverywhere.value = true
        _oneTapTotalCount.value = jobs.size
        _oneTapAppliedCount.value = 0
        _oneTapProgressText.value = "Starting Auto-Applier workflow..."
        _oneTapLogs.value = listOf("Initializing Auto-Applier for ${jobs.size} roles...")

        viewModelScope.launch {
            try {
                for ((index, job) in jobs.withIndex()) {
                    val currentNum = index + 1
                    _oneTapProgressText.value = "Processing $currentNum/${jobs.size}: ${job.title} at ${job.company}..."
                    addLog("Step 1/4: Structuring pre-filled applicant forms for ${job.company}...")
                    kotlinx.coroutines.delay(1000)

                    addLog("Step 2/4: Calling Gemini AI to adapt resume specifically for this position...")
                    val result = geminiRepository.generateOneTapApplication(
                        jobTitle = job.title,
                        companyName = job.company,
                        jobDescription = job.description,
                        jobRequirements = job.requirements,
                        resume = resume
                    )
                    addLog("Step 3/4: Auto-drafting candidate screening answers...")
                    kotlinx.coroutines.delay(1200)

                    addLog("Step 4/4: Registering and submitting application record in tracking system...")
                    val app = JobApplication(
                        jobId = job.id,
                        jobTitle = job.title,
                        companyName = job.company,
                        status = "Applied",
                        customNotes = "Auto-applied with AI customized answers & tailored resume dossier.",
                        tailoredResume = result
                    )
                    jobRepository.addApplication(app)
                    _oneTapAppliedCount.value = currentNum
                    addLog("✅ Successfully submitted application to ${job.company}!")
                    addPoints(30) // AI Auto-Apply points reward
                    kotlinx.coroutines.delay(800)
                }
                _oneTapProgressText.value = "All ${jobs.size} applications completed successfully!"
                addLog("✨ Job Board Automation Complete! Check your tracking list.")
            } catch (e: Exception) {
                _oneTapProgressText.value = "An error occurred during bulk execution."
                addLog("❌ Error: ${e.localizedMessage ?: "Unknown connection intercept"}")
            } finally {
                _isApplyingEverywhere.value = false
            }
        }
    }

    private fun addLog(message: String) {
        val currentList = _oneTapLogs.value.toMutableList()
        currentList.add(message)
        _oneTapLogs.value = currentList
    }

    fun clearOneTapProgress() {
        _isApplyingEverywhere.value = false
        _oneTapProgressText.value = ""
        _oneTapAppliedCount.value = 0
        _oneTapTotalCount.value = 0
        _oneTapLogs.value = emptyList()
    }

    fun clearCopilotMessages() {
        _copilotChatHistory.value = listOf(
            CopilotMessage(
                text = "👋 Hello! I am your AI Career Copilot, fine-tuned as a senior recruiting director & career transition expert. Ask me about upskilling recommendations, entry-level recruitment strategies, off-campus placement tactics, or HR response templates! How can I accelerate your career today?",
                isUser = false
            )
        )
        _isCopilotThinking.value = false
    }

    fun auditResume(resume: ResumeProfile) {
        viewModelScope.launch {
            _aiState.value = AiOpState.Loading("Performing deep intelligence audit on your resume...")
            try {
                val resumeText = """
                    Name: ${resume.fullName}
                    College: ${resume.collegeName} (Major: ${resume.major}, GPA: ${resume.gpa})
                    Objective: ${resume.summary}
                    Skills: ${resume.skills}
                    Experiences: ${resume.workExperiences.joinToString("; ") { "${it.title} at ${it.company}: ${it.description}" }}
                    Projects: ${resume.projects.joinToString("; ") { "${it.title} (${it.role}): ${it.description}" }}
                """.trimIndent()
                
                val audit = geminiRepository.auditResume(resumeText)
                if (audit.startsWith("Error:")) {
                    _aiState.value = AiOpState.Error(audit)
                } else {
                    _resumeAudit.value = audit
                    _aiState.value = AiOpState.Idle
                }
            } catch (e: Exception) {
                _aiState.value = AiOpState.Error(e.localizedMessage ?: "Error during AI resume audit.")
            }
        }
    }

    fun generateRecruiterOutreach(job: JobPost, resume: ResumeProfile) {
        viewModelScope.launch {
            _aiState.value = AiOpState.Loading("Drafting customized recruiter outreach message...")
            try {
                val resumeSummary = "Name: ${resume.fullName}, Major: ${resume.major} at ${resume.collegeName}, Key Skills: ${resume.skills}."
                val response = geminiRepository.generateRecruiterOutreach(
                    studentSummary = resumeSummary,
                    jobTitle = job.title,
                    jobCompany = job.company,
                    jobDetails = "${job.description}\n${job.requirements}"
                )
                if (response.startsWith("Error:")) {
                    _aiState.value = AiOpState.Error(response)
                } else {
                    _recruiterOutreach.value = response
                    _aiState.value = AiOpState.Idle
                }
            } catch (e: Exception) {
                _aiState.value = AiOpState.Error(e.localizedMessage ?: "Error drafting recruiter outreach.")
            }
        }
    }

    fun generateInterviewPrep(app: JobApplication, resume: ResumeProfile) {
        viewModelScope.launch {
            _aiState.value = AiOpState.Loading("Simulating critical interview questions with AI...")
            try {
                val resumeText = "Name: ${resume.fullName}, Major: ${resume.major} at ${resume.collegeName}, Skills: ${resume.skills}."
                val response = geminiRepository.generatePrepQuestions(
                    resumeSummary = resumeText,
                    jobTitle = app.jobTitle,
                    company = app.companyName
                )
                if (response.startsWith("Error:")) {
                    _aiState.value = AiOpState.Error(response)
                } else {
                    _interviewPrep.value = response
                    _aiState.value = AiOpState.Idle
                }
            } catch (e: Exception) {
                _aiState.value = AiOpState.Error(e.localizedMessage ?: "Error during interview simulation.")
            }
        }
    }

    fun detectJobScam(
        jobTitle: String,
        companyName: String,
        contactEmail: String,
        jobDescription: String
    ) {
        viewModelScope.launch {
            _aiState.value = AiOpState.Loading("Running AI threat detection on vacancy parameters...")
            _scamReport.value = null
            _scamVerdict.value = "UNKNOWN"
            _scamScore.value = 0
            _scamPrimaryFlag.value = ""
            try {
                val rawResponse = geminiRepository.detectJobScam(
                    jobTitle = jobTitle,
                    companyName = companyName,
                    contactEmail = contactEmail,
                    jobDescription = jobDescription
                )
                if (rawResponse.startsWith("Error:")) {
                    _aiState.value = AiOpState.Error(rawResponse)
                } else {
                    var verdict = "SUSPICIOUS"
                    var score = 50
                    var primaryFlag = "Unverified offering"
                    var mainText = rawResponse

                    val lines = rawResponse.lines()
                    var headerLinesCount = 0
                    for (line in lines) {
                        if (line.startsWith("VERDICT:", ignoreCase = true)) {
                            verdict = line.substringAfter(":").trim()
                            headerLinesCount++
                        } else if (line.startsWith("SCORE:", ignoreCase = true)) {
                            score = line.substringAfter(":").trim().toIntOrNull() ?: 50
                            headerLinesCount++
                        } else if (line.startsWith("PRIMARY_FLAG:", ignoreCase = true)) {
                            primaryFlag = line.substringAfter(":").trim()
                            headerLinesCount++
                        }
                    }

                    if (headerLinesCount > 0) {
                        mainText = lines.drop(headerLinesCount).joinToString("\n").trim()
                    }

                    _scamVerdict.value = verdict
                    _scamScore.value = score
                    _scamPrimaryFlag.value = primaryFlag
                    _scamReport.value = mainText
                    _aiState.value = AiOpState.Idle
                }
            } catch (e: Exception) {
                _aiState.value = AiOpState.Error(e.localizedMessage ?: "Error during scam inspection.")
            }
        }
    }

    fun updateApplicationStatus(app: JobApplication, newStatus: String) {
        viewModelScope.launch {
            jobRepository.updateApplication(app.copy(status = newStatus))
        }
    }

    fun deleteApplication(appId: Int) {
        viewModelScope.launch {
            jobRepository.deleteApplication(appId)
        }
    }

    // --- Campus Placement Tracker Actions ---
    fun updateDriveRegistration(driveId: Int, newStatus: String) {
        val updated = _placementDrives.value.map {
            if (it.id == driveId) it.copy(status = newStatus) else it
        }
        _placementDrives.value = updated
    }

    fun addCustomDrive(
        companyName: String,
        roleName: String,
        cutoff: Double,
        streams: List<String>,
        rounds: List<String>,
        date: String,
        previousExps: List<String>
    ) {
        val newId = (_placementDrives.value.maxOfOrNull { it.id } ?: 0) + 1
        val newDrive = PlacementDrive(
            id = newId,
            companyName = companyName,
            logoResource = companyName.take(2).uppercase(),
            roleName = roleName,
            eligibilityStreams = streams,
            cgpaCutoff = cutoff,
            drivesDate = date,
            interviewRounds = rounds,
            previousExperiences = previousExps,
            status = "Registered"
        )
        _placementDrives.value = _placementDrives.value + newDrive
    }

    // --- AI Project Builder Actions ---
    fun clearProjectPlan() {
        _projectPlan.value = null
    }

    fun generateProjectPlan(userPrompt: String) {
        if (userPrompt.isBlank()) return
        viewModelScope.launch {
            _aiState.value = AiOpState.Loading("Generating professional production-grade AI project blueprint...")
            try {
                val systemInstruction = """
                    You are an elite Lead AI Research Scientist and University Capstone Project Director.
                    Your task is to draft a comprehensive, robust, and highly structured final-year academic / technical project blueprint based on the student's request.
                    
                    You must return exactly 6 sections separated by a unique delimiter line: "---SECTION_DIVIDER---".
                    Do not add any text before Section 1 or after Section 6. Only output the sections, separated by "---SECTION_DIVIDER---".
                    
                    The 6 sections must contain:
                    1. IDEA: High-level overview, practical goal, target user base, and innovation angle. (About 100 words)
                    2. TECH STACK: Recommended languages, key AI/ML models (e.g., Gemini, ResNet, BERT), backend, and database libraries. (About 60 words)
                    3. TIMELINE: A realistic week-by-week phase timeline (Phases 1 to 4) over 12 weeks. (About 80 words)
                    4. GITHUB STRUCTURE: Visual tree structure of the repository (e.g. source folders, model scripts, app layouts). (Represent as visual tree using ASCII symbols)
                    5. PPT OUTLINE: Slide-by-slide structure (Slides 1 to 10) for final panel defense. (About 80 words)
                    6. REPORT TEMPLATE: Chapter outlines (Chapters 1 to 5) for thesis or project report submission based on standard engineering conventions. (About 100 words)
                    
                    Keep the tone inspiring, precise, and practical. Ensure sections are separated ONLY by a line with content exactly: ---SECTION_DIVIDER---
                """.trimIndent()

                val prompt = "Generate a project plan for this request:\n$userPrompt"
                val rawResponse = geminiRepository.callGemini(systemInstruction, prompt)

                if (rawResponse.startsWith("Error:")) {
                    _aiState.value = AiOpState.Error(rawResponse)
                } else {
                    val parts = rawResponse.split("---SECTION_DIVIDER---")
                    if (parts.size >= 6) {
                        val plan = AiProjectPlan(
                            prompt = userPrompt,
                            idea = parts[0].trim(),
                            techStack = parts[1].trim(),
                            timeline = parts[2].trim(),
                            githubStructure = parts[3].trim(),
                            pptOutline = parts[4].trim(),
                            reportTemplate = parts[5].trim()
                        )
                        _projectPlan.value = plan
                        _aiState.value = AiOpState.Idle
                    } else {
                        // Fallback parsing
                        val plan = AiProjectPlan(
                            prompt = userPrompt,
                            idea = rawResponse,
                            techStack = "Python, PyTorch, Hugging Face, Jetpack Compose",
                            timeline = "Weeks 1-3: Research. Weeks 4-8: Model training. Weeks 9-12: Client application frontend integration.",
                            githubStructure = ".\n├── data/\n├── models/\n├── src/\n│   ├── main.py\n└── README.md",
                            pptOutline = "Slide 1: Title\nSlide 2: Problem Statement\nSlide 3: Solution Proposed\nSlide 4: Tech Stack\nSlide 5: Results\nSlide 6: Conclusion",
                            reportTemplate = "Chapter 1: Introduction\nChapter 2: Literature Survey\nChapter 3: Methodology\nChapter 4: Implementation\nChapter 5: Future Enhancements"
                        )
                        _projectPlan.value = plan
                        _aiState.value = AiOpState.Idle
                    }
                }
            } catch (e: Exception) {
                _aiState.value = AiOpState.Error(e.localizedMessage ?: "Error building your project blueprint.")
            }
        }
    }
}

// Factory to inject repositories
class MainViewModelFactory(
    private val resumeRepository: ResumeRepository,
    private val jobRepository: JobRepository,
    private val geminiRepository: GeminiRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            return MainViewModel(resumeRepository, jobRepository, geminiRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
