package com.example

import com.example.domain.CalculatorEngine
import com.example.domain.ChildCountOption
import com.example.domain.CityTier
import com.example.domain.MilestoneStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculatorEngineTest {

    @Test
    fun `city tier multiplier scales total cost proportionally`() {
        val affordable = CalculatorEngine.calculatePlan(
            husbandSalary = 10_000_000L,
            wifeSalary = 5_000_000L,
            childOption = ChildCountOption.ONE,
            cityTier = CityTier.TERJANGKAU
        )
        val metro = CalculatorEngine.calculatePlan(
            husbandSalary = 10_000_000L,
            wifeSalary = 5_000_000L,
            childOption = ChildCountOption.ONE,
            cityTier = CityTier.TINGGI
        )

        assertTrue(metro.totalCostOneChild > affordable.totalCostOneChild)
        assertEquals(4, affordable.phaseBreakdowns.size)
        assertEquals(affordable.totalCostOneChild, affordable.totalCostAllChildren)
    }

    @Test
    fun `poverty chain warning triggers when 3 or more children and expense exceeds 70 percent`() {
        val tightPlan = CalculatorEngine.calculatePlan(
            husbandSalary = 4_000_000L,
            wifeSalary = 2_000_000L,
            childOption = ChildCountOption.THREE,
            cityTier = CityTier.MENENGAH
        )
        assertTrue(tightPlan.expenseToSalaryRatio > 0.70f)
        assertTrue(tightPlan.showPovertyChainWarning)

        val comfortableTwoChildPlan = CalculatorEngine.calculatePlan(
            husbandSalary = 20_000_000L,
            wifeSalary = 10_000_000L,
            childOption = ChildCountOption.TWO,
            cityTier = CityTier.MENENGAH
        )
        assertFalse(comfortableTwoChildPlan.showPovertyChainWarning)
    }

    @Test
    fun `savings milestones calculate cumulative targets and reach times`() {
        val plan = CalculatorEngine.calculatePlan(
            husbandSalary = 12_000_000L,
            wifeSalary = 8_000_000L,
            childOption = ChildCountOption.ONE,
            cityTier = CityTier.TERJANGKAU
        )

        val milestones = CalculatorEngine.calculateSavingsMilestones(
            result = plan,
            monthlySavings = 3_000_000L,
            annualReturnPercent = 0.0
        )

        assertEquals(5, milestones.size)
        assertEquals(plan.totalCostAllChildren, milestones.last().cumulativeTarget)
        milestones.forEach { milestone ->
            assertNotNull(milestone.monthsToReach)
            assertTrue(milestone.recommendedMonthlySavings > 0L)
        }
        assertEquals(MilestoneStatus.ON_TRACK, milestones.last().status)
    }
}
