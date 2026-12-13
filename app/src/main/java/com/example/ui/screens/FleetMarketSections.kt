package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PhoneCallback
import androidx.compose.material.icons.filled.PhoneDisabled
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.DriverEntity
import com.example.data.local.OfficeEntity
import com.example.data.local.TrafficFineEntity
import com.example.data.local.UsedCarListingEntity
import com.example.data.local.VehicleEntity
import com.example.model.DriverCandidate
import com.example.model.DriverStatus
import com.example.model.DriverTier
import com.example.model.GameCatalog
import com.example.model.TaxiModelSpec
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

@Composable
fun DriversSubScreen(
    drivers: List<DriverEntity>,
    vehicles: List<VehicleEntity>,
    trafficFines: List<TrafficFineEntity>,
    balanceAzn: Long,
    onHireDriver: (DriverCandidate) -> Unit,
    onRestDriver: (DriverEntity) -> Unit,
    onAssignDriver: (Long, Long) -> Unit,
    onGiveDriverGrace: (DriverEntity) -> Unit,
    onDemandDriverPayment: (DriverEntity) -> Unit,
    onFireDriver: (DriverEntity) -> Unit,
    onOpenFines: () -> Unit
) {
    val vehicleMap = remember(vehicles) { vehicles.associateBy { it.id } }
    val finesByDriver = remember(trafficFines) {
        trafficFines.filter { !it.isPaid && it.driverId != null }.groupBy { it.driverId!! }
    }
    val activeHiredNames = remember(drivers) {
        drivers.filter { it.statusName != DriverStatus.FLED.name }.map { it.fullName }.toSet()
    }
    var assignTargetDriver by remember { mutableStateOf<DriverEntity?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text("ŞİRKƏT SÜRÜCÜLƏRİ (${drivers.size})", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
        }
        items(drivers, key = { it.id }) { driver ->
            val assignedVehicle = driver.assignedVehicleId?.let { vehicleMap[it] }
            val driverFines = finesByDriver[driver.id].orEmpty()
            val tier = runCatching { DriverTier.valueOf(driver.driverTierName) }.getOrDefault(DriverTier.STANDARD)
            val status = runCatching { DriverStatus.valueOf(driver.statusName) }.getOrDefault(DriverStatus.ACTIVE)

            val tierColor = when (tier) {
                DriverTier.RISKY -> CrimsonAlert
                DriverTier.STANDARD -> SkyRoute
                DriverTier.PRO -> EmeraldProfit
            }
            val borderColor = when (status) {
                DriverStatus.FLED -> CrimsonAlert.copy(alpha = 0.8f)
                DriverStatus.DEBT_DELAY -> AmberPrimary.copy(alpha = 0.8f)
                DriverStatus.ACTIVE -> SlateBorder
            }

            Surface(
                color = SlateCard,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, borderColor),
                modifier = Modifier.fillMaxWidth().testTag("driver_card_${driver.id}")
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(driver.fullName, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Star, contentDescription = null, tint = AmberBright, modifier = Modifier.size(14.dp))
                                    Text("${driver.rating}", style = MaterialTheme.typography.labelMedium, color = AmberBright)
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Surface(color = tierColor.copy(alpha = 0.16f), shape = RoundedCornerShape(6.dp)) {
                                    Text(
                                        text = tier.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = tierColor,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                Text(
                                    text = "Plan: ${formatAzn(driver.dailyPlanAzn)}/gün • ${driver.completedTrips} gediş",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                            }
                        }
                        Surface(
                            color = when {
                                status == DriverStatus.FLED -> CrimsonContainer
                                assignedVehicle != null -> EmeraldContainer
                                else -> AmberContainer
                            },
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = if (status == DriverStatus.FLED) "QAÇIB" else assignedVehicle?.plate ?: "Boşda",
                                style = MaterialTheme.typography.labelMedium,
                                color = when {
                                    status == DriverStatus.FLED -> CrimsonAlert
                                    assignedVehicle != null -> EmeraldProfit
                                    else -> AmberBright
                                },
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    // Driving Skill & Unpaid Fines Badge
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val skillColor = if (driver.drivingSkillPct >= 80) EmeraldProfit else if (driver.drivingSkillPct >= 65) AmberBright else CrimsonAlert
                        Text("Sürüş qabiliyyəti: %${driver.drivingSkillPct}", style = MaterialTheme.typography.labelMedium, color = skillColor)
                        LinearProgressIndicator(
                            progress = { driver.drivingSkillPct / 100f },
                            modifier = Modifier.weight(1f).height(6.dp).clip(CircleShape),
                            color = skillColor,
                            trackColor = SlateElevated
                        )
                        if (driverFines.isNotEmpty()) {
                            Surface(
                                onClick = onOpenFines,
                                color = CrimsonContainer,
                                shape = RoundedCornerShape(7.dp),
                                border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.6f))
                            ) {
                                Text(
                                    text = "${driverFines.size} Cərimə",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CrimsonAlert,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }

                    if (status == DriverStatus.DEBT_DELAY) {
                        Surface(
                            color = AmberContainer,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, AmberPrimary.copy(alpha = 0.6f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Filled.WarningAmber, contentDescription = null, tint = AmberBright, modifier = Modifier.size(16.dp))
                                    Text(
                                        text = "Günlük planı gecikdirir • Borc: ${formatAzn(driver.debtAzn)} (Möhlət: ${driver.graceDaysGiven})",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = AmberBright
                                    )
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    OutlinedButton(
                                        onClick = { onGiveDriverGrace(driver) },
                                        border = BorderStroke(1.dp, AmberPrimary.copy(alpha = 0.7f)),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                        modifier = Modifier.weight(1f).testTag("driver_grace_btn_${driver.id}")
                                    ) {
                                        Icon(Icons.Filled.Schedule, contentDescription = null, tint = AmberBright, modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Möhlət", style = MaterialTheme.typography.labelMedium, color = AmberBright)
                                    }
                                    Button(
                                        onClick = { onDemandDriverPayment(driver) },
                                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldProfit),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                        modifier = Modifier.weight(1f).testTag("driver_call_btn_${driver.id}")
                                    ) {
                                        Icon(Icons.Filled.PhoneCallback, contentDescription = null, tint = ObsidianBg, modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Zəng Et", style = MaterialTheme.typography.labelMedium, color = ObsidianBg, fontWeight = FontWeight.Bold)
                                    }
                                    OutlinedButton(
                                        onClick = { onFireDriver(driver) },
                                        border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.7f)),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                        modifier = Modifier.weight(1f).testTag("driver_fire_btn_${driver.id}")
                                    ) {
                                        Text("Çıxar", style = MaterialTheme.typography.labelMedium, color = CrimsonAlert, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    } else if (status == DriverStatus.FLED) {
                        Surface(
                            color = CrimsonContainer,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.6f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Filled.PhoneDisabled, contentDescription = null, tint = CrimsonAlert, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = "Zəng çatmır! ${formatAzn(driver.debtAzn)} borcla qaçıb.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = CrimsonAlert,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                OutlinedButton(
                                    onClick = { onFireDriver(driver) },
                                    border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.7f)),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                    modifier = Modifier.testTag("driver_remove_btn_${driver.id}")
                                ) {
                                    Text("Sil", style = MaterialTheme.typography.labelMedium, color = CrimsonAlert, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    if (status != DriverStatus.FLED) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Yorğunluq: %${driver.fatiguePct}", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                            LinearProgressIndicator(
                                progress = { driver.fatiguePct / 100f },
                                modifier = Modifier.weight(1f).height(6.dp).clip(CircleShape),
                                color = if (driver.fatiguePct > 70) CrimsonAlert else EmeraldProfit,
                                trackColor = SlateElevated
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { onRestDriver(driver) },
                                enabled = driver.fatiguePct > 5,
                                border = BorderStroke(1.dp, SlateBorder),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.Hotel, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("İstirahət (₼ 18)", style = MaterialTheme.typography.labelMedium)
                            }
                            OutlinedButton(
                                onClick = { assignTargetDriver = driver },
                                enabled = vehicles.isNotEmpty(),
                                border = BorderStroke(1.dp, AmberPrimary.copy(alpha = 0.6f)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.SwapHoriz, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Maşın Təyin", style = MaterialTheme.typography.labelMedium, color = AmberBright)
                            }
                            if (status == DriverStatus.ACTIVE) {
                                OutlinedButton(
                                    onClick = { onFireDriver(driver) },
                                    border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.4f)),
                                    contentPadding = PaddingValues(horizontal = 10.dp),
                                    modifier = Modifier.testTag("driver_fire_active_btn_${driver.id}")
                                ) {
                                    Icon(Icons.Filled.DeleteOutline, contentDescription = "İşdən çıxar", tint = CrimsonAlert, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(6.dp))
            Text("SÜRÜCÜ İŞƏ QƏBULU", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
        }

        items(GameCatalog.driverPool.filter { it.fullName !in activeHiredNames }, key = { it.id }) { cand ->
            val tierColor = when (cand.driverTier) {
                DriverTier.RISKY -> CrimsonAlert
                DriverTier.STANDARD -> SkyRoute
                DriverTier.PRO -> EmeraldProfit
            }
            val skillColor = if (cand.drivingSkillPct >= 80) EmeraldProfit else if (cand.drivingSkillPct >= 65) AmberBright else CrimsonAlert

            Surface(
                color = SlateCard,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, SlateBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(cand.fullName, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                Text("${cand.rating}★", style = MaterialTheme.typography.labelMedium, color = AmberBright)
                                Surface(color = tierColor.copy(alpha = 0.16f), shape = RoundedCornerShape(6.dp)) {
                                    Text(
                                        text = cand.driverTier.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = tierColor,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(cand.specialty, style = MaterialTheme.typography.bodyMedium, color = SkyRoute)
                        }
                        Button(
                            onClick = { onHireDriver(cand) },
                            enabled = balanceAzn >= cand.hireFeeAzn,
                            colors = ButtonDefaults.buttonColors(containerColor = AmberPrimary),
                            modifier = Modifier.testTag("hire_driver_btn_${cand.id}")
                        ) {
                            Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(formatAzn(cand.hireFeeAzn), fontWeight = FontWeight.Bold)
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Sürüş qabiliyyəti: %${cand.drivingSkillPct}", style = MaterialTheme.typography.labelMedium, color = skillColor, fontWeight = FontWeight.Bold)
                        LinearProgressIndicator(
                            progress = { cand.drivingSkillPct / 100f },
                            modifier = Modifier.weight(1f).height(6.dp).clip(CircleShape),
                            color = skillColor,
                            trackColor = SlateElevated
                        )
                    }
                }
            }
        }
    }

    assignTargetDriver?.let { driver ->
        AlertDialog(
            onDismissRequest = { assignTargetDriver = null },
            containerColor = SlateCard,
            title = { Text("${driver.fullName} üçün Taksi", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    vehicles.forEach { v ->
                        Surface(
                            onClick = {
                                onAssignDriver(driver.id, v.id)
                                assignTargetDriver = null
                            },
                            color = SlateElevated,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, SlateBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(modifier = Modifier.padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${v.plate} • ${v.modelName}", color = TextPrimary)
                                Text(GameCatalog.zoneMap[v.currentZoneId]?.name?.substringBefore(" /") ?: "", color = AmberBright)
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { assignTargetDriver = null }) { Text("Bağla") } }
        )
    }
}

@Composable
fun DealershipSubScreen(
    offices: List<OfficeEntity>,
    ownedVehicles: List<VehicleEntity>,
    balanceAzn: Long,
    onBuyVehicle: (TaxiModelSpec, String) -> Unit
) {
    val unlockedZones = remember(offices) {
        offices.filter { it.isUnlocked }.mapNotNull { GameCatalog.zoneMap[it.zoneId] }.ifEmpty { listOf(GameCatalog.zones.first()) }
    }
    var deliveryZoneId by remember(unlockedZones) { mutableStateOf(unlockedZones.first().id) }
    var isGalleryView by remember { mutableStateOf(true) }
    var zoomedSpec by remember { mutableStateOf<TaxiModelSpec?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            ZoneSelectorCard(
                unlockedZones = unlockedZones,
                selectedZoneId = deliveryZoneId,
                onSelectZone = { deliveryZoneId = it }
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("0 KM AVTOSALON & QALEREYA", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Text("${GameCatalog.taxiCatalog.size} rəsmi model — şəkillərə toxunub böyüdün", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        onClick = { isGalleryView = true },
                        color = if (isGalleryView) AmberPrimary else SlateElevated,
                        contentColor = if (isGalleryView) ObsidianBg else TextSecondary,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, if (isGalleryView) AmberBright else SlateBorder)
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Collections, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Qalereya", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                    Surface(
                        onClick = { isGalleryView = false },
                        color = if (!isGalleryView) AmberPrimary else SlateElevated,
                        contentColor = if (!isGalleryView) ObsidianBg else TextSecondary,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, if (!isGalleryView) AmberBright else SlateBorder)
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.DirectionsCar, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Siyahı", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        items(GameCatalog.taxiCatalog, key = { it.id }) { spec ->
            val canAfford = balanceAzn >= spec.priceAzn
            val ownedCount = ownedVehicles.count { it.specId == spec.id }

            Surface(
                color = SlateCard,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, if (canAfford) AmberPrimary.copy(alpha = 0.6f) else SlateBorder),
                modifier = Modifier.fillMaxWidth().testTag("dealership_car_${spec.id}")
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (isGalleryView) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(190.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { zoomedSpec = spec }
                        ) {
                            Image(
                                painter = painterResource(id = spec.imageRes),
                                contentDescription = spec.modelName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Row(
                                modifier = Modifier.align(Alignment.TopStart).padding(8.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(color = ObsidianBg.copy(alpha = 0.85f), shape = RoundedCornerShape(6.dp)) {
                                    Text(
                                        text = "0 KM • ${spec.tier.displayName}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AmberBright,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                    )
                                }
                                if (ownedCount > 0) {
                                    Surface(color = EmeraldContainer, shape = RoundedCornerShape(6.dp)) {
                                        Text(
                                            text = "Parkda: $ownedCount ədəd",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = EmeraldProfit,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                        }
                        Text(spec.modelName, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                        Text(
                            text = "${spec.fuelLabel} • ${spec.fareMultiplier}x Tarif • Etibar: %${spec.reliabilityScore} • Plan: ${formatAzn(spec.dailyPlanAzn)}/gün",
                            style = MaterialTheme.typography.labelMedium,
                            color = EmeraldProfit
                        )
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(id = spec.imageRes),
                                contentDescription = spec.modelName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(width = 116.dp, height = 86.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { zoomedSpec = spec }
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Surface(color = AmberContainer, shape = RoundedCornerShape(6.dp)) {
                                    Text(
                                        text = "${spec.tier.displayName} • ${spec.fareMultiplier}x Tarif",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AmberBright,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                    )
                                }
                                Text(spec.modelName, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                Text(
                                    text = "${spec.fuelLabel} • Plan: ${formatAzn(spec.dailyPlanAzn)}/gün",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = EmeraldProfit
                                )
                            }
                        }
                    }

                    Text(spec.description, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("0 KM SALON QİYMƏTİ", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            Text(formatAzn(spec.priceAzn), style = MaterialTheme.typography.titleLarge, color = AmberBright)
                        }
                        Button(
                            onClick = { onBuyVehicle(spec, deliveryZoneId) },
                            enabled = canAfford,
                            colors = ButtonDefaults.buttonColors(containerColor = AmberPrimary),
                            modifier = Modifier.testTag("buy_taxi_btn_${spec.id}")
                        ) {
                            Icon(Icons.Filled.ShoppingCart, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (canAfford) "Satın Al" else "Balans Çatmır", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    zoomedSpec?.let { spec ->
        AlertDialog(
            onDismissRequest = { zoomedSpec = null },
            containerColor = SlateCard,
            title = { Text(spec.modelName, color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Image(
                        painter = painterResource(id = spec.imageRes),
                        contentDescription = spec.modelName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().height(210.dp).clip(RoundedCornerShape(12.dp))
                    )
                    Text("${spec.tier.displayName} • ${spec.fuelLabel}", color = AmberBright, fontWeight = FontWeight.Bold)
                    Text("Orta sürət: ${spec.avgSpeedKmH} km/s • Dözümlülük: %${spec.reliabilityScore} • Tarif: ${spec.fareMultiplier}x", color = TextSecondary)
                    Text(spec.description, color = TextPrimary)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onBuyVehicle(spec, deliveryZoneId)
                        zoomedSpec = null
                    },
                    enabled = balanceAzn >= spec.priceAzn,
                    colors = ButtonDefaults.buttonColors(containerColor = AmberPrimary)
                ) { Text("Al (${formatAzn(spec.priceAzn)})", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { zoomedSpec = null }) { Text("Bağla") }
            }
        )
    }
}

@Composable
fun UsedMarketSubScreen(
    usedCars: List<UsedCarListingEntity>,
    offices: List<OfficeEntity>,
    balanceAzn: Long,
    onBuyUsedCar: (UsedCarListingEntity, String) -> Unit,
    onRefreshUsedCars: () -> Unit
) {
    val unlockedZones = remember(offices) {
        offices.filter { it.isUnlocked }.mapNotNull { GameCatalog.zoneMap[it.zoneId] }.ifEmpty { listOf(GameCatalog.zones.first()) }
    }
    var deliveryZoneId by remember(unlockedZones) { mutableStateOf(unlockedZones.first().id) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            ZoneSelectorCard(
                unlockedZones = unlockedZones,
                selectedZoneId = deliveryZoneId,
                onSelectZone = { deliveryZoneId = it }
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("2-Cİ ƏL & XARAB AVTOBAZAR", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Text("Ucuz xarab maşın al, Mağazadan detal alıb bərpa et!", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                }
                OutlinedButton(
                    onClick = onRefreshUsedCars,
                    border = BorderStroke(1.dp, AmberPrimary.copy(alpha = 0.6f)),
                    modifier = Modifier.testTag("refresh_used_cars_btn")
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = "Yenilə", tint = AmberBright, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Yenilə", color = AmberBright, style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        items(usedCars, key = { it.id }) { listing ->
            val spec = GameCatalog.modelById[listing.specId] ?: GameCatalog.taxiCatalog.first()
            val canAfford = balanceAzn >= listing.askingPriceAzn

            Surface(
                color = SlateCard,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(
                    width = 1.dp,
                    color = if (listing.isBroken) CrimsonAlert.copy(alpha = 0.65f) else if (canAfford) AmberPrimary.copy(alpha = 0.55f) else SlateBorder
                ),
                modifier = Modifier.fillMaxWidth().testTag("used_car_card_${listing.id}")
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = spec.imageRes),
                            contentDescription = listing.modelName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(width = 112.dp, height = 82.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Surface(color = SkyContainer, shape = RoundedCornerShape(6.dp)) {
                                    Text(
                                        text = spec.tier.displayName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SkyRoute,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                Surface(color = CrimsonContainer, shape = RoundedCornerShape(6.dp)) {
                                    Text(
                                        text = if (listing.isBroken) "XARAB / TƏMİRLİK" else "2-ci Əl",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CrimsonAlert,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(listing.modelName, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text(
                                text = "Yürüş: ${formatKm(listing.mileageKm)} • Vəz: %${listing.conditionPct} • Yağ: %${listing.oilHealthPct}",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary
                            )
                        }
                    }

                    Surface(
                        color = if (listing.isBroken) CrimsonContainer else SlateElevated,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, if (listing.isBroken) CrimsonAlert.copy(alpha = 0.5f) else AmberPrimary.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Usta rəyi: ${listing.defectNote}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (listing.isBroken) CrimsonAlert else AmberBright,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("BAZAR QİYMƏTİ (0 km: ${formatAzn(spec.priceAzn)})", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            Text(formatAzn(listing.askingPriceAzn), style = MaterialTheme.typography.titleLarge, color = EmeraldProfit)
                        }
                        Button(
                            onClick = { onBuyUsedCar(listing, deliveryZoneId) },
                            enabled = canAfford,
                            colors = ButtonDefaults.buttonColors(containerColor = AmberPrimary),
                            modifier = Modifier.testTag("buy_used_car_btn_${listing.id}")
                        ) {
                            Icon(Icons.Filled.ShoppingCart, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(if (canAfford) "2-ci Əl Al" else "Balans Çatmır", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ZoneSelectorCard(
    unlockedZones: List<com.example.model.CityZone>,
    selectedZoneId: String,
    onSelectZone: (String) -> Unit
) {
    Surface(
        color = SlateCard,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, SlateBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("TƏHVİL ZONASI SEÇİN", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(unlockedZones, key = { it.id }) { zone ->
                    Surface(
                        onClick = { onSelectZone(zone.id) },
                        color = if (selectedZoneId == zone.id) AmberPrimary else SlateElevated,
                        contentColor = if (selectedZoneId == zone.id) MaterialTheme.colorScheme.onPrimary else TextSecondary,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, if (selectedZoneId == zone.id) AmberBright else SlateBorder)
                    ) {
                        Text(
                            text = zone.name.substringBefore(" /"),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}
