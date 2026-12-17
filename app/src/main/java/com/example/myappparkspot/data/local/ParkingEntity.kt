
package com.example.myappparkspot.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.myappparkspot.domain.model.Parking
import com.example.myappparkspot.domain.model.ParkingType
import com.example.myappparkspot.domain.model.VehicleType

@Entity(tableName = "parkings")
data class ParkingEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val address: String,
    val pricePerHour: Double,
    val vehicleType: VehicleType,
    val parkingType: ParkingType,
    val openingHours: String,
    val imageUri: String?,
    val latitude: Double,
    val longitude: Double
)

fun ParkingEntity.toDomain(): Parking {
    return Parking(
        id = id,
        name = name,
        address = address,
        pricePerHour = pricePerHour,
        vehicleType = vehicleType,
        parkingType = parkingType,
        openingHours = openingHours,
        imageUri = imageUri,
        latitude = latitude,
        longitude = longitude
    )
}

fun Parking.toEntity(): ParkingEntity {
    return ParkingEntity(
        id = id,
        name = name,
        address = address,
        pricePerHour = pricePerHour,
        vehicleType = vehicleType,
        parkingType = parkingType,
        openingHours = openingHours,
        imageUri = imageUri,
        latitude = latitude,
        longitude = longitude
    )
}
