
package com.example.myappparkspot

import android.app.TimePickerDialog
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageView
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.myappparkspot.Util.SessionManager
import com.example.myappparkspot.Util.Util
import java.util.Locale

class ParkingFilterActivity : AppCompatActivity() {

    private lateinit var btnBack: ImageView

    private lateinit var btnAllVehicles: Button
    private lateinit var btnCar: Button
    private lateinit var btnMotorcycle: Button
    private lateinit var btnBoth: Button

    private lateinit var btnAllParkingTypes: Button
    private lateinit var btnFree: Button
    private lateinit var btnPaid: Button

    private lateinit var txtMinimumPrice: EditText
    private lateinit var txtMaximumPrice: EditText
    private lateinit var txtLocation: EditText

    private lateinit var spnOpeningDay: Spinner
    private lateinit var btnFilterTime: Button
    private lateinit var chkAnyTime: CheckBox

    private lateinit var btnApplyFilters: Button
    private lateinit var btnClearFilters: Button

    private var selectedVehicle = "ALL"
    private var selectedParkingType = "ALL"

    private var selectedHour = 8
    private var selectedMinute = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (!SessionManager.isLoggedIn()) {
            Util.openActivity(this, LoginActivity::class.java)
            finish()
            return
        }

        if (SessionManager.isAdmin()) {
            Toast.makeText(
                this,
                getString(R.string.access_denied),
                Toast.LENGTH_SHORT
            ).show()

            finish()
            return
        }

        setContentView(R.layout.activity_parking_filter)

        initializeComponents()
        initializeSpinner()
        initializeEvents()

        updateVehicleSelection()
        updateParkingTypeSelection()
        updateTimeSelection()
    }

    private fun initializeComponents() {

        btnBack = findViewById(R.id.btnBack)

        btnAllVehicles = findViewById(R.id.btnAllVehicles)
        btnCar = findViewById(R.id.btnCar)
        btnMotorcycle = findViewById(R.id.btnMotorcycle)
        btnBoth = findViewById(R.id.btnBoth)

        btnAllParkingTypes = findViewById(R.id.btnAllParkingTypes)
        btnFree = findViewById(R.id.btnFree)
        btnPaid = findViewById(R.id.btnPaid)

        txtMinimumPrice = findViewById(R.id.txtMinimumPrice)
        txtMaximumPrice = findViewById(R.id.txtMaximumPrice)
        txtLocation = findViewById(R.id.txtLocation)

        spnOpeningDay = findViewById(R.id.spnOpeningDay)
        btnFilterTime = findViewById(R.id.btnFilterTime)
        chkAnyTime = findViewById(R.id.chkAnyTime)

        btnApplyFilters = findViewById(R.id.btnApplyFilters)
        btnClearFilters = findViewById(R.id.btnClearFilters)
    }

    private fun initializeSpinner() {

        val days = listOf(
            getString(R.string.any_day),
            getString(R.string.monday_short),
            getString(R.string.tuesday_short),
            getString(R.string.wednesday_short),
            getString(R.string.thursday_short),
            getString(R.string.friday_short),
            getString(R.string.saturday_short),
            getString(R.string.sunday_short)
        )

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            days
        )

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        spnOpeningDay.adapter = adapter
    }

    private fun initializeEvents() {

        btnBack.setOnClickListener {
            finish()
        }

        btnAllVehicles.setOnClickListener {
            selectedVehicle = "ALL"
            updateVehicleSelection()
        }

        btnCar.setOnClickListener {
            selectedVehicle = "CAR"
            updateVehicleSelection()
        }

        btnMotorcycle.setOnClickListener {
            selectedVehicle = "MOTORCYCLE"
            updateVehicleSelection()
        }

        btnBoth.setOnClickListener {
            selectedVehicle = "BOTH"
            updateVehicleSelection()
        }

        btnAllParkingTypes.setOnClickListener {
            selectedParkingType = "ALL"
            updateParkingTypeSelection()
        }

        btnFree.setOnClickListener {
            selectedParkingType = "FREE"
            updateParkingTypeSelection()
        }

        btnPaid.setOnClickListener {
            selectedParkingType = "PAID"
            updateParkingTypeSelection()
        }

        chkAnyTime.setOnCheckedChangeListener { _, _ ->
            updateTimeSelection()
        }

        btnFilterTime.setOnClickListener {
            selectTime()
        }

        btnApplyFilters.setOnClickListener {
            applyFilters()
        }

        btnClearFilters.setOnClickListener {
            clearFilters()
        }
    }

    private fun updateVehicleSelection() {

        updateButton(
            btnAllVehicles,
            selectedVehicle == "ALL"
        )

        updateButton(
            btnCar,
            selectedVehicle == "CAR"
        )

        updateButton(
            btnMotorcycle,
            selectedVehicle == "MOTORCYCLE"
        )

        updateButton(
            btnBoth,
            selectedVehicle == "BOTH"
        )
    }

    private fun updateParkingTypeSelection() {

        updateButton(
            btnAllParkingTypes,
            selectedParkingType == "ALL"
        )

        updateButton(
            btnFree,
            selectedParkingType == "FREE"
        )

        updateButton(
            btnPaid,
            selectedParkingType == "PAID"
        )

        if (selectedParkingType == "FREE") {

            txtMinimumPrice.setText("0")
            txtMaximumPrice.setText("0")

            txtMinimumPrice.isEnabled = false
            txtMaximumPrice.isEnabled = false

        } else {

            if (!txtMinimumPrice.isEnabled) {
                txtMinimumPrice.text.clear()
                txtMaximumPrice.text.clear()
            }

            txtMinimumPrice.isEnabled = true
            txtMaximumPrice.isEnabled = true
        }
    }

    private fun updateButton(
        button: Button,
        selected: Boolean
    ) {

        if (selected) {

            button.backgroundTintList =
                ColorStateList.valueOf(
                    getColor(R.color.primary_blue)
                )

            button.setTextColor(
                getColor(R.color.white)
            )

        } else {

            if (button.id == R.id.btnFree) {

                button.backgroundTintList =
                    ColorStateList.valueOf(
                        Color.parseColor("#DDF8E4")
                    )

                button.setTextColor(
                    Color.parseColor("#16A13A")
                )

            } else {

                button.backgroundTintList =
                    ColorStateList.valueOf(
                        Color.parseColor("#E4F1FF")
                    )

                button.setTextColor(
                    getColor(R.color.primary_blue)
                )
            }
        }
    }

    private fun selectTime() {

        val timePicker = TimePickerDialog(
            this,
            { _, hour, minute ->

                selectedHour = hour
                selectedMinute = minute

                updateTimeSelection()
            },
            selectedHour,
            selectedMinute,
            false
        )

        timePicker.show()
    }

    private fun formatTime(
        hour: Int,
        minute: Int
    ): String {

        val period = if (hour < 12) "AM" else "PM"

        val displayHour =
            if (hour % 12 == 0) 12 else hour % 12

        return String.format(
            Locale.US,
            "%02d:%02d %s",
            displayHour,
            minute,
            period
        )
    }

    private fun updateTimeSelection() {

        if (chkAnyTime.isChecked) {

            btnFilterTime.isEnabled = false

            btnFilterTime.alpha = 0.6f

            btnFilterTime.text =
                getString(R.string.any_time)

        } else {

            btnFilterTime.isEnabled = true

            btnFilterTime.alpha = 1f

            btnFilterTime.text = formatTime(
                selectedHour,
                selectedMinute
            )
        }
    }

    private fun applyFilters() {

        if (!SessionManager.isLoggedIn() ||
            SessionManager.isAdmin()
        ) {
            finish()
            return
        }

        val minimumText =
            txtMinimumPrice.text.toString().trim()

        val maximumText =
            txtMaximumPrice.text.toString().trim()

        val minimumPrice =
            if (minimumText.isEmpty()) {
                0.0
            } else {
                minimumText.toDoubleOrNull()
            }

        val maximumPrice =
            if (maximumText.isEmpty()) {
                Double.MAX_VALUE
            } else {
                maximumText.toDoubleOrNull()
            }

        if (minimumPrice == null ||
            maximumPrice == null ||
            !minimumPrice.isFinite() ||
            !maximumPrice.isFinite() ||
            minimumPrice < 0 ||
            maximumPrice < 0 ||
            minimumPrice > maximumPrice
        ) {

            Toast.makeText(
                this,
                getString(R.string.invalid_price_range),
                Toast.LENGTH_LONG
            ).show()

            return
        }

        val location =
            txtLocation.text.toString().trim()

        val openingDay =
            spnOpeningDay.selectedItemPosition

        val filterTime =
            !chkAnyTime.isChecked

        val resultIntent = Intent()

        resultIntent.putExtra(
            "vehicleFilter",
            selectedVehicle
        )

        resultIntent.putExtra(
            "parkingTypeFilter",
            selectedParkingType
        )

        resultIntent.putExtra(
            "minimumPrice",
            minimumPrice
        )

        resultIntent.putExtra(
            "maximumPrice",
            maximumPrice
        )

        resultIntent.putExtra(
            "locationFilter",
            location
        )

        resultIntent.putExtra(
            "openingDay",
            openingDay
        )

        resultIntent.putExtra(
            "filterTime",
            filterTime
        )

        resultIntent.putExtra(
            "selectedHour",
            selectedHour
        )

        resultIntent.putExtra(
            "selectedMinute",
            selectedMinute
        )

        setResult(RESULT_OK, resultIntent)

        finish()
    }

    private fun clearFilters() {

        selectedVehicle = "ALL"
        selectedParkingType = "ALL"

        selectedHour = 8
        selectedMinute = 0

        txtMinimumPrice.text.clear()
        txtMaximumPrice.text.clear()
        txtLocation.text.clear()

        spnOpeningDay.setSelection(0)

        chkAnyTime.isChecked = true

        updateVehicleSelection()
        updateParkingTypeSelection()
        updateTimeSelection()
    }
}
