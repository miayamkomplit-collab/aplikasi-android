package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "simulation_records")
data class SimulationRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val husbandSalary: Long,
    val wifeSalary: Long,
    val childOptionName: String,
    val cityTierName: String,
    val monthlySavings: Long,
    val returnOptionName: String,
    val monthlyChildExpense: Long,
    val totalAllChildrenCost: Long,
    val expenseRatio: Float,
    val idealChildCount: Int,
    val createdAt: Long = System.currentTimeMillis()
)
