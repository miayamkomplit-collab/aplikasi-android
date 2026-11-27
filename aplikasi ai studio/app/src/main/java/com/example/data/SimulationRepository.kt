package com.example.data

import kotlinx.coroutines.flow.Flow

class SimulationRepository(private val simulationDao: SimulationDao) {
    val allSimulations: Flow<List<SimulationRecord>> = simulationDao.getAllSimulations()

    suspend fun saveSimulation(record: SimulationRecord): Long {
        return simulationDao.insertSimulation(record)
    }

    suspend fun deleteSimulation(id: Long) {
        simulationDao.deleteSimulationById(id)
    }

    suspend fun clearAll() {
        simulationDao.deleteAllSimulations()
    }
}
