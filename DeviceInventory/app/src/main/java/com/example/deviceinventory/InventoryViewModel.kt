package com.example.deviceinventory

import android.database.SQLException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class DeviceDraft(
    val id: Long = 0, val name: String = "", val battery: String = ""
)
enum class WriteIssue { INVALID, FAILED, MISSING }
data class InventoryUiState(
    val rows: List<DeviceEntity> = emptyList(),
    val loading: Boolean = true,
    val readFailed: Boolean = false,
    val saving: Boolean = false,
    val draft: DeviceDraft? = null,
    val pendingDelete: DeviceEntity? = null,
    val issue: WriteIssue? = null
)

class InventoryViewModel(private val dao: DeviceDao) : ViewModel() {
    private val _ui = MutableStateFlow(InventoryUiState())
    val ui: StateFlow<InventoryUiState> = _ui.asStateFlow()
    private var observer: Job? = null

    init { observeRows() }

    fun observeRows() {
        observer?.cancel()
        _ui.update { it.copy(loading = true, readFailed = false) }
        observer = viewModelScope.launch {
            dao.observeAll()
                .catch { error ->
                    if (error is CancellationException) throw error
                    if (error !is SQLException) throw error
                    _ui.update { it.copy(loading = false, readFailed = true) }
                }
                .collect { rows ->
                    _ui.update { it.copy(rows = rows, loading = false,
                        readFailed = false) }
                }
        }
    }
 //Append Task 5 within this class
 fun edit(row: DeviceEntity? = null) {
     if (_ui.value.saving) return
     _ui.update { it.copy(draft = row?.let { d ->
         DeviceDraft(d.id, d.name, d.battery.toString())
     } ?: DeviceDraft(), pendingDelete = null, issue = null) }
 }
    fun changeName(value: String) {
        if (_ui.value.saving) return
        _ui.update { it.copy(draft = it.draft?.copy(name = value),
            issue = null) }
    }
    fun changeBattery(value: String) {
        if (_ui.value.saving) return
        _ui.update { it.copy(draft = it.draft?.copy(battery = value),
            issue = null) }
    }
    fun dismiss() {
        if (_ui.value.saving) return
        _ui.update { it.copy(draft = null, pendingDelete = null,
            issue = null) }
    }
    fun askDelete(row: DeviceEntity) {
        if (_ui.value.saving) return
        _ui.update { it.copy(pendingDelete = row, draft = null,
            issue = null) }
    }
    fun save() {
        if (_ui.value.saving) return
        val draft = _ui.value.draft ?: return
        val name = draft.name.trim()
        val battery = draft.battery.trim().toIntOrNull()
        if (name.isEmpty() || name.length > 40 ||
            battery == null || battery !in 0..100) {
            _ui.update { it.copy(issue = WriteIssue.INVALID) }
            return
        }
        val row = DeviceEntity(draft.id, name, battery)
        write {
            if (row.id == 0L) {
                dao.insert(row)
                true
            } else dao.update(row) == 1
        }
    }
    fun confirmDelete() {
        val row = _ui.value.pendingDelete ?: return
        write { dao.delete(row) == 1 }
    }
// Append Task 6 inside this class.
private fun write(operation: suspend () -> Boolean) {
    if (_ui.value.saving) return
    _ui.update { it.copy(saving = true, issue = null) }
    viewModelScope.launch {
        try {
            if (operation()) {
                _ui.update { it.copy(draft = null, pendingDelete = null) }
            } else {
                _ui.update { it.copy(issue = WriteIssue.MISSING) }
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: SQLException) {
            _ui.update { it.copy(issue = WriteIssue.FAILED) }
        } finally {
            _ui.update { it.copy(saving = false) }
        }
    }
}
}
