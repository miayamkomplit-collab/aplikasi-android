package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Recommend
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.ChildPhaseType
import com.example.domain.PhaseBreakdown
import com.example.domain.PlanCalculationResult
import com.example.ui.theme.DeepAmberText
import com.example.ui.theme.DeepCoralText
import com.example.ui.theme.DeepLavender
import com.example.ui.theme.DeepSage
import com.example.ui.theme.DeepSky
import com.example.ui.theme.PastelButter
import com.example.ui.theme.PastelButterBorder
import com.example.ui.theme.PastelLavender
import com.example.ui.theme.PastelSage
import com.example.ui.theme.PastelSageBorder
import com.example.ui.theme.PastelSky
import com.example.ui.theme.SoftPeachContainer
import com.example.ui.theme.WarmPeach
import com.example.ui.util.formatRupiah
import com.example.ui.util.formatRupiahCompact
import kotlin.math.roundToInt

@Composable
fun SalaryVsExpenseSummaryCard(
    result: PlanCalculationResult,
    onSaveClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val clampedProgress by animateFloatAsState(
        targetValue = result.expenseToSalaryRatio.coerceIn(0f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "expense_ratio_progress"
    )
    val percentage = (result.expenseToSalaryRatio * 100f).roundToInt()

    val barColor = when {
        result.expenseToSalaryRatio > 0.70f -> WarmPeach
        result.expenseToSalaryRatio > 0.50f -> Color(0xFFE7A93B)
        else -> Color(0xFF5FB48D)
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Ringkasan Finansial",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                FilledTonalButton(
                    onClick = onSaveClick,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = PastelSage,
                        contentColor = DeepSage
                    ),
                    modifier = Modifier.testTag("save_simulation_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.BookmarkAdd,
                        contentDescription = "Simpan Simulasi",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Simpan", style = MaterialTheme.typography.labelLarge)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricTile(
                    title = "Gaji Gabungan / Bln",
                    value = formatRupiah(result.totalCombinedSalary),
                    containerColor = PastelSage,
                    contentColor = DeepSage,
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    title = "Beban ${result.childOption.label} / Bln",
                    value = formatRupiah(result.estimatedMonthlyChildExpense),
                    containerColor = if (result.expenseToSalaryRatio > 0.70f) SoftPeachContainer else PastelSky,
                    contentColor = if (result.expenseToSalaryRatio > 0.70f) DeepCoralText else DeepSky,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Rasio Beban Biaya Anak terhadap Gaji",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "$percentage%",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (result.expenseToSalaryRatio > 0.70f) DeepCoralText else DeepSage
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp)
                    .clip(RoundedCornerShape(50))
                    .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(clampedProgress)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(50))
                        .background(barColor)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = when {
                    result.expenseToSalaryRatio <= 0.50f -> "Alokasi sangat sehat — masih tersisa ruang lega untuk tabungan keluarga & dana darurat."
                    result.expenseToSalaryRatio <= 0.70f -> "Cukup terjaga — perlu disiplin anggaran bulanan agar tabungan tetap aman."
                    else -> "Beban biaya melebihi 70% gaji — perlu strategi tabungan atau penyesuaian rencana secara bijak."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Ideal Child Count Recommendation Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = PastelSky.copy(alpha = 0.75f),
                border = BorderStroke(1.dp, DeepSky.copy(alpha = 0.18f))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Recommend,
                        contentDescription = "Rekomendasi Jumlah Anak Ideal",
                        tint = DeepSky,
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Rekomendasi Jumlah Anak Ideal",
                            style = MaterialTheme.typography.labelMedium,
                            color = DeepSky
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = result.idealRecommendationTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = result.idealRecommendationSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricTile(
    title: String,
    value: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = containerColor.copy(alpha = 0.8f)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = contentColor.copy(alpha = 0.85f)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = contentColor
            )
        }
    }
}

@Composable
fun PovertyChainAdviceCard(
    visible: Boolean,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + expandVertically(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)),
        exit = fadeOut() + shrinkVertically()
    ) {
        Card(
            modifier = modifier
                .fillMaxWidth()
                .testTag("poverty_chain_advice_card"),
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = PastelButter),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            border = BorderStroke(1.5.dp, PastelButterBorder)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = SoftPeachContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Favorite,
                                contentDescription = null,
                                tint = WarmPeach,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Pesan Hangat & Nasihat Keluarga",
                                style = MaterialTheme.typography.labelMedium,
                                color = DeepCoralText
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                FamilyUmbrellaIllustration(
                    modifier = Modifier.size(124.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Mari rencanakan masa depan anak, selamatkan anak kita dari rantai kemiskinan. Kasih sayang adalah fondasi utama, dan perencanaan finansial yang matang adalah wujud cinta nyata agar anak tumbuh sehat, berpendidikan tinggi, dan bahagia.",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = DeepAmberText
                )
            }
        }
    }
}

@Composable
fun PhaseBreakdownAccordionSection(
    result: PlanCalculationResult,
    expandedPhases: Set<ChildPhaseType>,
    onTogglePhase: (ChildPhaseType) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column {
            Text(
                text = "Rincian Biaya Lengkap per 1 Anak",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Otomatis disesuaikan kategori ${result.cityTier.title} (${result.cityTier.multiplier}x). Ketuk tiap fase untuk melihat detail.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        result.phaseBreakdowns.forEach { phase ->
            PhaseAccordionCard(
                phase = phase,
                isExpanded = phase.phaseType in expandedPhases,
                onClick = { onTogglePhase(phase.phaseType) }
            )
        }

        GrandTotalSummaryCard(result = result)
    }
}

@Composable
private fun PhaseAccordionCard(
    phase: PhaseBreakdown,
    isExpanded: Boolean,
    onClick: () -> Unit
) {
    val accentBg = when (phase.phaseType) {
        ChildPhaseType.PREGNANCY -> SoftPeachContainer.copy(alpha = 0.65f)
        ChildPhaseType.BIRTH_AND_BABY -> PastelSky.copy(alpha = 0.75f)
        ChildPhaseType.SCHOOL -> PastelSage.copy(alpha = 0.75f)
        ChildPhaseType.UNIVERSITY -> PastelLavender.copy(alpha = 0.8f)
    }
    val accentText = when (phase.phaseType) {
        ChildPhaseType.PREGNANCY -> DeepCoralText
        ChildPhaseType.BIRTH_AND_BABY -> DeepSky
        ChildPhaseType.SCHOOL -> DeepSage
        ChildPhaseType.UNIVERSITY -> DeepLavender
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("phase_card_${phase.phaseType.name}"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clickable(onClick = onClick)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PhaseIllustration(
                    phaseType = phase.phaseType,
                    modifier = Modifier.size(58.dp)
                )

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = accentBg
                    ) {
                        Text(
                            text = "Fase ${phase.phaseType.phaseNumber} • ${phase.phaseType.durationLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = accentText,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = phase.phaseType.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = formatRupiah(phase.totalPerChild),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = accentText
                    )
                }

                Icon(
                    imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (isExpanded) "Tutup rincian" else "Buka rincian",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(26.dp)
                )
            }

            AnimatedVisibility(
                visible = isExpanded,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.background.copy(alpha = 0.7f))
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    phase.items.forEachIndexed { index, item ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                                Text(
                                    text = item.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = item.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = formatRupiah(item.amount),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        if (index < phase.items.lastIndex) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GrandTotalSummaryCard(result: PlanCalculationResult) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = PastelSage,
        border = BorderStroke(1.5.dp, PastelSageBorder),
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.VolunteerActivism,
                    contentDescription = null,
                    tint = DeepSage,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Total Keseluruhan Biaya (Hamil – Lulus Kuliah)",
                    style = MaterialTheme.typography.titleMedium,
                    color = DeepSage
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Total Biaya 1 Anak",
                    style = MaterialTheme.typography.bodyMedium,
                    color = DeepSage
                )
                Text(
                    text = formatRupiah(result.totalCostOneChild),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = DeepSage
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = PastelSageBorder)
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Total Untuk ${result.childOption.label}",
                        style = MaterialTheme.typography.titleSmall,
                        color = DeepSage
                    )
                    Text(
                        text = "${result.childOption.count}x biaya 1 anak (${formatRupiahCompact(result.totalCostAllChildren)})",
                        style = MaterialTheme.typography.bodySmall,
                        color = DeepSage.copy(alpha = 0.8f)
                    )
                }
                Text(
                    text = formatRupiah(result.totalCostAllChildren),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = DeepSage
                )
            }
        }
    }
}
