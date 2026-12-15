
package com.example.myappparkspot.data.local

import androidx.room.TypeConverter
import com.example.myappparkspot.domain.model.ParkingType
import com.example.myappparkspot.domain.model.VehicleType

class Converters {

    @TypeConverter
    fun fromVehicleType(value: VehicleType?): String? {
        return value?.name
    }

    @TypeConverter
    fun toVehicleType(value: String?): VehicleType? {
        return value?.let { VehicleType.valueOf(it) }
    }

    @TypeConverter
    fun fromParkingType(value: ParkingType?): String? {
        return value?.name
    }

    @TypeConverter
    fun toParkingType(value: String?): ParkingType? {
        return value?.let { ParkingType.valueOf(it) }
    }
}
