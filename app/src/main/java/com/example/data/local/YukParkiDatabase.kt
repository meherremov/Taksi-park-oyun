package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        CompanyEntity::class,
        VehicleEntity::class,
        DriverEntity::class,
        TaxiOrderEntity::class,
        OfficeEntity::class,
        UsedCarListingEntity::class,
        PartInventoryEntity::class,
        TrafficFineEntity::class,
        PassengerReviewEntity::class,
        TransactionEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class YukParkiDatabase : RoomDatabase() {
    abstract fun gameDao(): GameDao

    companion object {
        @Volatile
        private var INSTANCE: YukParkiDatabase? = null

        fun getInstance(context: Context): YukParkiDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    YukParkiDatabase::class.java,
                    "taksi_parki_tycoon.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
