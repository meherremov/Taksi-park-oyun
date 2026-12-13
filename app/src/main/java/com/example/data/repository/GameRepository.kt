package com.example.data.repository

import com.example.data.local.CompanyEntity
import com.example.data.local.DriverEntity
import com.example.data.local.GameDao
import com.example.data.local.OfficeEntity
import com.example.data.local.PartInventoryEntity
import com.example.data.local.PassengerReviewEntity
import com.example.data.local.TaxiOrderEntity
import com.example.data.local.TrafficFineEntity
import com.example.data.local.TransactionEntity
import com.example.data.local.UsedCarListingEntity
import com.example.data.local.VehicleEntity
import com.example.model.BankLoanOffer
import com.example.model.DriverCandidate
import com.example.model.DriverStatus
import com.example.model.DriverTier
import com.example.model.GameCatalog
import com.example.model.RoadDilemmaEvent
import com.example.model.SparePartSpec
import com.example.model.TaxiModelSpec
import com.example.model.TaxiTier
import com.example.model.VehicleStatus
import com.example.model.formatAzn
import kotlinx.coroutines.flow.Flow
import kotlin.math.roundToInt
import kotlin.math.roundToLong
import kotlin.random.Random

class GameRepository(private val dao: GameDao) {

    private var ticksSinceLastPing = 0

    val companyFlow: Flow<CompanyEntity?> = dao.observeCompany()
    val vehiclesFlow: Flow<List<VehicleEntity>> = dao.observeVehicles()
    val driversFlow: Flow<List<DriverEntity>> = dao.observeDrivers()
    val ordersFlow: Flow<List<TaxiOrderEntity>> = dao.observeOrders()
    val officesFlow: Flow<List<OfficeEntity>> = dao.observeOffices()
    val usedCarsFlow: Flow<List<UsedCarListingEntity>> = dao.observeUsedCars()
    val partsInventoryFlow: Flow<List<PartInventoryEntity>> = dao.observePartsInventory()
    val trafficFinesFlow: Flow<List<TrafficFineEntity>> = dao.observeTrafficFines()
    val reviewsFlow: Flow<List<PassengerReviewEntity>> = dao.observeReviews()
    val transactionsFlow: Flow<List<TransactionEntity>> = dao.observeRecentTransactions()

    suspend fun registerNewCompany(companyName: String, homeZoneId: String): Result<String> {
        val trimmed = companyName.trim()
        if (trimmed.length < 3 || trimmed.length > 26) {
            return Result.failure(IllegalStateException("Taksi parkı adı 3–26 simvol olmalıdır"))
        }

        dao.resetAllGameData()

        val initialCompany = CompanyEntity(
            companyName = trimmed,
            homeZoneId = homeZoneId,
            balanceAzn = 2_400L,
            level = 1,
            xp = 0,
            reputation = 82,
            dayNumber = 1,
            minuteOfDay = 8 * 60,
            loanBalanceAzn = 0L,
            loanDailyPaymentAzn = 0L,
            loanMissedDays = 0,
            totalRides = 0,
            totalKmDriven = 0L,
            lastDailyBonusDay = 0,
            weatherSurgeId = "normal",
            dailyRidesCompleted = 0,
            dailyAirportRides = 0,
            dailyMissionRewardedMask = 0,
            campaignRidesProgress = 0,
            campaignTargetRides = 12,
            campaignRewardAzn = 260L
        )
        dao.upsertCompany(initialCompany)

        val starterDriverId = dao.insertDriver(
            DriverEntity(
                fullName = "Rəşad Əliyev",
                rating = 3,
                drivingSkillPct = 78,
                driverTierName = DriverTier.STANDARD.name,
                statusName = DriverStatus.ACTIVE.name,
                fatiguePct = 5,
                dailySalaryAzn = 24L,
                dailyPlanAzn = 36L,
                debtAzn = 0L,
                graceDaysGiven = 0,
                assignedVehicleId = 1L,
                completedTrips = 0
            )
        )

        val cobaltSpec = GameCatalog.modelById["cobalt"]!!
        dao.insertVehicle(
            VehicleEntity(
                specId = cobaltSpec.id,
                modelName = cobaltSpec.modelName,
                tierLevel = cobaltSpec.tier.level,
                plate = "90-TX-101",
                conditionPct = 78,
                cleanlinessPct = 86,
                oilHealthPct = 74,
                mileageKm = 74_200,
                currentZoneId = homeZoneId,
                destinationZoneId = null,
                statusName = VehicleStatus.IDLE.name,
                breakdownReason = null,
                isInsured = false,
                hasDvrEquipped = false,
                autoDispatchEnabled = false,
                routeProgress = 0f,
                rideStartedAtMillis = 0L,
                rideDurationSeconds = 0,
                totalRouteKm = 0,
                activeOrderId = null,
                assignedDriverId = starterDriverId,
                purchasePrice = cobaltSpec.priceAzn
            )
        )

        // Seed 1 starter oil kit in the entrepreneur's warehouse
        dao.upsertPart(PartInventoryEntity(partId = "oil_kit", quantity = 1))

        val offices = GameCatalog.zones.map { zone ->
            OfficeEntity(
                zoneId = zone.id,
                isUnlocked = zone.id == homeZoneId,
                dispatcherLevel = if (zone.id == homeZoneId) 1 else 0,
                chargerWashLevel = if (zone.id == homeZoneId) 1 else 0,
                corporateLevel = 0,
                totalCorporateEarningsAzn = 0L
            )
        }
        dao.insertOffices(offices)

        dao.insertReview(
            PassengerReviewEntity(
                passengerName = "Aysel M.",
                rating = 4,
                comment = "Yeni taksi parkına uğurlar! Səliqəli başlanğıc.",
                carModel = "Chevrolet Cobalt",
                dayNumber = 1
            )
        )

        dao.insertTransaction(
            TransactionEntity(
                title = "Nizamnamə kapitalı (Yeni qeydiyyat)",
                amountAzn = 2_400L,
                isIncome = true,
                category = "LOAN",
                dayNumber = 1
            )
        )

        dao.clearAvailableOrders()
        ticksSinceLastPing = 0
        spawnIncomingOrderPing(forceStarterFriendly = true)
        refreshUsedCarMarket()
        return Result.success("$trimmed taksi parkı fəaliyyətə başladı! İlk sifariş bildirişi gəldi.")
    }

    suspend fun resetGame() {
        ticksSinceLastPing = 0
        dao.resetAllGameData()
    }

    suspend fun refreshUsedCarMarket() {
        dao.clearUsedCars()
        val candidateSpecs = listOf("cobalt", "prius_20", "prius_30", "changan_a05", "byd_destroyer")
        val listings = List(6) { idx ->
            val specId = candidateSpecs[idx % candidateSpecs.size]
            val spec = GameCatalog.modelById[specId]!!
            val isBroken = idx % 2 == 1 // half of the 2nd-hand bazaar are broken fixer-uppers!
            val cond = if (isBroken) Random.nextInt(16, 40) else Random.nextInt(44, 72)
            val oil = if (isBroken) Random.nextInt(8, 28) else Random.nextInt(32, 68)
            val clean = Random.nextInt(30, 74)
            val discount = if (isBroken) {
                0.34 + (cond / 100.0) * 0.16
            } else {
                0.55 + (cond / 100.0) * 0.20
            }
            val price = (spec.priceAzn * discount).roundToLong()
            val mileage = Random.nextInt(92_000, 265_000)
            val note = if (isBroken) {
                GameCatalog.usedCarDefectNotes.filter { it.startsWith("XARAB") }.random()
            } else {
                GameCatalog.usedCarDefectNotes.filter { !it.startsWith("XARAB") }.random()
            }
            UsedCarListingEntity(
                specId = spec.id,
                modelName = spec.modelName,
                tierLevel = spec.tier.level,
                askingPriceAzn = price,
                conditionPct = cond,
                cleanlinessPct = clean,
                oilHealthPct = oil,
                mileageKm = mileage,
                isBroken = isBroken,
                defectNote = note
            )
        }
        dao.insertUsedCars(listings)
    }

    suspend fun requestIncomingPing(): Result<String> {
        val currentAvailable = dao.getOrdersByStatus("AVAILABLE")
        if (currentAvailable.size >= 3) {
            return Result.failure(IllegalStateException("Hazırda 3 aktiv çağırış gözləyir — maşın yönləndirin"))
        }
        val created = spawnIncomingOrderPing(forceStarterFriendly = false)
            ?: return Result.failure(IllegalStateException("Şirkət tapılmadı"))
        ticksSinceLastPing = 0
        val tierLabel = TaxiTier.entries.firstOrNull { it.level == created.minTierLevel }?.displayName ?: "Ekonom"
        return Result.success("Yeni çağırış ($tierLabel): ${created.orderTitle} • ${formatAzn(created.fareAzn)}")
    }

    suspend fun rejectIncomingOrder(order: TaxiOrderEntity): Result<String> {
        dao.deleteOrderById(order.id)
        return Result.success("Sifariş rədd edildi: ${order.orderTitle}")
    }

    private suspend fun spawnIncomingOrderPing(forceStarterFriendly: Boolean = false): TaxiOrderEntity? {
        val company = dao.getCompany() ?: return null
        val offices = dao.getOfficesOnce()
        val unlockedIds = offices.filter { it.isUnlocked }.map { it.zoneId }.ifEmpty { listOf(company.homeZoneId) }
        val allZoneIds = GameCatalog.zones.map { it.id }
        val vehicles = dao.getVehiclesOnce()
        val maxOwnedTier = vehicles.maxOfOrNull { it.tierLevel } ?: 1
        val surge = GameCatalog.weatherSurges.firstOrNull { it.id == company.weatherSurgeId } ?: GameCatalog.weatherSurges.first()

        val newOrder: TaxiOrderEntity = if (!forceStarterFriendly && Random.nextInt(100) < 12) {
            val tourPool = GameCatalog.regionalTours.filter { it.minTierLevel <= maxOwnedTier + 1 }
                .ifEmpty { GameCatalog.regionalTours.take(1) }
            val tour = tourPool.random()
            TaxiOrderEntity(
                originZoneId = unlockedIds.random(),
                destinationZoneId = "airport",
                orderTitle = "${tour.title} (${tour.destName})",
                passengerType = "VIP Turist / Bölgə",
                minTierLevel = tour.minTierLevel,
                fareAzn = (tour.baseFareAzn * surge.fareMultiplier).roundToLong(),
                distanceKm = tour.distanceKm,
                durationSeconds = tour.durationSeconds,
                isRegionalTour = true,
                status = "AVAILABLE",
                remainingSeconds = 60,
                assignedVehicleTier = 0
            )
        } else {
            val templatePool = when {
                forceStarterFriendly -> GameCatalog.rideTemplates.filter { it.minTierLevel <= 2 }
                Random.nextInt(100) < 62 -> GameCatalog.rideTemplates.filter { it.minTierLevel <= maxOwnedTier + 1 }
                else -> GameCatalog.rideTemplates
            }.ifEmpty { GameCatalog.rideTemplates }

            val template = templatePool.random()
            val origin = if (Random.nextInt(100) < 75) unlockedIds.random() else allZoneIds.random()
            val dest = allZoneIds.filter { it != origin }.random()
            val distanceKm = GameCatalog.distanceBetween(origin, dest)

            val originZone = GameCatalog.zoneMap[origin]
            val destZone = GameCatalog.zoneMap[dest]
            val office = offices.firstOrNull { it.zoneId == origin }
            val officeBonus = 1.0 + ((office?.dispatcherLevel ?: 0) * 0.07)
            val zoneDemand = maxOf(originZone?.demandMultiplier ?: 1.0, destZone?.demandMultiplier ?: 1.0)

            val rawFare = (template.baseFareAzn + distanceKm * template.ratePerKm) *
                zoneDemand * surge.fareMultiplier * officeBonus
            val fareAzn = rawFare.roundToLong().coerceAtLeast(5L)
            val durationSeconds = (24 + (distanceKm * 4.0)).roundToInt().coerceIn(28, 185)

            TaxiOrderEntity(
                originZoneId = origin,
                destinationZoneId = dest,
                orderTitle = template.title,
                passengerType = template.passengerType,
                minTierLevel = template.minTierLevel,
                fareAzn = fareAzn,
                distanceKm = distanceKm,
                durationSeconds = durationSeconds,
                isRegionalTour = false,
                status = "AVAILABLE",
                remainingSeconds = 60,
                assignedVehicleTier = 0
            )
        }

        dao.insertOrders(listOf(newOrder))
        return newOrder
    }

    suspend fun advanceRealTimeTick(speedMultiplier: Int): List<String> {
        val company = dao.getCompany() ?: return emptyList()
        if (speedMultiplier <= 0) return emptyList()

        val vehicles = dao.getVehiclesOnce()
        val drivers = dao.getDriversOnce()
        val offices = dao.getOfficesOnce()
        val activeOrders = dao.getOrdersByStatus("ACTIVE").associateBy { it.id }
        val surge = GameCatalog.weatherSurges.firstOrNull { it.id == company.weatherSurgeId } ?: GameCatalog.weatherSurges.first()

        val events = mutableListOf<String>()

        val prevHourBlock = company.minuteOfDay / 360
        var newMinute = company.minuteOfDay + speedMultiplier
        var newDay = company.dayNumber
        var crossedNewDay = false
        while (newMinute >= 24 * 60) {
            newMinute -= 24 * 60
            newDay += 1
            crossedNewDay = true
        }
        val newHourBlock = newMinute / 360
        var weatherSurgeId = company.weatherSurgeId
        if (newHourBlock != prevHourBlock || crossedNewDay) {
            val nextWeather = GameCatalog.weatherSurges.random()
            weatherSurgeId = nextWeather.id
            events.add("${nextWeather.title}: ${nextWeather.subtitle}")
        }

        var balance = company.balanceAzn
        var xp = company.xp
        var level = company.level
        var reputation = company.reputation
        var loanBalance = company.loanBalanceAzn
        var loanDailyPayment = company.loanDailyPaymentAzn
        var loanMissedDays = company.loanMissedDays
        var totalRides = company.totalRides
        var totalKm = company.totalKmDriven
        var dailyRides = if (crossedNewDay) 0 else company.dailyRidesCompleted
        var dailyAirport = if (crossedNewDay) 0 else company.dailyAirportRides
        val dailyMask = if (crossedNewDay) 0 else company.dailyMissionRewardedMask
        var campaignProgress = company.campaignRidesProgress

        for (v in vehicles) {
            val status = runCatching { VehicleStatus.valueOf(v.statusName) }.getOrDefault(VehicleStatus.IDLE)
            val driver = drivers.firstOrNull { it.id == v.assignedDriverId }
            val driverTier = runCatching { DriverTier.valueOf(driver?.driverTierName ?: "STANDARD") }.getOrDefault(DriverTier.STANDARD)
            val driverSkill = driver?.drivingSkillPct ?: 75
            val spec = GameCatalog.modelById[v.specId] ?: GameCatalog.taxiCatalog.first()

            if (status == VehicleStatus.EN_ROUTE && v.destinationZoneId != null) {
                val driverSpeedBoost = 1f + ((driver?.rating ?: 3) - 3) * 0.05f
                val step = (1f * speedMultiplier * surge.speedMultiplier.toFloat() * driverSpeedBoost) /
                    v.rideDurationSeconds.coerceAtLeast(20).toFloat()
                val nextProgress = (v.routeProgress + step).coerceAtMost(1f)

                // Mid-ride breakdown check when car is poorly maintained or cheap
                val skillBreakFactor = (115 - driverSkill).coerceIn(20, 80) / 55.0
                val riskWindow = v.routeProgress in 0.22f..0.78f
                if (riskWindow && nextProgress < 1f && (v.conditionPct < 60 || v.oilHealthPct < 30)) {
                    val baseRisk = ((65 - v.conditionPct).coerceAtLeast(0) * 0.035 +
                        (35 - v.oilHealthPct).coerceAtLeast(0) * 0.04 +
                        (100 - spec.reliabilityScore) * 0.025) * driverTier.wearMultiplier * skillBreakFactor * speedMultiplier
                    if (Random.nextDouble(0.0, 100.0) < baseRisk.coerceAtMost(2.8)) {
                        val reason = GameCatalog.breakdownReasons.random()
                        v.activeOrderId?.let { activeOrders[it] }?.let { ord ->
                            dao.updateOrder(ord.copy(status = "CANCELLED"))
                        }
                        dao.updateVehicle(
                            v.copy(
                                statusName = VehicleStatus.BREAKDOWN.name,
                                breakdownReason = reason,
                                routeProgress = nextProgress,
                                activeOrderId = null
                            )
                        )
                        reputation = (reputation - 2).coerceAtLeast(35)
                        dao.insertReview(
                            PassengerReviewEntity(
                                passengerName = listOf("Tural K.", "Nigar S.", "Elçin B.", "Səbinə R.").random(),
                                rating = 1,
                                comment = "${v.modelName} yarıda xarab oldu ($reason). Çox pis təcrübə!",
                                carModel = v.modelName,
                                dayNumber = newDay
                            )
                        )
                        events.add("QƏZA/NASAZLIQ: ${v.plate} yolda qaldı! ($reason)")
                        continue
                    }
                }

                // Customer pickup check (~25% mark): wrong car tier or dirty/damaged car can cause customer "ATKAS" (cancellation)!
                if (v.activeOrderId != null && v.routeProgress < 0.25f && nextProgress >= 0.25f) {
                    val activeOrd = activeOrders[v.activeOrderId]
                    if (activeOrd != null) {
                        val tierGap = activeOrd.minTierLevel - v.tierLevel
                        val reqTierName = TaxiTier.entries.firstOrNull { it.level == activeOrd.minTierLevel }?.displayName ?: "Komfort"
                        val mismatchCancel = when {
                            tierGap >= 2 -> Random.nextInt(100) < 85
                            tierGap == 1 -> Random.nextInt(100) < 55
                            else -> false
                        }
                        val dirtyCancel = !mismatchCancel && (v.cleanlinessPct < 38 || v.conditionPct < 34) && Random.nextInt(100) < 45
                        val rareFickleCancel = !mismatchCancel && !dirtyCancel && Random.nextInt(100) < 5

                        if (mismatchCancel || dirtyCancel || rareFickleCancel) {
                            dao.updateOrder(activeOrd.copy(status = "CANCELLED"))
                            dao.updateVehicle(
                                v.copy(
                                    statusName = VehicleStatus.IDLE.name,
                                    destinationZoneId = null,
                                    routeProgress = 0f,
                                    rideStartedAtMillis = 0L,
                                    rideDurationSeconds = 0,
                                    totalRouteKm = 0,
                                    activeOrderId = null
                                )
                            )
                            val reviewer = listOf("Nərmin T.", "Fəridə A.", "Rəvan M.", "Kənan S.").random()
                            if (mismatchCancel) {
                                reputation = (reputation - 2).coerceAtLeast(30)
                                dao.insertReview(
                                    PassengerReviewEntity(
                                        passengerName = reviewer,
                                        rating = 1,
                                        comment = "Mən $reqTierName sifariş etmişdim, amma ${v.modelName} göndərdiniz — imtina etdim!",
                                        carModel = v.modelName,
                                        dayNumber = newDay
                                    )
                                )
                                events.add("MÜŞTƏRİ ATKAZ ETDİ: ${v.plate} ($reqTierName sifarişə ${v.modelName} göndərildi!)")
                            } else if (dirtyCancel) {
                                reputation = (reputation - 2).coerceAtLeast(30)
                                dao.insertReview(
                                    PassengerReviewEntity(
                                        passengerName = reviewer,
                                        rating = 2,
                                        comment = "${v.modelName} çox çirkli və baxımsız idi, minməkdən imtina etdim.",
                                        carModel = v.modelName,
                                        dayNumber = newDay
                                    )
                                )
                                events.add("MÜŞTƏRİ ATKAZ ETDİ: ${v.plate} çirkli/nasaz olduğu üçün sərnişin minmədi!")
                            } else {
                                val cancelFee = 3L
                                balance += cancelFee
                                dao.insertTransaction(
                                    TransactionEntity(
                                        title = "Müştəri ləğvetmə haqqı: ${v.plate}",
                                        amountAzn = cancelFee,
                                        isIncome = true,
                                        category = "RIDE",
                                        dayNumber = newDay
                                    )
                                )
                                events.add("ATKAS: Müştəri son anda fikrini dəyişdi (${v.plate} • +${formatAzn(cancelFee)})")
                            }
                            continue
                        }
                    }
                }

                // Real-time DYP Traffic Fine Check (bus lane, no-parking, speed camera, red light)
                if (nextProgress < 1f && newMinute % 7 == 0) {
                    val skillRisk = ((105 - driverSkill).coerceAtLeast(4) / 22.0) // low skill = much higher fine risk
                    val fatigueRisk = if ((driver?.fatiguePct ?: 0) >= 65) 1.45 else 1.0
                    val rushRisk = if (surge.id == "morning_rush" || surge.id == "evening_rush") 1.4 else 1.0
                    val dvrProtection = if (v.hasDvrEquipped) 0.45 else 1.0
                    val fineChance = (0.45 * skillRisk * fatigueRisk * rushRisk * dvrProtection * speedMultiplier).coerceAtMost(5.5)

                    if (Random.nextDouble(0.0, 100.0) < fineChance) {
                        val violation = GameCatalog.trafficViolations.random()
                        val amount = Random.nextLong(violation.minFineAzn, violation.maxFineAzn + 1)
                        val zoneName = GameCatalog.zoneMap[v.destinationZoneId]?.name?.substringBefore(" /")
                            ?: GameCatalog.zoneMap[v.currentZoneId]?.name?.substringBefore(" /")
                            ?: "Bakı"
                        val drvName = driver?.fullName ?: "Naməlum sürücü"
                        dao.insertTrafficFine(
                            TrafficFineEntity(
                                vehicleId = v.id,
                                vehiclePlate = v.plate,
                                vehicleModel = v.modelName,
                                driverId = driver?.id,
                                driverName = drvName,
                                violationTitle = violation.title,
                                zoneName = zoneName,
                                amountAzn = amount,
                                dayNumber = newDay,
                                isPaid = false
                            )
                        )
                        events.add("DYP CƏRİMƏSİ: ${v.plate} ($drvName) — ${violation.title} (${formatAzn(amount)})")
                    }
                }

                if (nextProgress >= 1f) {
                    val order = v.activeOrderId?.let { activeOrders[it] }
                    val destName = GameCatalog.zoneMap[v.destinationZoneId]?.name ?: v.destinationZoneId
                    val skillWearFactor = (120 - driverSkill).coerceIn(25, 85) / 50f
                    val condLoss = ((v.totalRouteKm / 9f) * driverTier.wearMultiplier * skillWearFactor).roundToInt().coerceIn(2, 7)
                    val oilLoss = ((v.totalRouteKm / 6f) * driverTier.wearMultiplier).roundToInt().coerceIn(2, 8)
                    val cleanLoss = (v.totalRouteKm / 4).coerceIn(3, 10)
                    val updatedCondition = (v.conditionPct - condLoss).coerceAtLeast(10)
                    val updatedOil = (v.oilHealthPct - oilLoss).coerceAtLeast(5)
                    val updatedClean = (v.cleanlinessPct - cleanLoss).coerceAtLeast(10)

                    if (order != null) {
                        val repFactor = 1.0 + ((reputation - 75).coerceAtLeast(0) * 0.004)
                        val orderTierMultiplier = when {
                            v.tierLevel > order.minTierLevel -> 1.0 + (order.minTierLevel - 1) * 0.16
                            v.tierLevel < order.minTierLevel -> 0.85
                            else -> spec.fareMultiplier
                        }
                        val tipBonus = if (v.cleanlinessPct >= 75 && driverSkill >= 75 && v.tierLevel >= order.minTierLevel) {
                            Random.nextLong(1L, 8L)
                        } else 0L
                        val finalPayout = (order.fareAzn * orderTierMultiplier * repFactor).roundToLong() + tipBonus
                        balance += finalPayout
                        totalRides += 1
                        dailyRides += 1
                        campaignProgress += 1
                        if (v.destinationZoneId == "airport" || v.destinationZoneId == "sumqayit" ||
                            order.originZoneId == "airport" || order.originZoneId == "sumqayit" || order.isRegionalTour
                        ) {
                            dailyAirport += 1
                        }
                        reputation = when {
                            v.cleanlinessPct < 35 || v.tierLevel < order.minTierLevel -> (reputation - 1).coerceAtLeast(35)
                            v.tierLevel > order.minTierLevel -> (reputation + 2).coerceAtMost(100)
                            else -> (reputation + 1).coerceAtMost(100)
                        }
                        val earnedXp = 14 + (order.distanceKm / 3)
                        xp += earnedXp
                        while (xp >= GameCatalog.xpForNextLevel(level)) {
                            xp -= GameCatalog.xpForNextLevel(level)
                            level += 1
                            events.add("Təbriklər! Parkınız Səviyyə $level oldu!")
                        }
                        dao.updateOrder(order.copy(status = "COMPLETED"))

                        if (Random.nextInt(100) < 42) {
                            val reviewRating = when {
                                v.tierLevel < order.minTierLevel -> 2
                                v.cleanlinessPct >= 80 && v.conditionPct >= 75 && driverSkill >= 85 -> 5
                                v.cleanlinessPct < 45 || v.conditionPct < 45 || driverSkill < 60 -> 3
                                else -> 4
                            }
                            val reviewText = when {
                                v.tierLevel < order.minTierLevel -> "Sifariş etdiyim sinifdən aşağı maşın gəldi, birtəhər getdik."
                                v.tierLevel > order.minTierLevel -> "Ekonom sifarişə premium ${v.modelName} gəldi, əla xidmət!"
                                reviewRating == 5 -> listOf(
                                    "Təmiz salon, əla xidmət! Təşəkkürlər.",
                                    "Sürücü çox peşəkar idi, vaxtında çatdıq.",
                                    "Rahat və səssiz gediş, yenə sifariş edəcəm."
                                ).random()
                                reviewRating == 4 -> "Yaxşı gediş idi, qiymət münasibdir."
                                else -> "Sürüş kobud və ya maşın baxımsız idi, diqqət yetirin."
                            }
                            dao.insertReview(
                                PassengerReviewEntity(
                                    passengerName = listOf("Ləman Ə.", "Murad H.", "Cavid N.", "Günel Q.", "Samir V.").random(),
                                    rating = reviewRating,
                                    comment = reviewText,
                                    carModel = v.modelName,
                                    dayNumber = newDay
                                )
                            )
                        }

                        val tipLabel = if (tipBonus > 0L) " (+₼$tipBonus bəxşiş)" else ""
                        val destLabel = if (order.isRegionalTour) order.orderTitle else destName
                        dao.insertTransaction(
                            TransactionEntity(
                                title = "$destLabel$tipLabel",
                                amountAzn = finalPayout,
                                isIncome = true,
                                category = "RIDE",
                                dayNumber = newDay
                            )
                        )
                        events.add("${v.plate}: +${formatAzn(finalPayout)}$tipLabel")
                    }

                    totalKm += v.totalRouteKm.toLong()
                    dao.updateVehicle(
                        v.copy(
                            currentZoneId = v.destinationZoneId,
                            destinationZoneId = null,
                            statusName = VehicleStatus.IDLE.name,
                            routeProgress = 0f,
                            rideStartedAtMillis = 0L,
                            rideDurationSeconds = 0,
                            totalRouteKm = 0,
                            activeOrderId = null,
                            mileageKm = v.mileageKm + v.totalRouteKm,
                            conditionPct = updatedCondition,
                            cleanlinessPct = updatedClean,
                            oilHealthPct = updatedOil
                        )
                    )
                    if (driver != null) {
                        val fatigueAdd = (v.totalRouteKm / 3).coerceIn(4, 14)
                        dao.updateDriver(
                            driver.copy(
                                fatiguePct = (driver.fatiguePct + fatigueAdd).coerceAtMost(100),
                                completedTrips = driver.completedTrips + if (order != null) 1 else 0
                            )
                        )
                    }
                } else {
                    dao.updateVehicle(v.copy(routeProgress = nextProgress))
                }
            } else if (status == VehicleStatus.IDLE) {
                if (driver != null && driver.fatiguePct > 0 && newMinute % 4 == 0) {
                    dao.updateDriver(driver.copy(fatiguePct = (driver.fatiguePct - speedMultiplier).coerceAtLeast(0)))
                }
                val unpaidFinesCount = dao.getUnpaidFinesForVehicle(v.id).size
                if (v.autoDispatchEnabled && newMinute % 8 == 0 && driver != null &&
                    driver.statusName != DriverStatus.FLED.name && driver.fatiguePct < 85 &&
                    v.conditionPct >= 30 && v.oilHealthPct >= 15 && unpaidFinesCount < 3
                ) {
                    val matchingOrder = dao.getOrdersByStatus("AVAILABLE").firstOrNull { it.minTierLevel <= v.tierLevel }
                    if (matchingOrder != null) {
                        val approachKm = if (!matchingOrder.isRegionalTour && v.currentZoneId != matchingOrder.originZoneId) {
                            GameCatalog.distanceBetween(v.currentZoneId, matchingOrder.originZoneId)
                        } else 0
                        val totalRoute = matchingOrder.distanceKm + approachKm
                        val fuelCost = (totalRoute * spec.fuelCostPerKm).roundToLong().coerceAtLeast(1L)
                        if (balance >= fuelCost) {
                            balance -= fuelCost
                            dao.updateOrder(matchingOrder.copy(status = "ACTIVE"))
                            dao.updateVehicle(
                                v.copy(
                                    destinationZoneId = matchingOrder.destinationZoneId,
                                    statusName = VehicleStatus.EN_ROUTE.name,
                                    routeProgress = 0.02f,
                                    rideStartedAtMillis = System.currentTimeMillis(),
                                    rideDurationSeconds = (matchingOrder.durationSeconds + approachKm * 2).coerceAtLeast(28),
                                    totalRouteKm = totalRoute,
                                    activeOrderId = matchingOrder.id
                                )
                            )
                            dao.insertTransaction(
                                TransactionEntity(
                                    title = "Avto-Dispetçer yanacağı: ${v.plate}",
                                    amountAzn = fuelCost,
                                    isIncome = false,
                                    category = "FUEL",
                                    dayNumber = newDay
                                )
                            )
                            events.add("Avto-Xətt: ${v.plate} yeni sifariş götürdü")
                        }
                    }
                }
            }
        }

        // Morning Cycle: Driver Daily Plan Collection, Debt Delays, Fleeing, Bank Loan Enforcement & Repossession
        if (crossedNewDay) {
            val freshVehicles = dao.getVehiclesOnce().associateBy { it.id }
            for (drv in dao.getDriversOnce()) {
                if (drv.statusName == DriverStatus.FLED.name) continue
                val assignedV = drv.assignedVehicleId?.let { freshVehicles[it] } ?: continue
                val spec = GameCatalog.modelById[assignedV.specId] ?: GameCatalog.taxiCatalog.first()
                val planAmount = spec.dailyPlanAzn
                val tier = runCatching { DriverTier.valueOf(drv.driverTierName) }.getOrDefault(DriverTier.STANDARD)

                if (drv.debtAzn > 0 && (drv.graceDaysGiven >= 1 || Random.nextInt(100) < tier.fleeIfIndebtedPct)) {
                    val totalFledDebt = drv.debtAzn + planAmount
                    dao.updateDriver(
                        drv.copy(
                            statusName = DriverStatus.FLED.name,
                            debtAzn = totalFledDebt,
                            assignedVehicleId = null
                        )
                    )
                    dao.updateVehicle(assignedV.copy(assignedDriverId = null, autoDispatchEnabled = false))
                    events.add("XƏBƏRDARLIQ: ${drv.fullName} zəngi söndürüb ${formatAzn(totalFledDebt)} borcla qaçdı!")
                    continue
                }

                if (Random.nextInt(100) < tier.delayChancePct) {
                    val newDebt = drv.debtAzn + planAmount
                    dao.updateDriver(drv.copy(statusName = DriverStatus.DEBT_DELAY.name, debtAzn = newDebt, dailyPlanAzn = planAmount))
                    events.add("${drv.fullName} günlük planı (${formatAzn(planAmount)}) gecikdirir!")
                } else {
                    balance += planAmount
                    dao.insertTransaction(
                        TransactionEntity(
                            title = "Gün $newDay • ${drv.fullName} günlük planı",
                            amountAzn = planAmount,
                            isIncome = true,
                            category = "RIDE",
                            dayNumber = newDay
                        )
                    )
                }
            }

            var corpIncome = 0L
            offices.filter { it.isUnlocked && it.corporateLevel > 0 }.forEach { office ->
                val zone = GameCatalog.zoneMap[office.zoneId]
                val inc = ((zone?.baseOfficeIncomePerDay ?: 60L) * office.corporateLevel).toLong()
                corpIncome += inc
                dao.updateOffice(office.copy(totalCorporateEarningsAzn = office.totalCorporateEarningsAzn + inc))
            }
            if (corpIncome > 0L) {
                balance += corpIncome
                dao.insertTransaction(
                    TransactionEntity(
                        title = "Gün $newDay • Korporativ müqavilə gəliri",
                        amountAzn = corpIncome,
                        isIncome = true,
                        category = "CORPORATE",
                        dayNumber = newDay
                    )
                )
            }

            // Bank Daily Credit Collection & Repossession if unpaid for 2 days
            if (loanBalance > 0L) {
                val dailyInterest = (loanBalance * 0.025).roundToLong().coerceAtLeast(15L)
                loanBalance += dailyInterest
                val dueToday = minOf(loanBalance, maxOf(loanDailyPayment, 160L))

                if (balance >= dueToday) {
                    balance -= dueToday
                    loanBalance = (loanBalance - dueToday).coerceAtLeast(0L)
                    loanMissedDays = 0
                    if (loanBalance == 0L) loanDailyPayment = 0L
                    dao.insertTransaction(
                        TransactionEntity(
                            title = "Gün $newDay • Bank kredit ödənişi",
                            amountAzn = dueToday,
                            isIncome = false,
                            category = "LOAN",
                            dayNumber = newDay
                        )
                    )
                } else {
                    loanMissedDays += 1
                    if (loanMissedDays >= 2) {
                        val currentFleet = dao.getVehiclesOnce()
                        val seized = currentFleet.maxByOrNull { calculateResaleValue(it) }
                        if (seized != null) {
                            seized.assignedDriverId?.let { drvId ->
                                dao.getDriversOnce().firstOrNull { it.id == drvId }?.let { drv ->
                                    dao.updateDriver(drv.copy(assignedVehicleId = null))
                                }
                            }
                            seized.activeOrderId?.let { ordId ->
                                dao.getOrdersByStatus("ACTIVE").firstOrNull { it.id == ordId }?.let { ord ->
                                    dao.updateOrder(ord.copy(status = "CANCELLED"))
                                }
                            }
                            val seizedValue = calculateResaleValue(seized)
                            dao.deleteVehicle(seized.id)
                            loanBalance = (loanBalance - seizedValue).coerceAtLeast(0L)
                            if (loanBalance == 0L) loanDailyPayment = 0L
                            loanMissedDays = 0
                            reputation = (reputation - 8).coerceAtLeast(25)
                            dao.insertTransaction(
                                TransactionEntity(
                                    title = "BANK MÜSADİRƏSİ: ${seized.modelName} (${seized.plate})",
                                    amountAzn = seizedValue,
                                    isIncome = false,
                                    category = "LOAN",
                                    dayNumber = newDay
                                )
                            )
                            events.add("BANK MÜSADİRƏSİ: Kredit ödənilmədiyi üçün ${seized.modelName} (${seized.plate}) əlinizdən alındı!")
                        } else {
                            events.add("BANK XƏBƏRDARLIĞI: Ödənilməmiş ${formatAzn(loanBalance)} kredit borcunuz var!")
                        }
                    } else {
                        events.add("BANK XƏBƏRDARLIĞI: Kredit ödənişi (${formatAzn(dueToday)}) gecikir! (1 gün qalıb, əks halda maşın müsadirə olunacaq)")
                    }
                }
            }

            refreshUsedCarMarket()
            events.add("Gün $newDay başladı • 2-ci əl bazar yeniləndi, canlı sifariş bildirişləri aktivdir")
        }

        // 1-Minute Countdown on Incoming Dispatch Notifications + Waiting Cancellations + New Live Pings
        val liveAvailable = dao.getOrdersByStatus("AVAILABLE")
        var remainingLiveCount = liveAvailable.size
        for (ord in liveAvailable) {
            val nextSec = ord.remainingSeconds - 1
            if (nextSec <= 0) {
                dao.deleteOrderById(ord.id)
                remainingLiveCount -= 1
                events.add("VAXT BİTDİ: '${ord.orderTitle}' sifarişi (60 san) ləğv olundu")
            } else if (nextSec in 12..44 && nextSec % 6 == 0 && Random.nextInt(100) < 9) {
                dao.deleteOrderById(ord.id)
                remainingLiveCount -= 1
                events.add("MÜŞTƏRİ ATKAZ ETDİ: '${ord.orderTitle}' sifarişindən imtina olundu!")
            } else {
                dao.updateOrder(ord.copy(remainingSeconds = nextSec))
            }
        }

        ticksSinceLastPing += 1
        val shouldSpawnPing = when {
            remainingLiveCount == 0 && ticksSinceLastPing >= 6 -> true
            remainingLiveCount == 1 && ticksSinceLastPing >= 18 -> true
            remainingLiveCount == 2 && ticksSinceLastPing >= 28 -> true
            else -> false
        }
        if (shouldSpawnPing) {
            ticksSinceLastPing = 0
            spawnIncomingOrderPing(forceStarterFriendly = false)?.let { newPing ->
                val tierLabel = TaxiTier.entries.firstOrNull { it.level == newPing.minTierLevel }?.displayName ?: "Ekonom"
                events.add("YENİ SİFARİŞ ($tierLabel): ${newPing.orderTitle} • ${formatAzn(newPing.fareAzn)} (60 san)")
            }
        }

        dao.upsertCompany(
            company.copy(
                balanceAzn = balance,
                xp = xp,
                level = level,
                reputation = reputation,
                loanBalanceAzn = loanBalance,
                loanDailyPaymentAzn = loanDailyPayment,
                loanMissedDays = loanMissedDays,
                dayNumber = newDay,
                minuteOfDay = newMinute,
                totalRides = totalRides,
                totalKmDriven = totalKm,
                weatherSurgeId = weatherSurgeId,
                dailyRidesCompleted = dailyRides,
                dailyAirportRides = dailyAirport,
                dailyMissionRewardedMask = dailyMask,
                campaignRidesProgress = campaignProgress
            )
        )
        return events
    }

    suspend fun buySparePart(part: SparePartSpec, qty: Int = 1): Result<String> {
        val company = dao.getCompany() ?: return Result.failure(IllegalStateException("Şirkət tapılmadı"))
        val totalCost = part.priceAzn * qty
        if (company.balanceAzn < totalCost) {
            return Result.failure(IllegalStateException("${part.name} (${formatAzn(totalCost)}) üçün balans çatmır"))
        }
        val existing = dao.getPartById(part.id)
        val newQty = (existing?.quantity ?: 0) + qty
        dao.upsertPart(PartInventoryEntity(partId = part.id, quantity = newQty))
        dao.upsertCompany(company.copy(balanceAzn = company.balanceAzn - totalCost))
        dao.insertTransaction(
            TransactionEntity(
                title = "Mağaza alışı: ${part.name} x$qty",
                amountAzn = totalCost,
                isIncome = false,
                category = "REPAIR",
                dayNumber = company.dayNumber
            )
        )
        return Result.success("${part.name} anbara əlavə olundu (Stok: $newQty)")
    }

    suspend fun useSparePartOnVehicle(partId: String, vehicle: VehicleEntity): Result<String> {
        if (vehicle.statusName == VehicleStatus.EN_ROUTE.name) {
            return Result.failure(IllegalStateException("Sifarişdə olan maşına detal quraşdırmaq olmaz"))
        }
        val stock = dao.getPartById(partId)
        if (stock == null || stock.quantity <= 0) {
            return Result.failure(IllegalStateException("Anbarda bu detal bitib — Mağazadan alın"))
        }
        val partSpec = GameCatalog.partById[partId] ?: return Result.failure(IllegalStateException("Detal tapılmadı"))

        val updated = when (partId) {
            "oil_kit" -> {
                if (vehicle.oilHealthPct >= 98) return Result.failure(IllegalStateException("Yağ və filtr artıq tam yaxşıdır"))
                vehicle.copy(oilHealthPct = 100)
            }
            "tire_kit" -> {
                vehicle.copy(
                    conditionPct = (vehicle.conditionPct + 30).coerceAtMost(100),
                    statusName = if (vehicle.statusName == VehicleStatus.BREAKDOWN.name) VehicleStatus.IDLE.name else vehicle.statusName,
                    breakdownReason = if (vehicle.statusName == VehicleStatus.BREAKDOWN.name) null else vehicle.breakdownReason,
                    destinationZoneId = if (vehicle.statusName == VehicleStatus.BREAKDOWN.name) null else vehicle.destinationZoneId,
                    routeProgress = if (vehicle.statusName == VehicleStatus.BREAKDOWN.name) 0f else vehicle.routeProgress
                )
            }
            "engine_kit" -> {
                vehicle.copy(
                    conditionPct = (vehicle.conditionPct + 50).coerceAtMost(100),
                    oilHealthPct = maxOf(vehicle.oilHealthPct, 65),
                    statusName = VehicleStatus.IDLE.name,
                    breakdownReason = null,
                    destinationZoneId = null,
                    routeProgress = 0f,
                    activeOrderId = null
                )
            }
            "hybrid_battery" -> {
                vehicle.copy(
                    conditionPct = (vehicle.conditionPct + 65).coerceAtMost(100),
                    oilHealthPct = (vehicle.oilHealthPct + 25).coerceAtMost(100),
                    statusName = VehicleStatus.IDLE.name,
                    breakdownReason = null,
                    destinationZoneId = null,
                    routeProgress = 0f,
                    activeOrderId = null
                )
            }
            "gps_dvr" -> {
                if (vehicle.hasDvrEquipped) return Result.failure(IllegalStateException("Bu maşında GPS & Anti-Radar DVR artıq var"))
                vehicle.copy(hasDvrEquipped = true)
            }
            "wash_kit" -> {
                if (vehicle.cleanlinessPct >= 98) return Result.failure(IllegalStateException("Maşın artıq təmizdir"))
                vehicle.copy(cleanlinessPct = 100)
            }
            else -> return Result.failure(IllegalStateException("Naməlum detal"))
        }

        dao.updateVehicle(updated)
        dao.upsertPart(stock.copy(quantity = (stock.quantity - 1).coerceAtLeast(0)))
        return Result.success("${partSpec.name} ${vehicle.plate} üzərində tətbiq edildi!")
    }

    suspend fun payTrafficFine(fine: TrafficFineEntity): Result<String> {
        val company = dao.getCompany() ?: return Result.failure(IllegalStateException("Şirkət tapılmadı"))
        if (fine.isPaid) return Result.failure(IllegalStateException("Bu cərimə artıq ödənilib"))
        if (company.balanceAzn < fine.amountAzn) {
            return Result.failure(IllegalStateException("Cərimə (${formatAzn(fine.amountAzn)}) üçün balans çatmır"))
        }
        dao.upsertCompany(company.copy(balanceAzn = company.balanceAzn - fine.amountAzn))
        dao.updateTrafficFine(fine.copy(isPaid = true))
        dao.insertTransaction(
            TransactionEntity(
                title = "DYP Cəriməsi: ${fine.vehiclePlate} (${fine.violationTitle})",
                amountAzn = fine.amountAzn,
                isIncome = false,
                category = "FINE",
                dayNumber = company.dayNumber
            )
        )
        return Result.success("${fine.vehiclePlate} cəriməsi ödənildi (-${formatAzn(fine.amountAzn)})")
    }

    suspend fun payAllTrafficFines(): Result<String> {
        val company = dao.getCompany() ?: return Result.failure(IllegalStateException("Şirkət tapılmadı"))
        val unpaid = dao.getAllUnpaidFines()
        if (unpaid.isEmpty()) return Result.failure(IllegalStateException("Ödənilməmiş cərimə yoxdur"))
        val total = unpaid.sumOf { it.amountAzn }
        if (company.balanceAzn < total) {
            return Result.failure(IllegalStateException("Bütün cərimələr (${formatAzn(total)}) üçün balans çatmır"))
        }
        dao.upsertCompany(company.copy(balanceAzn = company.balanceAzn - total))
        unpaid.forEach { dao.updateTrafficFine(it.copy(isPaid = true)) }
        dao.insertTransaction(
            TransactionEntity(
                title = "Toplu DYP Cərimə Ödənişi (${unpaid.size} protokol)",
                amountAzn = total,
                isIncome = false,
                category = "FINE",
                dayNumber = company.dayNumber
            )
        )
        return Result.success("${unpaid.size} DYP cəriməsi ödənildi (-${formatAzn(total)})")
    }

    suspend fun giveDriverGracePeriod(driver: DriverEntity): Result<String> {
        if (driver.statusName != DriverStatus.DEBT_DELAY.name) {
            return Result.failure(IllegalStateException("Sürücünün gecikmiş borcu yoxdur"))
        }
        dao.updateDriver(driver.copy(graceDaysGiven = driver.graceDaysGiven + 1))
        return Result.success("${driver.fullName} üçün 1 günlük möhlət verildi. Diqqət: qaçma riski var!")
    }

    suspend fun demandDriverPayment(driver: DriverEntity): Result<String> {
        val company = dao.getCompany() ?: return Result.failure(IllegalStateException("Şirkət tapılmadı"))
        if (driver.debtAzn <= 0L || driver.statusName != DriverStatus.DEBT_DELAY.name) {
            return Result.failure(IllegalStateException("Bu sürücünün aktiv borcu yoxdur"))
        }
        val tier = runCatching { DriverTier.valueOf(driver.driverTierName) }.getOrDefault(DriverTier.STANDARD)
        if (Random.nextInt(100) < tier.fleeIfIndebtedPct) {
            val vId = driver.assignedVehicleId
            dao.updateDriver(driver.copy(statusName = DriverStatus.FLED.name, assignedVehicleId = null))
            if (vId != null) {
                dao.getVehiclesOnce().firstOrNull { it.id == vId }?.let { v ->
                    dao.updateVehicle(v.copy(assignedDriverId = null, autoDispatchEnabled = false))
                }
            }
            return Result.failure(IllegalStateException("Zəng çatmır! ${driver.fullName} telefonu söndürüb ${formatAzn(driver.debtAzn)} borcla qaçdı!"))
        }

        val recovered = if (Random.nextBoolean()) driver.debtAzn else (driver.debtAzn * 0.6).roundToLong().coerceAtLeast(10L)
        val remaining = (driver.debtAzn - recovered).coerceAtLeast(0L)
        dao.upsertCompany(company.copy(balanceAzn = company.balanceAzn + recovered))
        dao.updateDriver(
            driver.copy(
                debtAzn = remaining,
                statusName = if (remaining == 0L) DriverStatus.ACTIVE.name else DriverStatus.DEBT_DELAY.name,
                graceDaysGiven = if (remaining == 0L) 0 else driver.graceDaysGiven
            )
        )
        dao.insertTransaction(
            TransactionEntity(
                title = "Borc ödənişi: ${driver.fullName}",
                amountAzn = recovered,
                isIncome = true,
                category = "RIDE",
                dayNumber = company.dayNumber
            )
        )
        return Result.success("${driver.fullName} ${formatAzn(recovered)} ödədi!")
    }

    suspend fun fireOrRemoveDriver(driver: DriverEntity): Result<String> {
        driver.assignedVehicleId?.let { vId ->
            dao.getVehiclesOnce().firstOrNull { it.id == vId }?.let { v ->
                if (v.statusName == VehicleStatus.EN_ROUTE.name) {
                    return Result.failure(IllegalStateException("Sifarişdə olan sürücünü dərhal çıxarmaq olmaz"))
                }
                dao.updateVehicle(v.copy(assignedDriverId = null, autoDispatchEnabled = false))
            }
        }
        dao.deleteDriver(driver.id)
        return Result.success("${driver.fullName} siyahıdan çıxarıldı")
    }

    suspend fun dispatchOrder(order: TaxiOrderEntity, vehicle: VehicleEntity): Result<String> {
        val company = dao.getCompany() ?: return Result.failure(IllegalStateException("Şirkət tapılmadı"))
        if (vehicle.statusName == VehicleStatus.BREAKDOWN.name) {
            return Result.failure(IllegalStateException("Maşın xarab olub! Əvvəlcə evakuator və ya anbar detalı ilə təmir edin"))
        }
        if (vehicle.statusName != VehicleStatus.IDLE.name) {
            return Result.failure(IllegalStateException("Bu maşın hazırda başqa sifarişdədir"))
        }
        if (dao.getUnpaidFinesForVehicle(vehicle.id).size >= 3) {
            return Result.failure(IllegalStateException("${vehicle.plate} üzərində 3+ ödənilməmiş DYP cəriməsi var! Ödəniş edin"))
        }
        val driver = dao.getDriversOnce().firstOrNull { it.id == vehicle.assignedDriverId }
            ?: return Result.failure(IllegalStateException("Maşına sürücü təyin edilməyib"))
        if (driver.statusName == DriverStatus.FLED.name) {
            return Result.failure(IllegalStateException("Bu sürücü qaçıb, yeni sürücü təyin edin"))
        }
        if (driver.fatiguePct >= 90) {
            return Result.failure(IllegalStateException("${driver.fullName} çox yorğundur, dincəlməlidir"))
        }
        if (vehicle.conditionPct < 20) {
            return Result.failure(IllegalStateException("Texniki vəziyyət kritikdir (${vehicle.conditionPct}%), servisə salın"))
        }

        val spec = GameCatalog.modelById[vehicle.specId] ?: GameCatalog.taxiCatalog.first()
        val approachKm = if (!order.isRegionalTour && vehicle.currentZoneId != order.originZoneId) {
            GameCatalog.distanceBetween(vehicle.currentZoneId, order.originZoneId)
        } else 0
        val totalKm = order.distanceKm + approachKm
        val originOffice = dao.getOfficesOnce().firstOrNull { it.zoneId == vehicle.currentZoneId }
        val fuelDiscount = 1.0 - ((originOffice?.chargerWashLevel ?: 0) * 0.08).coerceAtMost(0.35)
        val fuelExpense = (totalKm * spec.fuelCostPerKm * fuelDiscount).roundToLong().coerceAtLeast(1L)

        if (company.balanceAzn < fuelExpense) {
            return Result.failure(IllegalStateException("Yanacaq (${formatAzn(fuelExpense)}) üçün balans çatmır"))
        }

        val durationSecs = (order.durationSeconds + (approachKm * 2)).coerceAtLeast(26)
        dao.upsertCompany(company.copy(balanceAzn = company.balanceAzn - fuelExpense))
        dao.updateOrder(order.copy(status = "ACTIVE", assignedVehicleTier = vehicle.tierLevel))
        dao.updateVehicle(
            vehicle.copy(
                destinationZoneId = order.destinationZoneId,
                statusName = VehicleStatus.EN_ROUTE.name,
                routeProgress = 0.02f,
                rideStartedAtMillis = System.currentTimeMillis(),
                rideDurationSeconds = durationSecs,
                totalRouteKm = totalKm,
                activeOrderId = order.id
            )
        )
        dao.insertTransaction(
            TransactionEntity(
                title = "Yanacaq/Şarj: ${vehicle.plate} (${totalKm} km)",
                amountAzn = fuelExpense,
                isIncome = false,
                category = "FUEL",
                dayNumber = company.dayNumber
            )
        )
        return Result.success("${vehicle.plate} sifarişə çıxdı (~${durationSecs} san)")
    }

    suspend fun emergencyRepairBreakdown(vehicle: VehicleEntity): Result<String> {
        val company = dao.getCompany() ?: return Result.failure(IllegalStateException("Şirkət tapılmadı"))
        if (vehicle.statusName != VehicleStatus.BREAKDOWN.name) {
            return Result.failure(IllegalStateException("Bu maşın xarab deyil"))
        }
        val rawCost = 115L + ((100 - vehicle.conditionPct) * 2L)
        val finalCost = if (vehicle.isInsured) (rawCost * 0.30).roundToLong().coerceAtLeast(25L) else rawCost
        if (company.balanceAzn < finalCost) {
            return Result.failure(IllegalStateException("Evakuator & təmir (${formatAzn(finalCost)}) üçün balans çatmır"))
        }
        dao.upsertCompany(company.copy(balanceAzn = company.balanceAzn - finalCost))
        dao.updateVehicle(
            vehicle.copy(
                statusName = VehicleStatus.IDLE.name,
                breakdownReason = null,
                conditionPct = 88,
                oilHealthPct = maxOf(vehicle.oilHealthPct, 65),
                destinationZoneId = null,
                routeProgress = 0f,
                activeOrderId = null
            )
        )
        val kaskoNote = if (vehicle.isInsured) " (Kasko 70% ödədi)" else ""
        dao.insertTransaction(
            TransactionEntity(
                title = "Evakuator & Təcili Servis: ${vehicle.plate}$kaskoNote",
                amountAzn = finalCost,
                isIncome = false,
                category = "REPAIR",
                dayNumber = company.dayNumber
            )
        )
        return Result.success("${vehicle.plate} təmir edildi və xəttə qayıtdı (-${formatAzn(finalCost)})$kaskoNote")
    }

    suspend fun serviceOilAndTires(vehicle: VehicleEntity): Result<String> {
        val company = dao.getCompany() ?: return Result.failure(IllegalStateException("Şirkət tapılmadı"))
        if (vehicle.statusName == VehicleStatus.EN_ROUTE.name) {
            return Result.failure(IllegalStateException("Sifarişdə olan maşına yağ dəyişmək olmaz"))
        }
        if (vehicle.oilHealthPct >= 96) {
            return Result.failure(IllegalStateException("Yağ və təkərlər yenidir"))
        }
        val cost = (42L + vehicle.tierLevel * 6L)
        if (company.balanceAzn < cost) {
            return Result.failure(IllegalStateException("Yağ & təkər baxımı (${formatAzn(cost)}) üçün balans çatmır"))
        }
        dao.upsertCompany(company.copy(balanceAzn = company.balanceAzn - cost))
        dao.updateVehicle(vehicle.copy(oilHealthPct = 100))
        dao.insertTransaction(
            TransactionEntity(
                title = "Yağ & Təkər baxımı: ${vehicle.plate}",
                amountAzn = cost,
                isIncome = false,
                category = "REPAIR",
                dayNumber = company.dayNumber
            )
        )
        return Result.success("${vehicle.plate} yağ və təkər baxımı tamamlandı (-${formatAzn(cost)})")
    }

    suspend fun toggleInsurance(vehicle: VehicleEntity): Result<String> {
        val company = dao.getCompany() ?: return Result.failure(IllegalStateException("Şirkət tapılmadı"))
        if (vehicle.isInsured) {
            dao.updateVehicle(vehicle.copy(isInsured = false))
            return Result.success("${vehicle.plate} Kasko sığortası deaktiv edildi")
        }
        val cost = 180L + (vehicle.tierLevel * 45L)
        if (company.balanceAzn < cost) {
            return Result.failure(IllegalStateException("Kasko sığorta (${formatAzn(cost)}) üçün balans çatmır"))
        }
        dao.upsertCompany(company.copy(balanceAzn = company.balanceAzn - cost))
        dao.updateVehicle(vehicle.copy(isInsured = true))
        dao.insertTransaction(
            TransactionEntity(
                title = "Kasko Sığorta Paketi: ${vehicle.plate}",
                amountAzn = cost,
                isIncome = false,
                category = "REPAIR",
                dayNumber = company.dayNumber
            )
        )
        return Result.success("${vehicle.plate} Kasko sığorta olundu (-${formatAzn(cost)})")
    }

    suspend fun toggleAutoDispatch(vehicle: VehicleEntity): Result<String> {
        val next = !vehicle.autoDispatchEnabled
        dao.updateVehicle(vehicle.copy(autoDispatchEnabled = next))
        return Result.success(
            if (next) "${vehicle.plate} Avto-Dispetçer aktivdir (özü sifariş götürəcək)"
            else "${vehicle.plate} Avto-Dispetçer söndürüldü"
        )
    }

    suspend fun buyUsedCar(listing: UsedCarListingEntity, zoneId: String): Result<String> {
        val company = dao.getCompany() ?: return Result.failure(IllegalStateException("Şirkət tapılmadı"))
        if (company.balanceAzn < listing.askingPriceAzn) {
            return Result.failure(IllegalStateException("Balans çatmır (${formatAzn(listing.askingPriceAzn)} lazımdır)"))
        }
        val prefix = listOf("90", "10", "99", "77", "50").random()
        val letters = listOf("TX", "AZ", "BK", "PR").random()
        val plate = "$prefix-$letters-${Random.nextInt(100, 999)}"
        val freeDriver = dao.getDriversOnce().firstOrNull { it.assignedVehicleId == null && it.statusName != DriverStatus.FLED.name }
        val spec = GameCatalog.modelById[listing.specId]

        val newId = dao.insertVehicle(
            VehicleEntity(
                specId = listing.specId,
                modelName = listing.modelName,
                tierLevel = listing.tierLevel,
                plate = plate,
                conditionPct = listing.conditionPct,
                cleanlinessPct = listing.cleanlinessPct,
                oilHealthPct = listing.oilHealthPct,
                mileageKm = listing.mileageKm,
                currentZoneId = zoneId,
                destinationZoneId = null,
                statusName = if (listing.isBroken) VehicleStatus.BREAKDOWN.name else VehicleStatus.IDLE.name,
                breakdownReason = if (listing.isBroken) listing.defectNote else null,
                isInsured = false,
                hasDvrEquipped = false,
                autoDispatchEnabled = false,
                routeProgress = 0f,
                rideStartedAtMillis = 0L,
                rideDurationSeconds = 0,
                totalRouteKm = 0,
                activeOrderId = null,
                assignedDriverId = freeDriver?.id,
                purchasePrice = listing.askingPriceAzn
            )
        )
        if (freeDriver != null) {
            dao.updateDriver(freeDriver.copy(assignedVehicleId = newId, dailyPlanAzn = spec?.dailyPlanAzn ?: freeDriver.dailyPlanAzn))
        }
        dao.deleteUsedCar(listing.id)
        dao.upsertCompany(company.copy(balanceAzn = company.balanceAzn - listing.askingPriceAzn, xp = company.xp + 20))
        dao.insertTransaction(
            TransactionEntity(
                title = "2-ci Əl Alış: ${listing.modelName} ($plate)",
                amountAzn = listing.askingPriceAzn,
                isIncome = false,
                category = "VEHICLE",
                dayNumber = company.dayNumber
            )
        )
        return Result.success(
            if (listing.isBroken) "Xarab ${listing.modelName} ($plate) alındı! Mağazadan detal alıb təmir edin."
            else "2-ci əl ${listing.modelName} ($plate) alındı!"
        )
    }

    suspend fun claimCampaignReward(): Result<String> {
        val company = dao.getCompany() ?: return Result.failure(IllegalStateException("Şirkət tapılmadı"))
        if (company.campaignRidesProgress < company.campaignTargetRides) {
            return Result.failure(IllegalStateException("Hədəfə hələ çatılmayıb"))
        }
        val reward = company.campaignRewardAzn
        val nextTarget = company.campaignTargetRides + 10
        val nextReward = company.campaignRewardAzn + 160L
        dao.upsertCompany(
            company.copy(
                balanceAzn = company.balanceAzn + reward,
                xp = company.xp + 40,
                campaignRidesProgress = company.campaignRidesProgress - company.campaignTargetRides,
                campaignTargetRides = nextTarget,
                campaignRewardAzn = nextReward
            )
        )
        dao.insertTransaction(
            TransactionEntity(
                title = "Partnyor Kampaniya Bonusu",
                amountAzn = reward,
                isIncome = true,
                category = "MISSION",
                dayNumber = company.dayNumber
            )
        )
        return Result.success("Partnyor Kampaniyası bonusu: +${formatAzn(reward)}!")
    }

    suspend fun repositionVehicle(vehicle: VehicleEntity, targetZoneId: String): Result<String> {
        val company = dao.getCompany() ?: return Result.failure(IllegalStateException("Şirkət tapılmadı"))
        if (vehicle.statusName != VehicleStatus.IDLE.name) {
            return Result.failure(IllegalStateException("Yalnız boş maşının zonasını dəyişmək olar"))
        }
        if (vehicle.currentZoneId == targetZoneId) {
            return Result.failure(IllegalStateException("Maşın artıq bu zonadadır"))
        }
        val spec = GameCatalog.modelById[vehicle.specId] ?: GameCatalog.taxiCatalog.first()
        val distanceKm = GameCatalog.distanceBetween(vehicle.currentZoneId, targetZoneId)
        val fuelCost = (distanceKm * spec.fuelCostPerKm).roundToLong().coerceAtLeast(1L)
        if (company.balanceAzn < fuelCost) {
            return Result.failure(IllegalStateException("Yanacaq üçün balans çatmır"))
        }
        val durationSecs = (16 + distanceKm * 2).coerceIn(18, 90)
        dao.upsertCompany(company.copy(balanceAzn = company.balanceAzn - fuelCost))
        dao.updateVehicle(
            vehicle.copy(
                destinationZoneId = targetZoneId,
                statusName = VehicleStatus.EN_ROUTE.name,
                routeProgress = 0.03f,
                rideStartedAtMillis = System.currentTimeMillis(),
                rideDurationSeconds = durationSecs,
                totalRouteKm = distanceKm,
                activeOrderId = null
            )
        )
        val destName = GameCatalog.zoneMap[targetZoneId]?.name ?: targetZoneId
        dao.insertTransaction(
            TransactionEntity(
                title = "Boş keçid: ${vehicle.plate} → $destName",
                amountAzn = fuelCost,
                isIncome = false,
                category = "FUEL",
                dayNumber = company.dayNumber
            )
        )
        return Result.success("${vehicle.plate} $destName zonasına yönəldildi")
    }

    suspend fun repairVehicle(vehicle: VehicleEntity): Result<String> {
        val company = dao.getCompany() ?: return Result.failure(IllegalStateException("Şirkət tapılmadı"))
        if (vehicle.statusName == VehicleStatus.BREAKDOWN.name) {
            return emergencyRepairBreakdown(vehicle)
        }
        if (vehicle.statusName == VehicleStatus.EN_ROUTE.name) {
            return Result.failure(IllegalStateException("Sifarişdə olan maşını təmir etmək olmaz"))
        }
        if (vehicle.conditionPct >= 100) {
            return Result.failure(IllegalStateException("Maşının texniki vəziyyəti tam yaxşıdır"))
        }
        val missing = 100 - vehicle.conditionPct
        val office = dao.getOfficesOnce().firstOrNull { it.zoneId == vehicle.currentZoneId }
        val discount = 1.0 - ((office?.chargerWashLevel ?: 0) * 0.08).coerceAtMost(0.35)
        val cost = (missing * 14.0 * discount).roundToLong().coerceAtLeast(18L)
        if (company.balanceAzn < cost) {
            return Result.failure(IllegalStateException("Təmir (${formatAzn(cost)}) üçün balans çatmır"))
        }
        dao.upsertCompany(company.copy(balanceAzn = company.balanceAzn - cost))
        dao.updateVehicle(vehicle.copy(conditionPct = 100))
        dao.insertTransaction(
            TransactionEntity(
                title = "Texniki servis: ${vehicle.plate}",
                amountAzn = cost,
                isIncome = false,
                category = "REPAIR",
                dayNumber = company.dayNumber
            )
        )
        return Result.success("${vehicle.plate} 100% təmir olundu (-${formatAzn(cost)})")
    }

    suspend fun washVehicle(vehicle: VehicleEntity): Result<String> {
        val company = dao.getCompany() ?: return Result.failure(IllegalStateException("Şirkət tapılmadı"))
        if (vehicle.statusName == VehicleStatus.EN_ROUTE.name) {
            return Result.failure(IllegalStateException("Sifarişdə olan maşını yumaq olmaz"))
        }
        if (vehicle.cleanlinessPct >= 98) {
            return Result.failure(IllegalStateException("Maşın artıq təmizdir"))
        }
        val office = dao.getOfficesOnce().firstOrNull { it.zoneId == vehicle.currentZoneId }
        val cost = (12L - (office?.chargerWashLevel ?: 0) * 2L).coerceAtLeast(5L)
        if (company.balanceAzn < cost) {
            return Result.failure(IllegalStateException("Avtoyuma (${formatAzn(cost)}) üçün balans çatmır"))
        }
        dao.upsertCompany(company.copy(balanceAzn = company.balanceAzn - cost))
        dao.updateVehicle(vehicle.copy(cleanlinessPct = 100))
        dao.insertTransaction(
            TransactionEntity(
                title = "Avtoyuma: ${vehicle.plate}",
                amountAzn = cost,
                isIncome = false,
                category = "WASH",
                dayNumber = company.dayNumber
            )
        )
        return Result.success("${vehicle.plate} təmizləndi (-${formatAzn(cost)})")
    }

    suspend fun updateVehiclePlate(vehicle: VehicleEntity, newPlate: String): Result<String> {
        val trimmed = newPlate.trim().uppercase()
        if (trimmed.length < 4 || trimmed.length > 12) {
            return Result.failure(IllegalStateException("Nömrə nişanı 4–12 simvol olmalıdır"))
        }
        dao.updateVehicle(vehicle.copy(plate = trimmed))
        return Result.success("Nömrə dəyişdirildi: $trimmed")
    }

    suspend fun sellVehicle(vehicle: VehicleEntity): Result<String> {
        val company = dao.getCompany() ?: return Result.failure(IllegalStateException("Şirkət tapılmadı"))
        if (vehicle.statusName == VehicleStatus.EN_ROUTE.name) {
            return Result.failure(IllegalStateException("Sifarişdə olan maşını satmaq olmaz"))
        }
        if (dao.getVehiclesOnce().size <= 1) {
            return Result.failure(IllegalStateException("Parkınızdakı sonuncu maşını sata bilməzsiniz"))
        }
        val resale = calculateResaleValue(vehicle)
        vehicle.assignedDriverId?.let { drvId ->
            dao.getDriversOnce().firstOrNull { it.id == drvId }?.let { d ->
                dao.updateDriver(d.copy(assignedVehicleId = null))
            }
        }
        dao.deleteVehicle(vehicle.id)
        dao.upsertCompany(company.copy(balanceAzn = company.balanceAzn + resale))
        dao.insertTransaction(
            TransactionEntity(
                title = "Avtomobil satışı: ${vehicle.modelName} (${vehicle.plate})",
                amountAzn = resale,
                isIncome = true,
                category = "VEHICLE",
                dayNumber = company.dayNumber
            )
        )
        return Result.success("${vehicle.plate} satıldı (+${formatAzn(resale)})")
    }

    suspend fun buyVehicle(spec: TaxiModelSpec, zoneId: String): Result<String> {
        val company = dao.getCompany() ?: return Result.failure(IllegalStateException("Şirkət tapılmadı"))
        if (company.balanceAzn < spec.priceAzn) {
            return Result.failure(IllegalStateException("Balans çatmır (${formatAzn(spec.priceAzn)} lazımdır)"))
        }
        val prefix = listOf("90", "10", "99", "77", "50").random()
        val letters = listOf("TX", "AZ", "BK", "PR", "CH").random()
        val plate = "$prefix-$letters-${Random.nextInt(100, 999)}"
        val freeDriver = dao.getDriversOnce().firstOrNull { it.assignedVehicleId == null && it.statusName != DriverStatus.FLED.name }

        val newId = dao.insertVehicle(
            VehicleEntity(
                specId = spec.id,
                modelName = spec.modelName,
                tierLevel = spec.tier.level,
                plate = plate,
                conditionPct = 100,
                cleanlinessPct = 100,
                oilHealthPct = 100,
                mileageKm = 0,
                currentZoneId = zoneId,
                destinationZoneId = null,
                statusName = VehicleStatus.IDLE.name,
                breakdownReason = null,
                isInsured = false,
                hasDvrEquipped = false,
                autoDispatchEnabled = false,
                routeProgress = 0f,
                rideStartedAtMillis = 0L,
                rideDurationSeconds = 0,
                totalRouteKm = 0,
                activeOrderId = null,
                assignedDriverId = freeDriver?.id,
                purchasePrice = spec.priceAzn
            )
        )
        if (freeDriver != null) {
            dao.updateDriver(freeDriver.copy(assignedVehicleId = newId, dailyPlanAzn = spec.dailyPlanAzn))
        }
        dao.upsertCompany(company.copy(balanceAzn = company.balanceAzn - spec.priceAzn, xp = company.xp + 30))
        dao.insertTransaction(
            TransactionEntity(
                title = "0 km Alış: ${spec.modelName} ($plate)",
                amountAzn = spec.priceAzn,
                isIncome = false,
                category = "VEHICLE",
                dayNumber = company.dayNumber
            )
        )
        return Result.success("${spec.modelName} ($plate) 0 km olaraq avtoparka qoşuldu!")
    }

    suspend fun hireDriver(candidate: DriverCandidate): Result<String> {
        val company = dao.getCompany() ?: return Result.failure(IllegalStateException("Şirkət tapılmadı"))
        if (dao.getDriversOnce().any { it.fullName == candidate.fullName && it.statusName != DriverStatus.FLED.name }) {
            return Result.failure(IllegalStateException("Bu sürücü artıq komandanızdadır"))
        }
        if (company.balanceAzn < candidate.hireFeeAzn) {
            return Result.failure(IllegalStateException("İşə qəbul ödənişi (${formatAzn(candidate.hireFeeAzn)}) üçün balans çatmır"))
        }
        val freeVehicle = dao.getVehiclesOnce().firstOrNull { it.assignedDriverId == null }
        val plan = freeVehicle?.let { GameCatalog.modelById[it.specId]?.dailyPlanAzn } ?: 36L
        val drvId = dao.insertDriver(
            DriverEntity(
                fullName = candidate.fullName,
                rating = candidate.rating,
                drivingSkillPct = candidate.drivingSkillPct,
                driverTierName = candidate.driverTier.name,
                statusName = DriverStatus.ACTIVE.name,
                fatiguePct = 0,
                dailySalaryAzn = candidate.dailySalaryAzn,
                dailyPlanAzn = plan,
                debtAzn = 0L,
                graceDaysGiven = 0,
                assignedVehicleId = freeVehicle?.id,
                completedTrips = 0
            )
        )
        if (freeVehicle != null) {
            dao.updateVehicle(freeVehicle.copy(assignedDriverId = drvId))
        }
        dao.upsertCompany(company.copy(balanceAzn = company.balanceAzn - candidate.hireFeeAzn))
        dao.insertTransaction(
            TransactionEntity(
                title = "Sürücü qəbulu: ${candidate.fullName}",
                amountAzn = candidate.hireFeeAzn,
                isIncome = false,
                category = "SALARY",
                dayNumber = company.dayNumber
            )
        )
        return Result.success("${candidate.fullName} (Sürüş: %${candidate.drivingSkillPct}) işə götürüldü!")
    }

    suspend fun assignDriverToVehicle(driverId: Long, vehicleId: Long): Result<String> {
        val vehicles = dao.getVehiclesOnce()
        val drivers = dao.getDriversOnce()
        val targetV = vehicles.firstOrNull { it.id == vehicleId } ?: return Result.failure(IllegalStateException("Maşın tapılmadı"))
        val targetD = drivers.firstOrNull { it.id == driverId } ?: return Result.failure(IllegalStateException("Sürücü tapılmadı"))

        if (targetD.statusName == DriverStatus.FLED.name) {
            return Result.failure(IllegalStateException("Qaçmış sürücünü təyin etmək olmaz"))
        }
        if (targetV.statusName == VehicleStatus.EN_ROUTE.name) {
            return Result.failure(IllegalStateException("Sifarişdə olan maşının sürücüsünü dəyişmək olmaz"))
        }
        targetV.assignedDriverId?.let { prevId ->
            drivers.firstOrNull { it.id == prevId }?.let { dao.updateDriver(it.copy(assignedVehicleId = null)) }
        }
        targetD.assignedVehicleId?.let { prevVId ->
            vehicles.firstOrNull { it.id == prevVId }?.let { prevV ->
                if (prevV.statusName == VehicleStatus.EN_ROUTE.name) {
                    return Result.failure(IllegalStateException("${targetD.fullName} hazırda sifarişdədir"))
                }
                dao.updateVehicle(prevV.copy(assignedDriverId = null))
            }
        }
        val spec = GameCatalog.modelById[targetV.specId]
        dao.updateVehicle(targetV.copy(assignedDriverId = targetD.id))
        dao.updateDriver(targetD.copy(assignedVehicleId = targetV.id, dailyPlanAzn = spec?.dailyPlanAzn ?: targetD.dailyPlanAzn))
        return Result.success("${targetD.fullName} → ${targetV.plate} təyin edildi")
    }

    suspend fun restDriver(driver: DriverEntity): Result<String> {
        val company = dao.getCompany() ?: return Result.failure(IllegalStateException("Şirkət tapılmadı"))
        if (driver.fatiguePct <= 5) {
            return Result.failure(IllegalStateException("${driver.fullName} artıq dincəlib"))
        }
        val cost = 18L
        if (company.balanceAzn < cost) {
            return Result.failure(IllegalStateException("İstirahət paketi (${formatAzn(cost)}) üçün balans çatmır"))
        }
        dao.upsertCompany(company.copy(balanceAzn = company.balanceAzn - cost))
        dao.updateDriver(driver.copy(fatiguePct = 0))
        dao.insertTransaction(
            TransactionEntity(
                title = "Sürücü istirahət: ${driver.fullName}",
                amountAzn = cost,
                isIncome = false,
                category = "SALARY",
                dayNumber = company.dayNumber
            )
        )
        return Result.success("${driver.fullName} tam dincəldi (Yorğunluq 0%)")
    }

    suspend fun unlockOffice(zoneId: String): Result<String> {
        val company = dao.getCompany() ?: return Result.failure(IllegalStateException("Şirkət tapılmadı"))
        val zone = GameCatalog.zoneMap[zoneId] ?: return Result.failure(IllegalStateException("Zona tapılmadı"))
        val office = dao.getOfficesOnce().firstOrNull { it.zoneId == zoneId } ?: return Result.failure(IllegalStateException("Ofis tapılmadı"))
        if (office.isUnlocked) return Result.failure(IllegalStateException("Bu zona artıq açıqdır"))
        if (company.balanceAzn < zone.unlockCostAzn) {
            return Result.failure(IllegalStateException("${zone.name} üçün ${formatAzn(zone.unlockCostAzn)} lazımdır"))
        }
        dao.upsertCompany(company.copy(balanceAzn = company.balanceAzn - zone.unlockCostAzn, xp = company.xp + 35))
        dao.updateOffice(office.copy(isUnlocked = true, dispatcherLevel = 1))
        dao.insertTransaction(
            TransactionEntity(
                title = "Yeni zona ofisi: ${zone.name}",
                amountAzn = zone.unlockCostAzn,
                isIncome = false,
                category = "OFFICE",
                dayNumber = company.dayNumber
            )
        )
        return Result.success("${zone.name} zonası açıldı!")
    }

    suspend fun upgradeOfficeModule(zoneId: String, moduleType: String): Result<String> {
        val company = dao.getCompany() ?: return Result.failure(IllegalStateException("Şirkət tapılmadı"))
        val zone = GameCatalog.zoneMap[zoneId] ?: return Result.failure(IllegalStateException("Zona tapılmadı"))
        val office = dao.getOfficesOnce().firstOrNull { it.zoneId == zoneId } ?: return Result.failure(IllegalStateException("Ofis tapılmadı"))
        if (!office.isUnlocked) return Result.failure(IllegalStateException("Əvvəlcə bu zonanı açın"))

        val currentLv = when (moduleType) {
            "DISPATCH" -> office.dispatcherLevel
            "CHARGER" -> office.chargerWashLevel
            else -> office.corporateLevel
        }
        if (currentLv >= 5) return Result.failure(IllegalStateException("Maksimum səviyyəyə (5) çatılıb"))

        val cost = when (moduleType) {
            "DISPATCH" -> 1_800L * (currentLv + 1)
            "CHARGER" -> 2_200L * (currentLv + 1)
            else -> 2_800L * (currentLv + 1)
        }
        if (company.balanceAzn < cost) {
            return Result.failure(IllegalStateException("Təkmilləşdirmə üçün ${formatAzn(cost)} lazımdır"))
        }

        val updated = when (moduleType) {
            "DISPATCH" -> office.copy(dispatcherLevel = currentLv + 1)
            "CHARGER" -> office.copy(chargerWashLevel = currentLv + 1)
            else -> office.copy(corporateLevel = currentLv + 1)
        }
        val label = when (moduleType) {
            "DISPATCH" -> "Dispetçer Ofisi"
            "CHARGER" -> "Şarj & Yuma Boksu"
            else -> "Korporativ Müqavilələr"
        }

        dao.upsertCompany(company.copy(balanceAzn = company.balanceAzn - cost, xp = company.xp + 20))
        dao.updateOffice(updated)
        dao.insertTransaction(
            TransactionEntity(
                title = "${zone.name} • $label Sv.${currentLv + 1}",
                amountAzn = cost,
                isIncome = false,
                category = "OFFICE",
                dayNumber = company.dayNumber
            )
        )
        return Result.success("${zone.name} $label Sv.${currentLv + 1} oldu!")
    }

    suspend fun takeLoanOffer(offer: BankLoanOffer): Result<String> {
        val company = dao.getCompany() ?: return Result.failure(IllegalStateException("Şirkət tapılmadı"))
        if (company.loanBalanceAzn + offer.amountAzn > 45_000L) {
            return Result.failure(IllegalStateException("Maksimum bank krediti limiti ₼ 45.000-dir"))
        }
        dao.upsertCompany(
            company.copy(
                balanceAzn = company.balanceAzn + offer.amountAzn,
                loanBalanceAzn = company.loanBalanceAzn + offer.amountAzn,
                loanDailyPaymentAzn = company.loanDailyPaymentAzn + offer.dailyInstallmentAzn,
                loanMissedDays = 0
            )
        )
        dao.insertTransaction(
            TransactionEntity(
                title = "Bank Krediti: ${offer.title}",
                amountAzn = offer.amountAzn,
                isIncome = true,
                category = "LOAN",
                dayNumber = company.dayNumber
            )
        )
        return Result.success("${formatAzn(offer.amountAzn)} kredit verildi! Günlük ödəniş: ${formatAzn(company.loanDailyPaymentAzn + offer.dailyInstallmentAzn)}")
    }

    suspend fun repayLoan(amount: Long): Result<String> {
        val company = dao.getCompany() ?: return Result.failure(IllegalStateException("Şirkət tapılmadı"))
        if (company.loanBalanceAzn <= 0L) return Result.failure(IllegalStateException("Kredit borcunuz yoxdur"))
        val pay = minOf(amount, company.loanBalanceAzn)
        if (company.balanceAzn < pay) return Result.failure(IllegalStateException("Balans çatmır"))
        val remainingLoan = (company.loanBalanceAzn - pay).coerceAtLeast(0L)
        dao.upsertCompany(
            company.copy(
                balanceAzn = company.balanceAzn - pay,
                loanBalanceAzn = remainingLoan,
                loanDailyPaymentAzn = if (remainingLoan == 0L) 0L else company.loanDailyPaymentAzn,
                loanMissedDays = 0
            )
        )
        dao.insertTransaction(
            TransactionEntity(
                title = "Bank kredit ödənişi",
                amountAzn = pay,
                isIncome = false,
                category = "LOAN",
                dayNumber = company.dayNumber
            )
        )
        return Result.success(
            if (remainingLoan == 0L) "Bütün bank kredit borcunuz bağlandı!"
            else "${formatAzn(pay)} kredit borcu ödənildi (Qalıq: ${formatAzn(remainingLoan)})"
        )
    }

    suspend fun claimDailyBonus(): Result<String> {
        val company = dao.getCompany() ?: return Result.failure(IllegalStateException("Şirkət tapılmadı"))
        if (company.lastDailyBonusDay >= company.dayNumber) {
            return Result.failure(IllegalStateException("Bugünkü növbə bonusu artıq alınıb"))
        }
        val bonus = 90L + (company.level * 30L)
        dao.upsertCompany(company.copy(balanceAzn = company.balanceAzn + bonus, lastDailyBonusDay = company.dayNumber))
        dao.insertTransaction(
            TransactionEntity(
                title = "Gün ${company.dayNumber} • Səhər növbəsi bonusu",
                amountAzn = bonus,
                isIncome = true,
                category = "MISSION",
                dayNumber = company.dayNumber
            )
        )
        return Result.success("+${formatAzn(bonus)} bonus qazandınız!")
    }

    suspend fun claimDailyMission(missionBit: Int, rewardAzn: Long, title: String): Result<String> {
        val company = dao.getCompany() ?: return Result.failure(IllegalStateException("Şirkət tapılmadı"))
        if ((company.dailyMissionRewardedMask and missionBit) != 0) {
            return Result.failure(IllegalStateException("Bu tapşırıq mükafatı artıq alınıb"))
        }
        dao.upsertCompany(
            company.copy(
                balanceAzn = company.balanceAzn + rewardAzn,
                xp = company.xp + 25,
                dailyMissionRewardedMask = company.dailyMissionRewardedMask or missionBit
            )
        )
        dao.insertTransaction(
            TransactionEntity(
                title = "Tapşırıq mükafatı: $title",
                amountAzn = rewardAzn,
                isIncome = true,
                category = "MISSION",
                dayNumber = company.dayNumber
            )
        )
        return Result.success("$title tamamlandı: +${formatAzn(rewardAzn)}!")
    }

    suspend fun resolveRoadDilemma(dilemma: RoadDilemmaEvent, chooseA: Boolean): Result<String> {
        val company = dao.getCompany() ?: return Result.failure(IllegalStateException("Şirkət tapılmadı"))
        val deltaAzn = if (chooseA) dilemma.optionADeltaAzn else dilemma.optionBDeltaAzn
        val deltaCond = if (chooseA) dilemma.optionADeltaCondition else dilemma.optionBDeltaCondition
        val deltaRep = if (chooseA) dilemma.optionADeltaReputation else dilemma.optionBDeltaReputation

        val newBal = (company.balanceAzn + deltaAzn).coerceAtLeast(0L)
        val newRep = (company.reputation + deltaRep).coerceIn(30, 100)
        dao.upsertCompany(company.copy(balanceAzn = newBal, reputation = newRep))

        val vehicles = dao.getVehiclesOnce()
        val targetVehicle = vehicles.firstOrNull { it.statusName == VehicleStatus.EN_ROUTE.name } ?: vehicles.firstOrNull()

        if (deltaCond != 0 && targetVehicle != null) {
            dao.updateVehicle(targetVehicle.copy(conditionPct = (targetVehicle.conditionPct + deltaCond).coerceIn(10, 100)))
        }

        if (dilemma.id == "bus_lane_choice" && !chooseA && targetVehicle != null) {
            val driver = dao.getDriversOnce().firstOrNull { it.id == targetVehicle.assignedDriverId }
            dao.insertTrafficFine(
                TrafficFineEntity(
                    vehicleId = targetVehicle.id,
                    vehiclePlate = targetVehicle.plate,
                    vehicleModel = targetVehicle.modelName,
                    driverId = driver?.id,
                    driverName = driver?.fullName ?: "Sürücü",
                    violationTitle = "Avtobus zolağına daxil olma",
                    zoneName = GameCatalog.zoneMap[targetVehicle.currentZoneId]?.name?.substringBefore(" /") ?: "Bakı",
                    amountAzn = 40L,
                    dayNumber = company.dayNumber,
                    isPaid = false
                )
            )
        } else if (deltaAzn != 0L) {
            dao.insertTransaction(
                TransactionEntity(
                    title = "Yol hadisəsi: ${dilemma.title}",
                    amountAzn = kotlin.math.abs(deltaAzn),
                    isIncome = deltaAzn > 0,
                    category = "MISSION",
                    dayNumber = company.dayNumber
                )
            )
        }
        val chosenTitle = if (chooseA) dilemma.optionATitle else dilemma.optionBTitle
        return Result.success("$chosenTitle seçildi!")
    }

    suspend fun renameCompany(newName: String): Result<String> {
        val trimmed = newName.trim()
        if (trimmed.length < 3 || trimmed.length > 26) {
            return Result.failure(IllegalStateException("Ad 3–26 simvol olmalıdır"))
        }
        val company = dao.getCompany() ?: return Result.failure(IllegalStateException("Şirkət tapılmadı"))
        dao.upsertCompany(company.copy(companyName = trimmed))
        return Result.success("Taksi parkı adı yeniləndi: $trimmed")
    }

    companion object {
        fun calculateResaleValue(vehicle: VehicleEntity): Long {
            val specPrice = GameCatalog.modelById[vehicle.specId]?.priceAzn ?: vehicle.purchasePrice
            val base = maxOf(vehicle.purchasePrice, specPrice)
            val conditionFactor = 0.42 + (vehicle.conditionPct / 100.0) * 0.44
            val mileageDiscount = (1.0 - (vehicle.mileageKm / 650_000.0)).coerceIn(0.65, 1.0)
            return (base * conditionFactor * mileageDiscount).roundToLong().coerceAtLeast(5_500L)
        }
    }
}
