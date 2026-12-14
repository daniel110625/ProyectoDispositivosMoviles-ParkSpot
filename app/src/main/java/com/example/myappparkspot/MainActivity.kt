package com.example.myappparkspot

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myappparkspot.Util.Util
import com.example.myappparkspot.data.memory.ParkingRepositoryProvider
import com.example.myappparkspot.viewmodel.ParkingViewModel
import com.example.myappparkspot.Util.SessionManager

class MainActivity : AppCompatActivity() {

    private lateinit var parkingViewModel: ParkingViewModel
    private lateinit var rvParkings: RecyclerView
    private lateinit var txtEmptyParkings: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!SessionManager.isLoggedIn()) {
            Util.openActivity(this, LoginActivity::class.java)
            finish()
            return
        }
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        parkingViewModel = ParkingViewModel(
            ParkingRepositoryProvider.repository
        )

        initializeComponents()
        initializeEvents()
        configurePermissions()
    }

    private fun initializeComponents() {

        rvParkings = findViewById(R.id.rvParkings)
        txtEmptyParkings = findViewById(R.id.txtEmptyParkings)

        rvParkings.layoutManager = LinearLayoutManager(this)
    }

    private fun initializeEvents() {
        val btnMenu: Button = findViewById(R.id.btnMenu)

        btnMenu.setOnClickListener {
            if (SessionManager.isAdmin()) {
                Util.openActivity(this, ParkingFormActivity::class.java)
            }
        }

        val btnLogout: Button = findViewById(R.id.btnLogout)

        btnLogout.setOnClickListener {
            Util.showDialogCondition(
                this,
                getString(R.string.logout_question)
            ) {
                logout()
            }
        }
        val btnEditParking: Button = findViewById(R.id.btnEditParking)

        btnEditParking.setOnClickListener {
            if (SessionManager.isAdmin()) {
                Util.openActivity(this, ParkingEditActivity::class.java)
            }
        }
    }

    private fun logout() {
        SessionManager.logout()
        Util.openActivity(this, LoginActivity::class.java)
        finish()
    }

    override fun onResume() {
        super.onResume()
        if (!SessionManager.isLoggedIn()) {
            finish()
            return
        }
        configurePermissions()
        loadParkings()
    }

    private fun loadParkings() {

        val parkings = parkingViewModel.getParkings()

        rvParkings.adapter = ParkingListAdapter(parkings)

        if (parkings.isEmpty()) {
            txtEmptyParkings.visibility = View.VISIBLE
            rvParkings.visibility = View.GONE
        } else {
            txtEmptyParkings.visibility = View.GONE
            rvParkings.visibility = View.VISIBLE
        }
    }
    private fun configurePermissions() {

        val btnMenu: Button = findViewById(R.id.btnMenu)
        val btnEditParking: Button = findViewById(R.id.btnEditParking)

        if (SessionManager.isAdmin()) {
            btnMenu.visibility = View.VISIBLE
            btnEditParking.visibility = View.VISIBLE
        } else {
            btnMenu.visibility = View.GONE
            btnEditParking.visibility = View.GONE
        }
    }
}
