package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.LocalTaxi
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.CompanyEntity
import com.example.data.local.DriverEntity
import com.example.data.local.TaxiOrderEntity
import com.example.data.local.TrafficFineEntity
import com.example.data.local.VehicleEntity
import com.example.model.GameCatalog
import com.example.model.TaxiTier
import com.example.model.VehicleStatus
import com.example.model.formatAzn
import com.example.model.formatKm
import com.example.ui.components.OrderTaxiPickerSheet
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarketScreen(
    company: CompanyEntity,
    orders: List<TaxiOrderEntity>,
    vehicles: List<VehicleEntity>,
    drivers: List<DriverEntity>,
    trafficFines: List<TrafficFineEntity>,
    selectedTierFilter: Int?,
    onTierFilterChange: (Int?) -> Unit,
    onRefreshOrders: () -> Unit,
    onRejectOrder: (TaxiOrderEntity) -> Unit,
    onDispatchOrder: (TaxiOrderEntity, VehicleEntity) -> Unit,
    onClaimCampaign: () -> Unit,
    onGoToDealership: () -> Unit,
    modifier: Modifier = Modifier
) {
    var pickingOrderId by remember { mutableStateOf<Long?>(null) }
    val pickingOrder = remember(orders, pickingOrderId) {
        orders.firstOrNull { it.id == pickingOrderId }
    }
    val driverMap = remember(drivers) { drivers.associateBy { it.id } }
    val unpaidFinesByVehicle = remember(trafficFines) {
        trafficFines.filter { !it.isPaid }.groupBy { it.vehicleId }.mapValues { it.value.size }
    }

    val filteredOrders = remember(orders, selectedTierFilter) {
        if (selectedTierFilter == null) orders
        else orders.filter { it.minTierLevel == selectedTierFilter }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        Surface(
            color = SlateCard,
            border = BorderStroke(1.dp, SlateBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Filled.NotificationsActive, contentDescription = null, tint = AmberBright, modifier = Modifier.size(18.dp))
                            Text("CANLI DİSPETÇER", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                        }
                        Text(
                            text = if (filteredOrders.isNotEmpty())
                                "${filteredOrders.size} canlı çağırış (60 san gözləmə)"
                            else
                                "Xətt açıqdır — yeni sifariş bildirişi gözlənilir",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                    OutlinedButton(
                        onClick = onRefreshOrders,
                        border = BorderStroke(1.dp, AmberPrimary.copy(alpha = 0.6f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = AmberBright),
                        modifier = Modifier.testTag("orders_refresh_btn")
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Çağırış Yoxla", modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Çağırış Al", style = MaterialTheme.typography.labelMedium)
                    }
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item {
                        OrderFilterChip("Hamısı", selectedTierFilter == null) { onTierFilterChange(null) }
                    }
                    items(TaxiTier.entries) { tier ->
                        OrderFilterChip(tier.displayName, selectedTierFilter == tier.level) { onTierFilterChange(tier.level) }
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                PartnerCampaignCard(
                    company = company,
                    onClaimCampaign = onClaimCampaign
                )
            }

            if (filteredOrders.isEmpty()) {
                item {
                    Surface(
                        color = SlateCard,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, SlateBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Filled.Radar, contentDescription = null, tint = AmberBright, modifier = Modifier.size(38.dp))
                            Text("Yeni Sifariş Bildirişi Gözlənilir...", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text(
                                "Taksi sifarişləri real vaxtda 1 dəqiqəlik bildiriş kimi gəlir. Gələn kimi uyğun sinif maşına yönləndirin, əks halda müştəri atkaz edə bilər.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                            Button(onClick = onRefreshOrders, colors = ButtonDefaults.buttonColors(containerColor = AmberPrimary)) {
                                Text("Yeni Çağırış Yoxla", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } else {
                items(filteredOrders, key = { it.id }) { order ->
                    TaxiOrderCard(
                        order = order,
                        hasCompatibleIdleTaxi = vehicles.any {
                            it.statusName == VehicleStatus.IDLE.name &&
                                it.tierLevel >= order.minTierLevel &&
                                it.assignedDriverId != null &&
                                (unpaidFinesByVehicle[it.id] ?: 0) < 3
                        },
                        onAcceptClick = { pickingOrderId = order.id },
                        onRejectClick = { onRejectOrder(order) }
                    )
                }
            }
        }
    }

    if (pickingOrder != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { pickingOrderId = null },
            sheetState = sheetState,
            containerColor = SlateCard,
            contentColor = TextPrimary
        ) {
            OrderTaxiPickerSheet(
                order = pickingOrder,
                vehicles = vehicles,
                driverMap = driverMap,
                unpaidFinesByVehicle = unpaidFinesByVehicle,
                onDispatch = { v ->
                    onDispatchOrder(pickingOrder, v)
                    pickingOrderId = null
                },
                onBuyCar = {
                    pickingOrderId = null
                    onGoToDealership()
                }
            )
        }
    }
}

@Composable
private fun PartnerCampaignCard(
    company: CompanyEntity,
    onClaimCampaign: () -> Unit
) {
    val target = company.campaignTargetRides.coerceAtLeast(1)
    val progress = company.campaignRidesProgress.coerceAtMost(target)
    val isReady = company.campaignRidesProgress >= target

    Surface(
        color = if (isReady) AmberContainer else SlateCard,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, if (isReady) AmberBright else SlateBorder),
        modifier = Modifier.fillMaxWidth().testTag("partner_campaign_card")
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = AmberBright, modifier = Modifier.size(19.dp))
                    Column {
                        Text("PARTNYOR KAMPANİYASI", style = MaterialTheme.typography.labelLarge, color = AmberBright)
                        Text("$progress / $target gediş • Mükafat: +${formatAzn(company.campaignRewardAzn)}", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                    }
                }
                if (isReady) {
                    Button(
                        onClick = onClaimCampaign,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldProfit),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("claim_campaign_btn")
                    ) {
                        Text("Bonusu Al", color = ObsidianBg, fontWeight = FontWeight.Bold)
                    }
                }
            }
            LinearProgressIndicator(
                progress = { progress / target.toFloat() },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                color = if (isReady) EmeraldProfit else AmberPrimary,
                trackColor = SlateElevated
            )
        }
    }
}

@Composable
private fun OrderFilterChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        color = if (selected) AmberPrimary else SlateElevated,
        contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else TextSecondary,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, if (selected) AmberBright else SlateBorder)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
        )
    }
}

@Composable
private fun TaxiOrderCard(
    order: TaxiOrderEntity,
    hasCompatibleIdleTaxi: Boolean,
    onAcceptClick: () -> Unit,
    onRejectClick: () -> Unit
) {
    val origin = GameCatalog.zoneMap[order.originZoneId]?.name ?: order.originZoneId
    val dest = if (order.isRegionalTour) "Azərbaycan Bölgələri" else (GameCatalog.zoneMap[order.destinationZoneId]?.name ?: order.destinationZoneId)
    val reqTier = TaxiTier.entries.firstOrNull { it.level == order.minTierLevel } ?: TaxiTier.ECONOM
    val isUrgent = order.remainingSeconds <= 15
    val timerFraction = (order.remainingSeconds / 60f).coerceIn(0f, 1f)

    Surface(
        color = SlateCard,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            width = if (isUrgent || order.isRegionalTour) 1.5.dp else 1.dp,
            color = when {
                isUrgent -> CrimsonAlert
                order.isRegionalTour -> AmberBright.copy(alpha = 0.75f)
                hasCompatibleIdleTaxi -> EmeraldProfit.copy(alpha = 0.55f)
                else -> SlateBorder
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("taxi_order_card_${order.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (order.isRegionalTour) {
                            Surface(color = AmberContainer, shape = RoundedCornerShape(6.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                ) {
                                    Icon(Icons.Filled.Explore, contentDescription = null, tint = AmberBright, modifier = Modifier.size(12.dp))
                                    Text("VIP TUR", style = MaterialTheme.typography.labelSmall, color = AmberBright, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        Surface(
                            color = if (hasCompatibleIdleTaxi) EmeraldContainer else SkyContainer,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "Tələb: ${reqTier.displayName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (hasCompatibleIdleTaxi) EmeraldProfit else SkyRoute,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                        Surface(color = SlateElevated, shape = RoundedCornerShape(6.dp)) {
                            Text(
                                text = order.passengerType,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(order.orderTitle, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(origin, style = MaterialTheme.typography.bodyMedium, color = AmberBright, fontWeight = FontWeight.SemiBold)
                        Icon(Icons.Filled.ArrowForward, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(13.dp))
                        Text(dest, style = MaterialTheme.typography.bodyMedium, color = EmeraldProfit, fontWeight = FontWeight.SemiBold)
                    }
                }

                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(formatAzn(order.fareAzn), style = MaterialTheme.typography.titleLarge, color = AmberBright)
                    Surface(
                        color = if (isUrgent) CrimsonContainer else AmberContainer,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Icon(Icons.Filled.Timer, contentDescription = "Qalan vaxt", tint = if (isUrgent) CrimsonAlert else AmberBright, modifier = Modifier.size(12.dp))
                            Text(
                                text = "${order.remainingSeconds} san",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isUrgent) CrimsonAlert else AmberBright,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            LinearProgressIndicator(
                progress = { timerFraction },
                modifier = Modifier.fillMaxWidth().height(4.dp).clip(CircleShape),
                color = if (isUrgent) CrimsonAlert else AmberPrimary,
                trackColor = SlateElevated
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Filled.Schedule, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(14.dp))
                        Text("~${order.durationSeconds} san", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Filled.LocalGasStation, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(14.dp))
                        Text(formatKm(order.distanceKm), style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = onRejectClick,
                        border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.55f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CrimsonAlert),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("reject_order_btn_${order.id}")
                    ) {
                        Text("Keç", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    }

                    Button(
                        onClick = onAcceptClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (hasCompatibleIdleTaxi) AmberPrimary else SlateElevated,
                            contentColor = if (hasCompatibleIdleTaxi) MaterialTheme.colorScheme.onPrimary else TextPrimary
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("accept_order_btn_${order.id}")
                    ) {
                        Icon(Icons.Filled.LocalTaxi, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Maşın Seç", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}
