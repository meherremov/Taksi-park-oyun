package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.local.CompanyEntity
import com.example.data.local.DriverEntity
import com.example.data.local.OfficeEntity
import com.example.data.local.PartInventoryEntity
import com.example.data.local.PassengerReviewEntity
import com.example.data.local.TaxiOrderEntity
import com.example.data.local.TrafficFineEntity
import com.example.data.local.TransactionEntity
import com.example.data.local.UsedCarListingEntity
import com.example.data.local.VehicleEntity
import com.example.data.repository.GameRepository
import com.example.model.BankLoanOffer
import com.example.model.DriverCandidate
import com.example.model.GameCatalog
import com.example.model.RoadDilemmaEvent
import com.example.model.SparePartSpec
import com.example.model.TaxiModelSpec
import com.example.model.VehicleStatus
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class MainTab {
    MAP,
    ORDERS,
    FLEET,
    OFFICES,
    FINANCE
}

enum class FleetSubTab {
    VEHICLES,
    PARTS_STORE,
    DRIVERS,
    DEALERSHIP,
    USED_MARKET
}

enum class FinanceSubTab {
    FINANCE,
    FINES,
    LEADERBOARD,
    REVIEWS
}

enum class SimulationSpeed(val multiplier: Int, val label: String) {
    PAUSED(0, "Pauza"),
    REALTIME(1, "1x"),
    FAST(2, "2x")
}

data class GameUiState(
    val isCheckingAuth: Boolean = false,
    val company: CompanyEntity? = null,
    val vehicles: List<VehicleEntity> = emptyList(),
    val drivers: List<DriverEntity> = emptyList(),
    val orders: List<TaxiOrderEntity> = emptyList(),
    val offices: List<OfficeEntity> = emptyList(),
    val usedCars: List<UsedCarListingEntity> = emptyList(),
    val partsInventory: List<PartInventoryEntity> = emptyList(),
    val trafficFines: List<TrafficFineEntity> = emptyList(),
    val reviews: List<PassengerReviewEntity> = emptyList(),
    val transactions: List<TransactionEntity> = emptyList(),
    val currentTab: MainTab = MainTab.MAP,
    val fleetSubTab: FleetSubTab = FleetSubTab.VEHICLES,
    val financeSubTab: FinanceSubTab = FinanceSubTab.FINANCE,
    val selectedVehicleId: Long? = null,
    val selectedOrderTierFilter: Int? = null,
    val simulationSpeed: SimulationSpeed = SimulationSpeed.REALTIME,
    val activeDilemma: RoadDilemmaEvent? = null,
    val dismissedNotificationIds: Set<Long> = emptySet()
) {
    val needsRegistration: Boolean get() = company == null
    val idleVehicleCount: Int get() = vehicles.count { it.statusName == VehicleStatus.IDLE.name }
    val availableOrders: List<TaxiOrderEntity> get() = orders.filter { it.status == "AVAILABLE" }
    val activeOrders: List<TaxiOrderEntity> get() = orders.filter { it.status == "ACTIVE" }
    val activeNotificationOrder: TaxiOrderEntity? get() = availableOrders.firstOrNull { it.id !in dismissedNotificationIds }
    val selectedVehicle: VehicleEntity? get() = vehicles.firstOrNull { it.id == selectedVehicleId } ?: vehicles.firstOrNull()
    val canClaimDailyBonus: Boolean get() = company != null && company.lastDailyBonusDay < company.dayNumber
    val unpaidFinesCount: Int get() = trafficFines.count { !it.isPaid }
}

private data class NavUiFilterState(
    val currentTab: MainTab = MainTab.MAP,
    val fleetSubTab: FleetSubTab = FleetSubTab.VEHICLES,
    val financeSubTab: FinanceSubTab = FinanceSubTab.FINANCE,
    val selectedVehicleId: Long? = null,
    val orderTierFilter: Int? = null,
    val speed: SimulationSpeed = SimulationSpeed.REALTIME,
    val activeDilemma: RoadDilemmaEvent? = null,
    val dismissedNotificationIds: Set<Long> = emptySet()
)

class GameViewModel(private val repository: GameRepository) : ViewModel() {

    private val navState = MutableStateFlow(NavUiFilterState())
    private var tickCounter = 0

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 16)
    val events: SharedFlow<String> = _events.asSharedFlow()

    val uiState: StateFlow<GameUiState> = combine(
        repository.companyFlow,
        repository.vehiclesFlow,
        repository.driversFlow,
        repository.ordersFlow,
        repository.officesFlow,
        repository.usedCarsFlow,
        repository.partsInventoryFlow,
        repository.trafficFinesFlow,
        repository.reviewsFlow,
        repository.transactionsFlow,
        navState
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val company = values[0] as CompanyEntity?
        @Suppress("UNCHECKED_CAST")
        val vehicles = values[1] as List<VehicleEntity>
        @Suppress("UNCHECKED_CAST")
        val drivers = values[2] as List<DriverEntity>
        @Suppress("UNCHECKED_CAST")
        val orders = values[3] as List<TaxiOrderEntity>
        @Suppress("UNCHECKED_CAST")
        val offices = values[4] as List<OfficeEntity>
        @Suppress("UNCHECKED_CAST")
        val usedCars = values[5] as List<UsedCarListingEntity>
        @Suppress("UNCHECKED_CAST")
        val partsInventory = values[6] as List<PartInventoryEntity>
        @Suppress("UNCHECKED_CAST")
        val trafficFines = values[7] as List<TrafficFineEntity>
        @Suppress("UNCHECKED_CAST")
        val reviews = values[8] as List<PassengerReviewEntity>
        @Suppress("UNCHECKED_CAST")
        val transactions = values[9] as List<TransactionEntity>
        val nav = values[10] as NavUiFilterState

        GameUiState(
            company = company,
            vehicles = vehicles,
            drivers = drivers,
            orders = orders,
            offices = offices,
            usedCars = usedCars,
            partsInventory = partsInventory,
            trafficFines = trafficFines,
            reviews = reviews,
            transactions = transactions,
            currentTab = nav.currentTab,
            fleetSubTab = nav.fleetSubTab,
            financeSubTab = nav.financeSubTab,
            selectedVehicleId = nav.selectedVehicleId ?: vehicles.firstOrNull()?.id,
            selectedOrderTierFilter = nav.orderTierFilter,
            simulationSpeed = nav.speed,
            activeDilemma = nav.activeDilemma,
            dismissedNotificationIds = nav.dismissedNotificationIds
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = GameUiState()
    )

    init {
        viewModelScope.launch {
            while (isActive) {
                delay(1_000L)
                val current = uiState.value
                val speed = navState.value.speed
                if (current.company != null && speed.multiplier > 0) {
                    val tickEvents = repository.advanceRealTimeTick(speed.multiplier)
                    tickEvents.forEach { _events.tryEmit(it) }

                    tickCounter += 1
                    val hasEnRoute = current.vehicles.any { it.statusName == VehicleStatus.EN_ROUTE.name }
                    if (hasEnRoute && tickCounter % 35 == 0 && navState.value.activeDilemma == null) {
                        navState.value = navState.value.copy(activeDilemma = GameCatalog.roadDilemmas.random())
                    }
                }
            }
        }
    }

    fun registerCompany(companyName: String, homeZoneId: String) {
        viewModelScope.launch {
            emitResult(repository.registerNewCompany(companyName, homeZoneId))
            navState.value = NavUiFilterState(currentTab = MainTab.MAP)
        }
    }

    fun resetGameForNewPlayer() {
        viewModelScope.launch {
            repository.resetGame()
            navState.value = NavUiFilterState()
            _events.tryEmit("Oyun sıfırlandı — yeni qeydiyyat edə bilərsiniz")
        }
    }

    fun selectTab(tab: MainTab) {
        navState.value = navState.value.copy(currentTab = tab)
    }

    fun selectFleetSubTab(subTab: FleetSubTab) {
        navState.value = navState.value.copy(fleetSubTab = subTab)
    }

    fun selectFinanceSubTab(subTab: FinanceSubTab) {
        navState.value = navState.value.copy(financeSubTab = subTab)
    }

    fun openFinesScreen() {
        navState.value = navState.value.copy(currentTab = MainTab.FINANCE, financeSubTab = FinanceSubTab.FINES)
    }

    fun openPartsStore() {
        navState.value = navState.value.copy(currentTab = MainTab.FLEET, fleetSubTab = FleetSubTab.PARTS_STORE)
    }

    fun selectVehicle(vehicleId: Long) {
        navState.value = navState.value.copy(selectedVehicleId = vehicleId)
    }

    fun setOrderTierFilter(tierLevel: Int?) {
        navState.value = navState.value.copy(orderTierFilter = tierLevel)
    }

    fun findOrderForVehicle(vehicle: VehicleEntity) {
        navState.value = navState.value.copy(
            selectedVehicleId = vehicle.id,
            currentTab = MainTab.ORDERS,
            orderTierFilter = null
        )
    }

    fun setSimulationSpeed(speed: SimulationSpeed) {
        navState.value = navState.value.copy(speed = speed)
    }

    fun refreshOrders() {
        viewModelScope.launch {
            emitResult(repository.requestIncomingPing())
        }
    }

    fun rejectOrder(order: TaxiOrderEntity) {
        viewModelScope.launch {
            emitResult(repository.rejectIncomingOrder(order))
        }
    }

    fun dismissNotificationBanner(orderId: Long) {
        navState.value = navState.value.copy(
            dismissedNotificationIds = navState.value.dismissedNotificationIds + orderId
        )
    }

    fun dispatchOrder(order: TaxiOrderEntity, vehicle: VehicleEntity) {
        viewModelScope.launch {
            emitResult(repository.dispatchOrder(order, vehicle))
        }
    }

    fun repositionVehicle(vehicle: VehicleEntity, targetZoneId: String) {
        viewModelScope.launch {
            emitResult(repository.repositionVehicle(vehicle, targetZoneId))
        }
    }

    fun repairVehicle(vehicle: VehicleEntity) {
        viewModelScope.launch {
            emitResult(repository.repairVehicle(vehicle))
        }
    }

    fun emergencyRepairBreakdown(vehicle: VehicleEntity) {
        viewModelScope.launch {
            emitResult(repository.emergencyRepairBreakdown(vehicle))
        }
    }

    fun serviceOilAndTires(vehicle: VehicleEntity) {
        viewModelScope.launch {
            emitResult(repository.serviceOilAndTires(vehicle))
        }
    }

    fun toggleInsurance(vehicle: VehicleEntity) {
        viewModelScope.launch {
            emitResult(repository.toggleInsurance(vehicle))
        }
    }

    fun toggleAutoDispatch(vehicle: VehicleEntity) {
        viewModelScope.launch {
            emitResult(repository.toggleAutoDispatch(vehicle))
        }
    }

    fun buySparePart(part: SparePartSpec, qty: Int = 1) {
        viewModelScope.launch {
            emitResult(repository.buySparePart(part, qty))
        }
    }

    fun useSparePart(partId: String, vehicle: VehicleEntity) {
        viewModelScope.launch {
            emitResult(repository.useSparePartOnVehicle(partId, vehicle))
        }
    }

    fun payTrafficFine(fine: TrafficFineEntity) {
        viewModelScope.launch {
            emitResult(repository.payTrafficFine(fine))
        }
    }

    fun payAllTrafficFines() {
        viewModelScope.launch {
            emitResult(repository.payAllTrafficFines())
        }
    }

    fun washVehicle(vehicle: VehicleEntity) {
        viewModelScope.launch {
            emitResult(repository.washVehicle(vehicle))
        }
    }

    fun updateVehiclePlate(vehicle: VehicleEntity, newPlate: String) {
        viewModelScope.launch {
            emitResult(repository.updateVehiclePlate(vehicle, newPlate))
        }
    }

    fun sellVehicle(vehicle: VehicleEntity) {
        viewModelScope.launch {
            emitResult(repository.sellVehicle(vehicle))
        }
    }

    fun buyVehicle(spec: TaxiModelSpec, zoneId: String) {
        viewModelScope.launch {
            emitResult(repository.buyVehicle(spec, zoneId))
        }
    }

    fun buyUsedCar(listing: UsedCarListingEntity, zoneId: String) {
        viewModelScope.launch {
            emitResult(repository.buyUsedCar(listing, zoneId))
        }
    }

    fun refreshUsedCars() {
        viewModelScope.launch {
            repository.refreshUsedCarMarket()
            _events.tryEmit("2-ci əl maşın bazarı yeniləndi")
        }
    }

    fun hireDriver(candidate: DriverCandidate) {
        viewModelScope.launch {
            emitResult(repository.hireDriver(candidate))
        }
    }

    fun assignDriver(driverId: Long, vehicleId: Long) {
        viewModelScope.launch {
            emitResult(repository.assignDriverToVehicle(driverId, vehicleId))
        }
    }

    fun restDriver(driver: DriverEntity) {
        viewModelScope.launch {
            emitResult(repository.restDriver(driver))
        }
    }

    fun giveDriverGrace(driver: DriverEntity) {
        viewModelScope.launch {
            emitResult(repository.giveDriverGracePeriod(driver))
        }
    }

    fun demandDriverPayment(driver: DriverEntity) {
        viewModelScope.launch {
            emitResult(repository.demandDriverPayment(driver))
        }
    }

    fun fireOrRemoveDriver(driver: DriverEntity) {
        viewModelScope.launch {
            emitResult(repository.fireOrRemoveDriver(driver))
        }
    }

    fun unlockOffice(zoneId: String) {
        viewModelScope.launch {
            emitResult(repository.unlockOffice(zoneId))
        }
    }

    fun upgradeOfficeModule(zoneId: String, moduleType: String) {
        viewModelScope.launch {
            emitResult(repository.upgradeOfficeModule(zoneId, moduleType))
        }
    }

    fun takeLoanOffer(offer: BankLoanOffer) {
        viewModelScope.launch {
            emitResult(repository.takeLoanOffer(offer))
        }
    }

    fun repayLoan(amount: Long) {
        viewModelScope.launch {
            emitResult(repository.repayLoan(amount))
        }
    }

    fun claimDailyBonus() {
        viewModelScope.launch {
            emitResult(repository.claimDailyBonus())
        }
    }

    fun claimDailyMission(bit: Int, rewardAzn: Long, title: String) {
        viewModelScope.launch {
            emitResult(repository.claimDailyMission(bit, rewardAzn, title))
        }
    }

    fun claimCampaignReward() {
        viewModelScope.launch {
            emitResult(repository.claimCampaignReward())
        }
    }

    fun resolveDilemma(dilemma: RoadDilemmaEvent, chooseA: Boolean) {
        navState.value = navState.value.copy(activeDilemma = null)
        viewModelScope.launch {
            emitResult(repository.resolveRoadDilemma(dilemma, chooseA))
        }
    }

    fun dismissDilemma() {
        navState.value = navState.value.copy(activeDilemma = null)
    }

    fun renameCompany(newName: String) {
        viewModelScope.launch {
            emitResult(repository.renameCompany(newName))
        }
    }

    private fun emitResult(result: Result<String>) {
        result.onSuccess { _events.tryEmit(it) }
            .onFailure { _events.tryEmit(it.message ?: "Xəta baş verdi") }
    }

    companion object {
        fun factory(repository: GameRepository): ViewModelProvider.Factory = viewModelFactory {
            initializer { GameViewModel(repository) }
        }
    }
}
