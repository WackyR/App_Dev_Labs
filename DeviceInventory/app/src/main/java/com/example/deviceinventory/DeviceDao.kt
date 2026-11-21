package com.example.deviceinventory

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface DeviceDao{
    @Query("SELECT * FROM devices ORDER BY name COLLATE NOCASE, id")
    fun observeAll(): Flow<List<DeviceEntity>>

    @Query("SELECT * FROM devices ORDER BY name COLLATE NOCASE, id")
    suspend fun getAll(): List<DeviceEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(device: DeviceEntity): Long

    @Update
    suspend fun update(device: DeviceEntity): Int

    @Delete
    suspend fun delete(device: DeviceEntity): Int
}
