package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PhoneInTalk
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.TipsAndUpdates
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.PsaPricingConfig
import com.example.ui.theme.AmberDelay
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.PsaCyanGlow
import com.example.ui.theme.PsaCyanPrimary
import com.example.ui.theme.PurpleNeon
import com.example.ui.theme.SlateBackground
import com.example.ui.theme.SlateCard
import com.example.ui.theme.SlateCardBorder
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.BusinessPresentationEngine
import com.example.util.CareerRankId
import com.example.util.PsaCountryConfig
import com.example.util.PsaCountryRegistry
import com.example.util.RealisticFunnelProjection
import com.example.util.ScalableGoalTier
import com.example.util.WeeklyPlanMode
import com.example.util.WeeklyProspectingPlanState
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DailyHoursSelectorBlock(
    planState: WeeklyProspectingPlanState,
    onPlanStateChange: (WeeklyProspectingPlanState) -> Unit,
    showSyncButton: Boolean = true,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Default.Schedule,
                    contentDescription = "Horas diarias dedicadas",
                    tint = PsaCyanGlow,
                    modifier = Modifier.size(17.dp)
                )
                Column {
                    Text(
                        text = "Horas reales por día",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp
                    )
                    Text(
                        text = "${planState.dailyHours}h/día × ${planState.activeDaysPerWeek} días = ${planState.dailyHours * planState.activeDaysPerWeek}h/sem",
                        color = TextMuted,
                        fontSize = 10.5.sp
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = {
                        val next = (planState.dailyHours - 1).coerceAtLeast(1)
                        onPlanStateChange(
                            planState.copy(
                                dailyHours = next,
                                mode = if (next >= 6) WeeklyPlanMode.FULL_TIME else WeeklyPlanMode.HALF_TIME
                            )
                        )
                    },
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = SlateBackground,
                        contentColor = TextPrimary
                    ),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("hours_dec_btn")
                ) {
                    Icon(Icons.Default.Remove, contentDescription = "Menos horas diarias", modifier = Modifier.size(18.dp))
                }
                Text(
                    text = "${planState.dailyHours}h",
                    color = PsaCyanGlow,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .testTag("hours_val_text")
                )
                IconButton(
                    onClick = {
                        val next = (planState.dailyHours + 1).coerceAtMost(10)
                        onPlanStateChange(
                            planState.copy(
                                dailyHours = next,
                                mode = if (next >= 6) WeeklyPlanMode.FULL_TIME else WeeklyPlanMode.HALF_TIME
                            )
                        )
                    },
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = PsaCyanPrimary.copy(alpha = 0.2f),
                        contentColor = PsaCyanGlow
                    ),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("hours_inc_btn")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Más horas diarias", modifier = Modifier.size(18.dp))
                }
            }
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(2, 4, 6, 8).forEach { hrs ->
                val selected = planState.dailyHours == hrs
                FilterChip(
                    selected = selected,
                    onClick = {
                        onPlanStateChange(
                            planState.copy(
                                dailyHours = hrs,
                                mode = if (hrs >= 6) WeeklyPlanMode.FULL_TIME else WeeklyPlanMode.HALF_TIME
                            )
                        )
                    },
                    label = {
                        Text(
                            text = "${hrs}h/día",
                            fontSize = 11.5.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PsaCyanPrimary.copy(alpha = 0.24f),
                        selectedLabelColor = PsaCyanGlow
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("hours_preset_$hrs")
                )
            }
        }

        if (showSyncButton) {
            OutlinedButton(
                onClick = { onPlanStateChange(planState.withRealisticGoalsForHours(planState.dailyHours)) },
                border = BorderStroke(1.dp, PsaCyanPrimary.copy(alpha = 0.55f)),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("btn_sync_goals_to_hours")
            ) {
                Icon(Icons.Default.Sync, contentDescription = null, tint = PsaCyanGlow, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Ajustar metas semanales al ritmo realista de ${planState.dailyHours}h/día",
                    color = PsaCyanGlow,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun RealisticFunnelCard(
    funnel: RealisticFunnelProjection,
    activeCountry: PsaCountryConfig,
    planState: WeeklyProspectingPlanState,
    modifier: Modifier = Modifier
) {
    val currencyFormat = remember(activeCountry.code) {
        PsaCountryRegistry.currencyNumberFormat(activeCountry)
    }

    Surface(
        color = SlateBackground,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.5.dp, PsaCyanPrimary.copy(alpha = 0.55f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("realistic_funnel_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.PhoneInTalk,
                    contentDescription = "Embudo realista de llamadas y visitas",
                    tint = PsaCyanGlow,
                    modifier = Modifier.size(18.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Embudo Realista (30 → 10 → 5 → 2)",
                        color = PsaCyanGlow,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp
                    )
                    Text(
                        text = "De 30 contactos: 10 atienden, 5 aceptan visita y 2 compran • ${funnel.demoDurationLabel}",
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                }
            }

            FunnelStepBar(
                stepLabel = "1. Contactos / llamadas diarias",
                valueLabel = "${funnel.goalDailyContactsNeeded}/día (${funnel.goalWeeklyContactsNeeded}/sem)",
                fraction = 1.0f,
                accent = PsaCyanGlow,
                tag = "funnel_daily_contacts_val"
            )
            FunnelStepBar(
                stepLabel = "2. Te atienden (~33%)",
                valueLabel = "~${String.format(Locale.US, "%.1f", funnel.goalDailyAnsweredExpected)}/día (${funnel.goalWeeklyAnsweredNeeded}/sem)",
                fraction = 0.66f,
                accent = PurpleNeon,
                tag = "funnel_daily_answered_val"
            )
            FunnelStepBar(
                stepLabel = "3. Visitas / demos (90–120 min c/u)",
                valueLabel = "${funnel.goalWeeklyVisitsNeeded}/sem (~${String.format(Locale.US, "%.1f", funnel.goalDailyVisitsExpected)}/día)",
                fraction = 0.44f,
                accent = AmberDelay,
                tag = "funnel_weekly_visits_val"
            )
            FunnelStepBar(
                stepLabel = "4. Ventas reales esperadas (40% de visitas)",
                valueLabel = "${funnel.goalWeeklyCloses}/sem • ${funnel.dailyHours}h rinde ~${funnel.capacityWeeklyCloses}/sem (${funnel.capacityMonthlyCloses}/mes)",
                fraction = 0.28f,
                accent = EmeraldSuccess,
                tag = "funnel_weekly_closes_val"
            )

            Surface(
                color = EmeraldSuccess.copy(alpha = 0.11f),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, EmeraldSuccess.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = "Ganancia realista con tus ${funnel.dailyHours}h/día (${funnel.activeDaysPerWeek} días/sem • ${funnel.capacityMonthlyCloses} ventas/mes):",
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                    Text(
                        text = "${currencyFormat.format(funnel.realisticMonthlyTotalWithRankBonus)}/mes  •  ${currencyFormat.format(funnel.realisticAnnualTotalWithRankBonus)}/año",
                        color = EmeraldSuccess,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.5.sp,
                        modifier = Modifier.testTag("hourly_realistic_income")
                    )
                    Text(
                        text = "Incluye venta directa + bono categoría ${planState.targetRank.code.uppercase(Locale.ROOT)} (${currencyFormat.format(funnel.realisticMonthlyPersonalIncome)} solo por ventas directas).",
                        color = TextMuted,
                        fontSize = 10.5.sp
                    )
                }
            }

            val alertAccent = if (funnel.isGoalAlignedWithHours) EmeraldSuccess else AmberDelay
            Surface(
                color = alertAccent.copy(alpha = 0.11f),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, alertAccent.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("hours_realism_alert")
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!funnel.isGoalAlignedWithHours) {
                        Icon(
                            imageVector = Icons.Default.WarningAmber,
                            contentDescription = null,
                            tint = AmberDelay,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(
                        text = funnel.hoursGapNote,
                        color = TextPrimary,
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun FunnelStepBar(
    stepLabel: String,
    valueLabel: String,
    fraction: Float,
    accent: Color,
    tag: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stepLabel,
                color = TextSecondary,
                fontSize = 11.sp,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = valueLabel,
                color = accent,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                modifier = Modifier.testTag(tag)
            )
        }
        LinearProgressIndicator(
            progress = { fraction.coerceIn(0f, 1f) },
            color = accent,
            trackColor = SlateCard,
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DailyStudyChecklistCard(
    planState: WeeklyProspectingPlanState,
    onPlanStateChange: (WeeklyProspectingPlanState) -> Unit,
    modifier: Modifier = Modifier
) {
    val completed = planState.studyChecklistCompletedCount
    val todayKey = remember { WeeklyProspectingPlanState.todayDateKey() }

    Surface(
        color = SlateBackground,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, AmberDelay.copy(alpha = 0.5f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("daily_study_checklist_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.MenuBook,
                        contentDescription = "Estudio y práctica diaria",
                        tint = AmberDelay,
                        modifier = Modifier.size(18.dp)
                    )
                    Column {
                        Text(
                            text = "Estudio y Práctica Diaria",
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Text(
                            text = "Sostiene el 40% de cierre: purificadores + demos + llamadas",
                            color = TextSecondary,
                            fontSize = 10.5.sp
                        )
                    }
                }
                Surface(
                    color = if (completed == 3) EmeraldSuccess.copy(alpha = 0.2f) else AmberDelay.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "$completed/3 hoy",
                        color = if (completed == 3) EmeraldSuccess else AmberDelay,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        modifier = Modifier
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .testTag("study_checklist_progress_badge")
                    )
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(20, 30, 45, 60).forEach { mins ->
                    val selected = planState.dailyStudyMinutes == mins
                    FilterChip(
                        selected = selected,
                        onClick = {
                            onPlanStateChange(planState.copy(dailyStudyMinutes = mins))
                        },
                        label = {
                            Text(
                                text = "${mins}m/día",
                                fontSize = 11.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AmberDelay.copy(alpha = 0.22f),
                            selectedLabelColor = AmberDelay
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("study_mins_$mins")
                    )
                }
            }

            LinearProgressIndicator(
                progress = { completed / 3f },
                color = if (completed == 3) EmeraldSuccess else AmberDelay,
                trackColor = SlateCard,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
            )

            StudyCheckRow(
                label = "Estudiar purificadores, beneficios y modelos (${(planState.dailyStudyMinutes / 3).coerceAtLeast(5)} min)",
                checked = planState.studiedPurifiersToday,
                tag = "check_study_purifiers",
                onToggle = {
                    onPlanStateChange(
                        planState.copy(
                            studiedPurifiersToday = !planState.studiedPurifiersToday,
                            studyChecklistDateKey = todayKey
                        )
                    )
                }
            )
            StudyCheckRow(
                label = "Practicar demostración en mesada y agua de pozo",
                checked = planState.practicedDemoToday,
                tag = "check_practice_demo",
                onToggle = {
                    onPlanStateChange(
                        planState.copy(
                            practicedDemoToday = !planState.practicedDemoToday,
                            studyChecklistDateKey = todayKey
                        )
                    )
                }
            )
            StudyCheckRow(
                label = "Practicar llamadas telefónicas y manejo de objeciones",
                checked = planState.practicedCallsToday,
                tag = "check_practice_calls",
                onToggle = {
                    onPlanStateChange(
                        planState.copy(
                            practicedCallsToday = !planState.practicedCallsToday,
                            studyChecklistDateKey = todayKey
                        )
                    )
                }
            )
        }
    }
}

@Composable
private fun StudyCheckRow(
    label: String,
    checked: Boolean,
    tag: String,
    onToggle: () -> Unit
) {
    Surface(
        color = if (checked) EmeraldSuccess.copy(alpha = 0.12f) else SlateCard,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, if (checked) EmeraldSuccess.copy(alpha = 0.5f) else SlateCardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onToggle)
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = if (checked) Icons.Default.CheckBox else Icons.Default.CheckBoxOutlineBlank,
                contentDescription = label,
                tint = if (checked) EmeraldSuccess else TextSecondary,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = label,
                color = if (checked) TextPrimary else TextSecondary,
                fontSize = 11.5.sp,
                fontWeight = if (checked) FontWeight.SemiBold else FontWeight.Normal,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CategoryRoadmapCard(
    pricingConfig: PsaPricingConfig,
    activeCountry: PsaCountryConfig,
    planState: WeeklyProspectingPlanState,
    onPlanStateChange: (WeeklyProspectingPlanState) -> Unit,
    modifier: Modifier = Modifier
) {
    val currencyFormat = remember(activeCountry.code) {
        PsaCountryRegistry.currencyNumberFormat(activeCountry)
    }
    val ascensionPlan = remember(pricingConfig, activeCountry, planState) {
        BusinessPresentationEngine.calculateCategoryAscensionPlan(
            pricingConfig = pricingConfig,
            activeCountry = activeCountry,
            planState = planState
        )
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = SlateCard),
        border = BorderStroke(1.5.dp, PurpleNeon.copy(alpha = 0.55f)),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("career_roadmap_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.RocketLaunch,
                    contentDescription = "Roadmap de Ascenso PSA",
                    tint = PurpleNeon,
                    modifier = Modifier.size(20.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Roadmap de Ascenso PSA",
                        color = TextPrimary,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp
                    )
                    Text(
                        text = "Calculado con embudo 30 contactos → 2 ventas y demos de 90–120 min",
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                }
            }

            // Escalera visual de niveles PSA + Barra de avance
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    CareerRankId.entries.forEach { rank ->
                        val isCurrent = rank == ascensionPlan.currentRank
                        val isTarget = rank == ascensionPlan.targetRank
                        val isPassed = rank.ordinal <= ascensionPlan.currentRank.ordinal
                        val badgeColor = when {
                            isTarget -> PurpleNeon
                            isCurrent -> EmeraldSuccess
                            isPassed -> PsaCyanGlow
                            else -> TextMuted
                        }
                        Surface(
                            color = badgeColor.copy(alpha = if (isCurrent || isTarget) 0.22f else 0.08f),
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(
                                width = if (isCurrent || isTarget) 1.dp else 0.5.dp,
                                color = badgeColor.copy(alpha = if (isCurrent || isTarget) 0.8f else 0.35f)
                            )
                        ) {
                            Text(
                                text = rank.code.uppercase(),
                                color = badgeColor,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 10.sp,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                LinearProgressIndicator(
                    progress = { ascensionPlan.ladderProgressFraction },
                    color = EmeraldSuccess,
                    trackColor = SlateBackground,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .testTag("roadmap_progress_bar")
                )
            }

            Text(
                text = "Tu punto de partida actual:",
                color = TextSecondary,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                CareerRankId.entries.dropLast(1).forEach { rank ->
                    val selected = planState.currentRank == rank
                    FilterChip(
                        selected = selected,
                        onClick = {
                            val curIdx = CareerRankId.entries.indexOf(rank)
                            val tgtIdx = CareerRankId.entries.indexOf(planState.targetRank)
                            val nextTarget = if (tgtIdx <= curIdx) {
                                CareerRankId.entries[(curIdx + 1).coerceAtMost(CareerRankId.entries.lastIndex)]
                            } else planState.targetRank
                            onPlanStateChange(planState.copy(currentRank = rank, targetRank = nextTarget))
                        },
                        label = { Text("${rank.code} (${rank.title.take(14)})", fontSize = 10.5.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PsaCyanPrimary.copy(alpha = 0.24f),
                            selectedLabelColor = PsaCyanGlow
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("roadmap_current_rank_${rank.code}")
                    )
                }
            }

            Text(
                text = "Próximo nivel a alcanzar:",
                color = TextSecondary,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold
            )
            val curIndex = CareerRankId.entries.indexOf(planState.currentRank).coerceAtLeast(0)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                CareerRankId.entries.drop(curIndex + 1).forEach { rank ->
                    val selected = ascensionPlan.targetRank == rank
                    FilterChip(
                        selected = selected,
                        onClick = { onPlanStateChange(planState.copy(targetRank = rank)) },
                        label = { Text("${rank.code.uppercase()} • ${rank.title}", fontSize = 10.5.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PurpleNeon.copy(alpha = 0.24f),
                            selectedLabelColor = PurpleNeon
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("roadmap_target_rank_${rank.code}")
                    )
                }
            }

            Text(
                text = "Intensidad escalable:",
                color = TextSecondary,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                ScalableGoalTier.entries.forEach { tier ->
                    val selected = planState.scalableTier == tier
                    FilterChip(
                        selected = selected,
                        onClick = { onPlanStateChange(planState.copy(scalableTier = tier)) },
                        label = { Text("${tier.label} (${tier.subtitle})", fontSize = 10.5.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldSuccess.copy(alpha = 0.22f),
                            selectedLabelColor = EmeraldSuccess
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("roadmap_tier_${tier.name}")
                    )
                }
            }

            Surface(
                color = EmeraldSuccess.copy(alpha = 0.12f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, EmeraldSuccess.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("roadmap_ascension_eta")
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "De ${ascensionPlan.currentRank.code.uppercase()} a ${ascensionPlan.targetRank.code.uppercase()}: ~${ascensionPlan.estimatedMonths} ${if (ascensionPlan.estimatedMonths == 1) "mes" else "meses"} (~${ascensionPlan.estimatedWeeks} semanas)",
                        color = EmeraldSuccess,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.5.sp
                    )
                    Text(
                        text = "Ingreso mensual proyectado en ${ascensionPlan.targetRank.title}: ${currencyFormat.format(ascensionPlan.projectedMonthlyIncomeAtTarget)}/mes",
                        color = TextPrimary,
                        fontSize = 11.5.sp
                    )
                }
            }

            ascensionPlan.steps.forEach { step ->
                Surface(
                    color = SlateBackground,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, SlateCardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(step.title, color = PsaCyanGlow, fontWeight = FontWeight.Bold, fontSize = 11.5.sp)
                        Text(step.metricLine, color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                        Text(step.detail, color = TextMuted, fontSize = 10.5.sp, lineHeight = 14.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun DailyStudyTipCard(
    modifier: Modifier = Modifier
) {
    Surface(
        color = SlateBackground,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, AmberDelay.copy(alpha = 0.5f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("biz_study_tip_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.TipsAndUpdates,
                contentDescription = "Tip de estudio y práctica",
                tint = AmberDelay,
                modifier = Modifier.size(22.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = "Tip diario para crecer en PSA",
                    color = AmberDelay,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp
                )
                Text(
                    text = "Dedica unos minutos al día a estudiar los purificadores y ensayar tus demostraciones (90–120 min) y llamadas telefónicas: así mantienes un cierre constante de 2 ventas cada 5 visitas.",
                    color = TextSecondary,
                    fontSize = 11.5.sp,
                    lineHeight = 15.5.sp
                )
            }
        }
    }
}

