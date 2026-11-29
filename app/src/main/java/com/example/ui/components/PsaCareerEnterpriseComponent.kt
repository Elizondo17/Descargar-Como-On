package com.example.ui.components

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.PsaPricingConfig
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
import com.example.util.CareerEnterpriseSummary
import com.example.util.CareerRankId
import com.example.util.PsaCountryConfig
import com.example.util.PsaCountryRegistry
import com.example.util.WeeklyProspectingPlanState
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Componente ergonómico de Carrera Empresarial y Metas PSA:
 * 1. Controles arriba (categoría, equipo de referencia, horas/día, días activos y ventas/mes).
 * 2. Resultado inmediato justo debajo (ganancia mensual, anual y embudo realista 30 -> 2).
 * 3. Roadmap visual de Ascenso PSA (dj -> D -> DC -> CE -> LE -> EM) con demos de 90–120 min.
 * 4. Tip breve de estudio/práctica y guardado/compartido por WhatsApp.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PsaCareerEnterpriseComponent(
    pricingConfig: PsaPricingConfig,
    activeCountry: PsaCountryConfig,
    planState: WeeklyProspectingPlanState,
    onPlanStateChange: (WeeklyProspectingPlanState) -> Unit,
    onSavePlan: (WeeklyProspectingPlanState) -> Unit = {},
    sellerName: String = "",
    onSharePlanWhatsApp: ((WeeklyProspectingPlanState, CareerEnterpriseSummary) -> Unit)? = null,
    monthlyPersonalUnits: Int? = null,
    onMonthlyPersonalUnitsChange: ((Int) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    @Suppress("DEPRECATION")
    val clipboardManager = LocalClipboardManager.current
    val currencyFormat = remember(activeCountry.code) {
        PsaCountryRegistry.currencyNumberFormat(activeCountry)
    }
    val catalogProducts = remember(pricingConfig) {
        pricingConfig.getAllPurifiers().take(4)
    }
    val effectiveMonthlyUnits = (monthlyPersonalUnits ?: (planState.closesPerWeek * 4)).coerceIn(1, 30)

    val categoryEarnings = remember(
        pricingConfig,
        activeCountry,
        planState.targetRank,
        planState.selectedReferencePurifierId,
        effectiveMonthlyUnits
    ) {
        BusinessPresentationEngine.calculateCategoryEarnings(
            pricingConfig = pricingConfig,
            activeCountry = activeCountry,
            rank = planState.targetRank,
            referencePurifierId = planState.selectedReferencePurifierId,
            monthlyPersonalUnits = effectiveMonthlyUnits
        )
    }
    val summary = remember(pricingConfig, activeCountry, planState) {
        BusinessPresentationEngine.calculateCareerEnterpriseSummary(
            pricingConfig = pricingConfig,
            activeCountry = activeCountry,
            planState = planState
        )
    }
    val funnel = remember(pricingConfig, activeCountry, planState) {
        BusinessPresentationEngine.calculateRealisticFunnel(
            pricingConfig = pricingConfig,
            activeCountry = activeCountry,
            planState = planState
        )
    }

    var savedBannerVisible by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("career_enterprise_component"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. CONTROLES ARRIBA: CATEGORÍA, EQUIPO, HORAS/DÍA, DÍAS Y META MENSUAL
        Card(
            colors = CardDefaults.cardColors(containerColor = SlateCard),
            border = BorderStroke(1.5.dp, PsaCyanPrimary.copy(alpha = 0.55f)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("career_controls_card")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(PsaCyanPrimary.copy(alpha = 0.14f), SlateCard)
                        )
                    )
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(PsaCyanPrimary.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = "Simulador de Carrera PSA",
                            tint = PsaCyanGlow,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "1. Configurá tu forma de trabajar",
                            color = TextPrimary,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.5.sp
                        )
                        Text(
                            text = "${activeCountry.flag} ${activeCountry.name} • Elegí categoría, horas y ritmo para ver tu ganancia abajo",
                            color = PsaCyanGlow,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // Categoría en Carrera PSA
                Text(
                    text = "Categoría en Carrera PSA (margen + bono de red):",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    CareerRankId.entries.forEach { rank ->
                        val selected = planState.targetRank == rank
                        FilterChip(
                            selected = selected,
                            onClick = {
                                savedBannerVisible = false
                                onPlanStateChange(planState.copy(targetRank = rank))
                            },
                            label = {
                                Text(
                                    text = "${rank.code} • ${rank.title}",
                                    fontSize = 11.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PurpleNeon.copy(alpha = 0.24f),
                                selectedLabelColor = PurpleNeon
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("calc_rank_chip_${rank.code}")
                        )
                    }
                }

                // Equipo de referencia del catálogo
                Text(
                    text = "Equipo de referencia del catálogo:",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    catalogProducts.forEach { product ->
                        val selected = summary.referencePurifierId == product.id
                        FilterChip(
                            selected = selected,
                            onClick = {
                                savedBannerVisible = false
                                onPlanStateChange(
                                    planState.copy(selectedReferencePurifierId = product.id)
                                )
                            },
                            label = {
                                Text(
                                    text = "${product.name.replace("PSA ", "").take(15)} (${currencyFormat.format(product.price)})",
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PsaCyanPrimary.copy(alpha = 0.24f),
                                selectedLabelColor = PsaCyanGlow
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("career_catalog_item_${product.id}")
                        )
                    }
                }

                // Horas reales por día (Presets 2h, 4h, 6h, 8h + selector manual)
                DailyHoursSelectorBlock(
                    planState = planState,
                    onPlanStateChange = { updated ->
                        savedBannerVisible = false
                        val synced = updated.withRealisticGoalsForHours(updated.dailyHours)
                        onPlanStateChange(synced)
                        onMonthlyPersonalUnitsChange?.invoke((synced.closesPerWeek * 4).coerceIn(1, 30))
                    },
                    showSyncButton = false
                )

                // Días activos por semana
                Text(
                    text = "Días activos por semana:",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(4, 5, 6, 7).forEach { days ->
                        FilterChip(
                            selected = planState.activeDaysPerWeek == days,
                            onClick = {
                                savedBannerVisible = false
                                val synced = planState
                                    .copy(activeDaysPerWeek = days)
                                    .withRealisticGoalsForHours(planState.dailyHours)
                                onPlanStateChange(synced)
                                onMonthlyPersonalUnitsChange?.invoke((synced.closesPerWeek * 4).coerceIn(1, 30))
                            },
                            leadingIcon = {
                                Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(15.dp))
                            },
                            label = { Text("$days días/sem", fontSize = 11.sp) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("weekly_days_$days")
                        )
                    }
                }

                // Meta personal mensual (sincronizada al instante con los resultados de abajo)
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Tus ventas personales mensuales",
                            color = TextSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "$effectiveMonthlyUnits u./mes (${currencyFormat.format(categoryEarnings.directUnitProfit)} c/u)",
                            color = PsaCyanGlow,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier.testTag("career_monthly_units_value")
                        )
                    }
                    Slider(
                        value = effectiveMonthlyUnits.toFloat(),
                        onValueChange = { raw ->
                            savedBannerVisible = false
                            val nextUnits = raw.roundToInt().coerceIn(1, 30)
                            onMonthlyPersonalUnitsChange?.invoke(nextUnits)
                            val weeklyCloses = max(1, (nextUnits / 4.0).roundToInt())
                            val weeklyDemos = ceil(weeklyCloses / 0.40).toInt()
                            onPlanStateChange(
                                planState.copy(
                                    closesPerWeek = weeklyCloses,
                                    demosPerWeek = weeklyDemos
                                )
                            )
                        },
                        valueRange = 1f..30f,
                        colors = SliderDefaults.colors(
                            thumbColor = PsaCyanGlow,
                            activeTrackColor = PsaCyanPrimary
                        ),
                        modifier = Modifier.testTag("career_monthly_units_slider")
                    )
                }
            }
        }

        // 2. RESULTADO JUSTO DEBAJO DE LOS CONTROLES (SIN SUBIR NI BAJAR)
        Card(
            colors = CardDefaults.cardColors(containerColor = SlateCard),
            border = BorderStroke(1.5.dp, EmeraldSuccess.copy(alpha = 0.6f)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("career_result_card")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AttachMoney,
                        contentDescription = "Resultado mensual proyectado",
                        tint = EmeraldSuccess
                    )
                    Text(
                        text = "Tu Ganancia Estimada • ${planState.targetRank.code.uppercase(Locale.ROOT)} (${activeCountry.currencyCode})",
                        color = EmeraldSuccess,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.5.sp
                    )
                }

                Text(
                    text = currencyFormat.format(categoryEarnings.totalMonthlyIncome),
                    color = TextPrimary,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 27.sp,
                    modifier = Modifier.testTag("biz_calc_monthly_total")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CareerMetricTile(
                        label = "Venta Directa ($effectiveMonthlyUnits u.)",
                        value = currencyFormat.format(categoryEarnings.directMonthlyEarnings),
                        accent = PsaCyanGlow,
                        tag = "career_direct_monthly_value",
                        modifier = Modifier.weight(1f)
                    )
                    CareerMetricTile(
                        label = "Bono / Red (${planState.targetRank.code})",
                        value = currencyFormat.format(categoryEarnings.teamMonthlyBonus),
                        accent = PurpleNeon,
                        tag = "career_team_bonus_value",
                        modifier = Modifier.weight(1f)
                    )
                }

                Surface(
                    color = SlateBackground,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, SlateCardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Proyección anual (12 meses)",
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                        Text(
                            text = currencyFormat.format(categoryEarnings.totalAnnualProjection),
                            color = EmeraldSuccess,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp,
                            modifier = Modifier.testTag("career_annual_total_value")
                        )
                    }
                }

                Text(
                    text = categoryEarnings.categoryRuleSummary,
                    color = TextSecondary,
                    fontSize = 11.5.sp,
                    lineHeight = 15.5.sp,
                    modifier = Modifier.testTag("biz_calc_category_rule")
                )

                // Embudo realista (30 contactos -> 10 atienden -> 5 visitas de 90-120 min -> 2 ventas)
                RealisticFunnelCard(
                    funnel = funnel,
                    activeCountry = activeCountry,
                    planState = planState
                )
            }
        }

        // 3. ROADMAP VISUAL DE ASCENSO PSA (dj -> D -> DC -> CE -> LE -> EM)
        CategoryRoadmapCard(
            pricingConfig = pricingConfig,
            activeCountry = activeCountry,
            planState = planState,
            onPlanStateChange = { updated ->
                savedBannerVisible = false
                onPlanStateChange(updated)
            }
        )

        // 4. TIP BREVE DE ESTUDIO Y PRÁCTICA DIARIA + ACCIONES
        DailyStudyTipCard()

        if (savedBannerVisible) {
            Surface(
                color = EmeraldSuccess.copy(alpha = 0.16f),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, EmeraldSuccess.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("weekly_plan_saved_banner")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(16.dp))
                    Text(
                        text = "Plan guardado: ${planState.targetRank.code.uppercase()} • ${planState.dailyHours}h/día (${planState.activeDaysPerWeek} días/sem)",
                        color = EmeraldSuccess,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    )
                }
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = {
                    savedBannerVisible = true
                    onSavePlan(planState)
                },
                colors = ButtonDefaults.buttonColors(containerColor = PsaCyanPrimary),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("btn_save_weekly_plan")
            ) {
                Icon(Icons.Default.Save, contentDescription = null, tint = SlateBackground, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Guardar Plan", color = SlateBackground, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }

            Button(
                onClick = {
                    savedBannerVisible = true
                    onSavePlan(planState)
                    if (onSharePlanWhatsApp != null) {
                        onSharePlanWhatsApp(planState, summary)
                    } else {
                        val text = BusinessPresentationEngine.buildWeeklyPlanWhatsAppMessage(
                            planState = planState,
                            summary = summary,
                            activeCountry = activeCountry,
                            sellerName = sellerName,
                            funnel = funnel
                        )
                        val url = BusinessPresentationEngine.buildWhatsAppUrl(phone = "", message = text)
                        runCatching {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            context.startActivity(intent)
                        }.onFailure {
                            clipboardManager.setText(AnnotatedString(text))
                            Toast.makeText(context, "Plan guardado y copiado para WhatsApp", Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("btn_share_weekly_plan_whatsapp")
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, tint = SlateBackground, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Guardar y Compartir Plan por WhatsApp", color = SlateBackground, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }
    }
}

@Composable
fun StatefulPsaCareerEnterpriseComponent(
    pricingConfig: PsaPricingConfig,
    activeCountry: PsaCountryConfig,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var planState by remember {
        mutableStateOf(WeeklyProspectingPlanState.loadFromPrefs(context))
    }
    PsaCareerEnterpriseComponent(
        pricingConfig = pricingConfig,
        activeCountry = activeCountry,
        planState = planState,
        onPlanStateChange = { updated -> planState = updated },
        onSavePlan = { saved -> WeeklyProspectingPlanState.saveToPrefs(context, saved) },
        modifier = modifier
    )
}

@Composable
private fun CareerMetricTile(
    label: String,
    value: String,
    accent: Color,
    tag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = SlateBackground,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                color = TextSecondary,
                fontSize = 10.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                color = accent,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.testTag(tag)
            )
        }
    }
}
