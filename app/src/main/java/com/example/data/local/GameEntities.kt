package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "company_state")
data class CompanyEntity(
    @PrimaryKey val id: Int = 1,
    val companyName: String,
    val homeZoneId: String,
    val balanceAzn: Long,
    val level: Int,
    val xp: Int,
    val reputation: Int,
    val dayNumber: Int,
    val minuteOfDay: Int,
    val loanBalanceAzn: Long,
    val loanDailyPaymentAzn: Long,
    val loanMissedDays: Int,
    val totalRides: Int,
    val totalKmDriven: Long,
    val lastDailyBonusDay: Int,
    val weatherSurgeId: String,
    val dailyRidesCompleted: Int,
    val dailyAirportRides: Int,
    val dailyMissionRewardedMask: Int,
    val campaignRidesProgress: Int,
    val campaignTargetRides: Int,
    val campaignRewardAzn: Long
)

@Entity(tableName = "vehicles")
data class VehicleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val specId: String,
    val modelName: String,
    val tierLevel: Int,
    val plate: String,
    val conditionPct: Int,
    val cleanlinessPct: Int,
    val oilHealthPct: Int,
    val mileageKm: Int,
    val currentZoneId: String,
    val destinationZoneId: String?,
    val statusName: String, // IDLE, EN_ROUTE, MAINTENANCE, BREAKDOWN
    val breakdownReason: String?,
    val isInsured: Boolean,
    val hasDvrEquipped: Boolean,
    val autoDispatchEnabled: Boolean,
    val routeProgress: Float,
    val rideStartedAtMillis: Long,
    val rideDurationSeconds: Int,
    val totalRouteKm: Int,
    val activeOrderId: Long?,
    val assignedDriverId: Long?,
    val purchasePrice: Long
)

@Entity(tableName = "drivers")
data class DriverEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fullName: String,
    val rating: Int,
    val drivingSkillPct: Int,
    val driverTierName: String, // RISKY, STANDARD, PRO
    val statusName: String, // ACTIVE, DEBT_DELAY, FLED
    val fatiguePct: Int,
    val dailySalaryAzn: Long,
    val dailyPlanAzn: Long,
    val debtAzn: Long,
    val graceDaysGiven: Int,
    val assignedVehicleId: Long?,
    val completedTrips: Int
)

@Entity(tableName = "taxi_orders")
data class TaxiOrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val originZoneId: String,
    val destinationZoneId: String,
    val orderTitle: String,
    val passengerType: String,
    val minTierLevel: Int,
    val fareAzn: Long,
    val distanceKm: Int,
    val durationSeconds: Int,
    val isRegionalTour: Boolean,
    val status: String, // AVAILABLE, ACTIVE, COMPLETED, CANCELLED, EXPIRED
    val remainingSeconds: Int = 60,
    val assignedVehicleTier: Int = 0
)

@Entity(tableName = "offices")
data class OfficeEntity(
    @PrimaryKey val zoneId: String,
    val isUnlocked: Boolean,
    val dispatcherLevel: Int,
    val chargerWashLevel: Int,
    val corporateLevel: Int,
    val totalCorporateEarningsAzn: Long
)

@Entity(tableName = "used_car_listings")
data class UsedCarListingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val specId: String,
    val modelName: String,
    val tierLevel: Int,
    val askingPriceAzn: Long,
    val conditionPct: Int,
    val cleanlinessPct: Int,
    val oilHealthPct: Int,
    val mileageKm: Int,
    val isBroken: Boolean,
    val defectNote: String
)

@Entity(tableName = "part_inventory")
data class PartInventoryEntity(
    @PrimaryKey val partId: String,
    val quantity: Int
)

@Entity(tableName = "traffic_fines")
data class TrafficFineEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val vehicleId: Long,
    val vehiclePlate: String,
    val vehicleModel: String,
    val driverId: Long?,
    val driverName: String,
    val violationTitle: String,
    val zoneName: String,
    val amountAzn: Long,
    val dayNumber: Int,
    val isPaid: Boolean = false
)

@Entity(tableName = "passenger_reviews")
data class PassengerReviewEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val passengerName: String,
    val rating: Int,
    val comment: String,
    val carModel: String,
    val dayNumber: Int
)

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val amountAzn: Long,
    val isIncome: Boolean,
    val category: String,
    val dayNumber: Int,
    val timestampMillis: Long = System.currentTimeMillis()
)
