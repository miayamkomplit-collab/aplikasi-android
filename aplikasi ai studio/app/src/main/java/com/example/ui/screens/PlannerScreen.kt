package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.domain.ChildCountOption
import com.example.domain.ChildPhaseType
import com.example.domain.CityTier
import com.example.domain.SavingsReturnOption
import com.example.ui.PlannerUiState
import com.example.ui.components.CalculatePlanButtonSection
import com.example.ui.components.ChildCountSelectorCard
import com.example.ui.components.CityTierSelectorCard
import com.example.ui.components.PhaseBreakdownAccordionSection
import com.example.ui.components.PlannerHeaderCard
import com.example.ui.components.PovertyChainAdviceCard
import com.example.ui.components.SalaryInputCard
import com.example.ui.components.SalaryVsExpenseSummaryCard
import com.example.ui.components.SavingsTimelineSection
import com.example.ui.theme.WarmPeach
import kotlinx.coroutines.launch

@Composable
fun PlannerScreen(
    uiState: PlannerUiState,
    onHusbandSalaryChange: (String) -> Unit,
    onWifeSalaryChange: (String) -> Unit,
    onSelectChildOption: (ChildCountOption) -> Unit,
    onSelectCityTier: (CityTier) -> Unit,
    onCalculateClick: () -> Unit,
    onTogglePhase: (ChildPhaseType) -> Unit,
    onMonthlySavingsChange: (String) -> Unit,
    onApplySavingsPercentage: (Int) -> Unit,
    onSelectReturnOption: (SavingsReturnOption) -> Unit,
    onSelectMilestone: (String) -> Unit,
    onSaveSimulation: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    var showSaveDialog by remember { mutableStateOf(false) }
    var saveTitleInput by remember { mutableStateOf("") }

    // Scroll gently to the calculation result when it first appears
    var previousHadResult by remember { mutableStateOf(uiState.calculationResult != null) }
    LaunchedEffect(uiState.calculationResult) {
        val hasResultNow = uiState.calculationResult != null
        if (hasResultNow && !previousHadResult) {
            coroutineScope.launch {
                listState.animateScrollToItem(5)
            }
        }
        previousHadResult = hasResultNow
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(key = "header") {
                PlannerHeaderCard()
            }

            item(key = "salary_inputs") {
                SalaryInputCard(
                    husbandSalaryDigits = uiState.husbandSalaryDigits,
                    wifeSalaryDigits = uiState.wifeSalaryDigits,
                    onHusbandSalaryChange = onHusbandSalaryChange,
                    onWifeSalaryChange = onWifeSalaryChange
                )
            }

            item(key = "child_selector") {
                ChildCountSelectorCard(
                    selectedOption = uiState.selectedChildOption,
                    onSelectOption = onSelectChildOption
                )
            }

            item(key = "city_selector") {
                CityTierSelectorCard(
                    selectedTier = uiState.selectedCityTier,
                    onSelectTier = onSelectCityTier
                )
            }

            item(key = "calculate_cta") {
                CalculatePlanButtonSection(
                    validationError = uiState.validationError,
                    isResultStale = uiState.isResultStale,
                    onCalculateClick = onCalculateClick
                )
            }

            item(key = "result_dashboard") {
                val result = uiState.calculationResult
                AnimatedVisibility(
                    visible = result != null,
                    enter = fadeIn() + expandVertically(
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
                    ),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    if (result != null) {
                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            SalaryVsExpenseSummaryCard(
                                result = result,
                                onSaveClick = {
                                    saveTitleInput = ""
                                    showSaveDialog = true
                                }
                            )

                            PovertyChainAdviceCard(visible = result.showPovertyChainWarning)

                            SavingsTimelineSection(
                                result = result,
                                monthlySavingsDigits = uiState.monthlySavingsDigits,
                                selectedReturnOption = uiState.selectedReturnOption,
                                milestones = uiState.milestones,
                                selectedMilestoneId = uiState.selectedMilestoneId,
                                onMonthlySavingsChange = onMonthlySavingsChange,
                                onApplyPercentage = onApplySavingsPercentage,
                                onSelectReturnOption = onSelectReturnOption,
                                onSelectMilestone = onSelectMilestone
                            )

                            PhaseBreakdownAccordionSection(
                                result = result,
                                expandedPhases = uiState.expandedPhases,
                                onTogglePhase = onTogglePhase
                            )

                            Spacer(modifier = Modifier.height(12.dp))
                        }
                    }
                }
            }
        }
    }

    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            shape = RoundedCornerShape(24.dp),
            title = {
                Text(
                    text = "Simpan Simulasi",
                    style = MaterialTheme.typography.headlineSmall
                )
            },
            text = {
                Column {
                    Text(
                        text = "Beri nama skenario agar mudah dibandingkan di tab Riwayat (opsional).",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = saveTitleInput,
                        onValueChange = { saveTitleInput = it },
                        label = { Text("Nama Rencana") },
                        placeholder = { Text("Contoh: Rencana 2 Anak Jakarta") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("save_title_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveSimulation(saveTitleInput)
                        showSaveDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = WarmPeach),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.testTag("confirm_save_button")
                ) {
                    Text("Simpan")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }
}
