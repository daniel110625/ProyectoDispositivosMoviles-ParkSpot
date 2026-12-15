
package com.example.myappparkspot.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ParkingDao {

    @Query("SELECT * FROM parkings")
    fun getAllParkings(): Flow<List<ParkingEntity>>

    @Query("SELECT * FROM parkings WHERE id = :idParking")
    suspend fun getParkingById(idParking: Int): ParkingEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertParking(parking: ParkingEntity)

    @Update
    suspend fun updateParking(parking: ParkingEntity)

    @Query("DELETE FROM parkings WHERE id = :idParking")
    suspend fun deleteParkingById(idParking: Int)
}
