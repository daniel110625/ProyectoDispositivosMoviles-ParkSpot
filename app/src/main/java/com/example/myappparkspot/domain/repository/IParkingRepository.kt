
package com.example.myappparkspot.domain.repository

import com.example.myappparkspot.domain.model.Parking
import kotlinx.coroutines.flow.Flow

interface IParkingRepository {

    fun getAll(): Flow<List<Parking>>

    suspend fun getById(id: Int): Parking?

    suspend fun add(parking: Parking)

    suspend fun update(parking: Parking)

    suspend fun delete(id: Int)
}
