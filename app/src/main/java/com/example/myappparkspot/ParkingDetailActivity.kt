package com.example.myappparkspot

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import com.example.myappparkspot.Util.Util
import com.example.myappparkspot.Util.SessionManager
import com.example.myappparkspot.data.memory.ParkingRepositoryProvider
import com.example.myappparkspot.domain.model.ParkingType
import com.example.myappparkspot.domain.model.VehicleType
import com.example.myappparkspot.viewmodel.ParkingViewModel

class ParkingDetailActivity : AppCompatActivity() {

    private lateinit var parkingViewModel: ParkingViewModel

    private var parkingId = -1

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        if (!SessionManager.isLoggedIn()) {
            finish()
            return
        }

        setContentView(R.layout.activity_parking_detail)

        parkingViewModel = ParkingViewModel(
            ParkingRepositoryProvider.repository
        )

        parkingId = intent.getIntExtra("parkingId", -1)

        initializeEvents()
        configurePermissions()
    }

    override fun onResume() {

        super.onResume()

        if (!SessionManager.isLoggedIn()) {
            finish()
            return
        }

        loadParking()
    }

    private fun initializeEvents() {

        findViewById<ImageView>(R.id.btnBack)
            .setOnClickListener {
                finish()
            }

        findViewById<LinearLayout>(R.id.btnEdit)
            .setOnClickListener {

                if (SessionManager.isAdmin()) {

                    val intent = Intent(
                        this,
                        ParkingEditActivity::class.java
                    )

                    intent.putExtra("parkingId", parkingId)

                    startActivity(intent)
                }
            }

        findViewById<LinearLayout>(R.id.btnDelete)
            .setOnClickListener {

                if (SessionManager.isAdmin()) {

                    Util.showDialogCondition(
                        this,
                        getString(R.string.delete_parking_question)
                    ) {
                        deleteParking()
                    }
                }
            }
    }

    private fun loadParking() {

        val parking = parkingViewModel.getParkingById(parkingId)

        if (parking == null) {

            Toast.makeText(
                this,
                getString(R.string.parking_not_found),
                Toast.LENGTH_SHORT
            ).show()

            finish()
            return
        }

        findViewById<TextView>(R.id.txtDetailId).text =
            getString(
                R.string.parking_id_value,
                parking.id
            )

        findViewById<TextView>(R.id.txtDetailName).text =
            parking.name

        findViewById<TextView>(R.id.txtDetailAddress).text =
            parking.address

        findViewById<TextView>(R.id.txtDetailSchedule).text =
            Util.translateSchedule(this, parking.openingHours)

        findViewById<TextView>(R.id.txtDetailLocation).text =
            parking.address

        val txtVehicle = findViewById<TextView>(
            R.id.txtDetailVehicle
        )

        when (parking.vehicleType) {

            VehicleType.CAR -> {

                txtVehicle.text = getString(R.string.car)

                txtVehicle.setCompoundDrawablesRelativeWithIntrinsicBounds(
                    R.drawable.ic_car_gray,
                    0,
                    0,
                    0
                )
            }

            VehicleType.MOTORCYCLE -> {

                txtVehicle.text = getString(R.string.motorcycle)

                txtVehicle.setCompoundDrawablesRelativeWithIntrinsicBounds(
                    R.drawable.ic_motorcycle,
                    0,
                    0,
                    0
                )
            }

            VehicleType.BOTH -> {

                txtVehicle.text =
                    getString(R.string.car_and_motorcycle)

                txtVehicle.setCompoundDrawablesRelativeWithIntrinsicBounds(
                    R.drawable.ic_car_gray,
                    0,
                    R.drawable.ic_motorcycle,
                    0
                )
            }
        }

        val txtPrice = findViewById<TextView>(
            R.id.txtDetailPrice
        )

        if (parking.parkingType == ParkingType.FREE) {

            txtPrice.text = getString(R.string.free)

            txtPrice.setBackgroundResource(
                R.drawable.bg_free_chip
            )

            txtPrice.setTextColor(
                android.graphics.Color.parseColor("#16A13A")
            )

        } else {

            txtPrice.text = getString(
                R.string.parking_hourly_price,
                parking.pricePerHour
            )

            txtPrice.setBackgroundResource(
                R.drawable.bg_price_chip
            )

            txtPrice.setTextColor(
                getColor(R.color.primary_blue)
            )
        }
    }


    private fun configurePermissions() {

        val btnEdit = findViewById<LinearLayout>(R.id.btnEdit)

        val btnDelete = findViewById<LinearLayout>(R.id.btnDelete)

        if (SessionManager.isAdmin()) {

            btnEdit.visibility = View.VISIBLE
            btnDelete.visibility = View.VISIBLE

        } else {

            btnEdit.visibility = View.GONE
            btnDelete.visibility = View.GONE
        }
    }

    private fun deleteParking() {

        if (!SessionManager.isAdmin()) {
            return
        }

        try {

            parkingViewModel.removeParking(parkingId)

            Toast.makeText(
                this,
                getString(R.string.parking_deleted_successfully),
                Toast.LENGTH_SHORT
            ).show()

            finish()

        } catch (e: Exception) {

            Toast.makeText(
                this,
                getString(R.string.error_deleting_parking),
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}