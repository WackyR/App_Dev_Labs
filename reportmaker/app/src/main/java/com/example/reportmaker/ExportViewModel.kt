package com.example.reportmaker

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.WorkInfo
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class ExportJob(
    val id: String,
    val state: WorkInfo.State,
    val percent: Int = 0,
    val fileName: String = "",
    val rows: Int = 0,
    val error: String = ""
)

class ExportViewModel(application: Application) :
    AndroidViewModel(application) {
    private val repository = ReportRepository(application)
    val jobs = repository.jobs.map { records ->
        records.map { info ->
            ExportJob(
                id = info.id.toString(),
                state = info.state,
                percent = info.progress.getInt(ReportWorker.PERCENT, 0)
                    .coerceIn(0, 100),
                fileName = info.outputData
                    .getString(ReportWorker.FILE_NAME).orEmpty(),
                rows = info.outputData.getInt(ReportWorker.ROWS, 0),
                error = info.outputData
                    .getString(ReportWorker.ERROR).orEmpty()
            )
        }.sortedBy { it.id }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000),
        emptyList())

    fun create() = repository.create()
    fun cancel() = repository.cancel()
}
