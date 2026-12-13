package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface GameDao {
    @Query("SELECT * FROM company_state WHERE id = 1")
    fun observeCompany(): Flow<CompanyEntity?>

    @Query("SELECT * FROM company_state WHERE id = 1")
    suspend fun getCompany(): CompanyEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCompany(company: CompanyEntity)

    @Query("DELETE FROM company_state")
    suspend fun clearCompany()

    @Query("SELECT * FROM vehicles ORDER BY id ASC")
    fun observeVehicles(): Flow<List<VehicleEntity>>

    @Query("SELECT * FROM vehicles ORDER BY id ASC")
    suspend fun getVehiclesOnce(): List<VehicleEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVehicle(vehicle: VehicleEntity): Long

    @Update
    suspend fun updateVehicle(vehicle: VehicleEntity)

    @Query("DELETE FROM vehicles WHERE id = :vehicleId")
    suspend fun deleteVehicle(vehicleId: Long)

    @Query("DELETE FROM vehicles")
    suspend fun clearVehicles()

    @Query("SELECT * FROM drivers ORDER BY id ASC")
    fun observeDrivers(): Flow<List<DriverEntity>>

    @Query("SELECT * FROM drivers ORDER BY id ASC")
    suspend fun getDriversOnce(): List<DriverEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDriver(driver: DriverEntity): Long

    @Update
    suspend fun updateDriver(driver: DriverEntity)

    @Query("DELETE FROM drivers WHERE id = :driverId")
    suspend fun deleteDriver(driverId: Long)

    @Query("DELETE FROM drivers")
    suspend fun clearDrivers()

    @Query("SELECT * FROM taxi_orders ORDER BY id DESC")
    fun observeOrders(): Flow<List<TaxiOrderEntity>>

    @Query("SELECT * FROM taxi_orders WHERE status = :status ORDER BY id DESC")
    suspend fun getOrdersByStatus(status: String): List<TaxiOrderEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrders(orders: List<TaxiOrderEntity>)

    @Update
    suspend fun updateOrder(order: TaxiOrderEntity)

    @Query("DELETE FROM taxi_orders WHERE status = 'AVAILABLE'")
    suspend fun clearAvailableOrders()

    @Query("DELETE FROM taxi_orders WHERE id = :orderId")
    suspend fun deleteOrderById(orderId: Long)

    @Query("DELETE FROM taxi_orders")
    suspend fun clearAllOrders()

    @Query("SELECT * FROM offices")
    fun observeOffices(): Flow<List<OfficeEntity>>

    @Query("SELECT * FROM offices")
    suspend fun getOfficesOnce(): List<OfficeEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOffices(offices: List<OfficeEntity>)

    @Update
    suspend fun updateOffice(office: OfficeEntity)

    @Query("DELETE FROM offices")
    suspend fun clearOffices()

    @Query("SELECT * FROM used_car_listings ORDER BY askingPriceAzn ASC")
    fun observeUsedCars(): Flow<List<UsedCarListingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUsedCars(listings: List<UsedCarListingEntity>)

    @Query("DELETE FROM used_car_listings WHERE id = :id")
    suspend fun deleteUsedCar(id: Long)

    @Query("DELETE FROM used_car_listings")
    suspend fun clearUsedCars()

    @Query("SELECT * FROM part_inventory")
    fun observePartsInventory(): Flow<List<PartInventoryEntity>>

    @Query("SELECT * FROM part_inventory WHERE partId = :partId")
    suspend fun getPartById(partId: String): PartInventoryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPart(part: PartInventoryEntity)

    @Query("DELETE FROM part_inventory")
    suspend fun clearParts()

    @Query("SELECT * FROM traffic_fines ORDER BY isPaid ASC, id DESC LIMIT 80")
    fun observeTrafficFines(): Flow<List<TrafficFineEntity>>

    @Query("SELECT * FROM traffic_fines WHERE isPaid = 0")
    suspend fun getAllUnpaidFines(): List<TrafficFineEntity>

    @Query("SELECT * FROM traffic_fines WHERE vehicleId = :vehicleId AND isPaid = 0")
    suspend fun getUnpaidFinesForVehicle(vehicleId: Long): List<TrafficFineEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrafficFine(fine: TrafficFineEntity): Long

    @Update
    suspend fun updateTrafficFine(fine: TrafficFineEntity)

    @Query("DELETE FROM traffic_fines")
    suspend fun clearTrafficFines()

    @Query("SELECT * FROM passenger_reviews ORDER BY id DESC LIMIT 25")
    fun observeReviews(): Flow<List<PassengerReviewEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReview(review: PassengerReviewEntity)

    @Query("DELETE FROM passenger_reviews")
    suspend fun clearReviews()

    @Query("SELECT * FROM transactions ORDER BY id DESC LIMIT 60")
    fun observeRecentTransactions(): Flow<List<TransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(tx: TransactionEntity)

    @Query("DELETE FROM transactions")
    suspend fun clearTransactions()

    @Transaction
    suspend fun resetAllGameData() {
        clearCompany()
        clearVehicles()
        clearDrivers()
        clearAllOrders()
        clearOffices()
        clearUsedCars()
        clearParts()
        clearTrafficFines()
        clearReviews()
        clearTransactions()
    }
}
