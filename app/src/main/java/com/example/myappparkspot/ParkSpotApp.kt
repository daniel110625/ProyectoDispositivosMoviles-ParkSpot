
package com.example.myappparkspot

import android.app.Application
import com.example.myappparkspot.data.local.AppDatabase
import com.example.myappparkspot.data.local.ParkingRoomRepository
import com.example.myappparkspot.domain.repository.IParkingRepository

class ParkSpotApp : Application() {

    val database: AppDatabase by lazy {
        AppDatabase.getDatabase(this)
    }

    val parkingRepository: IParkingRepository by lazy {
        ParkingRoomRepository(database.parkingDao())
    }
}
