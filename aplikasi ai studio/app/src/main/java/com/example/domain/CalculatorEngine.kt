package com.example.domain

import kotlin.math.ceil
import kotlin.math.roundToLong

object CalculatorEngine {

    private const val TOTAL_GROWTH_MONTHS = 261.0 // 9 bln hamil + 5 thn bayi + 12 thn sekolah + 4 thn kuliah

    private data class BaseItem(
        val name: String,
        val description: String,
        val baseAmount: Long
    )

    private val pregnancyBaseItems = listOf(
        BaseItem("Cek RS & USG Rutin", "Pemeriksaan kandungan bulanan & lab", 3_600_000L),
        BaseItem("Susu Hamil", "Nutrisi khusus ibu hamil 9 bulan", 2_700_000L),
        BaseItem("Protein & Makanan Bergizi", "Asupan harian tinggi protein & zat besi", 5_400_000L),
        BaseItem("Vitamin & Suplemen", "Asam folat, kalsium, dan DHA", 1_800_000L),
        BaseItem("Perlengkapan Ibu Hamil", "Pakaian nyaman & kebutuhan persalinan awal", 1_500_000L)
    )

    private val birthAndBabyBaseItems = listOf(
        BaseItem("Biaya Lahiran", "Persalinan rumah sakit/bidan & perawatan", 9_000_000L),
        BaseItem("Susu Bayi", "Susu formula / pendukung laktasi (3 tahun)", 10_800_000L),
        BaseItem("Popok Bayi", "Popok harian hingga usia 2,5 tahun", 7_500_000L),
        BaseItem("Bubur Bayi / MPASI", "Makanan pendamping & gizi balita", 14_400_000L),
        BaseItem("Cek Kesehatan & Imunisasi", "Vaksinasi wajib & kontrol dokter anak", 4_800_000L),
        BaseItem("Baju Bayi & Perlengkapan", "Pakaian, stroller, tempat tidur, lain-lain", 5_500_000L)
    )

    private val schoolBaseItems = listOf(
        BaseItem("Rata-rata SPP & Uang Pangkal", "Biaya pendidikan SD, SMP, hingga SMA (12 thn)", 54_000_000L),
        BaseItem("Makan & Minum Harian", "Bekal sekolah & kebutuhan gizi remaja", 72_000_000L),
        BaseItem("Pakaian & Seragam", "Seragam sekolah, sepatu, dan pakaian harian", 14_400_000L),
        BaseItem("Kesehatan & Skincare Remaja", "Perawatan dasar, kebersihan, & vitamin", 10_800_000L),
        BaseItem("Alat Tulis & Buku", "Buku pelajaran, pensil, tas, perlengkapan belajar", 9_600_000L),
        BaseItem("Uang Jajan & Transportasi", "Uang saku sekolah & ongkos harian", 31_200_000L)
    )

    private val universityBaseItems = listOf(
        BaseItem("Rata-rata UKT Universitas", "Uang kuliah tunggal 8 semester (S1)", 48_000_000L),
        BaseItem("Biaya Kos / Tempat Tinggal", "Sewa kamar & listrik selama 4 tahun", 38_400_000L),
        BaseItem("WiFi & Paket Internet", "Koneksi internet untuk tugas & riset", 7_200_000L),
        BaseItem("Uang Saku & Makan Bulanan", "Kebutuhan hidup harian mahasiswa 48 bulan", 57_600_000L)
    )

    fun calculatePlan(
        husbandSalary: Long,
        wifeSalary: Long,
        childOption: ChildCountOption,
        cityTier: CityTier
    ): PlanCalculationResult {
        val multiplier = cityTier.multiplier
        val totalCombinedSalary = husbandSalary + wifeSalary

        val phaseBreakdowns = listOf(
            buildPhase(ChildPhaseType.PREGNANCY, pregnancyBaseItems, multiplier),
            buildPhase(ChildPhaseType.BIRTH_AND_BABY, birthAndBabyBaseItems, multiplier),
            buildPhase(ChildPhaseType.SCHOOL, schoolBaseItems, multiplier),
            buildPhase(ChildPhaseType.UNIVERSITY, universityBaseItems, multiplier)
        )

        val totalCostOneChild = phaseBreakdowns.sumOf { it.totalPerChild }
        val totalCostAllChildren = totalCostOneChild * childOption.count

        val monthlyCostPerChild = (totalCostOneChild / TOTAL_GROWTH_MONTHS).roundToLong()
        val estimatedMonthlyChildExpense = monthlyCostPerChild * childOption.count

        val expenseRatio = if (totalCombinedSalary > 0L) {
            estimatedMonthlyChildExpense.toFloat() / totalCombinedSalary.toFloat()
        } else {
            1.5f
        }

        // Ideal child count keeps child expenses within a healthy ~55% of combined salary
        val comfortableBudget = totalCombinedSalary * 0.55
        val rawIdealCount = if (monthlyCostPerChild > 0L) {
            (comfortableBudget / monthlyCostPerChild.toDouble()).toInt()
        } else {
            0
        }

        val idealChildCount = rawIdealCount.coerceIn(0, 4)
        val (idealTitle, idealSubtitle) = buildIdealRecommendation(
            idealCount = idealChildCount,
            combinedSalary = totalCombinedSalary,
            monthlyCostPerChild = monthlyCostPerChild,
            cityTier = cityTier
        )

        val showWarning = childOption.count >= 3 && expenseRatio > 0.70f

        return PlanCalculationResult(
            husbandSalary = husbandSalary,
            wifeSalary = wifeSalary,
            totalCombinedSalary = totalCombinedSalary,
            childOption = childOption,
            cityTier = cityTier,
            phaseBreakdowns = phaseBreakdowns,
            totalCostOneChild = totalCostOneChild,
            totalCostAllChildren = totalCostAllChildren,
            monthlyCostPerChild = monthlyCostPerChild,
            estimatedMonthlyChildExpense = estimatedMonthlyChildExpense,
            expenseToSalaryRatio = expenseRatio,
            idealChildCount = idealChildCount,
            idealRecommendationTitle = idealTitle,
            idealRecommendationSubtitle = idealSubtitle,
            showPovertyChainWarning = showWarning
        )
    }

    fun calculateSavingsMilestones(
        result: PlanCalculationResult,
        monthlySavings: Long,
        annualReturnPercent: Double
    ): List<EducationalMilestone> {
        val children = result.childOption.count.toLong()
        val pregnancyTotal = result.phaseBreakdowns
            .first { it.phaseType == ChildPhaseType.PREGNANCY }.totalPerChild
        val birthPhase = result.phaseBreakdowns
            .first { it.phaseType == ChildPhaseType.BIRTH_AND_BABY }
        val birthFeeOnly = birthPhase.items.first().amount
        val babyTotal = birthPhase.totalPerChild
        val schoolTotal = result.phaseBreakdowns
            .first { it.phaseType == ChildPhaseType.SCHOOL }.totalPerChild
        val universityTotal = result.phaseBreakdowns
            .first { it.phaseType == ChildPhaseType.UNIVERSITY }.totalPerChild

        val stage1Target = (pregnancyTotal + birthFeeOnly) * children
        val stage2Target = (pregnancyTotal + babyTotal) * children
        val stage3Target = (pregnancyTotal + babyTotal + (schoolTotal * 0.45).roundToLong()) * children
        val stage4Target = (pregnancyTotal + babyTotal + schoolTotal) * children
        val stage5Target = (pregnancyTotal + babyTotal + schoolTotal + universityTotal) * children

        val specs = listOf(
            MilestoneSpec("birth", 1, "Persiapan Hamil & Lahiran", "Dana USG, nutrisi hamil, hingga persalinan RS", stage1Target, 1.0),
            MilestoneSpec("toddler", 2, "Dana Bayi & Pra-Sekolah", "Susu, popok, MPASI, imunisasi hingga usia 5 tahun", stage2Target, 5.0),
            MilestoneSpec("elementary", 3, "Pendidikan Sekolah Dasar (SD)", "Bekal, seragam, SPP & perlengkapan SD 6 tahun", stage3Target, 11.0),
            MilestoneSpec("highschool", 4, "Pendidikan SMP & SMA", "Biaya sekolah, kebutuhan remaja hingga lulus SMA", stage4Target, 17.0),
            MilestoneSpec("university", 5, "Dana Kuliah Lulus S1", "UKT 8 semester, biaya kos, internet & uang saku", stage5Target, 21.0)
        )

        return specs.map { spec ->
            val monthsNeeded = estimateMonthsToTarget(
                targetAmount = spec.cumulativeTarget,
                monthlyContribution = monthlySavings,
                annualReturnPercent = annualReturnPercent
            )
            val targetMonths = (spec.targetAgeYears * 12).toInt().coerceAtLeast(1)
            val recommendedMonthly = calculateRequiredMonthlySavings(
                targetAmount = spec.cumulativeTarget,
                targetMonths = targetMonths,
                annualReturnPercent = annualReturnPercent
            )
            val status = when {
                monthlySavings <= 0L || monthsNeeded == null -> MilestoneStatus.NO_SAVINGS
                monthsNeeded <= targetMonths -> MilestoneStatus.ON_TRACK
                else -> MilestoneStatus.NEEDS_BOOST
            }

            EducationalMilestone(
                id = spec.id,
                stepNumber = spec.stepNumber,
                title = spec.title,
                subtitle = spec.subtitle,
                cumulativeTarget = spec.cumulativeTarget,
                targetAgeYears = spec.targetAgeYears,
                monthsToReach = monthsNeeded,
                recommendedMonthlySavings = recommendedMonthly,
                status = status
            )
        }
    }

    private data class MilestoneSpec(
        val id: String,
        val stepNumber: Int,
        val title: String,
        val subtitle: String,
        val cumulativeTarget: Long,
        val targetAgeYears: Double
    )

    private fun estimateMonthsToTarget(
        targetAmount: Long,
        monthlyContribution: Long,
        annualReturnPercent: Double
    ): Int? {
        if (targetAmount <= 0L) return 0
        if (monthlyContribution <= 0L) return null

        val monthlyRate = (annualReturnPercent / 100.0) / 12.0
        var balance = 0.0
        val maxMonths = 600 // cap at 50 years
        for (month in 1..maxMonths) {
            balance = balance * (1.0 + monthlyRate) + monthlyContribution.toDouble()
            if (balance >= targetAmount.toDouble()) {
                return month
            }
        }
        return maxMonths
    }

    private fun calculateRequiredMonthlySavings(
        targetAmount: Long,
        targetMonths: Int,
        annualReturnPercent: Double
    ): Long {
        if (targetMonths <= 0) return targetAmount
        val monthlyRate = (annualReturnPercent / 100.0) / 12.0
        if (monthlyRate <= 0.0) {
            return ceil(targetAmount.toDouble() / targetMonths).toLong()
        }
        val factor = (Math.pow(1.0 + monthlyRate, targetMonths.toDouble()) - 1.0) / monthlyRate
        return ceil(targetAmount.toDouble() / factor).toLong()
    }

    private fun buildPhase(
        type: ChildPhaseType,
        baseItems: List<BaseItem>,
        multiplier: Double
    ): PhaseBreakdown {
        val scaledItems = baseItems.map { item ->
            PhaseCostItem(
                name = item.name,
                description = item.description,
                amount = ((item.baseAmount * multiplier) / 10_000.0).roundToLong() * 10_000L
            )
        }
        return PhaseBreakdown(
            phaseType = type,
            items = scaledItems,
            totalPerChild = scaledItems.sumOf { it.amount }
        )
    }

    private fun buildIdealRecommendation(
        idealCount: Int,
        combinedSalary: Long,
        monthlyCostPerChild: Long,
        cityTier: CityTier
    ): Pair<String, String> {
        return when {
            combinedSalary <= 0L -> Pair(
                "Masukkan Gaji Terlebih Dahulu",
                "Isi gaji suami dan/atau istri untuk mengetahui rekomendasi jumlah anak yang paling nyaman."
            )
            idealCount == 0 -> Pair(
                "1 Anak (Dengan Persiapan Bertahap)",
                "Dengan biaya kota ${cityTier.title.lowercase()} (±${formatShortMillions(monthlyCostPerChild)}/bln), disarankan membangun dana darurat sebelum memulai program anak."
            )
            idealCount == 1 -> Pair(
                "Ideal: 1 Anak",
                "Pendapatan gabungan Anda cukup nyaman untuk membiayai 1 anak secara optimal hingga lulus kuliah tanpa mengorbankan kebutuhan pokok."
            )
            idealCount == 2 -> Pair(
                "Ideal: 2 Anak",
                "Kondisi finansial Anda sangat mendukung untuk merencanakan hingga 2 anak dengan kualitas gizi, sekolah, dan tabungan kuliah terjaga."
            )
            idealCount == 3 -> Pair(
                "Ideal: 3 Anak",
                "Penghasilan keluarga Anda mampu menopang hingga 3 anak dengan alokasi sehat sambil tetap menyisihkan dana tabungan masa depan."
            )
            else -> Pair(
                "Ideal: 4+ Anak",
                "Pendapatan gabungan Anda sangat leluasa untuk membesarkan 4 anak atau lebih dengan perencanaan pendidikan tinggi yang matang."
            )
        }
    }

    private fun formatShortMillions(amount: Long): String {
        val jt = amount / 1_000_000.0
        return if (jt >= 1.0) {
            String.format(java.util.Locale("in", "ID"), "Rp %.1f jt", jt)
        } else {
            String.format(java.util.Locale("in", "ID"), "Rp %,d", amount).replace(',', '.')
        }
    }
}
