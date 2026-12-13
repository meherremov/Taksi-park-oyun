package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.PartInventoryEntity
import com.example.data.local.VehicleEntity
import com.example.model.GameCatalog
import com.example.model.SparePartSpec
import com.example.model.VehicleStatus
import com.example.model.formatAzn
import com.example.ui.theme.AmberBright
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberPrimary
import com.example.ui.theme.CrimsonAlert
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
fun PartsStoreSubScreen(
    partsInventory: List<PartInventoryEntity>,
    vehicles: List<VehicleEntity>,
    balanceAzn: Long,
    onBuyPart: (SparePartSpec) -> Unit,
    onUsePart: (String, VehicleEntity) -> Unit
) {
    val stockMap = remember(partsInventory) { partsInventory.associate { it.partId to it.quantity } }
    val totalStock = remember(partsInventory) { partsInventory.sumOf { it.quantity } }
    var applyTargetPart by remember { mutableStateOf<SparePartSpec?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Surface(
                color = SlateCard,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, AmberPrimary.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Filled.Storefront, contentDescription = null, tint = AmberBright, modifier = Modifier.size(26.dp))
                        Column {
                            Text("SAHİBKAR EHTİYAT HİSSƏ MAĞAZASI", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text("Xarab maşınları təmir etmək və avadanlıq quraşdırmaq üçün anbara detal alın.", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        }
                    }
                    Surface(color = EmeraldContainer, shape = RoundedCornerShape(10.dp)) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Filled.Inventory2, contentDescription = null, tint = EmeraldProfit, modifier = Modifier.size(16.dp))
                            Text("Anbar: $totalStock", style = MaterialTheme.typography.labelLarge, color = EmeraldProfit)
                        }
                    }
                }
            }
        }

        items(GameCatalog.sparePartsCatalog, key = { it.id }) { part ->
            val stock = stockMap[part.id] ?: 0
            val canAfford = balanceAzn >= part.priceAzn

            Surface(
                color = SlateCard,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, if (stock > 0) EmeraldProfit.copy(alpha = 0.5f) else SlateBorder),
                modifier = Modifier.fillMaxWidth().testTag("parts_store_card_${part.id}")
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Surface(color = SkyContainer, shape = RoundedCornerShape(6.dp)) {
                                    Text(
                                        text = part.categoryLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SkyRoute,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                    )
                                }
                                Surface(color = AmberContainer, shape = RoundedCornerShape(6.dp)) {
                                    Text(
                                        text = part.effectSummary,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AmberBright,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Text(part.name, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text(part.description, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        }

                        Surface(
                            color = if (stock > 0) EmeraldContainer else SlateElevated,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "Stok: $stock",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (stock > 0) EmeraldProfit else TextSecondary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = { onBuyPart(part) },
                            enabled = canAfford,
                            colors = ButtonDefaults.buttonColors(containerColor = AmberPrimary),
                            modifier = Modifier.weight(1f).testTag("buy_part_btn_${part.id}")
                        ) {
                            Icon(Icons.Filled.ShoppingCart, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Al (${formatAzn(part.priceAzn)})", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = { applyTargetPart = part },
                            enabled = stock > 0 && vehicles.isNotEmpty(),
                            border = BorderStroke(1.dp, if (stock > 0) EmeraldProfit.copy(alpha = 0.7f) else SlateBorder),
                            modifier = Modifier.weight(1f).testTag("use_part_btn_${part.id}")
                        ) {
                            Icon(Icons.Filled.Build, contentDescription = null, tint = if (stock > 0) EmeraldProfit else TextSecondary, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = "Maşına Tax",
                                color = if (stock > 0) EmeraldProfit else TextSecondary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }

    applyTargetPart?.let { part ->
        AlertDialog(
            onDismissRequest = { applyTargetPart = null },
            containerColor = SlateCard,
            title = { Text("${part.name} tətbiq et", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(part.effectSummary, color = AmberBright, style = MaterialTheme.typography.labelLarge)
                    vehicles.forEach { v ->
                        val isEnRoute = v.statusName == VehicleStatus.EN_ROUTE.name
                        val isBroken = v.statusName == VehicleStatus.BREAKDOWN.name
                        Surface(
                            onClick = {
                                if (!isEnRoute) {
                                    onUsePart(part.id, v)
                                    applyTargetPart = null
                                }
                            },
                            enabled = !isEnRoute,
                            color = SlateElevated,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, if (isBroken) CrimsonAlert else SlateBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${v.plate} • ${v.modelName}", color = TextPrimary, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        text = when {
                                            isEnRoute -> "Sifarişdədir (gözləyin)"
                                            isBroken -> "XARAB • Vəziyyət: %${v.conditionPct}"
                                            part.id == "gps_dvr" && v.hasDvrEquipped -> "DVR artıq quraşdırılıb"
                                            else -> "Vəziyyət: %${v.conditionPct} • Yağ: %${v.oilHealthPct}"
                                        },
                                        color = if (isBroken) CrimsonAlert else TextSecondary,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                                if (!isEnRoute) {
                                    Text("Seç", color = EmeraldProfit, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { applyTargetPart = null }) { Text("Bağla") } }
        )
    }
}
