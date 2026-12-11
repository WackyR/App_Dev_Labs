package com.example.reportmaker

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.work.WorkInfo

@Composable
fun ExportRoute(vm: ExportViewModel = viewModel()) {
    val jobs by vm.jobs.collectAsStateWithLifecycle()
    ExportScreen(jobs, onCreate = vm::create, onCancel = vm::cancel)
}

@Composable
fun ExportScreen(
    jobs: List<ExportJob>,
    onCreate: () -> Unit,
    onCancel: () -> Unit
) {
    val active = jobs.any { !it.state.isFinished }
    Scaffold { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    stringResource(R.string.report_title),
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.semantics { heading() }
                )
            }
            item { Text(stringResource(R.string.report_help)) }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onCreate,
                        enabled = !active,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(stringResource(R.string.create_report))
                    }
                    OutlinedButton(
                        onClick = onCancel,
                        enabled = active,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(stringResource(R.string.cancel_report))
                    }
                }
            }
            if (jobs.isEmpty()) item {
                Text(stringResource(R.string.no_reports))
            }
            items(jobs, key = { it.id }) { job ->
                ExportCard(job)
            }
        }
    }
}

@Composable
private fun ExportCard(job: ExportJob) {
    val status = when (job.state) {
        WorkInfo.State.ENQUEUED -> stringResource(R.string.waiting)
        WorkInfo.State.RUNNING ->
            stringResource(R.string.running, job.percent)
        WorkInfo.State.SUCCEEDED ->
            stringResource(R.string.complete, job.rows)
        WorkInfo.State.CANCELLED -> stringResource(R.string.cancelled)
        WorkInfo.State.BLOCKED -> stringResource(R.string.blocked)
        WorkInfo.State.FAILED -> stringResource(
            when (job.error) {
                "input" -> R.string.input_error
                "io" -> R.string.storage_error
                else -> R.string.unknown_error
            }
        )
    }
    Card(Modifier.fillMaxWidth()) {
        Column(
            Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                stringResource(R.string.report_label, job.id.take(8)),
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                status,
                modifier = Modifier.semantics {
                    if (job.state.isFinished) {
                        liveRegion = LiveRegionMode.Polite
                    }
                }
            )
            if (job.state == WorkInfo.State.RUNNING) {
                LinearProgressIndicator(
                    progress = { job.percent / 100f },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (job.state == WorkInfo.State.SUCCEEDED) {
                Text(stringResource(R.string.saved_file, job.fileName))
            }
        }
    }
}
