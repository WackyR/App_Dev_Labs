package com.example.reportmaker

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import java.util.concurrent.TimeUnit

class ReportRepository(context: Context) {
    private val manager = WorkManager.getInstance(context.applicationContext)
    private val uniqueName = "lab10-report"
    val jobs = manager.getWorkInfosForUniqueWorkFlow(uniqueName)

    fun create(requiresCharging: Boolean = false) {
        val request = OneTimeWorkRequestBuilder<ReportWorker>()
            .setInputData(workDataOf(ReportWorker.COUNT to 20))
            .setConstraints(Constraints.Builder()
                .setRequiresCharging(requiresCharging)
                .build())
            .setBackoffCriteria(
                BackoffPolicy.EXPONENTIAL, 10, TimeUnit.SECONDS
            )
            .build()
        manager.enqueueUniqueWork(
            uniqueName, ExistingWorkPolicy.KEEP, request
        )
    }

    fun cancel() {
        manager.cancelUniqueWork(uniqueName)
    }
}
