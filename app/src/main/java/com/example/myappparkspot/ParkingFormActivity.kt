
package com.example.myappparkspot

import android.os.Bundle
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.example.myappparkspot.domain.model.Parking
import com.example.myappparkspot.domain.model.ParkingType
import com.example.myappparkspot.domain.model.VehicleType
import com.example.myappparkspot.viewmodel.ParkingViewModel
import com.example.myappparkspot.Util.SessionManager
import android.widget.TextView
import android.graphics.Color
import android.graphics.Typeface
import android.widget.Button
import android.widget.CheckBox
import android.app.TimePickerDialog
import android.text.Editable
import android.text.TextWatcher
import java.util.Locale
import com.example.myappparkspot.Util.Util
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class ParkingFormActivity : AppCompatActivity() {

    private lateinit var parkingViewModel: ParkingViewModel

    private lateinit var txtParkingName: EditText
    private lateinit var txtAddress: EditText
    private lateinit var txtPrice: EditText
    private lateinit var txtLocationReference: TextView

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
    private lateinit var btnSave: LinearLayout

    private var openingHour = 6
    private var openingMinute = 0

    private var closingHour = 22
    private var closingMinute = 0

    private var updatingDays = false

    private var selectedVehicleType = VehicleType.CAR
    private var selectedParkingType = ParkingType.FREE

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (!SessionManager.isAdmin()) {
            finish()
            return
        }

        setContentView(R.layout.activity_parking_form)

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
    }

    private fun initializeComponents() {

        txtParkingName = findViewById(R.id.txtParkingName)
        txtAddress = findViewById(R.id.txtAddress)
        txtPrice = findViewById(R.id.txtPrice)

        txtLocationReference =
            findViewById(R.id.txtLocationReference)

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

        btnSave = findViewById(R.id.btnSave)
    }

    private fun initializeEvents() {

        val btnBack = findViewById<ImageView>(R.id.btnBack)

        btnBack.setOnClickListener {
            finish()
        }

        findViewById<LinearLayout>(
            R.id.btnCar
        ).setOnClickListener {

            selectedVehicleType = VehicleType.CAR
            updateVehicleSelection()
        }

        findViewById<LinearLayout>(
            R.id.btnMotorcycle
        ).setOnClickListener {

            selectedVehicleType = VehicleType.MOTORCYCLE
            updateVehicleSelection()
        }

        findViewById<LinearLayout>(
            R.id.btnBoth
        ).setOnClickListener {

            selectedVehicleType = VehicleType.BOTH
            updateVehicleSelection()
        }

        findViewById<LinearLayout>(
            R.id.btnFree
        ).setOnClickListener {

            selectedParkingType = ParkingType.FREE
            updateParkingTypeSelection()
        }

        findViewById<LinearLayout>(
            R.id.btnPaid
        ).setOnClickListener {

            selectedParkingType = ParkingType.PAID
            updateParkingTypeSelection()
        }

        btnSave.setOnClickListener {
            saveParking()
        }

        txtAddress.addTextChangedListener(
            object : TextWatcher {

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

                override fun afterTextChanged(
                    s: Editable?
                ) {
                }
            }
        )

        initializeScheduleEvents()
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

    private fun saveParking() {

        if (!SessionManager.isAdmin()) {
            return
        }

        val name = txtParkingName.text.toString().trim()
        val address = txtAddress.text.toString().trim()
        val openingHours = buildSchedule()
        val priceText = txtPrice.text.toString().trim()

        if (name.isEmpty() ||
            address.isEmpty() ||
            openingHours.isEmpty()
        ) {

            Toast.makeText(
                this,
                getString(R.string.required_fields),
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        if (!chkOpen24Hours.isChecked) {

            val openingTotal =
                openingHour * 60 + openingMinute

            val closingTotal =
                closingHour * 60 + closingMinute

            if (openingTotal == closingTotal) {

                Toast.makeText(
                    this,
                    getString(
                        R.string.equal_opening_closing_times
                    ),
                    Toast.LENGTH_SHORT
                ).show()

                return
            }
        }

        val price = if (
            selectedParkingType == ParkingType.FREE
        ) {

            0.0

        } else {

            val enteredPrice = priceText.toDoubleOrNull()

            if (enteredPrice == null ||
                !enteredPrice.isFinite() ||
                enteredPrice <= 0
            ) {

                Toast.makeText(
                    this,
                    getString(R.string.invalid_price),
                    Toast.LENGTH_SHORT
                ).show()

                return
            }

            enteredPrice
        }

        val vehicleType = selectedVehicleType
        val parkingType = selectedParkingType

        btnSave.isEnabled = false

        lifecycleScope.launch {

            try {

                val nextId = (
                        parkingViewModel.getParkings().maxOfOrNull {
                            it.id
                        } ?: 0
                        ) + 1

                val parking = Parking(
                    id = nextId,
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

                val totalParkings =
                    parkingViewModel.getParkings().size

                Toast.makeText(
                    this@ParkingFormActivity,
                    getString(
                        R.string.parking_saved_details,
                        parking.id,
                        totalParkings
                    ),
                    Toast.LENGTH_LONG
                ).show()

                clearFields()

                finish()

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                Toast.makeText(
                    this@ParkingFormActivity,
                    getString(R.string.error_saving_parking),
                    Toast.LENGTH_SHORT
                ).show()

            } finally {

                btnSave.isEnabled = true
            }
        }
    }

    private fun clearFields() {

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

        updateVehicleSelection()
        updateParkingTypeSelection()
        updateScheduleSummary()
        updateLocationReference()
    }

    private fun updateVehicleSelection() {

        val btnCar =
            findViewById<LinearLayout>(R.id.btnCar)

        val btnMotorcycle =
            findViewById<LinearLayout>(R.id.btnMotorcycle)

        val btnBoth =
            findViewById<LinearLayout>(R.id.btnBoth)

        updateOption(
            btnCar,
            findViewById(R.id.lblCar),
            selectedVehicleType == VehicleType.CAR
        )

        updateOption(
            btnMotorcycle,
            findViewById(R.id.lblMotorcycle),
            selectedVehicleType == VehicleType.MOTORCYCLE
        )

        updateOption(
            btnBoth,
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

            label.setTextColor(
                getColor(R.color.primary_blue)
            )

            label.setTypeface(null, Typeface.BOLD)

        } else {

            button.setBackgroundResource(
                R.drawable.bg_vehicle_normal
            )

            label.setTextColor(
                getColor(R.color.secondary_text)
            )

            label.setTypeface(null, Typeface.NORMAL)
        }
    }

    private fun updateParkingTypeSelection() {

        val btnFree =
            findViewById<LinearLayout>(R.id.btnFree)

        val btnPaid =
            findViewById<LinearLayout>(R.id.btnPaid)

        val lblFree =
            findViewById<TextView>(R.id.lblFree)

        val lblPaid =
            findViewById<TextView>(R.id.lblPaid)

        if (selectedParkingType == ParkingType.FREE) {

            btnFree.setBackgroundResource(
                R.drawable.bg_free_option
            )

            lblFree.setTextColor(
                Color.parseColor("#16A13A")
            )

            lblFree.setTypeface(null, Typeface.BOLD)

            updateOption(btnPaid, lblPaid, false)

            txtPrice.setText("0")
            txtPrice.isEnabled = false

        } else {

            updateOption(btnFree, lblFree, false)
            updateOption(btnPaid, lblPaid, true)

            txtPrice.isEnabled = true

            if (txtPrice.text.toString() == "0") {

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

        chkEveryDay.setOnCheckedChangeListener {
                _, isChecked ->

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
                        getDayCheckBoxes().all {
                            it.isChecked
                        }

                    updatingDays = false

                    updateScheduleSummary()
                }
            }
        }

        chkOpen24Hours.setOnCheckedChangeListener {
                _, isChecked ->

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

        val hour = if (isOpening) {
            openingHour
        } else {
            closingHour
        }

        val minute = if (isOpening) {
            openingMinute
        } else {
            closingMinute
        }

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

    private fun formatTime(
        hour: Int,
        minute: Int
    ): String {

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

        getDayCheckBoxes().forEachIndexed {
                index, checkBox ->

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
}
