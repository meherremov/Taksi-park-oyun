package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.LocalTaxi
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.CompanyEntity
import com.example.model.GameCatalog
import com.example.model.formatAzn
import com.example.ui.SimulationSpeed
import com.example.ui.theme.AmberBright
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberPrimary
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldProfit
import com.example.ui.theme.SkyContainer
import com.example.ui.theme.SkyRoute
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateCard
import com.example.ui.theme.SlateElevated
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.TextSecondary

@Composable
fun TopCommandHud(
    company: CompanyEntity,
    idleCount: Int,
    totalFleetCount: Int,
    unpaidFinesCount: Int,
    speed: SimulationSpeed,
    canClaimBonus: Boolean,
    onSpeedChange: (SimulationSpeed) -> Unit,
    onClaimBonus: () -> Unit,
    onRenameCompany: () -> Unit,
    onBalanceClick: () -> Unit,
    onFleetClick: () -> Unit,
    onFinesClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val xpTarget = GameCatalog.xpForNextLevel(company.level).coerceAtLeast(1)
    val xpFraction = (company.xp.toFloat() / xpTarget.toFloat()).coerceIn(0f, 1f)
    val hour = (company.minuteOfDay / 60).toString().padStart(2, '0')
    val min = (company.minuteOfDay % 60).toString().padStart(2, '0')
    val surge = GameCatalog.weatherSurges.firstOrNull { it.id == company.weatherSurgeId } ?: GameCatalog.weatherSurges.first()

    Surface(
        color = SlateSurface,
        border = BorderStroke(1.dp, SlateBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onRenameCompany)
                        .padding(end = 8.dp)
                        .testTag("company_header_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Brush.linearGradient(listOf(AmberPrimary, Color(0xFFD97706)))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocalTaxi,
                            contentDescription = stringResource(R.string.cd_company_emblem),
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = company.companyName.uppercase(),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = "Park ayarları",
                                tint = TextSecondary,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Sv.${company.level}",
                                style = MaterialTheme.typography.labelMedium,
                                color = AmberBright
                            )
                            LinearProgressIndicator(
                                progress = { xpFraction },
                                modifier = Modifier
                                    .width(60.dp)
                                    .height(5.dp)
                                    .clip(CircleShape),
                                color = AmberPrimary,
                                trackColor = SlateElevated
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = SlateCard,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, SlateBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Schedule,
                                contentDescription = "Oyun saatı",
                                tint = AmberBright,
                                modifier = Modifier.size(15.dp)
                            )
                            Column {
                                Text(
                                    text = "${company.dayNumber}-ci GÜN",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                                Text(
                                    text = "$hour:$min",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    SpeedToggleGroup(speed = speed, onSpeedChange = onSpeedChange)
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HudMetricPill(
                    icon = Icons.Filled.AccountBalanceWallet,
                    iconTint = EmeraldProfit,
                    label = "BALANS",
                    value = formatAzn(company.balanceAzn),
                    onClick = onBalanceClick,
                    testTag = "hud_balance_pill"
                )
                HudMetricPill(
                    icon = Icons.Filled.LocalTaxi,
                    iconTint = AmberBright,
                    label = "XƏTDƏ / PARK",
                    value = "$idleCount / $totalFleetCount",
                    onClick = onFleetClick,
                    testTag = "hud_fleet_pill"
                )
                HudMetricPill(
                    icon = Icons.Filled.Shield,
                    iconTint = SkyRoute,
                    label = "ETİBAR",
                    value = "%${company.reputation}",
                    onClick = null,
                    testTag = "hud_reputation_pill"
                )
                Surface(
                    color = if (surge.fareMultiplier > 1.0) AmberContainer else SlateCard,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, if (surge.fareMultiplier > 1.0) AmberPrimary.copy(alpha = 0.6f) else SlateBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Bolt,
                            contentDescription = "Tarif vəziyyəti",
                            tint = if (surge.fareMultiplier > 1.0) AmberBright else SkyRoute,
                            modifier = Modifier.size(15.dp)
                        )
                        Column {
                            Text(
                                text = surge.title,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                            Text(
                                text = "${surge.fareMultiplier}x Tarif",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (surge.fareMultiplier > 1.0) AmberBright else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
                if (unpaidFinesCount > 0) {
                    Surface(
                        onClick = onFinesClick,
                        color = CrimsonContainer,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.8f)),
                        modifier = Modifier.testTag("hud_fines_pill")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.WarningAmber,
                                contentDescription = "Ödənilməmiş DYP cərimələri",
                                tint = CrimsonAlert,
                                modifier = Modifier.size(16.dp)
                            )
                            Column {
                                Text(
                                    text = "DYP CƏRİMƏ",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CrimsonAlert
                                )
                                Text(
                                    text = "$unpaidFinesCount protokol",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = CrimsonAlert,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
                if (company.loanMissedDays > 0 && company.loanBalanceAzn > 0L) {
                    Surface(
                        onClick = onBalanceClick,
                        color = CrimsonContainer,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, CrimsonAlert),
                        modifier = Modifier.testTag("hud_loan_overdue_pill")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.WarningAmber,
                                contentDescription = "Kredit gecikməsi",
                                tint = CrimsonAlert,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "KREDİT GECİKİR!",
                                style = MaterialTheme.typography.labelMedium,
                                color = CrimsonAlert,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                if (canClaimBonus) {
                    Surface(
                        onClick = onClaimBonus,
                        color = EmeraldContainer,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, EmeraldProfit.copy(alpha = 0.6f)),
                        modifier = Modifier.testTag("claim_daily_bonus_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CardGiftcard,
                                contentDescription = "Gündəlik bonus",
                                tint = EmeraldProfit,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Növbə Bonusu",
                                style = MaterialTheme.typography.labelMedium,
                                color = EmeraldProfit,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SpeedToggleGroup(
    speed: SimulationSpeed,
    onSpeedChange: (SimulationSpeed) -> Unit
) {
    Surface(
        color = SlateCard,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, SlateBorder)
    ) {
        Row(
            modifier = Modifier.padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SpeedChip(
                selected = speed == SimulationSpeed.PAUSED,
                onClick = { onSpeedChange(SimulationSpeed.PAUSED) },
                testTag = "speed_pause_btn"
            ) {
                Icon(Icons.Filled.Pause, contentDescription = stringResource(R.string.cd_speed_pause), modifier = Modifier.size(15.dp))
            }
            SpeedChip(
                selected = speed == SimulationSpeed.REALTIME,
                onClick = { onSpeedChange(SimulationSpeed.REALTIME) },
                testTag = "speed_1x_btn"
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = stringResource(R.string.cd_speed_normal), modifier = Modifier.size(15.dp))
            }
            SpeedChip(
                selected = speed == SimulationSpeed.FAST,
                onClick = { onSpeedChange(SimulationSpeed.FAST) },
                testTag = "speed_2x_btn"
            ) {
                Icon(Icons.Filled.FastForward, contentDescription = stringResource(R.string.cd_speed_fast), modifier = Modifier.size(15.dp))
            }
        }
    }
}

@Composable
private fun SpeedChip(
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    content: @Composable () -> Unit
) {
    Surface(
        onClick = onClick,
        color = if (selected) AmberPrimary else Color.Transparent,
        contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else TextSecondary,
        shape = RoundedCornerShape(7.dp),
        modifier = Modifier
            .size(30.dp)
            .testTag(testTag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            content()
        }
    }
}

@Composable
private fun HudMetricPill(
    icon: ImageVector,
    iconTint: Color,
    label: String,
    value: String,
    onClick: (() -> Unit)?,
    testTag: String
) {
    Surface(
        onClick = onClick ?: {},
        enabled = onClick != null,
        color = SlateCard,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, SlateBorder),
        modifier = Modifier.testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(SkyContainer.copy(alpha = 0.55f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = label, tint = iconTint, modifier = Modifier.size(14.dp))
            }
            Column {
                Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                Text(value, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}
