package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.domain.EducationalMilestone
import com.example.domain.MilestoneStatus
import com.example.domain.PlanCalculationResult
import com.example.domain.SavingsReturnOption
import com.example.ui.theme.DeepAmberText
import com.example.ui.theme.DeepCoralText
import com.example.ui.theme.DeepSage
import com.example.ui.theme.DeepSky
import com.example.ui.theme.PastelButter
import com.example.ui.theme.PastelButterBorder
import com.example.ui.theme.PastelSage
import com.example.ui.theme.PastelSageBorder
import com.example.ui.theme.PastelSky
import com.example.ui.theme.PastelSkyBorder
import com.example.ui.theme.SoftPeachContainer
import com.example.ui.theme.WarmPeach
import com.example.ui.util.ThousandSeparatorVisualTransformation
import com.example.ui.util.formatRupiah
import com.example.ui.util.formatRupiahCompact

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SavingsTimelineSection(
    result: PlanCalculationResult,
    monthlySavingsDigits: String,
    selectedReturnOption: SavingsReturnOption,
    milestones: List<EducationalMilestone>,
    selectedMilestoneId: String,
    onMonthlySavingsChange: (String) -> Unit,
    onApplyPercentage: (Int) -> Unit,
    onSelectReturnOption: (SavingsReturnOption) -> Unit,
    onSelectMilestone: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(PastelSky),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Savings,
                        contentDescription = "Ikon Target Tabungan",
                        tint = DeepSky,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Kalkulator Target Tabungan",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Timeline pencapaian dana pendidikan ${result.childOption.label} (${formatRupiahCompact(result.totalCostAllChildren)})",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = monthlySavingsDigits,
                onValueChange = onMonthlySavingsChange,
                label = { Text("Tabungan Saat Ini per Bulan (Rp)", style = MaterialTheme.typography.bodyMedium) },
                placeholder = { Text("Contoh: 2.500.000", style = MaterialTheme.typography.bodyMedium) },
                prefix = {
                    Text(
                        text = "Rp ",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                visualTransformation = ThousandSeparatorVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = DeepSky,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    focusedLabelColor = DeepSky,
                    focusedContainerColor = MaterialTheme.colorScheme.background,
                    unfocusedContainerColor = MaterialTheme.colorScheme.background
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("monthly_savings_input")
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Pilih cepat dari total gaji:",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(10, 20, 30, 40).forEach { pct ->
                    FilterChip(
                        selected = false,
                        onClick = { onApplyPercentage(pct) },
                        label = {
                            Text(
                                text = "$pct% Gaji",
                                style = MaterialTheme.typography.labelMedium
                            )
                        },
                        shape = RoundedCornerShape(50),
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = PastelSage.copy(alpha = 0.65f),
                            labelColor = DeepSage
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = false,
                            borderColor = PastelSageBorder
                        ),
                        modifier = Modifier.testTag("savings_pct_$pct")
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Asumsi imbal hasil tabungan / investasi per tahun:",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SavingsReturnOption.entries.forEach { option ->
                    val selected = option == selectedReturnOption
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectReturnOption(option) },
                        leadingIcon = if (selected) {
                            {
                                Icon(
                                    imageVector = Icons.Rounded.TrendingUp,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        } else null,
                        label = {
                            Text(
                                text = option.label,
                                style = MaterialTheme.typography.labelMedium
                            )
                        },
                        shape = RoundedCornerShape(50),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PastelSky,
                            selectedLabelColor = DeepSky,
                            selectedLeadingIconColor = DeepSky
                        ),
                        modifier = Modifier.testTag("return_rate_${option.name}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Timeline Interaktif Pencapaian Pendidikan",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Ketuk setiap tonggak pendidikan untuk melihat rincian waktu dan saran tabungan.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(14.dp))

            Column {
                milestones.forEachIndexed { index, milestone ->
                    TimelineMilestoneItem(
                        milestone = milestone,
                        isSelected = milestone.id == selectedMilestoneId,
                        isLast = index == milestones.lastIndex,
                        onClick = { onSelectMilestone(milestone.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun TimelineMilestoneItem(
    milestone: EducationalMilestone,
    isSelected: Boolean,
    isLast: Boolean,
    onClick: () -> Unit
) {
    val nodeBg = when (milestone.status) {
        MilestoneStatus.ON_TRACK -> PastelSage
        MilestoneStatus.NEEDS_BOOST -> PastelButter
        MilestoneStatus.NO_SAVINGS -> SoftPeachContainer
    }
    val nodeContent = when (milestone.status) {
        MilestoneStatus.ON_TRACK -> DeepSage
        MilestoneStatus.NEEDS_BOOST -> DeepAmberText
        MilestoneStatus.NO_SAVINGS -> DeepCoralText
    }
    val lineColor = when (milestone.status) {
        MilestoneStatus.ON_TRACK -> PastelSageBorder
        MilestoneStatus.NEEDS_BOOST -> PastelButterBorder
        MilestoneStatus.NO_SAVINGS -> WarmPeach.copy(alpha = 0.45f)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
    ) {
        // Left Timeline Spine & Node
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(40.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(nodeBg),
                contentAlignment = Alignment.Center
            ) {
                if (milestone.status == MilestoneStatus.ON_TRACK) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "Tepat Waktu",
                        tint = nodeContent,
                        modifier = Modifier.size(18.dp)
                    )
                } else {
                    Text(
                        text = "${milestone.stepNumber}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = nodeContent
                    )
                }
            }

            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .weight(1f)
                        .fillMaxHeight()
                        .background(lineColor)
                )
            }
        }

        Spacer(modifier = Modifier.width(10.dp))

        // Right Interactive Milestone Card
        Surface(
            modifier = Modifier
                .weight(1f)
                .padding(bottom = if (isLast) 0.dp else 12.dp)
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(18.dp))
                .clickable(onClick = onClick)
                .testTag("milestone_node_${milestone.id}"),
            shape = RoundedCornerShape(18.dp),
            color = if (isSelected) PastelSky.copy(alpha = 0.55f) else MaterialTheme.colorScheme.background,
            border = BorderStroke(
                width = if (isSelected) 1.8.dp else 1.dp,
                color = if (isSelected) DeepSky.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline
            )
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = milestone.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f).padding(end = 8.dp)
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = nodeBg
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = nodeContent,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = milestone.yearsToReachText,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = nodeContent
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Target Kumulatif: ${formatRupiah(milestone.cumulativeTarget)}",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = DeepSky
                )

                AnimatedVisibility(
                    visible = isSelected,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = milestone.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        val ageLabel = if (milestone.targetAgeYears % 1.0 == 0.0) {
                            "${milestone.targetAgeYears.toInt()} tahun"
                        } else {
                            "${milestone.targetAgeYears} tahun"
                        }
                        Text(
                            text = "Patokan jenjang dimulai/selesai: ±$ageLabel",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        val statusText = when (milestone.status) {
                            MilestoneStatus.ON_TRACK -> "Laju tabungan Anda saat ini sudah tepat waktu sebelum jenjang ini tercapai."
                            MilestoneStatus.NEEDS_BOOST -> "Agar tercapai dalam $ageLabel, disarankan menabung ${formatRupiah(milestone.recommendedMonthlySavings)} / bulan."
                            MilestoneStatus.NO_SAVINGS -> "Masukkan nominal tabungan bulanan untuk melihat estimasi waktu pencapaian."
                        }
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = nodeContent
                        )
                    }
                }
            }
        }
    }
}
