package com.example.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.CarCrash
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalTaxi
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Route
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.CompanyEntity
import com.example.data.local.OfficeEntity
import com.example.data.local.TaxiOrderEntity
import com.example.data.local.VehicleEntity
import com.example.model.CityZone
import com.example.model.GameCatalog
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
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.roundToInt

@Composable
fun MapScreen(
    company: CompanyEntity,
    vehicles: List<VehicleEntity>,
    offices: List<OfficeEntity>,
    activeOrders: List<TaxiOrderEntity>,
    onNavigateToOrders: () -> Unit,
    onNavigateToOffices: () -> Unit,
    onSelectVehicle: (Long) -> Unit,
    onClaimMission: (bit: Int, rewardAzn: Long, title: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedZoneId by remember(company.homeZoneId) { mutableStateOf(company.homeZoneId) }
    val officeMap = remember(offices) { offices.associateBy { it.zoneId } }
    val orderMap = remember(activeOrders) { activeOrders.associateBy { it.id } }
    val enRouteVehicles = remember(vehicles) {
        vehicles.filter { it.statusName == VehicleStatus.EN_ROUTE.name && it.destinationZoneId != null }
    }
    val brokenVehicles = remember(vehicles) {
        vehicles.filter { it.statusName == VehicleStatus.BREAKDOWN.name }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Baku & Absheron Live Map
        item {
            Surface(
                color = SlateCard,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, SlateBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.Route, contentDescription = null, tint = AmberBright, modifier = Modifier.size(20.dp))
                            Text(
                                text = "BAKI & ABŞERON CANLI XƏRİTƏSİ",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                        }
                        Surface(
                            color = if (enRouteVehicles.isNotEmpty()) SkyContainer else SlateElevated,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "${enRouteVehicles.size} taksi sifarişdə",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (enRouteVehicles.isNotEmpty()) SkyRoute else TextSecondary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    BakuTaxiMapCanvas(
                        officeMap = officeMap,
                        enRouteVehicles = enRouteVehicles,
                        brokenVehicles = brokenVehicles,
                        selectedZoneId = selectedZoneId,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1.42f)
                            .clip(RoundedCornerShape(14.dp))
                    )

                    Spacer(Modifier.height(10.dp))

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(GameCatalog.zones, key = { it.id }) { zone ->
                            val isUnlocked = officeMap[zone.id]?.isUnlocked == true
                            val isSelected = selectedZoneId == zone.id
                            Surface(
                                onClick = { selectedZoneId = zone.id },
                                color = if (isSelected) AmberPrimary else SlateElevated,
                                contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else TextPrimary,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) AmberBright else if (isUnlocked) EmeraldProfit.copy(alpha = 0.4f) else SlateBorder
                                ),
                                modifier = Modifier.testTag("map_zone_chip_${zone.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isUnlocked) Icons.Filled.LocationOn else Icons.Filled.Lock,
                                        contentDescription = zone.name,
                                        modifier = Modifier.size(13.dp),
                                        tint = if (isSelected) MaterialTheme.colorScheme.onPrimary else if (isUnlocked) EmeraldProfit else TextMuted
                                    )
                                    Text(
                                        text = zone.name,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Selected Zone Info Banner
        item {
            val zone = GameCatalog.zoneMap[selectedZoneId] ?: GameCatalog.zones.first()
            val office = officeMap[zone.id]
            val parkedHere = vehicles.count { it.currentZoneId == zone.id && it.statusName == VehicleStatus.IDLE.name }
            SelectedZoneBanner(
                zone = zone,
                office = office,
                parkedCount = parkedHere,
                onOpenOrders = onNavigateToOrders,
                onOpenOffices = onNavigateToOffices
            )
        }

        if (brokenVehicles.isNotEmpty()) {
            items(brokenVehicles, key = { "broken_${it.id}" }) { broken ->
                Surface(
                    onClick = { onSelectVehicle(broken.id) },
                    color = CrimsonContainer,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.75f)),
                    modifier = Modifier.fillMaxWidth().testTag("map_broken_card_${broken.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Filled.CarCrash, contentDescription = null, tint = CrimsonAlert, modifier = Modifier.size(22.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("XƏTDƏ QƏZA: ${broken.plate} • ${broken.modelName}", style = MaterialTheme.typography.titleMedium, color = CrimsonAlert)
                            Text(broken.breakdownReason ?: "Texniki nasazlıq", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                        }
                        Text("Təmir Et →", style = MaterialTheme.typography.labelLarge, color = AmberBright, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Active Real-Time Rides
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "CANLI SİFARİŞLƏR (${enRouteVehicles.size})",
                    style = MaterialTheme.typography.labelLarge,
                    color = TextSecondary
                )
                if (enRouteVehicles.isEmpty()) {
                    Text(
                        text = "Sifariş lövhəsinə keç →",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AmberBright,
                        modifier = Modifier
                            .clickable(onClick = onNavigateToOrders)
                            .padding(vertical = 4.dp)
                    )
                }
            }
        }

        if (enRouteVehicles.isEmpty()) {
            item {
                Surface(
                    color = SlateCard,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, SlateBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.LocalTaxi, contentDescription = null, tint = AmberBright, modifier = Modifier.size(32.dp))
                        Text("Hazırda xətdə aktiv sifariş yoxdur", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text(
                            "Real vaxt rejimində maşınlarınızı Bakı məhəllələrinə yönləndirib gəlir qazanın.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        Button(
                            onClick = onNavigateToOrders,
                            colors = ButtonDefaults.buttonColors(containerColor = AmberPrimary),
                            modifier = Modifier.testTag("map_empty_go_orders_btn")
                        ) {
                            Icon(Icons.Filled.ReceiptLong, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Sifariş Seç", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            items(enRouteVehicles, key = { it.id }) { vehicle ->
                val order = vehicle.activeOrderId?.let { orderMap[it] }
                val originName = GameCatalog.zoneMap[vehicle.currentZoneId]?.name ?: vehicle.currentZoneId
                val destName = GameCatalog.zoneMap[vehicle.destinationZoneId]?.name ?: "-"
                val pct = (vehicle.routeProgress * 100).roundToInt().coerceIn(0, 100)
                val remainingSecs = ((1f - vehicle.routeProgress) * vehicle.rideDurationSeconds).roundToInt().coerceAtLeast(1)

                Surface(
                    onClick = { onSelectVehicle(vehicle.id) },
                    color = SlateCard,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, SkyRoute.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${vehicle.plate} • ${vehicle.modelName}", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                Text("$originName → $destName (${formatKm(vehicle.totalRouteKm)})", style = MaterialTheme.typography.bodyMedium, color = SkyRoute)
                            }
                            if (order != null) {
                                Surface(color = AmberContainer, shape = RoundedCornerShape(8.dp)) {
                                    Text(
                                        text = "+${formatAzn(order.fareAzn)}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = AmberBright,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            LinearProgressIndicator(
                                progress = { vehicle.routeProgress.coerceIn(0f, 1f) },
                                modifier = Modifier.weight(1f).height(7.dp).clip(CircleShape),
                                color = SkyRoute,
                                trackColor = SlateElevated
                            )
                            Text("~$remainingSecs san (%$pct)", style = MaterialTheme.typography.labelMedium, color = TextPrimary)
                        }
                    }
                }
            }
        }

        // Daily Missions Section
        item {
            DailyMissionsCard(
                company = company,
                vehicles = vehicles,
                onClaimMission = onClaimMission
            )
        }
    }
}

@Composable
private fun DailyMissionsCard(
    company: CompanyEntity,
    vehicles: List<VehicleEntity>,
    onClaimMission: (Int, Long, String) -> Unit
) {
    val allClean = vehicles.isNotEmpty() && vehicles.all { it.cleanlinessPct >= 80 }
    Surface(
        color = SlateCard,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, SlateBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = AmberBright, modifier = Modifier.size(18.dp))
                Text("GÜNLÜK TAPŞIRIQLAR (GÜN ${company.dayNumber})", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            }

            MissionRow(
                title = "5 Şəhər Sifarişi Tamamla",
                progressText = "${company.dailyRidesCompleted.coerceAtMost(5)} / 5",
                isReady = company.dailyRidesCompleted >= 5,
                isClaimed = (company.dailyMissionRewardedMask and 1) != 0,
                rewardAzn = 160L,
                onClaim = { onClaimMission(1, 160L, "5 Şəhər Sifarişi") }
            )
            MissionRow(
                title = "2 Hava Limanı / Sumqayıt Reysi",
                progressText = "${company.dailyAirportRides.coerceAtMost(2)} / 2",
                isReady = company.dailyAirportRides >= 2,
                isClaimed = (company.dailyMissionRewardedMask and 2) != 0,
                rewardAzn = 240L,
                onClaim = { onClaimMission(2, 240L, "Hava Limanı / Sumqayıt Reysləri") }
            )
            MissionRow(
                title = "Təmiz Park (Bütün maşınlar 80%+)",
                progressText = if (allClean) "Hazır" else "Yuma lazımdır",
                isReady = allClean,
                isClaimed = (company.dailyMissionRewardedMask and 4) != 0,
                rewardAzn = 95L,
                onClaim = { onClaimMission(4, 95L, "Təmiz Avtopark") }
            )
        }
    }
}

@Composable
private fun MissionRow(
    title: String,
    progressText: String,
    isReady: Boolean,
    isClaimed: Boolean,
    rewardAzn: Long,
    onClaim: () -> Unit
) {
    Surface(
        color = SlateElevated,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, if (isReady && !isClaimed) EmeraldProfit.copy(alpha = 0.6f) else SlateBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
                Text("Status: $progressText • Mükafat: ${formatAzn(rewardAzn)}", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            }
            when {
                isClaimed -> {
                    Icon(Icons.Filled.CheckCircle, contentDescription = "Alınıb", tint = EmeraldProfit, modifier = Modifier.size(22.dp))
                }
                isReady -> {
                    Button(
                        onClick = onClaim,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldProfit),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text("Götür", fontWeight = FontWeight.Bold, color = ObsidianBg)
                    }
                }
                else -> {
                    Surface(color = SlateCard, shape = RoundedCornerShape(6.dp)) {
                        Text(progressText, style = MaterialTheme.typography.labelSmall, color = TextSecondary, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun SelectedZoneBanner(
    zone: CityZone,
    office: OfficeEntity?,
    parkedCount: Int,
    onOpenOrders: () -> Unit,
    onOpenOffices: () -> Unit
) {
    val isUnlocked = office?.isUnlocked == true
    Surface(
        color = SlateCard,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, SlateBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isUnlocked) AmberContainer else SlateElevated),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isUnlocked) Icons.Filled.Apartment else Icons.Filled.Lock,
                    contentDescription = zone.name,
                    tint = if (isUnlocked) AmberBright else TextMuted,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("${zone.name} (${zone.district})", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Text(
                    text = if (isUnlocked && office != null) {
                        "Dispetçer Sv.${office.dispatcherLevel} • Tələb: ${zone.demandMultiplier}x • Parkda $parkedCount taksi"
                    } else {
                        "${zone.description} • Açılış: ${formatAzn(zone.unlockCostAzn)}"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
            Button(
                onClick = if (isUnlocked) onOpenOrders else onOpenOffices,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isUnlocked) AmberPrimary else SlateElevated,
                    contentColor = if (isUnlocked) MaterialTheme.colorScheme.onPrimary else TextPrimary
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text(if (isUnlocked) "Sifariş" else "Zonanı Aç", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun BakuTaxiMapCanvas(
    officeMap: Map<String, OfficeEntity>,
    enRouteVehicles: List<VehicleEntity>,
    brokenVehicles: List<VehicleEntity>,
    selectedZoneId: String,
    modifier: Modifier = Modifier
) {
    val textMeasurer: TextMeasurer = rememberTextMeasurer()
    val infiniteTransition = rememberInfiniteTransition(label = "taxiRadar")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(animation = tween(1400), repeatMode = RepeatMode.Reverse),
        label = "pulseAlpha"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF0E1521), Color(0xFF131D2D), Color(0xFF0B1929))
            )
        )

        // Baku Bay / Caspian Sea contour along south-east
        val bayPath = Path().apply {
            moveTo(0f, h * 0.80f)
            cubicTo(w * 0.25f, h * 0.72f, w * 0.50f, h * 0.70f, w * 0.65f, h * 0.68f)
            cubicTo(w * 0.80f, h * 0.64f, w * 0.90f, h * 0.58f, w, h * 0.56f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(
            path = bayPath,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF0D253C), Color(0xFF071625)),
                startY = h * 0.56f,
                endY = h
            )
        )

        val gridColor = Color(0xFF1E293B).copy(alpha = 0.55f)
        for (i in 1..6) {
            drawLine(gridColor, Offset(w * (i / 7f), 0f), Offset(w * (i / 7f), h), strokeWidth = 1f)
        }
        for (j in 1..4) {
            drawLine(gridColor, Offset(0f, h * (j / 5f)), Offset(w, h * (j / 5f)), strokeWidth = 1f)
        }

        // Baku Road Network
        GameCatalog.roadLinks.forEach { link ->
            val from = GameCatalog.zoneMap[link.fromId] ?: return@forEach
            val to = GameCatalog.zoneMap[link.toId] ?: return@forEach
            val p1 = Offset(from.mapX * w, from.mapY * h)
            val p2 = Offset(to.mapX * w, to.mapY * h)
            val unlocked = (officeMap[from.id]?.isUnlocked == true) && (officeMap[to.id]?.isUnlocked == true)
            drawLine(
                color = if (unlocked) AmberPrimary.copy(alpha = 0.45f) else Color(0xFF334155).copy(alpha = 0.7f),
                start = p1,
                end = p2,
                strokeWidth = if (unlocked) 3.5f else 2f,
                cap = StrokeCap.Round,
                pathEffect = if (unlocked) null else PathEffect.dashPathEffect(floatArrayOf(9f, 8f))
            )
        }

        // Moving Taxis
        enRouteVehicles.forEach { v ->
            val from = GameCatalog.zoneMap[v.currentZoneId] ?: return@forEach
            val to = GameCatalog.zoneMap[v.destinationZoneId] ?: return@forEach
            val p1 = Offset(from.mapX * w, from.mapY * h)
            val p2 = Offset(to.mapX * w, to.mapY * h)
            drawLine(SkyRoute.copy(alpha = 0.72f), p1, p2, strokeWidth = 4.5f, cap = StrokeCap.Round)

            val pos = Offset(
                p1.x + (p2.x - p1.x) * v.routeProgress.coerceIn(0f, 1f),
                p1.y + (p2.y - p1.y) * v.routeProgress.coerceIn(0f, 1f)
            )
            drawCircle(SkyRoute.copy(alpha = 0.28f * pulse), radius = 15f, center = pos)
            drawCircle(AmberBright, radius = 7f, center = pos)
            drawCircle(Color.White, radius = 7f, center = pos, style = Stroke(width = 2f))
        }

        // Broken Down Taxis in Crimson
        brokenVehicles.forEach { v ->
            val from = GameCatalog.zoneMap[v.currentZoneId] ?: return@forEach
            val to = v.destinationZoneId?.let { GameCatalog.zoneMap[it] }
            val pos = if (to != null) {
                val p1 = Offset(from.mapX * w, from.mapY * h)
                val p2 = Offset(to.mapX * w, to.mapY * h)
                Offset(
                    p1.x + (p2.x - p1.x) * v.routeProgress.coerceIn(0f, 1f),
                    p1.y + (p2.y - p1.y) * v.routeProgress.coerceIn(0f, 1f)
                )
            } else {
                Offset(from.mapX * w, from.mapY * h)
            }
            drawCircle(CrimsonAlert.copy(alpha = 0.35f * pulse), radius = 18f, center = pos)
            drawCircle(CrimsonAlert, radius = 8f, center = pos)
            drawCircle(Color.White, radius = 8f, center = pos, style = Stroke(width = 2f))
        }

        // Zones
        GameCatalog.zones.forEach { zone ->
            val pos = Offset(zone.mapX * w, zone.mapY * h)
            val isUnlocked = officeMap[zone.id]?.isUnlocked == true
            val isSelected = selectedZoneId == zone.id

            if (isSelected) {
                drawCircle(AmberPrimary.copy(alpha = 0.28f * pulse), radius = 18f, center = pos)
            }
            drawCircle(
                color = when {
                    isSelected -> AmberBright
                    isUnlocked -> EmeraldProfit
                    else -> Color(0xFF475569)
                },
                radius = if (isSelected) 8.5f else 6.5f,
                center = pos
            )
            drawCircle(ObsidianBg, radius = if (isSelected) 8.5f else 6.5f, center = pos, style = Stroke(width = 2f))

            val shortLabel = zone.name.substringBefore(" /")
            val layout = textMeasurer.measure(
                text = shortLabel,
                style = TextStyle(
                    color = if (isSelected) AmberBright else if (isUnlocked) TextPrimary else TextSecondary,
                    fontSize = 9.5.sp,
                    fontWeight = if (isSelected || isUnlocked) FontWeight.Bold else FontWeight.Normal
                )
            )
            val lx = (pos.x - layout.size.width / 2f).coerceIn(4f, w - layout.size.width - 4f)
            val ly = if (pos.y > h * 0.80f) pos.y - layout.size.height - 9f else pos.y + 10f
            drawText(layout, topLeft = Offset(lx, ly))
        }
    }
}
