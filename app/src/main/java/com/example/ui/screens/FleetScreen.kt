package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CarCrash
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalCarWash
import androidx.compose.material.icons.filled.LocalTaxi
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.OilBarrel
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.Sell
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.DriverEntity
import com.example.data.local.OfficeEntity
import com.example.data.local.PartInventoryEntity
import com.example.data.local.TrafficFineEntity
import com.example.data.local.UsedCarListingEntity
import com.example.data.local.VehicleEntity
import com.example.data.repository.GameRepository
import com.example.model.DriverCandidate
import com.example.model.DriverStatus
import com.example.model.GameCatalog
import com.example.model.SparePartSpec
import com.example.model.TaxiModelSpec
import com.example.model.VehicleStatus
import com.example.model.formatAzn
import com.example.model.formatKm
import com.example.ui.FleetSubTab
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
fun FleetScreen(
    vehicles: List<VehicleEntity>,
    drivers: List<DriverEntity>,
    offices: List<OfficeEntity>,
    usedCars: List<UsedCarListingEntity>,
    partsInventory: List<PartInventoryEntity>,
    trafficFines: List<TrafficFineEntity>,
    balanceAzn: Long,
    subTab: FleetSubTab,
    selectedVehicle: VehicleEntity?,
    onSelectSubTab: (FleetSubTab) -> Unit,
    onSelectVehicle: (Long) -> Unit,
    onFindOrder: (VehicleEntity) -> Unit,
    onRepairVehicle: (VehicleEntity) -> Unit,
    onEmergencyRepair: (VehicleEntity) -> Unit,
    onServiceOil: (VehicleEntity) -> Unit,
    onToggleInsurance: (VehicleEntity) -> Unit,
    onToggleAutoDispatch: (VehicleEntity) -> Unit,
    onBuyPart: (SparePartSpec) -> Unit,
    onUsePart: (String, VehicleEntity) -> Unit,
    onWashVehicle: (VehicleEntity) -> Unit,
    onSellVehicle: (VehicleEntity) -> Unit,
    onRenamePlate: (VehicleEntity, String) -> Unit,
    onRepositionVehicle: (VehicleEntity, String) -> Unit,
    onAssignDriver: (Long, Long) -> Unit,
    onHireDriver: (DriverCandidate) -> Unit,
    onRestDriver: (DriverEntity) -> Unit,
    onGiveDriverGrace: (DriverEntity) -> Unit,
    onDemandDriverPayment: (DriverEntity) -> Unit,
    onFireDriver: (DriverEntity) -> Unit,
    onBuyVehicle: (TaxiModelSpec, String) -> Unit,
    onBuyUsedCar: (UsedCarListingEntity, String) -> Unit,
    onRefreshUsedCars: () -> Unit,
    onOpenFines: () -> Unit,
    modifier: Modifier = Modifier
) {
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
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.LocalTaxi, contentDescription = null, tint = AmberBright, modifier = Modifier.size(20.dp))
                    Text("AVTOPARK (${vehicles.size})", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item {
                        FleetSubTabPill(stringResource(R.string.tab_vehicles), subTab == FleetSubTab.VEHICLES) {
                            onSelectSubTab(FleetSubTab.VEHICLES)
                        }
                    }
                    item {
                        FleetSubTabPill(stringResource(R.string.tab_parts_store), subTab == FleetSubTab.PARTS_STORE) {
                            onSelectSubTab(FleetSubTab.PARTS_STORE)
                        }
                    }
                    item {
                        FleetSubTabPill(stringResource(R.string.tab_drivers), subTab == FleetSubTab.DRIVERS) {
                            onSelectSubTab(FleetSubTab.DRIVERS)
                        }
                    }
                    item {
                        FleetSubTabPill(stringResource(R.string.tab_buy), subTab == FleetSubTab.DEALERSHIP) {
                            onSelectSubTab(FleetSubTab.DEALERSHIP)
                        }
                    }
                    item {
                        FleetSubTabPill(stringResource(R.string.tab_used_cars), subTab == FleetSubTab.USED_MARKET) {
                            onSelectSubTab(FleetSubTab.USED_MARKET)
                        }
                    }
                }
            }
        }

        when (subTab) {
            FleetSubTab.VEHICLES -> {
                VehiclesSubScreen(
                    vehicles = vehicles,
                    drivers = drivers,
                    offices = offices,
                    partsInventory = partsInventory,
                    trafficFines = trafficFines,
                    selectedVehicle = selectedVehicle,
                    onSelectVehicle = onSelectVehicle,
                    onFindOrder = onFindOrder,
                    onRepairVehicle = onRepairVehicle,
                    onEmergencyRepair = onEmergencyRepair,
                    onServiceOil = onServiceOil,
                    onToggleInsurance = onToggleInsurance,
                    onToggleAutoDispatch = onToggleAutoDispatch,
                    onUsePart = onUsePart,
                    onOpenPartsStore = { onSelectSubTab(FleetSubTab.PARTS_STORE) },
                    onOpenUsedMarket = { onSelectSubTab(FleetSubTab.USED_MARKET) },
                    onOpenDealership = { onSelectSubTab(FleetSubTab.DEALERSHIP) },
                    onOpenFines = onOpenFines,
                    onWashVehicle = onWashVehicle,
                    onSellVehicle = onSellVehicle,
                    onRenamePlate = onRenamePlate,
                    onRepositionVehicle = onRepositionVehicle,
                    onAssignDriver = onAssignDriver
                )
            }
            FleetSubTab.PARTS_STORE -> {
                PartsStoreSubScreen(
                    partsInventory = partsInventory,
                    vehicles = vehicles,
                    balanceAzn = balanceAzn,
                    onBuyPart = onBuyPart,
                    onUsePart = onUsePart
                )
            }
            FleetSubTab.DRIVERS -> {
                DriversSubScreen(
                    drivers = drivers,
                    vehicles = vehicles,
                    trafficFines = trafficFines,
                    balanceAzn = balanceAzn,
                    onHireDriver = onHireDriver,
                    onRestDriver = onRestDriver,
                    onAssignDriver = onAssignDriver,
                    onGiveDriverGrace = onGiveDriverGrace,
                    onDemandDriverPayment = onDemandDriverPayment,
                    onFireDriver = onFireDriver,
                    onOpenFines = onOpenFines
                )
            }
            FleetSubTab.DEALERSHIP -> {
                DealershipSubScreen(
                    offices = offices,
                    ownedVehicles = vehicles,
                    balanceAzn = balanceAzn,
                    onBuyVehicle = onBuyVehicle
                )
            }
            FleetSubTab.USED_MARKET -> {
                UsedMarketSubScreen(
                    usedCars = usedCars,
                    offices = offices,
                    balanceAzn = balanceAzn,
                    onBuyUsedCar = onBuyUsedCar,
                    onRefreshUsedCars = onRefreshUsedCars
                )
            }
        }
    }
}

@Composable
private fun FleetSubTabPill(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        color = if (selected) AmberPrimary else SlateElevated,
        contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else TextSecondary,
        shape = RoundedCornerShape(9.dp),
        border = BorderStroke(1.dp, if (selected) AmberBright else SlateBorder)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)
        )
    }
}

@Composable
private fun VehiclesSubScreen(
    vehicles: List<VehicleEntity>,
    drivers: List<DriverEntity>,
    offices: List<OfficeEntity>,
    partsInventory: List<PartInventoryEntity>,
    trafficFines: List<TrafficFineEntity>,
    selectedVehicle: VehicleEntity?,
    onSelectVehicle: (Long) -> Unit,
    onFindOrder: (VehicleEntity) -> Unit,
    onRepairVehicle: (VehicleEntity) -> Unit,
    onEmergencyRepair: (VehicleEntity) -> Unit,
    onServiceOil: (VehicleEntity) -> Unit,
    onToggleInsurance: (VehicleEntity) -> Unit,
    onToggleAutoDispatch: (VehicleEntity) -> Unit,
    onUsePart: (String, VehicleEntity) -> Unit,
    onOpenPartsStore: () -> Unit,
    onOpenUsedMarket: () -> Unit,
    onOpenDealership: () -> Unit,
    onOpenFines: () -> Unit,
    onWashVehicle: (VehicleEntity) -> Unit,
    onSellVehicle: (VehicleEntity) -> Unit,
    onRenamePlate: (VehicleEntity, String) -> Unit,
    onRepositionVehicle: (VehicleEntity, String) -> Unit,
    onAssignDriver: (Long, Long) -> Unit
) {
    if (vehicles.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize().padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                color = SlateCard,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Filled.CarCrash, contentDescription = null, tint = CrimsonAlert, modifier = Modifier.size(38.dp))
                    Text("Parkınızda hazırda maşın yoxdur!", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                    Text(
                        "Bank müsadirəsi və ya satış səbəbindən maşın qalmayıb. Avtosalondan 0 km və ya 2-ci Əl bazardan ucuz maşın alın.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = onOpenUsedMarket, colors = ButtonDefaults.buttonColors(containerColor = AmberPrimary)) {
                            Text("2-ci Əl Bazar", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(onClick = onOpenDealership, border = BorderStroke(1.dp, SlateBorder)) {
                            Text("Avtosalon 0 km", color = AmberBright)
                        }
                    }
                }
            }
        }
        return
    }

    val activeVehicle = remember(vehicles, selectedVehicle) {
        vehicles.firstOrNull { it.id == selectedVehicle?.id } ?: vehicles.firstOrNull()
    }
    val driverMap = remember(drivers) { drivers.associateBy { it.id } }
    val finesByVehicle = remember(trafficFines) {
        trafficFines.filter { !it.isPaid }.groupBy { it.vehicleId }
    }

    var plateDialogVehicle by remember { mutableStateOf<VehicleEntity?>(null) }
    var sellDialogVehicle by remember { mutableStateOf<VehicleEntity?>(null) }
    var dispatchDialogVehicle by remember { mutableStateOf<VehicleEntity?>(null) }
    var assignDriverVehicle by remember { mutableStateOf<VehicleEntity?>(null) }
    var warehouseDialogVehicle by remember { mutableStateOf<VehicleEntity?>(null) }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 680.dp

        if (isWide) {
            Row(
                modifier = Modifier.fillMaxSize().padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LazyColumn(
                    modifier = Modifier.weight(0.38f).fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(vehicles, key = { it.id }) { vehicle ->
                        TaxiListRowCard(
                            vehicle = vehicle,
                            unpaidFinesCount = finesByVehicle[vehicle.id]?.size ?: 0,
                            isSelected = activeVehicle?.id == vehicle.id,
                            onClick = { onSelectVehicle(vehicle.id) }
                        )
                    }
                }
                Box(
                    modifier = Modifier.weight(0.62f).fillMaxHeight().verticalScroll(rememberScrollState())
                ) {
                    if (activeVehicle != null) {
                        TaxiShowcaseDetailCard(
                            vehicle = activeVehicle,
                            driver = activeVehicle.assignedDriverId?.let { driverMap[it] },
                            vehicleFines = finesByVehicle[activeVehicle.id].orEmpty(),
                            totalWarehouseParts = partsInventory.sumOf { it.quantity },
                            onFindOrder = { onFindOrder(activeVehicle) },
                            onRepair = { onRepairVehicle(activeVehicle) },
                            onEmergencyRepair = { onEmergencyRepair(activeVehicle) },
                            onServiceOil = { onServiceOil(activeVehicle) },
                            onToggleInsurance = { onToggleInsurance(activeVehicle) },
                            onToggleAutoDispatch = { onToggleAutoDispatch(activeVehicle) },
                            onOpenWarehouse = { warehouseDialogVehicle = activeVehicle },
                            onOpenFines = onOpenFines,
                            onWash = { onWashVehicle(activeVehicle) },
                            onSell = { sellDialogVehicle = activeVehicle },
                            onReposition = { dispatchDialogVehicle = activeVehicle },
                            onChangePlate = { plateDialogVehicle = activeVehicle },
                            onChangeDriver = { assignDriverVehicle = activeVehicle }
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(vehicles, key = { it.id }) { vehicle ->
                            Box(modifier = Modifier.width(220.dp)) {
                                TaxiListRowCard(
                                    vehicle = vehicle,
                                    unpaidFinesCount = finesByVehicle[vehicle.id]?.size ?: 0,
                                    isSelected = activeVehicle?.id == vehicle.id,
                                    onClick = { onSelectVehicle(vehicle.id) }
                                )
                            }
                        }
                    }
                }
                if (activeVehicle != null) {
                    item {
                        TaxiShowcaseDetailCard(
                            vehicle = activeVehicle,
                            driver = activeVehicle.assignedDriverId?.let { driverMap[it] },
                            vehicleFines = finesByVehicle[activeVehicle.id].orEmpty(),
                            totalWarehouseParts = partsInventory.sumOf { it.quantity },
                            onFindOrder = { onFindOrder(activeVehicle) },
                            onRepair = { onRepairVehicle(activeVehicle) },
                            onEmergencyRepair = { onEmergencyRepair(activeVehicle) },
                            onServiceOil = { onServiceOil(activeVehicle) },
                            onToggleInsurance = { onToggleInsurance(activeVehicle) },
                            onToggleAutoDispatch = { onToggleAutoDispatch(activeVehicle) },
                            onOpenWarehouse = { warehouseDialogVehicle = activeVehicle },
                            onOpenFines = onOpenFines,
                            onWash = { onWashVehicle(activeVehicle) },
                            onSell = { sellDialogVehicle = activeVehicle },
                            onReposition = { dispatchDialogVehicle = activeVehicle },
                            onChangePlate = { plateDialogVehicle = activeVehicle },
                            onChangeDriver = { assignDriverVehicle = activeVehicle }
                        )
                    }
                }
            }
        }
    }

    warehouseDialogVehicle?.let { v ->
        val stockMap = partsInventory.associate { it.partId to it.quantity }
        AlertDialog(
            onDismissRequest = { warehouseDialogVehicle = null },
            containerColor = SlateCard,
            title = { Text("Anbar Detalları (${v.plate})", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    GameCatalog.sparePartsCatalog.forEach { part ->
                        val qty = stockMap[part.id] ?: 0
                        Surface(
                            onClick = {
                                if (qty > 0) {
                                    onUsePart(part.id, v)
                                    warehouseDialogVehicle = null
                                }
                            },
                            enabled = qty > 0,
                            color = SlateElevated,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, if (qty > 0) EmeraldProfit.copy(alpha = 0.55f) else SlateBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(part.name, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                                    Text(part.effectSummary, color = AmberBright, style = MaterialTheme.typography.bodyMedium)
                                }
                                Text(
                                    text = if (qty > 0) "Stok: $qty • Tax" else "Bitib",
                                    color = if (qty > 0) EmeraldProfit else TextSecondary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        warehouseDialogVehicle = null
                        onOpenPartsStore()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AmberPrimary)
                ) { Text("Mağazadan Al", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { warehouseDialogVehicle = null }) { Text("Bağla") }
            }
        )
    }

    plateDialogVehicle?.let { v ->
        var text by remember(v.id) { mutableStateOf(v.plate) }
        AlertDialog(
            onDismissRequest = { plateDialogVehicle = null },
            containerColor = SlateCard,
            title = { Text("Nömrə Nişanı", color = TextPrimary) },
            text = {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text("Dövlət Nömrəsi") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onRenamePlate(v, text)
                        plateDialogVehicle = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AmberPrimary)
                ) { Text("Saxla", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { plateDialogVehicle = null }) { Text("İmtina") }
            }
        )
    }

    sellDialogVehicle?.let { v ->
        val resale = GameRepository.calculateResaleValue(v)
        AlertDialog(
            onDismissRequest = { sellDialogVehicle = null },
            containerColor = SlateCard,
            title = { Text("Maşını Sat?", color = TextPrimary) },
            text = {
                Text("${v.modelName} (${v.plate}) ${formatAzn(resale)} qiymətinə satılacaq.", color = TextSecondary)
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSellVehicle(v)
                        sellDialogVehicle = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonAlert)
                ) { Text("Sat", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { sellDialogVehicle = null }) { Text("Ləğv Et") }
            }
        )
    }

    dispatchDialogVehicle?.let { v ->
        val unlockedZones = offices.filter { it.isUnlocked }.mapNotNull { GameCatalog.zoneMap[it.zoneId] }
        AlertDialog(
            onDismissRequest = { dispatchDialogVehicle = null },
            containerColor = SlateCard,
            title = { Text("Zona Dəyiş (${v.plate})", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    unlockedZones.filter { it.id != v.currentZoneId }.forEach { zone ->
                        val dist = GameCatalog.distanceBetween(v.currentZoneId, zone.id)
                        Surface(
                            onClick = {
                                onRepositionVehicle(v, zone.id)
                                dispatchDialogVehicle = null
                            },
                            color = SlateElevated,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, SlateBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(zone.name, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                                Text(formatKm(dist), color = AmberBright)
                            }
                        }
                    }
                    if (unlockedZones.size <= 1) {
                        Text("Yeni zona açmaq üçün 'Ofislər' bölməsinə keçin.", color = AmberBright)
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { dispatchDialogVehicle = null }) { Text("Bağla") } }
        )
    }

    assignDriverVehicle?.let { v ->
        val availableDrivers = drivers.filter { it.statusName != DriverStatus.FLED.name }
        AlertDialog(
            onDismissRequest = { assignDriverVehicle = null },
            containerColor = SlateCard,
            title = { Text("Sürücü Təyin Et", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (availableDrivers.isEmpty()) {
                        Text("Aktiv sürücü yoxdur. 'Sürücülər' bölməsindən işə götürün.", color = AmberBright)
                    } else {
                        availableDrivers.forEach { d ->
                            val selected = d.assignedVehicleId == v.id
                            Surface(
                                onClick = {
                                    onAssignDriver(d.id, v.id)
                                    assignDriverVehicle = null
                                },
                                color = if (selected) AmberContainer else SlateElevated,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, if (selected) AmberPrimary else SlateBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(d.fullName, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                                        Text("Sürüş: %${d.drivingSkillPct} • Yorğunluq: %${d.fatiguePct}", color = TextSecondary)
                                    }
                                    if (selected) Text("Aktiv", color = AmberBright)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { assignDriverVehicle = null }) { Text("Bağla") } }
        )
    }
}

@Composable
private fun TaxiListRowCard(
    vehicle: VehicleEntity,
    unpaidFinesCount: Int,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val spec = GameCatalog.modelById[vehicle.specId] ?: GameCatalog.taxiCatalog.first()
    val status = runCatching { VehicleStatus.valueOf(vehicle.statusName) }.getOrDefault(VehicleStatus.IDLE)
    val zoneName = GameCatalog.zoneMap[vehicle.currentZoneId]?.name?.substringBefore(" /") ?: vehicle.currentZoneId
    val statusColor = when (status) {
        VehicleStatus.IDLE -> EmeraldProfit
        VehicleStatus.EN_ROUTE -> SkyRoute
        VehicleStatus.MAINTENANCE, VehicleStatus.BREAKDOWN -> CrimsonAlert
    }
    val shortStatus = when (status) {
        VehicleStatus.IDLE -> "BOŞ"
        VehicleStatus.EN_ROUTE -> "YOLDA"
        VehicleStatus.MAINTENANCE -> "SERVİS"
        VehicleStatus.BREAKDOWN -> "XARAB"
    }

    Surface(
        onClick = onClick,
        color = SlateCard,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(
            width = if (isSelected || status == VehicleStatus.BREAKDOWN) 1.5.dp else 1.dp,
            color = if (status == VehicleStatus.BREAKDOWN) CrimsonAlert else if (isSelected) AmberPrimary else SlateBorder
        ),
        modifier = Modifier.fillMaxWidth().testTag("fleet_taxi_row_${vehicle.id}")
    ) {
        Column(modifier = Modifier.padding(11.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(vehicle.modelName, style = MaterialTheme.typography.labelLarge, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("${vehicle.plate} • ${spec.tier.displayName}", style = MaterialTheme.typography.bodyMedium, color = TextSecondary, maxLines = 1)
                }
                Surface(color = statusColor.copy(alpha = 0.16f), shape = RoundedCornerShape(6.dp)) {
                    Text(
                        text = shortStatus,
                        style = MaterialTheme.typography.labelSmall,
                        color = statusColor,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LinearProgressIndicator(
                    progress = { vehicle.conditionPct / 100f },
                    modifier = Modifier.weight(1f).height(5.dp).clip(CircleShape),
                    color = if (vehicle.conditionPct >= 70) EmeraldProfit else if (vehicle.conditionPct >= 45) AmberPrimary else CrimsonAlert,
                    trackColor = SlateElevated
                )
                if (unpaidFinesCount > 0) {
                    Text("⚠ $unpaidFinesCount cərimə", style = MaterialTheme.typography.labelSmall, color = CrimsonAlert, fontWeight = FontWeight.Bold)
                } else {
                    Text(zoneName, style = MaterialTheme.typography.labelSmall, color = AmberBright)
                }
            }
        }
    }
}

@Composable
private fun TaxiShowcaseDetailCard(
    vehicle: VehicleEntity,
    driver: DriverEntity?,
    vehicleFines: List<TrafficFineEntity>,
    totalWarehouseParts: Int,
    onFindOrder: () -> Unit,
    onRepair: () -> Unit,
    onEmergencyRepair: () -> Unit,
    onServiceOil: () -> Unit,
    onToggleInsurance: () -> Unit,
    onToggleAutoDispatch: () -> Unit,
    onOpenWarehouse: () -> Unit,
    onOpenFines: () -> Unit,
    onWash: () -> Unit,
    onSell: () -> Unit,
    onReposition: () -> Unit,
    onChangePlate: () -> Unit,
    onChangeDriver: () -> Unit
) {
    val spec = GameCatalog.modelById[vehicle.specId] ?: GameCatalog.taxiCatalog.first()
    val status = runCatching { VehicleStatus.valueOf(vehicle.statusName) }.getOrDefault(VehicleStatus.IDLE)
    val zoneName = GameCatalog.zoneMap[vehicle.currentZoneId]?.name?.substringBefore(" /") ?: vehicle.currentZoneId
    val destName = vehicle.destinationZoneId?.let { GameCatalog.zoneMap[it]?.name?.substringBefore(" /") ?: it }
    val resale = GameRepository.calculateResaleValue(vehicle)
    val statusColor = when (status) {
        VehicleStatus.IDLE -> EmeraldProfit
        VehicleStatus.EN_ROUTE -> SkyRoute
        VehicleStatus.MAINTENANCE, VehicleStatus.BREAKDOWN -> CrimsonAlert
    }

    val rawEmergencyCost = 115L + ((100 - vehicle.conditionPct) * 2L)
    val emergencyCost = if (vehicle.isInsured) (rawEmergencyCost * 0.30).roundToLong().coerceAtLeast(25L) else rawEmergencyCost
    val oilCost = 42L + (vehicle.tierLevel * 6L)
    val kaskoCost = 180L + (vehicle.tierLevel * 45L)
    val finesTotal = vehicleFines.sumOf { it.amountAzn }

    Surface(
        color = SlateCard,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, if (status == VehicleStatus.BREAKDOWN) CrimsonAlert else SlateBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(vehicle.modelName.uppercase(), style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(color = Color.White, shape = RoundedCornerShape(6.dp)) {
                            Text(
                                text = vehicle.plate,
                                style = MaterialTheme.typography.labelLarge,
                                color = Color(0xFF0F172A),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Surface(color = statusColor.copy(alpha = 0.16f), shape = RoundedCornerShape(6.dp)) {
                            Text(
                                text = status.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = statusColor,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        if (vehicle.hasDvrEquipped) {
                            Surface(color = SkyContainer, shape = RoundedCornerShape(6.dp)) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(Icons.Filled.Videocam, contentDescription = null, tint = SkyRoute, modifier = Modifier.size(12.dp))
                                    Text("DVR", style = MaterialTheme.typography.labelSmall, color = SkyRoute, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
                Surface(color = SlateElevated, shape = RoundedCornerShape(10.dp), border = BorderStroke(1.dp, SlateBorder)) {
                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), horizontalAlignment = Alignment.End) {
                        Text("BAZAR DƏYƏRİ", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        Text(formatAzn(resale), style = MaterialTheme.typography.labelLarge, color = AmberBright)
                    }
                }
            }

            if (vehicleFines.isNotEmpty()) {
                Surface(
                    onClick = onOpenFines,
                    color = CrimsonContainer,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.7f)),
                    modifier = Modifier.fillMaxWidth().testTag("vehicle_fines_alert_${vehicle.id}")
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
                            Icon(Icons.Filled.ReportProblem, contentDescription = null, tint = CrimsonAlert, modifier = Modifier.size(20.dp))
                            Column {
                                Text(
                                    text = "${vehicleFines.size} Ödənilməmiş DYP Cəriməsi (${formatAzn(finesTotal)})",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = CrimsonAlert
                                )
                                Text(
                                    text = vehicleFines.first().violationTitle + if (vehicleFines.size >= 3) " • XƏTDƏN BLOKLANIB!" else "",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextPrimary
                                )
                            }
                        }
                        Text("Ödə →", color = AmberBright, fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (status == VehicleStatus.BREAKDOWN) {
                Surface(
                    color = CrimsonContainer,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.8f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.CarCrash, contentDescription = null, tint = CrimsonAlert, modifier = Modifier.size(22.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("MAŞIN XARAB OLUB!", style = MaterialTheme.typography.titleMedium, color = CrimsonAlert)
                                Text(
                                    text = vehicle.breakdownReason ?: "Texniki nasazlıq səbəbindən hərəkət dayandırılıb.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextPrimary
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = onEmergencyRepair,
                                colors = ButtonDefaults.buttonColors(containerColor = CrimsonAlert),
                                modifier = Modifier.weight(1.2f).testTag("emergency_repair_btn_${vehicle.id}")
                            ) {
                                Icon(Icons.Filled.Build, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("Usta (${formatAzn(emergencyCost)})", fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = onOpenWarehouse,
                                border = BorderStroke(1.dp, AmberPrimary.copy(alpha = 0.7f)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.Inventory2, contentDescription = null, tint = AmberBright, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("Anbar ($totalWarehouseParts)", color = AmberBright, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(175.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(SlateElevated)
            ) {
                Image(
                    painter = painterResource(id = spec.imageRes),
                    contentDescription = stringResource(R.string.cd_vehicle_preview),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xCC0B0E14)), startY = 160f))
                )
                Row(
                    modifier = Modifier.align(Alignment.BottomStart).padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(color = Color(0xCC141A24), shape = RoundedCornerShape(7.dp)) {
                        Text(
                            text = "${spec.tier.displayName} • ${spec.fareMultiplier}x Tarif",
                            style = MaterialTheme.typography.labelMedium,
                            color = AmberBright,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    if (status == VehicleStatus.EN_ROUTE && destName != null) {
                        Surface(color = SkyContainer, shape = RoundedCornerShape(7.dp)) {
                            Text(
                                text = "$zoneName → $destName (%${(vehicle.routeProgress * 100).toInt()})",
                                style = MaterialTheme.typography.labelMedium,
                                color = SkyRoute,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TelemetryTile(
                    label = "VƏZİYYƏT",
                    value = "%${vehicle.conditionPct}",
                    accent = if (vehicle.conditionPct >= 70) EmeraldProfit else if (vehicle.conditionPct >= 45) AmberBright else CrimsonAlert,
                    modifier = Modifier.weight(1f)
                )
                TelemetryTile(
                    label = "YAĞ/TƏKƏR",
                    value = "%${vehicle.oilHealthPct}",
                    accent = if (vehicle.oilHealthPct >= 60) EmeraldProfit else if (vehicle.oilHealthPct >= 30) AmberBright else CrimsonAlert,
                    modifier = Modifier.weight(1f)
                )
                TelemetryTile(
                    label = "TƏMİZLİK",
                    value = "%${vehicle.cleanlinessPct}",
                    accent = if (vehicle.cleanlinessPct >= 75) SkyRoute else AmberBright,
                    modifier = Modifier.weight(1f)
                )
                TelemetryTile(
                    label = "YÜRÜŞ",
                    value = formatKm(vehicle.mileageKm),
                    accent = TextPrimary,
                    modifier = Modifier.weight(1f)
                )
            }

            // Auto-Dispatch & Kasko Insurance Controls
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    color = SlateElevated,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, if (vehicle.autoDispatchEnabled) EmeraldProfit.copy(alpha = 0.5f) else SlateBorder),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = if (vehicle.autoDispatchEnabled) EmeraldProfit else TextSecondary, modifier = Modifier.size(16.dp))
                            Column {
                                Text("Avto-Xətt", style = MaterialTheme.typography.labelMedium, color = TextPrimary)
                                Text(if (vehicle.autoDispatchEnabled) "Aktiv" else "Bağlı", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            }
                        }
                        Switch(
                            checked = vehicle.autoDispatchEnabled,
                            onCheckedChange = { onToggleAutoDispatch() },
                            colors = SwitchDefaults.colors(checkedThumbColor = ObsidianBg, checkedTrackColor = EmeraldProfit),
                            modifier = Modifier.testTag("auto_dispatch_switch_${vehicle.id}")
                        )
                    }
                }

                Surface(
                    onClick = onToggleInsurance,
                    color = if (vehicle.isInsured) EmeraldContainer else SlateElevated,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, if (vehicle.isInsured) EmeraldProfit.copy(alpha = 0.6f) else SlateBorder),
                    modifier = Modifier.weight(1f).testTag("kasko_toggle_btn_${vehicle.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Filled.Shield, contentDescription = null, tint = if (vehicle.isInsured) EmeraldProfit else AmberBright, modifier = Modifier.size(18.dp))
                        Column {
                            Text(if (vehicle.isInsured) "Kasko Aktiv ✓" else "Kasko Sığorta", style = MaterialTheme.typography.labelMedium, color = TextPrimary)
                            Text(
                                text = if (vehicle.isInsured) "Təmir -70%" else formatAzn(kaskoCost),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (vehicle.isInsured) EmeraldProfit else AmberBright
                            )
                        }
                    }
                }
            }

            Surface(
                color = SlateElevated,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, SlateBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.Person, contentDescription = null, tint = AmberBright, modifier = Modifier.size(20.dp))
                        Column {
                            Text(driver?.fullName ?: "Sürücü yoxdur", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text(
                                text = if (driver != null) "Sürüş: %${driver.drivingSkillPct} • Yorğunluq: %${driver.fatiguePct} • Zona: $zoneName" else "Sürücü təyin edin",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }
                    TextButton(onClick = onChangeDriver) {
                        Text("Dəyiş", color = AmberBright, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onFindOrder,
                    enabled = status == VehicleStatus.IDLE && vehicleFines.size < 3,
                    colors = ButtonDefaults.buttonColors(containerColor = AmberPrimary),
                    modifier = Modifier.weight(1.3f).testTag("taxi_find_order_btn")
                ) {
                    Icon(Icons.Filled.ReceiptLong, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(5.dp))
                    Text(stringResource(R.string.action_find_cargo), style = MaterialTheme.typography.labelLarge)
                }
                OutlinedButton(
                    onClick = onOpenWarehouse,
                    enabled = status != VehicleStatus.EN_ROUTE,
                    border = BorderStroke(1.dp, EmeraldProfit.copy(alpha = 0.6f)),
                    modifier = Modifier.weight(1f).testTag("open_warehouse_btn_${vehicle.id}")
                ) {
                    Icon(Icons.Filled.Inventory2, contentDescription = null, tint = EmeraldProfit, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Anbar ($totalWarehouseParts)", style = MaterialTheme.typography.labelMedium, color = EmeraldProfit)
                }
                Button(
                    onClick = onSell,
                    enabled = status != VehicleStatus.EN_ROUTE,
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonAlert),
                    contentPadding = PaddingValues(horizontal = 10.dp)
                ) {
                    Icon(Icons.Filled.Sell, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(stringResource(R.string.action_sell), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(
                    onClick = onRepair,
                    enabled = status != VehicleStatus.EN_ROUTE && vehicle.conditionPct < 100,
                    border = BorderStroke(1.dp, SlateBorder),
                    contentPadding = PaddingValues(horizontal = 8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Filled.Build, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(3.dp))
                    Text("Təmir", style = MaterialTheme.typography.labelSmall)
                }
                OutlinedButton(
                    onClick = onServiceOil,
                    enabled = status != VehicleStatus.EN_ROUTE && vehicle.oilHealthPct < 96,
                    border = BorderStroke(1.dp, AmberPrimary.copy(alpha = 0.45f)),
                    contentPadding = PaddingValues(horizontal = 8.dp),
                    modifier = Modifier.weight(1.1f).testTag("service_oil_btn_${vehicle.id}")
                ) {
                    Icon(Icons.Filled.OilBarrel, contentDescription = null, tint = AmberBright, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(3.dp))
                    Text("Yağ (${formatAzn(oilCost)})", style = MaterialTheme.typography.labelSmall, color = AmberBright)
                }
                OutlinedButton(
                    onClick = onWash,
                    enabled = status != VehicleStatus.EN_ROUTE && vehicle.cleanlinessPct < 98,
                    border = BorderStroke(1.dp, SkyRoute.copy(alpha = 0.5f)),
                    contentPadding = PaddingValues(horizontal = 8.dp),
                    modifier = Modifier.weight(0.9f).testTag("taxi_wash_btn")
                ) {
                    Icon(Icons.Filled.LocalCarWash, contentDescription = null, tint = SkyRoute, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(2.dp))
                    Text("Yuma", style = MaterialTheme.typography.labelSmall, color = SkyRoute)
                }
                OutlinedButton(
                    onClick = onReposition,
                    enabled = status == VehicleStatus.IDLE,
                    border = BorderStroke(1.dp, SlateBorder),
                    contentPadding = PaddingValues(horizontal = 8.dp),
                    modifier = Modifier.weight(0.8f)
                ) {
                    Icon(Icons.Filled.LocationOn, contentDescription = null, modifier = Modifier.size(14.dp))
                }
                OutlinedButton(
                    onClick = onChangePlate,
                    border = BorderStroke(1.dp, SlateBorder),
                    contentPadding = PaddingValues(horizontal = 8.dp),
                    modifier = Modifier.weight(0.8f)
                ) {
                    Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                }
            }
        }
    }
}

@Composable
private fun TelemetryTile(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Surface(
        color = SlateElevated,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, SlateBorder),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary, maxLines = 1)
            Spacer(Modifier.height(2.dp))
            Text(value, style = MaterialTheme.typography.titleMedium, color = accent, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
