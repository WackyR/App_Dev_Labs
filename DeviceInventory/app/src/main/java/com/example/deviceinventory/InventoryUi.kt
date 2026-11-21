package com.example.deviceinventory

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun InventoryRoute() {
    val context = LocalContext.current.applicationContext
    val factory = remember(context) {
        InventoryFactory(InventoryDatabase.get(context).deviceDao())
    }
    val vm: InventoryViewModel = viewModel(factory = factory)
    val state by vm.ui.collectAsStateWithLifecycle()
    InventoryScreen(state, onAdd = { vm.edit() }, onEdit = vm::edit,
        onDelete = vm::askDelete, onRetry = vm::observeRows)
    state.draft?.let { draft ->
        EditorDialog(draft, state.saving, state.issue, vm::changeName,
            vm::changeBattery, vm::save, vm::dismiss)
    }
    state.pendingDelete?.let { row ->
        DeleteDialog(row, state.saving, state.issue,
            vm::confirmDelete, vm::dismiss)
    }
}

@Composable
fun InventoryScreen(
    state: InventoryUiState, onAdd: () -> Unit,
    onEdit: (DeviceEntity) -> Unit, onDelete: (DeviceEntity) -> Unit,
    onRetry: () -> Unit
) {
    Scaffold { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(stringResource(R.string.inventory_title),
                    style = MaterialTheme.typography.headlineSmall)
            }
            when {
                state.loading -> item {
                    CircularProgressIndicator()
                    Text(stringResource(R.string.loading))
                }
                state.readFailed -> item {
                    Text(stringResource(R.string.read_error))
                    Button(onClick = onRetry) { Text(stringResource(R.string.retry)) }
                }
                else -> {
                    item { Button(onClick = onAdd, enabled = !state.saving) {
                        Text(stringResource(R.string.add_device))
                    } }
                    if (state.rows.isEmpty()) item {
                        Text(stringResource(R.string.empty_inventory))
                    }
                    items(state.rows, key = { it.id }) { row ->
                        DeviceRow(row, !state.saving, onEdit, onDelete)
                    }
                }
            }
        }
    }
}

@Composable
fun DeviceRow(row: DeviceEntity, enabled: Boolean,
    onEdit: (DeviceEntity) -> Unit, onDelete: (DeviceEntity) -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp)) {
            Text(stringResource(R.string.device_row, row.name, row.battery))
            TextButton(onClick = { onEdit(row) }, enabled = enabled) {
                Text(stringResource(R.string.edit_named, row.name))
            }
            TextButton(onClick = { onDelete(row) }, enabled = enabled) {
                Text(stringResource(R.string.delete_named, row.name))
            }
        }
    }
}

@Composable
fun EditorDialog(draft: DeviceDraft, saving: Boolean, issue: WriteIssue?,
    onName: (String) -> Unit, onBattery: (String) -> Unit,
    onSave: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = { if (!saving) onDismiss() },
        title = { Text(stringResource(if (draft.id == 0L)
            R.string.add_device else R.string.edit_device)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = draft.name, onValueChange = onName,
                    label = { Text(stringResource(R.string.device_name)) },
                    enabled = !saving, singleLine = true,
                    modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = draft.battery,
                    onValueChange = onBattery,
                    label = { Text(stringResource(R.string.battery)) },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number),
                    enabled = !saving, singleLine = true,
                    modifier = Modifier.fillMaxWidth())
                IssueText(issue)
                if (saving) Text(stringResource(R.string.saving))
            }
        },
        confirmButton = {
            TextButton(onClick = onSave, enabled = !saving) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !saving) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}

@Composable
fun DeleteDialog(row: DeviceEntity, saving: Boolean, issue: WriteIssue?,
    onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = { if (!saving) onDismiss() },
        title = { Text(stringResource(R.string.delete_device)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text(stringResource(R.string.delete_question, row.name))
                IssueText(issue)
                if (saving) Text(stringResource(R.string.saving))
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm, enabled = !saving) {
                Text(stringResource(R.string.delete))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !saving) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}

@Composable
fun IssueText(issue: WriteIssue?) {
    val label = when (issue) {
        WriteIssue.INVALID -> R.string.invalid_input
        WriteIssue.FAILED -> R.string.write_failed
        WriteIssue.MISSING -> R.string.missing_row
        null -> return
    }
    Text(stringResource(label), color = MaterialTheme.colorScheme.error,
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
}
