
package com.example.myappparkspot

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myappparkspot.Util.SessionManager
import com.example.myappparkspot.Util.Util
import com.example.myappparkspot.viewmodel.ParkingViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class ParkingMapActivity : AppCompatActivity() {

    private lateinit var parkingViewModel: ParkingViewModel

    private lateinit var btnNavParking: LinearLayout
    private lateinit var rvMapParkings: RecyclerView
    private lateinit var txtEmptyMapParkings: TextView
    private lateinit var txtMapParkingCount: TextView

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        if (!SessionManager.isLoggedIn()) {

            Util.openActivity(this, LoginActivity::class.java)

            finish()
            return
        }

        setContentView(R.layout.activity_parking_map)

        parkingViewModel = ViewModelProvider(
            this,
            ParkingViewModel.Factory(application)
        )[ParkingViewModel::class.java]

        initializeComponents()
        initializeEvents()
    }

    private fun initializeComponents() {

        btnNavParking = findViewById(R.id.btnNavParking)

        rvMapParkings = findViewById(R.id.rvMapParkings)

        txtEmptyMapParkings =
            findViewById(R.id.txtEmptyMapParkings)

        txtMapParkingCount =
            findViewById(R.id.txtMapParkingCount)

        rvMapParkings.layoutManager =
            LinearLayoutManager(this)
    }

    private fun initializeEvents() {

        btnNavParking.setOnClickListener {
            finish()
        }
    }

    override fun onResume() {

        super.onResume()

        if (!SessionManager.isLoggedIn()) {

            finish()
            return
        }

        loadParkings()
    }

    private fun loadParkings() {

        lifecycleScope.launch {

            try {

                val parkings =
                    parkingViewModel.getParkings()

                if (!SessionManager.isLoggedIn()) {
                    return@launch
                }

                txtMapParkingCount.text = getString(
                    R.string.parking_count,
                    parkings.size
                )

                rvMapParkings.adapter =
                    ParkingListAdapter(parkings) { parking ->

                        val intent = Intent(
                            this@ParkingMapActivity,
                            ParkingDetailActivity::class.java
                        )

                        intent.putExtra(
                            "parkingId",
                            parking.id
                        )

                        startActivity(intent)
                    }

                if (parkings.isEmpty()) {

                    txtEmptyMapParkings.visibility =
                        View.VISIBLE

                    rvMapParkings.visibility =
                        View.GONE

                } else {

                    txtEmptyMapParkings.visibility =
                        View.GONE

                    rvMapParkings.visibility =
                        View.VISIBLE
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                Toast.makeText(
                    this@ParkingMapActivity,
                    getString(R.string.error_loading_parking),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}
