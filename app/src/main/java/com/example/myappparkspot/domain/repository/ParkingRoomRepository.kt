
package com.example.myappparkspot.data.local

import com.example.myappparkspot.domain.model.Parking
import com.example.myappparkspot.domain.repository.IParkingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ParkingRoomRepository(private val parkingDao: ParkingDao) :
    IParkingRepository {

    override fun getAll(): Flow<List<Parking>> {
        return parkingDao.getAllParkings().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getById(id: Int): Parking? {
        return parkingDao.getParkingById(id)?.toDomain()
    }

    override suspend fun add(parking: Parking) {
        parkingDao.insertParking(parking.toEntity())
    }

    override suspend fun update(parking: Parking) {
        parkingDao.updateParking(parking.toEntity())
    }

    override suspend fun delete(id: Int) {
        parkingDao.deleteParkingById(id)
    }
}
