
package com.example.myappparkspot.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.myappparkspot.ParkSpotApp
import com.example.myappparkspot.domain.model.Parking
import com.example.myappparkspot.domain.model.ParkingType
import com.example.myappparkspot.domain.model.VehicleType
import com.example.myappparkspot.domain.repository.IParkingRepository
import com.example.myappparkspot.Util.SessionManager
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class ParkingViewModel(application: Application) :
    AndroidViewModel(application) {

    private val repository: IParkingRepository =
        (application as ParkSpotApp).parkingRepository

    val parkings: StateFlow<List<Parking>> =
        repository.getAll().stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

    suspend fun getParkings(): List<Parking> {
        return repository.getAll().first()
    }

    suspend fun getParkingById(id: Int): Parking? {
        return repository.getById(id)
    }

    suspend fun createParking(parking: Parking) {

        if (!SessionManager.isAdmin()) {
            throw Exception(
                "You do not have permission to create parkings."
            )
        }

        if (repository.getById(parking.id) == null) {
            repository.add(parking)
        } else {
            throw Exception(
                "The parking is duplicated. " +
                        "Please add a new one."
            )
        }
    }

    suspend fun updateParking(parking: Parking) {

        if (!SessionManager.isAdmin()) {
            throw Exception(
                "You do not have permission to update parkings."
            )
        }

        if (repository.getById(parking.id) != null) {
            repository.update(parking)
        } else {
            throw Exception(
                "It's not possible to update the parking " +
                        "because it does not exist."
            )
        }
    }

    suspend fun removeParking(id: Int) {

        if (!SessionManager.isAdmin()) {
            throw Exception(
                "You do not have permission to delete parkings."
            )
        }

        if (repository.getById(id) != null) {
            repository.delete(id)
        } else {
            throw Exception(
                "It's not possible to delete the parking " +
                        "because it does not exist."
            )
        }
    }

    suspend fun filterParkings(
        vehicleFilter: String,
        parkingTypeFilter: String,
        minimumPrice: Double,
        maximumPrice: Double,
        locationFilter: String,
        openingDay: Int,
        filterTime: Boolean,
        selectedHour: Int,
        selectedMinute: Int
    ): List<Parking> {

        if (!SessionManager.isLoggedIn() ||
            SessionManager.isAdmin()
        ) {
            return emptyList()
        }

        var parkings = getParkings()

        when (vehicleFilter) {

            "CAR" -> {
                parkings = parkings.filter {
                    it.vehicleType == VehicleType.CAR ||
                            it.vehicleType == VehicleType.BOTH
                }
            }

            "MOTORCYCLE" -> {
                parkings = parkings.filter {
                    it.vehicleType == VehicleType.MOTORCYCLE ||
                            it.vehicleType == VehicleType.BOTH
                }
            }

            "BOTH" -> {
                parkings = parkings.filter {
                    it.vehicleType == VehicleType.BOTH
                }
            }
        }

        when (parkingTypeFilter) {

            "FREE" -> {
                parkings = parkings.filter {
                    it.parkingType == ParkingType.FREE
                }
            }

            "PAID" -> {
                parkings = parkings.filter {
                    it.parkingType == ParkingType.PAID
                }
            }
        }

        parkings = parkings.filter {
            it.pricePerHour >= minimumPrice &&
                    it.pricePerHour <= maximumPrice
        }

        if (locationFilter.isNotBlank()) {

            parkings = parkings.filter {
                it.address.contains(
                    locationFilter,
                    ignoreCase = true
                )
            }
        }

        if (openingDay != 0 || filterTime) {

            parkings = parkings.filter {

                matchesSchedule(
                    it.openingHours,
                    openingDay,
                    filterTime,
                    selectedHour,
                    selectedMinute
                )
            }
        }

        return parkings
    }

    private fun matchesSchedule(
        schedule: String,
        openingDay: Int,
        filterTime: Boolean,
        selectedHour: Int,
        selectedMinute: Int
    ): Boolean {

        val dayNames = listOf(
            "Mon", "Tue", "Wed", "Thu",
            "Fri", "Sat", "Sun"
        )

        val scheduleParts = schedule.split("|")

        if (scheduleParts.size != 2) {
            return false
        }

        val days = scheduleParts[0].trim()
        val hours = scheduleParts[1].trim()

        val availableDays = if (days == "Every day") {

            dayNames

        } else {

            days.split(",").map {
                it.trim()
            }
        }

        if (openingDay !in 0..7) {
            return false
        }

        val selectedDay = if (openingDay == 0) {

            ""

        } else {

            dayNames[openingDay - 1]
        }

        val matchesDay =
            openingDay == 0 ||
                    availableDays.contains(selectedDay)

        if (!filterTime) {
            return matchesDay
        }

        if (hours == "Open 24 hours") {
            return matchesDay
        }

        val timeParts = hours.split(" - ")

        if (timeParts.size != 2) {
            return false
        }

        val openingTime =
            convertTimeToMinutes(timeParts[0])

        val closingTime =
            convertTimeToMinutes(timeParts[1])

        if (openingTime == null || closingTime == null) {
            return false
        }

        val requestedTime =
            selectedHour * 60 + selectedMinute

        if (openingTime == closingTime) {
            return false
        }

        if (openingTime < closingTime) {

            return matchesDay &&
                    requestedTime >= openingTime &&
                    requestedTime < closingTime
        }

        // Schedule that continues after midnight.

        if (requestedTime >= openingTime) {
            return matchesDay
        }

        if (requestedTime < closingTime) {

            if (openingDay == 0) {
                return availableDays.isNotEmpty()
            }

            val previousDayIndex =
                (openingDay + 5) % 7

            val previousDay =
                dayNames[previousDayIndex]

            return availableDays.contains(previousDay)
        }

        return false
    }

    private fun convertTimeToMinutes(
        time: String
    ): Int? {

        return try {

            val formatter = SimpleDateFormat(
                "hh:mm a",
                Locale.US
            )

            formatter.isLenient = false

            val date = formatter.parse(time.trim())
                ?: return null

            val calendar = Calendar.getInstance()

            calendar.time = date

            val hour =
                calendar.get(Calendar.HOUR_OF_DAY)

            val minute =
                calendar.get(Calendar.MINUTE)

            hour * 60 + minute

        } catch (e: Exception) {

            null
        }
    }

    class Factory(
        private val application: Application
    ) : ViewModelProvider.Factory {

        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(
            modelClass: Class<T>
        ): T {

            if (modelClass.isAssignableFrom(
                    ParkingViewModel::class.java
                )
            ) {
                return ParkingViewModel(application) as T
            } else {
                throw IllegalArgumentException(
                    "Unknown ViewModel class"
                )
            }
        }
    }
}
