package com.example.reportmaker

import android.content.Context
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.work.WorkInfo
import org.junit.*
import org.junit.Assert.assertEquals
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ExportScreenTest {
    @get:Rule val compose = createComposeRule()
    private val context = ApplicationProvider
        .getApplicationContext<Context>()
    private fun label(id: Int) = context.getString(id)

    @Test fun emptyScreen_createCallsAction() {
        var calls = 0
        compose.setContent {
            MaterialTheme { ExportScreen(emptyList(), { calls++ }, {}) }
        }
        compose.onNodeWithText(label(R.string.cancel_report))
            .assertIsNotEnabled()
        compose.onNodeWithText(label(R.string.create_report)).performClick()
        compose.runOnIdle { assertEquals(1, calls) }
    }

    @Test fun waitingScreen_cancelCallsAction() {
        var calls = 0
        val job = ExportJob("waiting-id", WorkInfo.State.ENQUEUED)
        compose.setContent {
            MaterialTheme { ExportScreen(listOf(job), {}, { calls++ }) }
        }
        compose.onNodeWithText(label(R.string.create_report))
            .assertIsNotEnabled()
        compose.onNodeWithText(label(R.string.cancel_report)).performClick()
        compose.runOnIdle { assertEquals(1, calls) }
    }

    @Test fun failedScreen_explainsStorageProblem() {
        val job = ExportJob("failed-id", WorkInfo.State.FAILED, error = "io")
        compose.setContent {
            MaterialTheme { ExportScreen(listOf(job), {}, {}) }
        }
        compose.onNodeWithText(label(R.string.storage_error))
            .performScrollTo().assertIsDisplayed()
        compose.onNodeWithText(label(R.string.create_report))
            .assertIsEnabled()
    }

    @Test fun runningScreen_showsProgressAndNotReady() {
        val job = ExportJob("running-id", WorkInfo.State.RUNNING, percent = 100)
        compose.setContent {
            MaterialTheme { ExportScreen(listOf(job), {}, {}) }
        }
        compose.onNodeWithText(context.getString(R.string.running, 100))
            .assertIsDisplayed()
        compose.onNodeWithText(context.getString(R.string.complete, 20))
            .assertDoesNotExist()
        compose.onNodeWithText(label(R.string.create_report))
            .assertIsNotEnabled()
    }

    @Test fun succeededScreen_showsMetadataAndSavedFile() {
        val job = ExportJob(
            id = "succeeded-id",
            state = WorkInfo.State.SUCCEEDED,
            rows = 20,
            fileName = "report-succeeded-id.csv"
        )
        compose.setContent {
            MaterialTheme { ExportScreen(listOf(job), {}, {}) }
        }
        compose.onNodeWithText(context.getString(R.string.complete, 20))
            .assertIsDisplayed()
        compose.onNodeWithText(context.getString(R.string.saved_file, "report-succeeded-id.csv"))
            .assertIsDisplayed()
        compose.onNodeWithText(label(R.string.create_report))
            .assertIsEnabled()
    }
}
