package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.YukParkiDatabase
import com.example.data.repository.GameRepository
import com.example.ui.FleetSubTab
import com.example.ui.GameViewModel
import com.example.ui.MainTab
import com.example.ui.components.IncomingOrderNotificationBanner
import com.example.ui.components.OrderTaxiPickerSheet
import com.example.ui.components.TopCommandHud
import com.example.ui.components.TycoonBottomBar
import com.example.ui.components.TycoonNavigationRail
import com.example.ui.screens.FinanceScreen
import com.example.ui.screens.FleetScreen
import com.example.ui.screens.HubsScreen
import com.example.ui.screens.MapScreen
import com.example.ui.screens.MarketScreen
import com.example.ui.screens.RegistrationScreen
import com.example.ui.theme.AmberBright
import com.example.ui.theme.AmberPrimary
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateCard
import com.example.ui.theme.SlateElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.YukParkiTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = YukParkiDatabase.getInstance(applicationContext)
        val repository = GameRepository(db.gameDao())
        val factory = GameViewModel.factory(repository)

        setContent {
            YukParkiTheme {
                val viewModel: GameViewModel = viewModel(factory = factory)
                TaksiParkiApp(viewModel = viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaksiParkiApp(viewModel: GameViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showParkSettingsDialog by remember { mutableStateOf(false) }
    var bannerPickingOrderId by remember { mutableStateOf<Long?>(null) }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { msg ->
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg)
        }
    }

    val company = uiState.company
    if (company == null) {
        RegistrationScreen(
            onRegister = viewModel::registerCompany
        )
        return
    }

    BackHandler(enabled = uiState.currentTab != MainTab.MAP) {
        viewModel.selectTab(MainTab.MAP)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        val useRail = maxWidth >= 720.dp

        Scaffold(
            containerColor = ObsidianBg,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                TopCommandHud(
                    company = company,
                    idleCount = uiState.idleVehicleCount,
                    totalFleetCount = uiState.vehicles.size,
                    unpaidFinesCount = uiState.unpaidFinesCount,
                    speed = uiState.simulationSpeed,
                    canClaimBonus = uiState.canClaimDailyBonus,
                    onSpeedChange = viewModel::setSimulationSpeed,
                    onClaimBonus = viewModel::claimDailyBonus,
                    onRenameCompany = { showParkSettingsDialog = true },
                    onBalanceClick = { viewModel.selectTab(MainTab.FINANCE) },
                    onFleetClick = { viewModel.selectTab(MainTab.FLEET) },
                    onFinesClick = viewModel::openFinesScreen
                )
            },
            bottomBar = {
                if (!useRail) {
                    TycoonBottomBar(
                        currentTab = uiState.currentTab,
                        liveOrdersCount = uiState.availableOrders.size,
                        onSelectTab = viewModel::selectTab
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Row(modifier = Modifier.fillMaxSize()) {
                    if (useRail) {
                        TycoonNavigationRail(
                            currentTab = uiState.currentTab,
                            liveOrdersCount = uiState.availableOrders.size,
                            onSelectTab = viewModel::selectTab
                        )
                    }

                    Column(modifier = Modifier.weight(1f).fillMaxSize()) {
                        when (uiState.currentTab) {
                            MainTab.MAP -> {
                                MapScreen(
                                    company = company,
                                    vehicles = uiState.vehicles,
                                    offices = uiState.offices,
                                    activeOrders = uiState.activeOrders,
                                    onNavigateToOrders = { viewModel.selectTab(MainTab.ORDERS) },
                                    onNavigateToOffices = { viewModel.selectTab(MainTab.OFFICES) },
                                    onSelectVehicle = { id ->
                                        viewModel.selectVehicle(id)
                                        viewModel.selectFleetSubTab(FleetSubTab.VEHICLES)
                                        viewModel.selectTab(MainTab.FLEET)
                                    },
                                    onClaimMission = viewModel::claimDailyMission
                                )
                            }

                            MainTab.ORDERS -> {
                                MarketScreen(
                                    company = company,
                                    orders = uiState.availableOrders,
                                    vehicles = uiState.vehicles,
                                    drivers = uiState.drivers,
                                    trafficFines = uiState.trafficFines,
                                    selectedTierFilter = uiState.selectedOrderTierFilter,
                                    onTierFilterChange = viewModel::setOrderTierFilter,
                                    onRefreshOrders = viewModel::refreshOrders,
                                    onRejectOrder = viewModel::rejectOrder,
                                    onDispatchOrder = viewModel::dispatchOrder,
                                    onClaimCampaign = viewModel::claimCampaignReward,
                                    onGoToDealership = {
                                        viewModel.selectFleetSubTab(FleetSubTab.DEALERSHIP)
                                        viewModel.selectTab(MainTab.FLEET)
                                    }
                                )
                            }

                        MainTab.FLEET -> {
                            FleetScreen(
                                vehicles = uiState.vehicles,
                                drivers = uiState.drivers,
                                offices = uiState.offices,
                                usedCars = uiState.usedCars,
                                partsInventory = uiState.partsInventory,
                                trafficFines = uiState.trafficFines,
                                balanceAzn = company.balanceAzn,
                                subTab = uiState.fleetSubTab,
                                selectedVehicle = uiState.selectedVehicle,
                                onSelectSubTab = viewModel::selectFleetSubTab,
                                onSelectVehicle = viewModel::selectVehicle,
                                onFindOrder = viewModel::findOrderForVehicle,
                                onRepairVehicle = viewModel::repairVehicle,
                                onEmergencyRepair = viewModel::emergencyRepairBreakdown,
                                onServiceOil = viewModel::serviceOilAndTires,
                                onToggleInsurance = viewModel::toggleInsurance,
                                onToggleAutoDispatch = viewModel::toggleAutoDispatch,
                                onBuyPart = { part -> viewModel.buySparePart(part, 1) },
                                onUsePart = viewModel::useSparePart,
                                onWashVehicle = viewModel::washVehicle,
                                onSellVehicle = viewModel::sellVehicle,
                                onRenamePlate = viewModel::updateVehiclePlate,
                                onRepositionVehicle = viewModel::repositionVehicle,
                                onAssignDriver = viewModel::assignDriver,
                                onHireDriver = viewModel::hireDriver,
                                onRestDriver = viewModel::restDriver,
                                onGiveDriverGrace = viewModel::giveDriverGrace,
                                onDemandDriverPayment = viewModel::demandDriverPayment,
                                onFireDriver = viewModel::fireOrRemoveDriver,
                                onBuyVehicle = viewModel::buyVehicle,
                                onBuyUsedCar = viewModel::buyUsedCar,
                                onRefreshUsedCars = viewModel::refreshUsedCars,
                                onOpenFines = viewModel::openFinesScreen
                            )
                        }

                        MainTab.OFFICES -> {
                            HubsScreen(
                                offices = uiState.offices,
                                vehicles = uiState.vehicles,
                                balanceAzn = company.balanceAzn,
                                onUnlockOffice = viewModel::unlockOffice,
                                onUpgradeModule = viewModel::upgradeOfficeModule
                            )
                        }

                        MainTab.FINANCE -> {
                            FinanceScreen(
                                company = company,
                                vehicles = uiState.vehicles,
                                offices = uiState.offices,
                                transactions = uiState.transactions,
                                trafficFines = uiState.trafficFines,
                                reviews = uiState.reviews,
                                subTab = uiState.financeSubTab,
                                onSelectSubTab = viewModel::selectFinanceSubTab,
                                onTakeLoanOffer = viewModel::takeLoanOffer,
                                onRepayLoan = viewModel::repayLoan,
                                onPayFine = viewModel::payTrafficFine,
                                onPayAllFines = viewModel::payAllTrafficFines
                            )
                        }
                    }
                }
            }

                val liveNotification = uiState.activeNotificationOrder
                val showFloatingBanner = liveNotification != null &&
                    uiState.currentTab != MainTab.ORDERS &&
                    bannerPickingOrderId == null

                AnimatedVisibility(
                    visible = showFloatingBanner,
                    enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
                    exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    if (liveNotification != null) {
                        IncomingOrderNotificationBanner(
                            order = liveNotification,
                            totalLiveCount = uiState.availableOrders.size,
                            onAssignClick = { bannerPickingOrderId = liveNotification.id },
                            onRejectClick = { viewModel.rejectOrder(liveNotification) },
                            onMinimizeClick = { viewModel.dismissNotificationBanner(liveNotification.id) }
                        )
                    }
                }
            }
        }
    }

    val bannerPickingOrder = remember(uiState.availableOrders, bannerPickingOrderId) {
        uiState.availableOrders.firstOrNull { it.id == bannerPickingOrderId }
    }
    if (bannerPickingOrder != null) {
        val driverMap = remember(uiState.drivers) { uiState.drivers.associateBy { it.id } }
        val unpaidFinesByVehicle = remember(uiState.trafficFines) {
            uiState.trafficFines.filter { !it.isPaid }.groupBy { it.vehicleId }.mapValues { it.value.size }
        }
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { bannerPickingOrderId = null },
            sheetState = sheetState,
            containerColor = SlateCard,
            contentColor = TextPrimary
        ) {
            OrderTaxiPickerSheet(
                order = bannerPickingOrder,
                vehicles = uiState.vehicles,
                driverMap = driverMap,
                unpaidFinesByVehicle = unpaidFinesByVehicle,
                onDispatch = { v ->
                    viewModel.dispatchOrder(bannerPickingOrder, v)
                    bannerPickingOrderId = null
                },
                onBuyCar = {
                    bannerPickingOrderId = null
                    viewModel.selectFleetSubTab(FleetSubTab.DEALERSHIP)
                    viewModel.selectTab(MainTab.FLEET)
                }
            )
        }
    }

    // Road Dilemma Random Event Dialog
    uiState.activeDilemma?.let { dilemma ->
        AlertDialog(
            onDismissRequest = viewModel::dismissDilemma,
            containerColor = SlateCard,
            icon = {
                Icon(Icons.Filled.WarningAmber, contentDescription = null, tint = AmberBright, modifier = Modifier.size(32.dp))
            },
            title = { Text(dilemma.title, color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(dilemma.description, color = TextSecondary)
                    Surface(
                        onClick = { viewModel.resolveDilemma(dilemma, true) },
                        color = SlateElevated,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, AmberPrimary.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(dilemma.optionATitle, style = MaterialTheme.typography.titleMedium, color = AmberBright)
                            Text(dilemma.optionASubtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        }
                    }
                    Surface(
                        onClick = { viewModel.resolveDilemma(dilemma, false) },
                        color = SlateElevated,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, SlateBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(dilemma.optionBTitle, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text(dilemma.optionBSubtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        }
                    }
                }
            },
            confirmButton = {}
        )
    }

    // Company Rename & New Game Reset Dialog
    if (showParkSettingsDialog) {
        var nameInput by remember(company.companyName) { mutableStateOf(company.companyName) }
        AlertDialog(
            onDismissRequest = { showParkSettingsDialog = false },
            containerColor = SlateCard,
            title = { Text("Taksi Parkı Ayarları", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("Taksi parkı adı") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("rename_company_input")
                    )
                    Spacer(Modifier.height(4.dp))
                    OutlinedButton(
                        onClick = {
                            showParkSettingsDialog = false
                            viewModel.resetGameForNewPlayer()
                        },
                        border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.7f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CrimsonAlert),
                        modifier = Modifier.fillMaxWidth().testTag("reset_game_btn")
                    ) {
                        Icon(Icons.Filled.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Oyunu Sıfırla (Yeni Qeydiyyat)", fontWeight = FontWeight.Bold)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.renameCompany(nameInput)
                        showParkSettingsDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AmberPrimary)
                ) { Text("Saxla", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showParkSettingsDialog = false }) { Text("Bağla") }
            }
        )
    }
}
