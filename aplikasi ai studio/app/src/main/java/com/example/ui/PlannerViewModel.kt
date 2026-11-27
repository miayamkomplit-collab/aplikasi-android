package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.SimulationRecord
import com.example.data.SimulationRepository
import com.example.domain.CalculatorEngine
import com.example.domain.ChildCountOption
import com.example.domain.ChildPhaseType
import com.example.domain.CityTier
import com.example.domain.EducationalMilestone
import com.example.domain.PlanCalculationResult
import com.example.domain.SavingsReturnOption
import com.example.ui.util.digitsToLong
import com.example.ui.util.sanitizeDigits
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class AppDestination {
    PLANNER,
    HISTORY
}

data class PlannerUiState(
    val currentDestination: AppDestination = AppDestination.PLANNER,
    val husbandSalaryDigits: String = "",
    val wifeSalaryDigits: String = "",
    val selectedChildOption: ChildCountOption = ChildCountOption.TWO,
    val selectedCityTier: CityTier = CityTier.MENENGAH,
    val calculationResult: PlanCalculationResult? = null,
    val isResultStale: Boolean = false,
    val expandedPhases: Set<ChildPhaseType> = setOf(ChildPhaseType.PREGNANCY),
    val monthlySavingsDigits: String = "",
    val selectedReturnOption: SavingsReturnOption = SavingsReturnOption.PLAIN,
    val milestones: List<EducationalMilestone> = emptyList(),
    val selectedMilestoneId: String = "university",
    val validationError: String? = null,
    val snackbarMessage: String? = null
)

class PlannerViewModel(
    private val repository: SimulationRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PlannerUiState())
    val uiState: StateFlow<PlannerUiState> = _uiState.asStateFlow()

    val savedSimulations: StateFlow<List<SimulationRecord>> = repository.allSimulations
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun onDestinationSelected(destination: AppDestination) {
        _uiState.update { it.copy(currentDestination = destination) }
    }

    fun onHusbandSalaryChange(input: String) {
        val sanitized = sanitizeDigits(input)
        _uiState.update {
            it.copy(
                husbandSalaryDigits = sanitized,
                validationError = null,
                isResultStale = it.calculationResult != null
            )
        }
    }

    fun onWifeSalaryChange(input: String) {
        val sanitized = sanitizeDigits(input)
        _uiState.update {
            it.copy(
                wifeSalaryDigits = sanitized,
                validationError = null,
                isResultStale = it.calculationResult != null
            )
        }
    }

    fun onSelectChildOption(option: ChildCountOption) {
        _uiState.update { state ->
            val updatedState = state.copy(
                selectedChildOption = option,
                isResultStale = state.calculationResult != null
            )
            if (state.calculationResult != null) {
                // Keep milestones synced immediately if user clicks Calculate next, or mark stale
                updatedState
            } else {
                updatedState
            }
        }
    }

    fun onSelectCityTier(tier: CityTier) {
        _uiState.update { state ->
            state.copy(
                selectedCityTier = tier,
                isResultStale = state.calculationResult != null
            )
        }
    }

    fun calculatePlan() {
        val current = _uiState.value
        val husband = digitsToLong(current.husbandSalaryDigits)
        val wife = digitsToLong(current.wifeSalaryDigits)

        if (husband <= 0L && wife <= 0L) {
            _uiState.update {
                it.copy(
                    validationError = "Masukkan minimal satu penghasilan (suami atau istri) terlebih dahulu ya."
                )
            }
            return
        }

        val result = CalculatorEngine.calculatePlan(
            husbandSalary = husband,
            wifeSalary = wife,
            childOption = current.selectedChildOption,
            cityTier = current.selectedCityTier
        )

        val defaultSavingsDigits = if (current.monthlySavingsDigits.isEmpty()) {
            val suggested = ((husband + wife) * 0.20).toLong().coerceAtLeast(500_000L)
            suggested.toString()
        } else {
            current.monthlySavingsDigits
        }

        val savingsAmount = digitsToLong(defaultSavingsDigits)
        val milestones = CalculatorEngine.calculateSavingsMilestones(
            result = result,
            monthlySavings = savingsAmount,
            annualReturnPercent = current.selectedReturnOption.annualRatePercent
        )

        _uiState.update {
            it.copy(
                calculationResult = result,
                isResultStale = false,
                validationError = null,
                monthlySavingsDigits = defaultSavingsDigits,
                milestones = milestones
            )
        }
    }

    fun togglePhaseExpanded(phase: ChildPhaseType) {
        _uiState.update { state ->
            val updated = if (phase in state.expandedPhases) {
                state.expandedPhases - phase
            } else {
                state.expandedPhases + phase
            }
            state.copy(expandedPhases = updated)
        }
    }

    fun onMonthlySavingsChange(input: String) {
        val sanitized = sanitizeDigits(input)
        _uiState.update { state ->
            val result = state.calculationResult
            val newMilestones = if (result != null) {
                CalculatorEngine.calculateSavingsMilestones(
                    result = result,
                    monthlySavings = digitsToLong(sanitized),
                    annualReturnPercent = state.selectedReturnOption.annualRatePercent
                )
            } else {
                emptyList()
            }
            state.copy(
                monthlySavingsDigits = sanitized,
                milestones = newMilestones
            )
        }
    }

    fun applySavingsPercentageOfSalary(percent: Int) {
        val state = _uiState.value
        val totalSalary = digitsToLong(state.husbandSalaryDigits) + digitsToLong(state.wifeSalaryDigits)
        if (totalSalary <= 0L) return
        val amount = (totalSalary * percent) / 100L
        onMonthlySavingsChange(amount.toString())
    }

    fun onSelectReturnOption(option: SavingsReturnOption) {
        _uiState.update { state ->
            val result = state.calculationResult
            val newMilestones = if (result != null) {
                CalculatorEngine.calculateSavingsMilestones(
                    result = result,
                    monthlySavings = digitsToLong(state.monthlySavingsDigits),
                    annualReturnPercent = option.annualRatePercent
                )
            } else {
                emptyList()
            }
            state.copy(
                selectedReturnOption = option,
                milestones = newMilestones
            )
        }
    }

    fun onSelectMilestone(milestoneId: String) {
        _uiState.update { it.copy(selectedMilestoneId = milestoneId) }
    }

    fun saveCurrentSimulation(customTitle: String) {
        val state = _uiState.value
        val result = state.calculationResult ?: return
        val trimmedTitle = customTitle.trim().ifEmpty {
            val formatter = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("in", "ID"))
            "Rencana ${result.childOption.label} • ${formatter.format(Date())}"
        }

        val record = SimulationRecord(
            title = trimmedTitle,
            husbandSalary = result.husbandSalary,
            wifeSalary = result.wifeSalary,
            childOptionName = result.childOption.name,
            cityTierName = result.cityTier.name,
            monthlySavings = digitsToLong(state.monthlySavingsDigits),
            returnOptionName = state.selectedReturnOption.name,
            monthlyChildExpense = result.estimatedMonthlyChildExpense,
            totalAllChildrenCost = result.totalCostAllChildren,
            expenseRatio = result.expenseToSalaryRatio,
            idealChildCount = result.idealChildCount
        )

        viewModelScope.launch {
            repository.saveSimulation(record)
            _uiState.update {
                it.copy(snackbarMessage = "Simulasi \"$trimmedTitle\" berhasil disimpan di perangkat.")
            }
        }
    }

    fun loadSimulation(record: SimulationRecord) {
        val childOption = ChildCountOption.entries.firstOrNull { it.name == record.childOptionName }
            ?: ChildCountOption.TWO
        val cityTier = CityTier.entries.firstOrNull { it.name == record.cityTierName }
            ?: CityTier.MENENGAH
        val returnOption = SavingsReturnOption.entries.firstOrNull { it.name == record.returnOptionName }
            ?: SavingsReturnOption.PLAIN

        val result = CalculatorEngine.calculatePlan(
            husbandSalary = record.husbandSalary,
            wifeSalary = record.wifeSalary,
            childOption = childOption,
            cityTier = cityTier
        )
        val savingsDigits = if (record.monthlySavings > 0L) record.monthlySavings.toString() else ""
        val milestones = CalculatorEngine.calculateSavingsMilestones(
            result = result,
            monthlySavings = record.monthlySavings,
            annualReturnPercent = returnOption.annualRatePercent
        )

        _uiState.update {
            it.copy(
                currentDestination = AppDestination.PLANNER,
                husbandSalaryDigits = if (record.husbandSalary > 0L) record.husbandSalary.toString() else "",
                wifeSalaryDigits = if (record.wifeSalary > 0L) record.wifeSalary.toString() else "",
                selectedChildOption = childOption,
                selectedCityTier = cityTier,
                monthlySavingsDigits = savingsDigits,
                selectedReturnOption = returnOption,
                calculationResult = result,
                isResultStale = false,
                milestones = milestones,
                validationError = null,
                snackbarMessage = "Simulasi \"${record.title}\" dimuat."
            )
        }
    }

    fun deleteSimulation(id: Long) {
        viewModelScope.launch {
            repository.deleteSimulation(id)
            _uiState.update { it.copy(snackbarMessage = "Riwayat simulasi dihapus.") }
        }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }
}

class PlannerViewModelFactory(
    private val repository: SimulationRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PlannerViewModel::class.java)) {
            return PlannerViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
