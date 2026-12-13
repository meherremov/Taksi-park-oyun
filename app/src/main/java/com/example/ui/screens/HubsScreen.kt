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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.EvStation
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.OfficeEntity
import com.example.data.local.VehicleEntity
import com.example.model.CityZone
import com.example.model.GameCatalog
import com.example.model.formatAzn
import com.example.ui.theme.AmberBright
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberPrimary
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

@Composable
fun HubsScreen(
    offices: List<OfficeEntity>,
    vehicles: List<VehicleEntity>,
    balanceAzn: Long,
    onUnlockOffice: (String) -> Unit,
    onUpgradeModule: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val officeMap = remember(offices) { offices.associateBy { it.zoneId } }
    val unlockedCount = remember(offices) { offices.count { it.isUnlocked } }
    val dailyCorpIncome = remember(offices) {
        offices.filter { it.isUnlocked && it.corporateLevel > 0 }.sumOf { office ->
            val base = GameCatalog.zoneMap[office.zoneId]?.baseOfficeIncomePerDay ?: 60L
            base * office.corporateLevel
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Surface(
                color = SlateCard,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, SlateBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("OFİSLƏR VƏ QARAJLAR", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                        Text(
                            "Yeni Bakı zonalarını açın, şarj/yuma boksları qurun və korporativ müştərilərdən günlük sabit gəlir əldə edin.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Surface(
                        color = EmeraldContainer,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, EmeraldProfit.copy(alpha = 0.5f))
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.End
                        ) {
                            Text("KORPORATİV", style = MaterialTheme.typography.labelSmall, color = EmeraldProfit)
                            Text("${formatAzn(dailyCorpIncome)}/gün", style = MaterialTheme.typography.titleMedium, color = EmeraldProfit)
                            Text("$unlockedCount / ${GameCatalog.zones.size} zona", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        }
                    }
                }
            }
        }

        val sortedZones = GameCatalog.zones.sortedByDescending { officeMap[it.id]?.isUnlocked == true }
        items(sortedZones, key = { it.id }) { zone ->
            val office = officeMap[zone.id]
            val parkedHere = vehicles.count { it.currentZoneId == zone.id }
            ZoneOfficeCard(
                zone = zone,
                office = office,
                parkedCount = parkedHere,
                balanceAzn = balanceAzn,
                onUnlock = { onUnlockOffice(zone.id) },
                onUpgradeModule = { mod -> onUpgradeModule(zone.id, mod) }
            )
        }
    }
}

@Composable
private fun ZoneOfficeCard(
    zone: CityZone,
    office: OfficeEntity?,
    parkedCount: Int,
    balanceAzn: Long,
    onUnlock: () -> Unit,
    onUpgradeModule: (String) -> Unit
) {
    val isUnlocked = office?.isUnlocked == true
    Surface(
        color = SlateCard,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, if (isUnlocked) AmberPrimary.copy(alpha = 0.45f) else SlateBorder),
        modifier = Modifier.fillMaxWidth().testTag("office_card_${zone.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(
                            imageVector = if (isUnlocked) Icons.Filled.Apartment else Icons.Filled.Lock,
                            contentDescription = zone.name,
                            tint = if (isUnlocked) AmberBright else TextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(zone.name, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    }
                    Spacer(Modifier.height(3.dp))
                    Text("${zone.district} • ${zone.description}", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                }

                if (!isUnlocked) {
                    val canAfford = balanceAzn >= zone.unlockCostAzn
                    Button(
                        onClick = onUnlock,
                        enabled = canAfford,
                        colors = ButtonDefaults.buttonColors(containerColor = AmberPrimary),
                        modifier = Modifier.testTag("unlock_office_btn_${zone.id}")
                    ) {
                        Icon(Icons.Filled.LockOpen, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(formatAzn(zone.unlockCostAzn), fontWeight = FontWeight.Bold)
                    }
                } else {
                    Surface(color = AmberContainer, shape = RoundedCornerShape(8.dp)) {
                        Text(
                            text = "$parkedCount taksi",
                            style = MaterialTheme.typography.labelMedium,
                            color = AmberBright,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            if (isUnlocked && office != null) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OfficeModuleRow(
                        icon = Icons.Filled.HeadsetMic,
                        iconTint = AmberBright,
                        title = "Dispetçer Ofisi (Sv.${office.dispatcherLevel}/5)",
                        benefit = "Bu zonadan sifarişlər +${office.dispatcherLevel * 7}% baha",
                        cost = 1_800L * (office.dispatcherLevel + 1),
                        isMax = office.dispatcherLevel >= 5,
                        canAfford = balanceAzn >= 1_800L * (office.dispatcherLevel + 1),
                        onUpgrade = { onUpgradeModule("DISPATCH") }
                    )
                    OfficeModuleRow(
                        icon = Icons.Filled.EvStation,
                        iconTint = SkyRoute,
                        title = "Şarj & Yuma Boksu (Sv.${office.chargerWashLevel}/5)",
                        benefit = "Yanacaq, təmir və yuma -${(office.chargerWashLevel * 8).coerceAtMost(35)}%",
                        cost = 2_200L * (office.chargerWashLevel + 1),
                        isMax = office.chargerWashLevel >= 5,
                        canAfford = balanceAzn >= 2_200L * (office.chargerWashLevel + 1),
                        onUpgrade = { onUpgradeModule("CHARGER") }
                    )
                    OfficeModuleRow(
                        icon = Icons.Filled.BusinessCenter,
                        iconTint = EmeraldProfit,
                        title = "Korporativ Müqavilələr (Sv.${office.corporateLevel}/5)",
                        benefit = "Günlük sabit gəlir: +${formatAzn(zone.baseOfficeIncomePerDay * office.corporateLevel)}",
                        cost = 2_800L * (office.corporateLevel + 1),
                        isMax = office.corporateLevel >= 5,
                        canAfford = balanceAzn >= 2_800L * (office.corporateLevel + 1),
                        onUpgrade = { onUpgradeModule("CORPORATE") }
                    )
                }
            }
        }
    }
}

@Composable
private fun OfficeModuleRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    benefit: String,
    cost: Long,
    isMax: Boolean,
    canAfford: Boolean,
    onUpgrade: () -> Unit
) {
    Surface(
        color = SlateElevated,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, SlateBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(18.dp))
                Column {
                    Text(title, style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                    Text(benefit, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                }
            }

            if (isMax) {
                Surface(color = SkyContainer, shape = RoundedCornerShape(8.dp)) {
                    Text("MAKS", style = MaterialTheme.typography.labelSmall, color = SkyRoute, modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp))
                }
            } else {
                OutlinedButton(
                    onClick = onUpgrade,
                    enabled = canAfford,
                    border = BorderStroke(1.dp, if (canAfford) AmberPrimary else SlateBorder),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Filled.ArrowUpward, contentDescription = null, modifier = Modifier.size(14.dp), tint = if (canAfford) AmberBright else TextMuted)
                    Spacer(Modifier.width(4.dp))
                    Text(formatAzn(cost), style = MaterialTheme.typography.labelMedium, color = if (canAfford) AmberBright else TextMuted)
                }
            }
        }
    }
}
