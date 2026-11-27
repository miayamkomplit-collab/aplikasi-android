package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SimulationDao {
    @Query("SELECT * FROM simulation_records ORDER BY createdAt DESC")
    fun getAllSimulations(): Flow<List<SimulationRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSimulation(record: SimulationRecord): Long

    @Query("DELETE FROM simulation_records WHERE id = :id")
    suspend fun deleteSimulationById(id: Long)

    @Query("DELETE FROM simulation_records")
    suspend fun deleteAllSimulations()
}
