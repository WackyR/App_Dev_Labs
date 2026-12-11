package com.example.reportmaker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import java.io.File
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

class ReportWorker(context: Context, params: WorkerParameters) :
    CoroutineWorker(context, params) {
    companion object {
        const val COUNT = "count"
        const val PERCENT = "percent"
        const val FILE_NAME = "file_name"
        const val ROWS = "rows"
        const val ERROR = "error"
    }

    override suspend fun doWork(): Result {
        val count = inputData.getInt(COUNT, 0)
        if (count !in 1..1000) {
            return Result.failure(workDataOf(ERROR to "input"))
        }
        return try {
            val name = writeReport(count)
            Result.success(workDataOf(FILE_NAME to name, ROWS to count))
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (io: IOException) {
            if (runAttemptCount < 2) Result.retry()
            else Result.failure(workDataOf(ERROR to "io"))
        }
    }

    private suspend fun writeReport(count: Int): String =
        withContext(Dispatchers.IO) {
            val directory = File(applicationContext.filesDir, "reports")
            if (!directory.isDirectory && !directory.mkdirs()) {
                throw IOException("Cannot create report directory")
            }
            val name = "report-$id.csv"
            val target = File(directory, name)
            val temporary = File(directory, "$name.tmp")
            try {
                setProgress(workDataOf(PERCENT to 0))
                temporary.bufferedWriter(Charsets.UTF_8).use { writer ->
                    writer.write("sample_id,value\n")
                    for (index in 1..count) {
                        currentCoroutineContext().ensureActive()
                        writer.write("$index,${20 + index % 5}\n")
                        if (index % 5 == 0 || index == count) {
                            setProgress(workDataOf(
                                PERCENT to index * 100 / count
                            ))
                        }
                    }
                }
                currentCoroutineContext().ensureActive()
                if (!temporary.renameTo(target)) {
                    throw IOException("Cannot publish report")
                }
                name
            } finally {
                temporary.delete()
            }
        }
}
