package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.data.database.AppDatabase
import com.example.data.repository.GeminiRepository
import com.example.data.repository.JobRepository
import com.example.data.repository.ResumeRepository
import com.example.ui.screens.MainAppContainer
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.MainViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize Database and DAOs
        val database = AppDatabase.getDatabase(this)
        val resumeDao = database.resumeDao()
        val jobDao = database.jobDao()

        // Initialize Repositories
        val resumeRepository = ResumeRepository(resumeDao)
        val jobRepository = JobRepository(jobDao)
        val geminiRepository = GeminiRepository()

        // Instantiate ViewModel
        val factory = MainViewModelFactory(resumeRepository, jobRepository, geminiRepository)
        val viewModel: MainViewModel by viewModels { factory }

        setContent {
            MyApplicationTheme {
                MainAppContainer(viewModel = viewModel)
            }
        }
    }
}
