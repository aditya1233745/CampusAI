package com.example

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.example.data.database.AppDatabase
import com.example.data.repository.GeminiRepository
import com.example.data.repository.JobRepository
import com.example.data.repository.ResumeRepository
import com.example.ui.screens.MainAppContainer
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.MainViewModel
import androidx.test.core.app.ApplicationProvider
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36])
class AppCrashTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun test_full_app_flow_no_crash() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val db = AppDatabase.getDatabase(context)
        val resumeDao = db.resumeDao()
        val jobDao = db.jobDao()

        val resumeRepository = ResumeRepository(resumeDao)
        val jobRepository = JobRepository(jobDao)
        val geminiRepository = GeminiRepository()

        val viewModel = MainViewModel(resumeRepository, jobRepository, geminiRepository)

        // Set up composable content with VM
        composeTestRule.setContent {
            MyApplicationTheme {
                MainAppContainer(viewModel = viewModel)
            }
        }

        // Wait for idle to let any initial DB/IO processes complete
        composeTestRule.waitForIdle()

        // Check if welcome screen or main container displays
        // Initially currentUser is null, so it should display the WelcomeScreen (Landing page)
        composeTestRule.onNodeWithTag("landing_signup_btn").assertExists()
        
        // Let's sign up the user to enter normal home layout
        viewModel.signUpUser(
            name = "Test Student",
            email = "student@test.edu",
            college = "Test College",
            major = "Computer Science",
            gradYear = "2027"
        )
        
        composeTestRule.waitForIdle()
        
        // The app navigation bar should then exist
        composeTestRule.onNodeWithTag("app_navigation_bar").assertExists()
        
        // Let's test going to the home hub tabs to see if they render without any crash
        composeTestRule.onNodeWithTag("home_segmented_tabs").assertExists()
    }
}
