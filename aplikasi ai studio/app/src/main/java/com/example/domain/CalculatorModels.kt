package com.example.domain

enum class ChildCountOption(
    val count: Int,
    val label: String,
    val shortLabel: String
) {
    ONE(1, "1 Anak", "1"),
    TWO(2, "2 Anak", "2"),
    THREE(3, "3 Anak", "3"),
    FOUR_PLUS(4, "4+ Anak", "4+")
}

enum class CityTier(
    val title: String,
    val subtitle: String,
    val multiplier: Double
) {
    TERJANGKAU(
        title = "Biaya Terjangkau",
        subtitle = "Kota Kecil / Daerah (1.0x)",
        multiplier = 1.0
    ),
    MENENGAH(
        title = "Menengah",
        subtitle = "Kota Besar (1.35x)",
        multiplier = 1.35
    ),
    TINGGI(
        title = "Tinggi",
        subtitle = "Metropolitan (1.75x)",
        multiplier = 1.75
    )
}

enum class ChildPhaseType(
    val phaseNumber: Int,
    val title: String,
    val durationLabel: String
) {
    PREGNANCY(1, "Masa Hamil", "9 Bulan"),
    BIRTH_AND_BABY(2, "Lahiran & Bayi", "0 – 5 Tahun"),
    SCHOOL(3, "Sekolah SD – SMA", "12 Tahun"),
    UNIVERSITY(4, "Kuliah (S1)", "4 Tahun")
}

data class PhaseCostItem(
    val name: String,
    val description: String,
    val amount: Long
)

data class PhaseBreakdown(
    val phaseType: ChildPhaseType,
    val items: List<PhaseCostItem>,
    val totalPerChild: Long
)

enum class SavingsReturnOption(
    val label: String,
    val annualRatePercent: Double
) {
    PLAIN("0% (Tabungan)", 0.0),
    LOW_RISK("5% (Deposito/RDPU)", 5.0),
    MODERATE("7% (Reksa Dana)", 7.0)
}

enum class MilestoneStatus {
    ON_TRACK,
    NEEDS_BOOST,
    NO_SAVINGS
}

data class EducationalMilestone(
    val id: String,
    val stepNumber: Int,
    val title: String,
    val subtitle: String,
    val cumulativeTarget: Long,
    val targetAgeYears: Double,
    val monthsToReach: Int?,
    val recommendedMonthlySavings: Long,
    val status: MilestoneStatus
) {
    val yearsToReachText: String
        get() {
            val totalMonths = monthsToReach ?: return "Belum terhitung"
            if (totalMonths == 0) return "Sudah tercapai"
            val yrs = totalMonths / 12
            val mos = totalMonths % 12
            return when {
                yrs > 0 && mos > 0 -> "$yrs tahun $mos bulan"
                yrs > 0 -> "$yrs tahun"
                else -> "$mos bulan"
            }
        }
}

data class PlanCalculationResult(
    val husbandSalary: Long,
    val wifeSalary: Long,
    val totalCombinedSalary: Long,
    val childOption: ChildCountOption,
    val cityTier: CityTier,
    val phaseBreakdowns: List<PhaseBreakdown>,
    val totalCostOneChild: Long,
    val totalCostAllChildren: Long,
    val monthlyCostPerChild: Long,
    val estimatedMonthlyChildExpense: Long,
    val expenseToSalaryRatio: Float,
    val idealChildCount: Int,
    val idealRecommendationTitle: String,
    val idealRecommendationSubtitle: String,
    val showPovertyChainWarning: Boolean
)
