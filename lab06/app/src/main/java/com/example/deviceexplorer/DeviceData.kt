package com.example.deviceexplorer

import androidx.compose.runtime.mutableStateListOf

data class Device(val id: String, val name: String, val battery: Int)

val devices = mutableStateListOf(
    Device("d1", "Sensor-A", 80),
    Device("d2", "Camera-B", 45),
    Device("d3", "Gateway-C", 20),
    Device("d4", "Camera-C", 75)
)

fun findDevice(id: String?): Device? = devices.find { it.id == id }

fun updateDevice(id: String, name: String, battery: Int) {
    val index = devices.indexOfFirst { it.id == id }
    if (index != -1) {
        devices[index] = devices[index].copy(name = name, battery = battery)
    }
}

const val HOME = "home"
const val DETAILS = "details/{deviceId}"
const val SUMMARY = "summary/{deviceId}?reviewed={reviewed}"
const val EDIT = "edit/{deviceId}"
