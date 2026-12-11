package com.example.reportmaker

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.work.ListenableWorker.Result
import androidx.work.testing.TestListenableWorkerBuilder
import androidx.work.workDataOf
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.*
import org.junit.Assert.*
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ReportWorkerTest {
    private val context = ApplicationProvider
        .getApplicationContext<Context>()
    private val cleanup = mutableListOf<File>()

    @After fun cleanFiles() {
        cleanup.forEach { it.deleteRecursively() }
    }

    @Test fun validInput_writesExactCsv() = runBlocking {
        val worker = TestListenableWorkerBuilder<ReportWorker>(context)
            .setInputData(workDataOf(ReportWorker.COUNT to 3)).build()
        val name = "report-${worker.id}.csv"
        val file = File(context.filesDir, "reports/$name")
        cleanup += file
        cleanup += File(context.filesDir, "reports/$name.tmp")
        val result = worker.doWork()
        assertEquals(
            Result.success(workDataOf(
                ReportWorker.FILE_NAME to name, ReportWorker.ROWS to 3
            )),
            result
        )
        assertEquals(
            listOf("sample_id,value", "1,21", "2,22", "3,23"),
            file.readLines()
        )
    }

    @Test fun zeroCount_failsValidation() = runBlocking {
        val worker = TestListenableWorkerBuilder<ReportWorker>(context)
            .setInputData(workDataOf(ReportWorker.COUNT to 0)).build()
        assertEquals(
            Result.failure(workDataOf(
                ReportWorker.ERROR to "input"
            )),
            worker.doWork()
        )
    }

    private fun workerWithBlockedFile(attempt: Int): ReportWorker {
        val worker = TestListenableWorkerBuilder<ReportWorker>(context)
            .setInputData(workDataOf(ReportWorker.COUNT to 3))
            .setRunAttemptCount(attempt).build()
        val obstruction = File(
            context.filesDir,
            "reports/report-${worker.id}.csv.tmp"
        )
        check(obstruction.mkdirs())
        File(obstruction, "blocker").writeText("test only")
        cleanup += obstruction
        return worker
    }

    @Test fun firstIoFailure_requestsRetry() = runBlocking {
        val worker = workerWithBlockedFile(attempt = 0)
        assertEquals(Result.retry(), worker.doWork())
    }

    @Test fun thirdIoFailure_isTerminal() = runBlocking {
        val worker = workerWithBlockedFile(attempt = 2)
        assertEquals(
            Result.failure(workDataOf(
                ReportWorker.ERROR to "io"
            )),
            worker.doWork()
        )
    }

    @Test fun validInput_1000Records_writesExactCsv() = runBlocking {
        val worker = TestListenableWorkerBuilder<ReportWorker>(context)
            .setInputData(workDataOf(ReportWorker.COUNT to 1000)).build()
        val name = "report-${worker.id}.csv"
        val file = File(context.filesDir, "reports/$name")
        cleanup += file
        cleanup += File(context.filesDir, "reports/$name.tmp")
        val result = worker.doWork()
        assertEquals(
            Result.success(workDataOf(
                ReportWorker.FILE_NAME to name, ReportWorker.ROWS to 1000
            )),
            result
        )
        val lines = file.readLines()
        assertEquals(1001, lines.size)
        assertEquals("sample_id,value", lines.first())
        assertEquals("1000,20", lines.last())
    }

    @Test fun count1001_failsValidation() = runBlocking {
        val worker = TestListenableWorkerBuilder<ReportWorker>(context)
            .setInputData(workDataOf(ReportWorker.COUNT to 1001)).build()
        assertEquals(
            Result.failure(workDataOf(
                ReportWorker.ERROR to "input"
            )),
            worker.doWork()
        )
    }
}
