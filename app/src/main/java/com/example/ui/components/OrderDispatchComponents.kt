package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocalTaxi
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.DriverEntity
import com.example.data.local.TaxiOrderEntity
import com.example.data.local.VehicleEntity
import com.example.model.DriverStatus
import com.example.model.GameCatalog
import com.example.model.TaxiTier
import com.example.model.VehicleStatus
import com.example.model.formatAzn
import com.example.model.formatKm
import com.example.ui.theme.AmberBright
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberPrimary
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldProfit
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SkyContainer
import com.example.ui.theme.SkyRoute
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateCard
import com.example.ui.theme.SlateElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.roundToLong

@Composable
fun IncomingOrderNotificationBanner(
    order: TaxiOrderEntity,
    totalLiveCount: Int,
    onAssignClick: () -> Unit,
    onRejectClick: () -> Unit,
    onMinimizeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val origin = GameCatalog.zoneMap[order.originZoneId]?.name?.substringBefore(" /") ?: order.originZoneId
    val dest = if (order.isRegionalTour) "Bölgə Turu" else (GameCatalog.zoneMap[order.destinationZoneId]?.name?.substringBefore(" /") ?: order.destinationZoneId)
    val reqTier = TaxiTier.entries.firstOrNull { it.level == order.minTierLevel } ?: TaxiTier.ECONOM
    val isUrgent = order.remainingSeconds <= 15
    val borderColor by animateColorAsState(
        targetValue = if (isUrgent) CrimsonAlert else AmberBright,
        label = "bannerBorder"
    )
    val timerFraction = (order.remainingSeconds / 60f).coerceIn(0f, 1f)

    Surface(
        color = SlateCard,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.5.dp, borderColor),
        shadowElevation = 10.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("incoming_order_banner_${order.id}")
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(if (isUrgent) CrimsonContainer else AmberContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.NotificationsActive,
                            contentDescription = "Yeni sifariş bildirişi",
                            tint = if (isUrgent) CrimsonAlert else AmberBright,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Column {
                        Text(
                            text = if (totalLiveCount > 1) "YENİ ÇAĞIRIŞ (+${totalLiveCount - 1} gözləyir)" else "YENİ SİFARİŞ BİLDİRİŞİ",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isUrgent) CrimsonAlert else AmberBright,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${reqTier.displayName} • ${order.passengerType}",
                            style = MaterialTheme.typography.labelSmall,
                            color = SkyRoute
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(
                        color = if (isUrgent) CrimsonContainer else AmberContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Timer,
                                contentDescription = "Qalan vaxt",
                                tint = if (isUrgent) CrimsonAlert else AmberBright,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "${order.remainingSeconds} san",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isUrgent) CrimsonAlert else AmberBright,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    IconButton(
                        onClick = onMinimizeClick,
                        modifier = Modifier
                            .size(32.dp)
                            .testTag("banner_minimize_btn_${order.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Bildirişi gizlət",
                            tint = TextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            LinearProgressIndicator(
                progress = { timerFraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(CircleShape),
                color = if (isUrgent) CrimsonAlert else AmberPrimary,
                trackColor = SlateElevated
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(
                        text = order.orderTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(origin, style = MaterialTheme.typography.bodyMedium, color = AmberBright, fontWeight = FontWeight.SemiBold)
                        Icon(Icons.Filled.ArrowForward, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(13.dp))
                        Text("$dest (${formatKm(order.distanceKm)})", style = MaterialTheme.typography.bodyMedium, color = EmeraldProfit, fontWeight = FontWeight.SemiBold)
                    }
                }
                Text(
                    text = formatAzn(order.fareAzn),
                    style = MaterialTheme.typography.titleLarge,
                    color = AmberBright,
                    fontWeight = FontWeight.Bold
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onRejectClick,
                    border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.6f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CrimsonAlert),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("banner_reject_btn_${order.id}")
                ) {
                    Text("Rədd Et", fontWeight = FontWeight.SemiBold)
                }

                Button(
                    onClick = onAssignClick,
                    colors = ButtonDefaults.buttonColors(containerColor = AmberPrimary),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("banner_assign_btn_${order.id}")
                ) {
                    Icon(Icons.Filled.LocalTaxi, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Maşına Yönləndir", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun OrderTaxiPickerSheet(
    order: TaxiOrderEntity,
    vehicles: List<VehicleEntity>,
    driverMap: Map<Long, DriverEntity>,
    unpaidFinesByVehicle: Map<Long, Int>,
    onDispatch: (VehicleEntity) -> Unit,
    onBuyCar: () -> Unit
) {
    val reqTier = TaxiTier.entries.firstOrNull { it.level == order.minTierLevel } ?: TaxiTier.ECONOM
    val sortedVehicles = vehicles.sortedWith(
        compareBy<VehicleEntity> { it.statusName != VehicleStatus.IDLE.name }
            .thenBy { kotlin.math.abs(it.tierLevel - order.minTierLevel) }
            .thenByDescending { it.tierLevel }
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("MAŞIN SEÇ VƏ YÖNLƏNDİR", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                Text(
                    text = "${order.orderTitle} • Tələb olunan sinif: ${reqTier.displayName}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = AmberBright
                )
            }
            Surface(
                color = if (order.remainingSeconds <= 15) CrimsonContainer else AmberContainer,
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "${order.remainingSeconds} san",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (order.remainingSeconds <= 15) CrimsonAlert else AmberBright,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }

        Text(
            text = "Ekonom sifarişə ekonom, Premium sifarişə isə Komfort/Biznes/VIP maşın göndərmək tövsiyə olunur. Aşağı sinif maşın göndərsəniz müştəri atkaz edə bilər!",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )

        if (sortedVehicles.isEmpty()) {
            Surface(
                color = SlateElevated,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, SlateBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Avtoparkınızda hazırda maşın yoxdur.", style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
                    Button(onClick = onBuyCar, colors = ButtonDefaults.buttonColors(containerColor = AmberPrimary)) {
                        Text("Avtosalona Bax", fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            sortedVehicles.forEach { vehicle ->
                val spec = GameCatalog.modelById[vehicle.specId] ?: GameCatalog.taxiCatalog.first()
                val driver = vehicle.assignedDriverId?.let { driverMap[it] }
                val isIdle = vehicle.statusName == VehicleStatus.IDLE.name
                val isBroken = vehicle.statusName == VehicleStatus.BREAKDOWN.name
                val driverFled = driver?.statusName == DriverStatus.FLED.name
                val unpaidFines = unpaidFinesByVehicle[vehicle.id] ?: 0
                val isFineBlocked = unpaidFines >= 3
                val ready = isIdle && !isFineBlocked && driver != null && !driverFled && driver.fatiguePct < 90 && vehicle.conditionPct >= 20

                val estMultiplier = when {
                    vehicle.tierLevel > order.minTierLevel -> 1.0 + (order.minTierLevel - 1) * 0.16
                    vehicle.tierLevel < order.minTierLevel -> 0.85
                    else -> spec.fareMultiplier
                }
                val estPayout = (order.fareAzn * estMultiplier).roundToLong()
                val fuelEst = (order.distanceKm * spec.fuelCostPerKm).roundToLong().coerceAtLeast(1L)

                val matchLabel: String
                val matchBg: Color
                val matchFg: Color
                when {
                    vehicle.tierLevel == order.minTierLevel -> {
                        matchLabel = "İDEAL UYĞUN (${spec.tier.displayName})"
                        matchBg = EmeraldContainer
                        matchFg = EmeraldProfit
                    }
                    vehicle.tierLevel > order.minTierLevel -> {
                        matchLabel = "YÜKSƏK SİNİF (${spec.tier.displayName})"
                        matchBg = SkyContainer
                        matchFg = SkyRoute
                    }
                    else -> {
                        matchLabel = "SİNİF ÇATMIR — ATKAZ RİSKİ!"
                        matchBg = CrimsonContainer
                        matchFg = CrimsonAlert
                    }
                }

                Surface(
                    color = SlateElevated,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(
                        width = 1.dp,
                        color = when {
                            !ready -> SlateBorder
                            vehicle.tierLevel < order.minTierLevel -> CrimsonAlert.copy(alpha = 0.6f)
                            vehicle.tierLevel == order.minTierLevel -> EmeraldProfit.copy(alpha = 0.65f)
                            else -> SkyRoute.copy(alpha = 0.5f)
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("picker_vehicle_card_${vehicle.id}")
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Image(
                                painter = painterResource(spec.imageRes),
                                contentDescription = vehicle.modelName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(width = 74.dp, height = 50.dp)
                                    .clip(RoundedCornerShape(9.dp))
                            )

                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Surface(color = matchBg, shape = RoundedCornerShape(6.dp)) {
                                    Text(
                                        text = matchLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = matchFg,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                Text("${vehicle.plate} • ${vehicle.modelName}", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                Text(
                                    text = "Qazanc: ~${formatAzn(estPayout)} • Yanacaq: -${formatAzn(fuelEst)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = AmberBright
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f).padding(end = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (ready && vehicle.tierLevel < order.minTierLevel) {
                                    Icon(Icons.Filled.WarningAmber, contentDescription = null, tint = CrimsonAlert, modifier = Modifier.size(14.dp))
                                }
                                Text(
                                    text = when {
                                        isBroken -> "Maşın xarab olub — təmir lazımdır"
                                        isFineBlocked -> "$unpaidFines ödənilməmiş DYP cəriməsi var"
                                        !isIdle -> "Hazırda sifarişdədir"
                                        driver == null || driverFled -> "Sürücü təyin edilməyib"
                                        vehicle.conditionPct < 20 -> "Texniki vəziyyət kritikdir (%${vehicle.conditionPct})"
                                        driver.fatiguePct >= 90 -> "${driver.fullName} çox yorğundur"
                                        vehicle.tierLevel < order.minTierLevel -> "${driver.fullName} • Müştəri imtina edə bilər!"
                                        vehicle.cleanlinessPct < 40 -> "${driver.fullName} • Çirkli (%${vehicle.cleanlinessPct}) — Atkaz riski"
                                        else -> "${driver.fullName} • Təmizlik %${vehicle.cleanlinessPct}"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = when {
                                        !ready -> CrimsonAlert
                                        vehicle.tierLevel < order.minTierLevel || vehicle.cleanlinessPct < 40 -> AmberBright
                                        else -> EmeraldProfit
                                    }
                                )
                            }

                            Button(
                                onClick = { onDispatch(vehicle) },
                                enabled = ready,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (vehicle.tierLevel < order.minTierLevel) CrimsonAlert else AmberPrimary
                                ),
                                modifier = Modifier.testTag("picker_dispatch_btn_${vehicle.id}")
                            ) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = if (vehicle.tierLevel < order.minTierLevel) "Risklə Göndər" else "Göndər",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
