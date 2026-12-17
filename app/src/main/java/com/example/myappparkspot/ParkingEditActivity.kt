
package com.example.myappparkspot

import android.os.Bundle
import android.app.TimePickerDialog
import android.graphics.Color
import android.graphics.Typeface
import android.view.View
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import android.text.Editable
import android.text.TextWatcher
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.example.myappparkspot.Util.Util
import com.example.myappparkspot.Util.SessionManager
import com.example.myappparkspot.domain.model.Parking
import com.example.myappparkspot.domain.model.ParkingType
import com.example.myappparkspot.domain.model.VehicleType
import com.example.myappparkspot.viewmodel.ParkingViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.util.Locale
import java.text.SimpleDateFormat
import java.util.Calendar

class ParkingEditActivity : AppCompatActivity() {

    private lateinit var parkingViewModel: ParkingViewModel

    private lateinit var txtParkingId: EditText
    private lateinit var txtParkingName: EditText
    private lateinit var txtAddress: EditText
    private lateinit var txtPrice: EditText
    private lateinit var txtLocationReference: TextView

    private lateinit var txtFormTitle: TextView
    private lateinit var lblSaveUpdate: TextView

    private lateinit var chkMonday: CheckBox
    private lateinit var chkTuesday: CheckBox
    private lateinit var chkWednesday: CheckBox
    private lateinit var chkThursday: CheckBox
    private lateinit var chkFriday: CheckBox
    private lateinit var chkSaturday: CheckBox
    private lateinit var chkSunday: CheckBox

    private lateinit var chkEveryDay: CheckBox
    private lateinit var chkOpen24Hours: CheckBox

    private lateinit var btnOpeningTime: Button
    private lateinit var btnClosingTime: Button
    private lateinit var txtScheduleSummary: TextView

    private lateinit var btnSearch: Button
    private lateinit var btnUpdate: LinearLayout
    private lateinit var btnDelete: Button
    private lateinit var btnClear: Button

    private var openingHour = 6
    private var openingMinute = 0
    private var closingHour = 22
    private var closingMinute = 0

    private var updatingDays = false
    private var isEditMode = false
    private var isProcessing = false

    private var selectedVehicleType = VehicleType.CAR
    private var selectedParkingType = ParkingType.FREE

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        if (!SessionManager.isAdmin()) {
            finish()
            return
        }

        setContentView(R.layout.activity_parking_edit)

        parkingViewModel = ViewModelProvider(
            this,
            ParkingViewModel.Factory(application)
        )[ParkingViewModel::class.java]

        initializeComponents()
        initializeEvents()

        updateVehicleSelection()
        updateParkingTypeSelection()
        updateScheduleSummary()
        updateLocationReference()
        updateFormMode()

        val parkingId = intent.getIntExtra("parkingId", -1)

        if (parkingId != -1) {

            txtParkingId.setText(parkingId.toString())

            searchParking(parkingId.toString())
        }
    }

    private fun initializeComponents() {

        txtParkingId = findViewById(R.id.txtParkingId)
        txtParkingName = findViewById(R.id.txtParkingName)
        txtAddress = findViewById(R.id.txtAddress)
        txtPrice = findViewById(R.id.txtPrice)

        txtLocationReference =
            findViewById(R.id.txtLocationReference)

        txtFormTitle = findViewById(R.id.txtFormTitle)
        lblSaveUpdate = findViewById(R.id.lblSaveUpdate)

        chkMonday = findViewById(R.id.chkMonday)
        chkTuesday = findViewById(R.id.chkTuesday)
        chkWednesday = findViewById(R.id.chkWednesday)
        chkThursday = findViewById(R.id.chkThursday)
        chkFriday = findViewById(R.id.chkFriday)
        chkSaturday = findViewById(R.id.chkSaturday)
        chkSunday = findViewById(R.id.chkSunday)

        chkEveryDay = findViewById(R.id.chkEveryDay)
        chkOpen24Hours = findViewById(R.id.chkOpen24Hours)

        btnOpeningTime = findViewById(R.id.btnOpeningTime)
        btnClosingTime = findViewById(R.id.btnClosingTime)

        txtScheduleSummary =
            findViewById(R.id.txtScheduleSummary)

        btnSearch = findViewById(R.id.btnSearch)
        btnUpdate = findViewById(R.id.btnUpdate)
        btnDelete = findViewById(R.id.btnDelete)
        btnClear = findViewById(R.id.btnClear)
    }

    private fun initializeEvents() {

        findViewById<ImageView>(R.id.btnBack).setOnClickListener {

            finish()
        }

        btnSearch.setOnClickListener {

            searchParking(txtParkingId.text.toString().trim())
        }

        findViewById<LinearLayout>(R.id.btnCar).setOnClickListener {

            selectedVehicleType = VehicleType.CAR
            updateVehicleSelection()
        }

        findViewById<LinearLayout>(R.id.btnMotorcycle).setOnClickListener {

            selectedVehicleType = VehicleType.MOTORCYCLE
            updateVehicleSelection()
        }

        findViewById<LinearLayout>(R.id.btnBoth).setOnClickListener {

            selectedVehicleType = VehicleType.BOTH
            updateVehicleSelection()
        }

        findViewById<LinearLayout>(R.id.btnFree).setOnClickListener {

            selectedParkingType = ParkingType.FREE
            updateParkingTypeSelection()
        }

        findViewById<LinearLayout>(R.id.btnPaid).setOnClickListener {

            selectedParkingType = ParkingType.PAID
            updateParkingTypeSelection()
        }

        btnUpdate.setOnClickListener {

            if (!isProcessing) {

                if (isEditMode) {

                    Util.showDialogCondition(
                        this,
                        getString(R.string.update_parking_question)
                    ) {
                        updateParking()
                    }

                } else {

                    saveParking()
                }
            }
        }

        btnDelete.setOnClickListener {

            if (isEditMode && !isProcessing) {

                Util.showDialogCondition(
                    this,
                    getString(R.string.delete_parking_question)
                ) {
                    deleteParking()
                }
            }
        }

        btnClear.setOnClickListener {

            if (!isProcessing) {

                clearFields()
            }
        }

        txtAddress.addTextChangedListener(object : TextWatcher {

            override fun beforeTextChanged(
                s: CharSequence?,
                start: Int,
                count: Int,
                after: Int
            ) {
            }

            override fun onTextChanged(
                s: CharSequence?,
                start: Int,
                before: Int,
                count: Int
            ) {

                updateLocationReference()
            }

            override fun afterTextChanged(s: Editable?) {
            }
        })

        initializeScheduleEvents()
    }

    private fun updateFormMode() {

        if (isEditMode) {

            txtFormTitle.text =
                getString(R.string.edit_parking)

            lblSaveUpdate.text =
                getString(R.string.update)

            btnDelete.visibility = View.VISIBLE

        } else {

            txtFormTitle.text =
                getString(R.string.register_parking)

            lblSaveUpdate.text =
                getString(R.string.save)

            btnDelete.visibility = View.GONE
        }

        setProcessing(isProcessing)
    }

    private fun updateLocationReference() {

        val address = txtAddress.text.toString().trim()

        if (address.isEmpty()) {

            txtLocationReference.text =
                getString(R.string.address_hint)

        } else {

            txtLocationReference.text = address
        }
    }

    private fun setProcessing(processing: Boolean) {

        isProcessing = processing

        btnSearch.isEnabled =
            !processing && !isEditMode

        btnUpdate.isEnabled = !processing

        btnDelete.isEnabled =
            !processing && isEditMode

        btnClear.isEnabled = !processing

        txtParkingId.isEnabled =
            !processing && !isEditMode
    }

    private fun searchParking(id: String) {

        if (!SessionManager.isAdmin() ||
            isProcessing ||
            isEditMode
        ) {
            return
        }

        val parkingId = id.toIntOrNull()

        if (parkingId == null || parkingId <= 0) {

            showMessage(
                getString(R.string.invalid_parking_id)
            )

            return
        }

        setProcessing(true)

        lifecycleScope.launch {

            try {

                val parking =
                    parkingViewModel.getParkingById(parkingId)

                if (parking == null) {

                    showMessage(
                        getString(R.string.parking_not_found)
                    )

                    return@launch
                }

                isEditMode = true

                txtParkingId.setText(parking.id.toString())

                txtParkingName.setText(parking.name)
                txtAddress.setText(parking.address)
                txtPrice.setText(parking.pricePerHour.toString())

                updateLocationReference()

                selectedVehicleType = parking.vehicleType
                selectedParkingType = parking.parkingType

                updateVehicleSelection()
                updateParkingTypeSelection()

                loadSchedule(parking.openingHours)

                updateFormMode()

                showMessage(
                    getString(R.string.parking_found_successfully)
                )

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                showMessage(
                    getString(R.string.error_loading_parking)
                )

            } finally {

                setProcessing(false)
            }
        }
    }

    private fun saveParking() {

        if (!SessionManager.isAdmin() ||
            isProcessing ||
            isEditMode
        ) {
            return
        }

        val id = txtParkingId.text.toString().trim().toIntOrNull()

        if (id == null || id <= 0) {

            showMessage(
                getString(R.string.invalid_parking_id)
            )

            return
        }

        val name = txtParkingName.text.toString().trim()
        val address = txtAddress.text.toString().trim()
        val openingHours = buildSchedule()

        if (name.isEmpty() ||
            address.isEmpty() ||
            openingHours.isEmpty()
        ) {

            showMessage(
                getString(R.string.required_fields)
            )

            return
        }

        if (!chkOpen24Hours.isChecked &&
            openingHour == closingHour &&
            openingMinute == closingMinute
        ) {

            showMessage(
                getString(R.string.equal_opening_closing_times)
            )

            return
        }

        val price = if (
            selectedParkingType == ParkingType.FREE
        ) {

            0.0

        } else {

            val enteredPrice =
                txtPrice.text.toString().toDoubleOrNull()

            if (enteredPrice == null ||
                !enteredPrice.isFinite() ||
                enteredPrice <= 0
            ) {

                showMessage(
                    getString(R.string.invalid_price)
                )

                return
            }

            enteredPrice
        }

        val vehicleType = selectedVehicleType
        val parkingType = selectedParkingType

        setProcessing(true)

        lifecycleScope.launch {

            try {

                val existingParking =
                    parkingViewModel.getParkingById(id)

                if (existingParking != null) {

                    showMessage(
                        getString(R.string.parking_already_exists)
                    )

                    return@launch
                }

                val parking = Parking(
                    id = id,
                    name = name,
                    address = address,
                    pricePerHour = price,
                    vehicleType = vehicleType,
                    parkingType = parkingType,
                    openingHours = openingHours,
                    imageUri = null,
                    latitude = 0.0,
                    longitude = 0.0
                )

                parkingViewModel.createParking(parking)

                showMessage(
                    getString(R.string.parking_saved_successfully)
                )

                clearFields()

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                showMessage(
                    getString(R.string.error_saving_parking)
                )

            } finally {

                setProcessing(false)
            }
        }
    }

    private fun updateParking() {

        if (!SessionManager.isAdmin() || isProcessing) {
            return
        }

        val id = txtParkingId.text.toString().toIntOrNull()

        if (!isEditMode || id == null) {
            return
        }

        val name = txtParkingName.text.toString().trim()
        val address = txtAddress.text.toString().trim()
        val openingHours = buildSchedule()

        if (name.isEmpty() ||
            address.isEmpty() ||
            openingHours.isEmpty()
        ) {

            showMessage(
                getString(R.string.required_fields)
            )

            return
        }

        if (!chkOpen24Hours.isChecked &&
            openingHour == closingHour &&
            openingMinute == closingMinute
        ) {

            showMessage(
                getString(R.string.equal_opening_closing_times)
            )

            return
        }

        val price = if (
            selectedParkingType == ParkingType.FREE
        ) {

            0.0

        } else {

            val enteredPrice =
                txtPrice.text.toString().toDoubleOrNull()

            if (enteredPrice == null ||
                !enteredPrice.isFinite() ||
                enteredPrice <= 0
            ) {

                showMessage(
                    getString(R.string.invalid_price)
                )

                return
            }

            enteredPrice
        }

        val vehicleType = selectedVehicleType
        val parkingType = selectedParkingType

        setProcessing(true)

        lifecycleScope.launch {

            try {

                val existingParking =
                    parkingViewModel.getParkingById(id)

                if (existingParking == null) {

                    showMessage(
                        getString(R.string.parking_not_found)
                    )

                    return@launch
                }

                val parking = Parking(
                    id = id,
                    name = name,
                    address = address,
                    pricePerHour = price,
                    vehicleType = vehicleType,
                    parkingType = parkingType,
                    openingHours = openingHours,
                    imageUri = existingParking.imageUri,
                    latitude = existingParking.latitude,
                    longitude = existingParking.longitude
                )

                parkingViewModel.updateParking(parking)

                showMessage(
                    getString(R.string.parking_updated_successfully)
                )

                clearFields()

                finish()

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                showMessage(
                    getString(R.string.error_updating_parking)
                )

            } finally {

                setProcessing(false)
            }
        }
    }

    private fun deleteParking() {

        if (!SessionManager.isAdmin() || isProcessing) {
            return
        }

        val id = txtParkingId.text.toString().toIntOrNull()

        if (!isEditMode || id == null) {
            return
        }

        setProcessing(true)

        lifecycleScope.launch {

            try {

                parkingViewModel.removeParking(id)

                showMessage(
                    getString(R.string.parking_deleted_successfully)
                )

                clearFields()

                finish()

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                showMessage(
                    getString(R.string.error_deleting_parking)
                )

            } finally {

                setProcessing(false)
            }
        }
    }

    private fun clearFields() {

        isEditMode = false

        txtParkingId.text.clear()
        txtParkingName.text.clear()
        txtAddress.text.clear()
        txtPrice.text.clear()

        selectedVehicleType = VehicleType.CAR
        selectedParkingType = ParkingType.FREE

        openingHour = 6
        openingMinute = 0
        closingHour = 22
        closingMinute = 0

        updatingDays = true

        chkEveryDay.isChecked = false

        getDayCheckBoxes().forEach {
            it.isChecked = false
        }

        updatingDays = false

        chkOpen24Hours.isChecked = false

        btnOpeningTime.isEnabled = true
        btnClosingTime.isEnabled = true

        updateVehicleSelection()
        updateParkingTypeSelection()
        updateScheduleSummary()
        updateLocationReference()
        updateFormMode()

        txtParkingId.requestFocus()
    }

    private fun updateVehicleSelection() {

        updateOption(
            findViewById(R.id.btnCar),
            findViewById(R.id.lblCar),
            selectedVehicleType == VehicleType.CAR
        )

        updateOption(
            findViewById(R.id.btnMotorcycle),
            findViewById(R.id.lblMotorcycle),
            selectedVehicleType == VehicleType.MOTORCYCLE
        )

        updateOption(
            findViewById(R.id.btnBoth),
            findViewById(R.id.lblBoth),
            selectedVehicleType == VehicleType.BOTH
        )
    }

    private fun updateOption(
        button: LinearLayout,
        label: TextView,
        selected: Boolean
    ) {

        if (selected) {

            button.setBackgroundResource(
                R.drawable.bg_vehicle_selected
            )

            label.setTextColor(getColor(R.color.primary_blue))
            label.setTypeface(null, Typeface.BOLD)

        } else {

            button.setBackgroundResource(
                R.drawable.bg_vehicle_normal
            )

            label.setTextColor(getColor(R.color.secondary_text))
            label.setTypeface(null, Typeface.NORMAL)
        }
    }

    private fun updateParkingTypeSelection() {

        val btnFree = findViewById<LinearLayout>(R.id.btnFree)
        val btnPaid = findViewById<LinearLayout>(R.id.btnPaid)

        val lblFree = findViewById<TextView>(R.id.lblFree)
        val lblPaid = findViewById<TextView>(R.id.lblPaid)

        if (selectedParkingType == ParkingType.FREE) {

            btnFree.setBackgroundResource(
                R.drawable.bg_free_option
            )

            lblFree.setTextColor(Color.parseColor("#16A13A"))
            lblFree.setTypeface(null, Typeface.BOLD)

            updateOption(btnPaid, lblPaid, false)

            txtPrice.setText("0")
            txtPrice.isEnabled = false

        } else {

            updateOption(btnFree, lblFree, false)
            updateOption(btnPaid, lblPaid, true)

            txtPrice.isEnabled = true

            if (txtPrice.text.toString().toDoubleOrNull() == 0.0) {

                txtPrice.text.clear()
            }
        }
    }

    private fun getDayCheckBoxes(): List<CheckBox> {

        return listOf(
            chkMonday,
            chkTuesday,
            chkWednesday,
            chkThursday,
            chkFriday,
            chkSaturday,
            chkSunday
        )
    }

    private fun initializeScheduleEvents() {

        chkEveryDay.setOnCheckedChangeListener { _, isChecked ->

            if (!updatingDays) {

                updatingDays = true

                getDayCheckBoxes().forEach {
                    it.isChecked = isChecked
                }

                updatingDays = false

                updateScheduleSummary()
            }
        }

        getDayCheckBoxes().forEach { checkBox ->

            checkBox.setOnCheckedChangeListener { _, _ ->

                if (!updatingDays) {

                    updatingDays = true

                    chkEveryDay.isChecked =
                        getDayCheckBoxes().all { it.isChecked }

                    updatingDays = false

                    updateScheduleSummary()
                }
            }
        }

        chkOpen24Hours.setOnCheckedChangeListener { _, isChecked ->

            btnOpeningTime.isEnabled = !isChecked
            btnClosingTime.isEnabled = !isChecked

            updateScheduleSummary()
        }

        btnOpeningTime.setOnClickListener {

            selectTime(true)
        }

        btnClosingTime.setOnClickListener {

            selectTime(false)
        }
    }

    private fun selectTime(isOpening: Boolean) {

        val hour = if (isOpening) openingHour else closingHour
        val minute = if (isOpening) openingMinute else closingMinute

        val timePicker = TimePickerDialog(
            this,
            { _, selectedHour, selectedMinute ->

                if (isOpening) {

                    openingHour = selectedHour
                    openingMinute = selectedMinute

                } else {

                    closingHour = selectedHour
                    closingMinute = selectedMinute
                }

                updateScheduleSummary()
            },
            hour,
            minute,
            false
        )

        timePicker.show()
    }

    private fun formatTime(hour: Int, minute: Int): String {

        val period = if (hour < 12) "AM" else "PM"

        val displayHour = if (hour % 12 == 0) {
            12
        } else {
            hour % 12
        }

        return String.format(
            Locale.US,
            "%02d:%02d %s",
            displayHour,
            minute,
            period
        )
    }

    private fun buildSchedule(): String {

        val dayNames = listOf(
            "Mon", "Tue", "Wed", "Thu",
            "Fri", "Sat", "Sun"
        )

        val selectedDays = mutableListOf<String>()

        getDayCheckBoxes().forEachIndexed { index, checkBox ->

            if (checkBox.isChecked) {

                selectedDays.add(dayNames[index])
            }
        }

        if (selectedDays.isEmpty()) {
            return ""
        }

        val days = if (selectedDays.size == 7) {
            "Every day"
        } else {
            selectedDays.joinToString(", ")
        }

        val hours = if (chkOpen24Hours.isChecked) {

            "Open 24 hours"

        } else {

            "${formatTime(openingHour, openingMinute)} - " +
                    formatTime(closingHour, closingMinute)
        }

        return "$days | $hours"
    }

    private fun updateScheduleSummary() {

        btnOpeningTime.text =
            formatTime(openingHour, openingMinute)

        btnClosingTime.text =
            formatTime(closingHour, closingMinute)

        val schedule = buildSchedule()

        txtScheduleSummary.text = if (schedule.isEmpty()) {

            getString(R.string.select_opening_days)

        } else {

            Util.translateSchedule(this, schedule)
        }
    }

    private fun loadSchedule(schedule: String) {

        updatingDays = true

        chkEveryDay.isChecked = false

        getDayCheckBoxes().forEach {
            it.isChecked = false
        }

        chkOpen24Hours.isChecked = false

        openingHour = 6
        openingMinute = 0
        closingHour = 22
        closingMinute = 0

        val parts = schedule.split("|")

        if (parts.size != 2) {

            updatingDays = false

            updateScheduleSummary()

            showMessage(
                getString(R.string.select_schedule_again)
            )

            return
        }

        val days = parts[0].trim()
        val hours = parts[1].trim()

        val dayNames = listOf(
            "Mon", "Tue", "Wed", "Thu",
            "Fri", "Sat", "Sun"
        )

        if (days == "Every day") {

            chkEveryDay.isChecked = true

            getDayCheckBoxes().forEach {
                it.isChecked = true
            }

        } else {

            val selectedDays = days.split(",").map {
                it.trim()
            }

            getDayCheckBoxes().forEachIndexed { index, checkBox ->

                checkBox.isChecked =
                    selectedDays.contains(dayNames[index])
            }

            chkEveryDay.isChecked =
                getDayCheckBoxes().all { it.isChecked }
        }

        if (hours == "Open 24 hours") {

            chkOpen24Hours.isChecked = true

        } else {

            val timeParts = hours.split(" - ")

            if (timeParts.size == 2) {

                loadTime(timeParts[0].trim(), true)
                loadTime(timeParts[1].trim(), false)

            } else {

                showMessage(
                    getString(R.string.select_schedule_again)
                )
            }
        }

        updatingDays = false

        btnOpeningTime.isEnabled = !chkOpen24Hours.isChecked
        btnClosingTime.isEnabled = !chkOpen24Hours.isChecked

        updateScheduleSummary()
    }

    private fun loadTime(time: String, isOpening: Boolean) {

        try {

            val formatter = SimpleDateFormat(
                "hh:mm a",
                Locale.US
            )

            formatter.isLenient = false

            val date = formatter.parse(time)

            if (date != null) {

                val calendar = Calendar.getInstance()

                calendar.time = date

                val hour = calendar.get(Calendar.HOUR_OF_DAY)
                val minute = calendar.get(Calendar.MINUTE)

                if (isOpening) {

                    openingHour = hour
                    openingMinute = minute

                } else {

                    closingHour = hour
                    closingMinute = minute
                }
            }

        } catch (e: Exception) {

            showMessage(
                getString(R.string.invalid_saved_time)
            )
        }
    }

    private fun showMessage(message: String) {

        Toast.makeText(
            this,
            message,
            Toast.LENGTH_SHORT
        ).show()
    }
}
