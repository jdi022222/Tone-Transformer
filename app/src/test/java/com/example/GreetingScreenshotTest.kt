package com.example

import android.content.Context
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.EmailDatabase
import com.example.data.EmailRepository
import com.example.service.TextTransformer
import com.example.service.TransformationResult
import com.example.ui.ToneTransformerScreen
import com.example.ui.ToneTransformerViewModel
import com.example.ui.theme.MyApplicationTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class GreetingScreenshotTest {

    @get:Rule val composeTestRule = createComposeRule()

    private lateinit var database: EmailDatabase
    private lateinit var repository: EmailRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, EmailDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = EmailRepository(database.emailDao())
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun greeting_screenshot() {
        val fakeTransformer = object : TextTransformer {
            override suspend fun transform(text: String, relationship: String, tone: String): TransformationResult {
                return TransformationResult(
                    subject = "테스트 제목",
                    body = "테스트 본문 내용입니다.",
                    profanityDetected = false,
                    explanation = "테스트 팁"
                )
            }
        }

        val viewModel = ToneTransformerViewModel(repository, fakeTransformer)

        composeTestRule.setContent {
            MyApplicationTheme {
                ToneTransformerScreen(viewModel = viewModel)
            }
        }

        composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/greeting.png")
    }
}
