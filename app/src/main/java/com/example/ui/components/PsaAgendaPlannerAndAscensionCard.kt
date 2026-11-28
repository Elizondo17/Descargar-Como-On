package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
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
import com.example.util.ScalableGoalTier
import com.example.util.WeeklyPlanMode
import com.example.util.WeeklyProspectingPlanState

/**
 * Módulo asociado y activable dentro de la Agenda normal para distribuidores PSA:
 * - Conecta citas reales de la Agenda con el embudo realista (30 -> 10 -> 5 -> 2)
 * - Incluye selector de horas diarias, rutina diaria de estudio y práctica
 * - Calcula metas escalables y un plan real con tiempo estimado para subir de categoría
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PsaAgendaPlannerAndAscensionCard(
    pricingConfig: PsaPricingConfig,
    activeCountry: PsaCountryConfig,
    bookedVisitsThisWeek: Int,
    planState: WeeklyProspectingPlanState,
    onPlanStateChange: (WeeklyProspectingPlanState) -> Unit,
    modifier: Modifier = Modifier
) {
    val currencyFormat = remember(activeCountry.code) {
        PsaCountryRegistry.currencyNumberFormat(activeCountry)
    }
    val funnel = remember(pricingConfig, activeCountry, planState) {
        BusinessPresentationEngine.calculateRealisticFunnel(
            pricingConfig = pricingConfig,
            activeCountry = activeCountry,
            planState = planState
        )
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
        border = BorderStroke(
            width = if (planState.agendaPlannerEnabled) 1.5.dp else 1.dp,
            color = if (planState.agendaPlannerEnabled) PurpleNeon.copy(alpha = 0.55f) else SlateCardBorder
        ),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("agenda_planner_companion_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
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
                        imageVector = Icons.Default.RocketLaunch,
                        contentDescription = "Planificador y Ascenso PSA",
                        tint = if (planState.agendaPlannerEnabled) PurpleNeon else TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = "Planificador, Estudio y Ascenso PSA",
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp
                        )
                        Text(
                            text = if (planState.agendaPlannerEnabled) {
                                "${planState.dailyHours}h/día • ${funnel.goalDailyContactsNeeded} contactos/día • Meta ${ascensionPlan.targetRank.code}"
                            } else {
                                "Actívalo para seguir tu estudio diario, contactos/día y plan de ascenso"
                            },
                            color = if (planState.agendaPlannerEnabled) PsaCyanGlow else TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }

                Switch(
                    checked = planState.agendaPlannerEnabled,
                    onCheckedChange = { enabled ->
                        onPlanStateChange(planState.copy(agendaPlannerEnabled = enabled))
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = SlateBackground,
                        checkedTrackColor = PurpleNeon
                    ),
                    modifier = Modifier.testTag("agenda_planner_toggle_switch")
                )
            }

            AnimatedVisibility(visible = planState.agendaPlannerEnabled) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    HorizontalDivider(color = SlateCardBorder)

                    // 1. Seguimiento real contra la Agenda semanal
                    Surface(
                        color = SlateBackground,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, PsaCyanPrimary.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Agenda semanal vs. Meta realista",
                                    color = PsaCyanGlow,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp
                                )
                                Surface(
                                    color = EmeraldSuccess.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.testTag("agenda_daily_contacts_badge")
                                ) {
                                    Text(
                                        text = "${funnel.goalDailyContactsNeeded} contactos hoy",
                                        color = EmeraldSuccess,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            val visitGoal = funnel.goalWeeklyVisitsNeeded.coerceAtLeast(1)
                            val visitProgress = (bookedVisitsThisWeek.toFloat() / visitGoal.toFloat()).coerceIn(0f, 1f)
                            Text(
                                text = "Visitas agendadas esta semana: $bookedVisitsThisWeek de $visitGoal requeridas (para ~${funnel.goalWeeklyCloses} ventas al 40%)",
                                color = TextPrimary,
                                fontSize = 11.5.sp
                            )
                            LinearProgressIndicator(
                                progress = { visitProgress },
                                color = if (bookedVisitsThisWeek >= visitGoal) EmeraldSuccess else PsaCyanPrimary,
                                trackColor = SlateCard,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(4.dp))
                            )
                            Text(
                                text = "Ritmo diario recomendado: ${funnel.goalDailyContactsNeeded} contactos → ~${"%.1f".format(funnel.goalDailyAnsweredExpected)} atienden → ~${"%.1f".format(funnel.goalDailyVisitsExpected)} visita/día.",
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }

                    // 2. Horas diarias y días activos
                    DailyHoursSelectorBlock(
                        planState = planState,
                        onPlanStateChange = onPlanStateChange,
                        showSyncButton = true
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(4, 5, 6, 7).forEach { days ->
                            FilterChip(
                                selected = planState.activeDaysPerWeek == days,
                                onClick = {
                                    onPlanStateChange(planState.copy(activeDaysPerWeek = days))
                                },
                                leadingIcon = {
                                    Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(14.dp))
                                },
                                label = { Text("$days d/sem", fontSize = 11.sp) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("agenda_days_$days")
                            )
                        }
                    }

                    // 3. Estudio de purificadores y práctica diaria
                    DailyStudyChecklistCard(
                        planState = planState,
                        onPlanStateChange = onPlanStateChange
                    )

                    // 4. Metas escalables y plan real de ascenso de categoría
                    Surface(
                        color = SlateBackground,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.5.dp, PurpleNeon.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("agenda_ascension_plan_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = PurpleNeon, modifier = Modifier.size(18.dp))
                                Column {
                                    Text(
                                        text = "Plan Real de Ascenso de Categoría",
                                        color = PurpleNeon,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.5.sp
                                    )
                                    Text(
                                        text = "Metas escalables según tus horas y equipo para subir de nivel en PSA",
                                        color = TextSecondary,
                                        fontSize = 11.sp
                                    )
                                }
                            }

                            Text("Tu categoría actual:", color = TextSecondary, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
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
                                        label = { Text(rank.code.uppercase(), fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = PsaCyanPrimary.copy(alpha = 0.24f),
                                            selectedLabelColor = PsaCyanGlow
                                        ),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("agenda_current_rank_${rank.code}")
                                    )
                                }
                            }

                            Text("Categoría objetivo a alcanzar:", color = TextSecondary, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                            val curIndex = CareerRankId.entries.indexOf(planState.currentRank).coerceAtLeast(0)
                            val higherRanks = CareerRankId.entries.drop(curIndex + 1)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                higherRanks.forEach { rank ->
                                    val selected = ascensionPlan.targetRank == rank
                                    FilterChip(
                                        selected = selected,
                                        onClick = {
                                            onPlanStateChange(planState.copy(targetRank = rank))
                                        },
                                        label = { Text("${rank.code.uppercase()} (${rank.title.take(14)})", fontSize = 11.sp) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = PurpleNeon.copy(alpha = 0.24f),
                                            selectedLabelColor = PurpleNeon
                                        ),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("agenda_target_rank_${rank.code}")
                                    )
                                }
                            }

                            Text("Ritmo escalable:", color = TextSecondary, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                ScalableGoalTier.entries.forEach { tier ->
                                    val selected = planState.scalableTier == tier
                                    FilterChip(
                                        selected = selected,
                                        onClick = {
                                            onPlanStateChange(planState.copy(scalableTier = tier))
                                        },
                                        label = {
                                            Text(
                                                text = "${tier.label} (${tier.subtitle})",
                                                fontSize = 11.sp,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = EmeraldSuccess.copy(alpha = 0.22f),
                                            selectedLabelColor = EmeraldSuccess
                                        ),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("agenda_tier_${tier.name}")
                                    )
                                }
                            }

                            Surface(
                                color = EmeraldSuccess.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, EmeraldSuccess.copy(alpha = 0.5f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("agenda_ascension_eta")
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "Ascenso ${ascensionPlan.currentRank.code.uppercase()} → ${ascensionPlan.targetRank.code.uppercase()}: ~${ascensionPlan.estimatedMonths} ${if (ascensionPlan.estimatedMonths == 1) "mes" else "meses"} (~${ascensionPlan.estimatedWeeks} semanas)",
                                        color = EmeraldSuccess,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.sp
                                    )
                                    Text(
                                        text = "Ingreso estimado al lograrlo: ${currencyFormat.format(ascensionPlan.projectedMonthlyIncomeAtTarget)}/mes • Premio: ${currencyFormat.format(ascensionPlan.targetAwardAmount)}",
                                        color = TextPrimary,
                                        fontSize = 11.5.sp
                                    )
                                }
                            }

                            ascensionPlan.steps.forEach { step ->
                                Surface(
                                    color = SlateCard,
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

                            Button(
                                onClick = {
                                    val recommendedHours = planState.scalableTier.recommendedDailyHours
                                    onPlanStateChange(
                                        planState.copy(
                                            dailyHours = maxOf(planState.dailyHours, recommendedHours),
                                            mode = if (maxOf(planState.dailyHours, recommendedHours) >= 6) WeeklyPlanMode.FULL_TIME else WeeklyPlanMode.HALF_TIME,
                                            demosPerWeek = ascensionPlan.weeklyDemosNeeded,
                                            closesPerWeek = ascensionPlan.weeklyClosesTarget,
                                            pnsPerWeek = ascensionPlan.weeklyPnsNeeded,
                                            followUpsPerWeek = ascensionPlan.weeklyFollowUpsNeeded,
                                            targetRank = ascensionPlan.targetRank
                                        )
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = PurpleNeon),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("agenda_apply_ascension_btn")
                            ) {
                                Icon(Icons.Default.TrendingUp, contentDescription = null, tint = SlateBackground, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Aplicar Plan ${ascensionPlan.targetRank.code.uppercase()} a mi Semana",
                                    color = SlateBackground,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
