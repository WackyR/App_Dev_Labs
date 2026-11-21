package com.example.deviceinventory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

class InventoryFactory(private val dao: DeviceDao) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass == InventoryViewModel::class.java)
        return InventoryViewModel(dao) as T
    }
}
