
package com.example.myappparkspot

import android.app.Activity
import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myappparkspot.Util.Util
import com.example.myappparkspot.Util.SessionManager
import com.example.myappparkspot.domain.model.ParkingType
import com.example.myappparkspot.domain.model.VehicleType
import com.example.myappparkspot.viewmodel.ParkingViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var parkingViewModel: ParkingViewModel

    private lateinit var rvParkings: RecyclerView
    private lateinit var txtEmptyParkings: TextView
    private lateinit var txtSearch: EditText

    private lateinit var btnMenu: Button
    private lateinit var btnLogout: Button
    private lateinit var btnEditParking: Button

    private lateinit var btnAll: Button
    private lateinit var btnCar: Button
    private lateinit var btnMotorcycle: Button
    private lateinit var btnFree: Button
    private lateinit var btnPaid: Button

    private lateinit var btnNavMap: LinearLayout

    private lateinit var btnAdvancedFilters: ImageView
    private lateinit var layoutQuickFilters: View
    private lateinit var layoutActiveFilters: LinearLayout
    private lateinit var btnResetAdvancedFilters: Button

    private var loadParkingsJob: Job? = null

    private var selectedFilter = "ALL"

    private var vehicleFilter = "ALL"
    private var parkingTypeFilter = "ALL"

    private var minimumPrice = 0.0
    private var maximumPrice = Double.MAX_VALUE

    private var locationFilter = ""
    private var openingDay = 0

    private var filterTime = false
    private var selectedHour = 8
    private var selectedMinute = 0

    private var advancedFiltersActive = false

    private val filterLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->

        if (result.resultCode == Activity.RESULT_OK &&
            SessionManager.isLoggedIn() &&
            !SessionManager.isAdmin()
        ) {

            val data = result.data

            if (data != null) {

                vehicleFilter =
                    data.getStringExtra("vehicleFilter") ?: "ALL"

                parkingTypeFilter =
                    data.getStringExtra("parkingTypeFilter") ?: "ALL"

                minimumPrice =
                    data.getDoubleExtra("minimumPrice", 0.0)

                maximumPrice =
                    data.getDoubleExtra(
                        "maximumPrice",
                        Double.MAX_VALUE
                    )

                locationFilter =
                    data.getStringExtra("locationFilter") ?: ""

                openingDay =
                    data.getIntExtra("openingDay", 0)

                filterTime =
                    data.getBooleanExtra("filterTime", false)

                selectedHour =
                    data.getIntExtra("selectedHour", 8)

                selectedMinute =
                    data.getIntExtra("selectedMinute", 0)

                selectedFilter = "ALL"

                advancedFiltersActive =
                    hasAdvancedFilters()

                updateFilterButtons()
                updateAdvancedFiltersVisibility()
                loadParkings()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (!SessionManager.isLoggedIn()) {

            Util.openActivity(
                this,
                LoginActivity::class.java
            )

            finish()
            return
        }

        enableEdgeToEdge()

        setContentView(R.layout.activity_main)

        parkingViewModel = ViewModelProvider(
            this,
            ParkingViewModel.Factory(application)
        )[ParkingViewModel::class.java]

        initializeComponents()
        initializeEvents()
        configurePermissions()
        updateFilterButtons()
        updateAdvancedFiltersVisibility()
    }

    private fun initializeComponents() {

        rvParkings = findViewById(R.id.rvParkings)

        txtEmptyParkings =
            findViewById(R.id.txtEmptyParkings)

        txtSearch = findViewById(R.id.txtSearch)

        btnMenu = findViewById(R.id.btnMenu)

        btnLogout = findViewById(R.id.btnLogout)

        btnEditParking =
            findViewById(R.id.btnEditParking)

        btnAll = findViewById(R.id.btnAll)

        btnCar = findViewById(R.id.btnCar)

        btnMotorcycle =
            findViewById(R.id.btnMotorcycle)

        btnFree = findViewById(R.id.btnFree)

        btnPaid = findViewById(R.id.btnPaid)

        btnNavMap = findViewById(R.id.btnNavMap)

        btnAdvancedFilters =
            findViewById(R.id.btnAdvancedFilters)

        layoutQuickFilters =
            findViewById(R.id.layoutQuickFilters)

        layoutActiveFilters =
            findViewById(R.id.layoutActiveFilters)

        btnResetAdvancedFilters =
            findViewById(R.id.btnResetAdvancedFilters)

        rvParkings.layoutManager =
            LinearLayoutManager(this)
    }

    private fun initializeEvents() {

        btnMenu.setOnClickListener {

            if (SessionManager.isAdmin()) {

                Util.openActivity(
                    this,
                    ParkingFormActivity::class.java
                )
            }
        }

        btnLogout.setOnClickListener {

            Util.showDialogCondition(
                this,
                getString(R.string.logout_question)
            ) {
                logout()
            }
        }

        btnEditParking.setOnClickListener {

            if (SessionManager.isAdmin()) {

                Util.openActivity(
                    this,
                    ParkingEditActivity::class.java
                )
            }
        }

        btnNavMap.setOnClickListener {

            Util.openActivity(
                this,
                ParkingMapActivity::class.java
            )
        }

        btnAdvancedFilters.setOnClickListener {

            if (SessionManager.isLoggedIn() &&
                !SessionManager.isAdmin()
            ) {

                val intent = Intent(
                    this,
                    ParkingFilterActivity::class.java
                )

                filterLauncher.launch(intent)
            }
        }

        btnResetAdvancedFilters.setOnClickListener {

            resetAdvancedFilters()

            selectedFilter = "ALL"

            updateFilterButtons()
            updateAdvancedFiltersVisibility()
            loadParkings()
        }

        btnAll.setOnClickListener {
            selectQuickFilter("ALL")
        }

        btnCar.setOnClickListener {
            selectQuickFilter("CAR")
        }

        btnMotorcycle.setOnClickListener {
            selectQuickFilter("MOTORCYCLE")
        }

        btnFree.setOnClickListener {
            selectQuickFilter("FREE")
        }

        btnPaid.setOnClickListener {
            selectQuickFilter("PAID")
        }

        txtSearch.addTextChangedListener(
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
                    loadParkings()
                }

                override fun afterTextChanged(
                    s: Editable?
                ) {
                }
            }
        )
    }

    private fun selectQuickFilter(filter: String) {

        if (!SessionManager.isLoggedIn() ||
            SessionManager.isAdmin()
        ) {
            return
        }

        resetAdvancedFilters()

        selectedFilter = filter

        updateFilterButtons()
        updateAdvancedFiltersVisibility()
        loadParkings()
    }

    private fun hasAdvancedFilters(): Boolean {

        return vehicleFilter != "ALL" ||
                parkingTypeFilter != "ALL" ||
                minimumPrice > 0.0 ||
                maximumPrice < Double.MAX_VALUE ||
                locationFilter.isNotBlank() ||
                openingDay != 0 ||
                filterTime
    }

    private fun resetAdvancedFilters() {

        vehicleFilter = "ALL"
        parkingTypeFilter = "ALL"

        minimumPrice = 0.0
        maximumPrice = Double.MAX_VALUE

        locationFilter = ""
        openingDay = 0

        filterTime = false

        selectedHour = 8
        selectedMinute = 0

        advancedFiltersActive = false
    }

    private fun updateAdvancedFiltersVisibility() {

        if (SessionManager.isLoggedIn() &&
            !SessionManager.isAdmin() &&
            advancedFiltersActive
        ) {

            layoutActiveFilters.visibility =
                View.VISIBLE

        } else {

            layoutActiveFilters.visibility =
                View.GONE
        }
    }

    override fun onResume() {
        super.onResume()

        if (!SessionManager.isLoggedIn()) {

            finish()
            return
        }

        configurePermissions()
        updateFilterButtons()
        updateAdvancedFiltersVisibility()
        loadParkings()
    }

    private fun loadParkings() {

        if (!SessionManager.isLoggedIn()) {
            return
        }

        loadParkingsJob?.cancel()

        loadParkingsJob = lifecycleScope.launch {

            try {

                var parkings = if (
                    !SessionManager.isAdmin() &&
                    advancedFiltersActive
                ) {

                    parkingViewModel.filterParkings(
                        vehicleFilter,
                        parkingTypeFilter,
                        minimumPrice,
                        maximumPrice,
                        locationFilter,
                        openingDay,
                        filterTime,
                        selectedHour,
                        selectedMinute
                    )

                } else {

                    parkingViewModel.getParkings()
                }

                if (!SessionManager.isAdmin() &&
                    !advancedFiltersActive
                ) {

                    when (selectedFilter) {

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
                }

                val search =
                    txtSearch.text.toString().trim()

                if (search.isNotEmpty()) {

                    parkings = parkings.filter { parking ->

                        parking.name.contains(
                            search,
                            ignoreCase = true
                        ) ||

                                parking.address.contains(
                                    search,
                                    ignoreCase = true
                                )
                    }
                }

                if (!SessionManager.isLoggedIn()) {
                    return@launch
                }

                rvParkings.adapter = ParkingListAdapter(
                    parkings
                ) { parking ->

                    val intent = Intent(
                        this@MainActivity,
                        ParkingDetailActivity::class.java
                    )

                    intent.putExtra(
                        "parkingId",
                        parking.id
                    )

                    startActivity(intent)
                }

                if (parkings.isEmpty()) {

                    txtEmptyParkings.visibility =
                        View.VISIBLE

                    rvParkings.visibility =
                        View.GONE

                } else {

                    txtEmptyParkings.visibility =
                        View.GONE

                    rvParkings.visibility =
                        View.VISIBLE
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                Toast.makeText(
                    this@MainActivity,
                    getString(R.string.error_loading_parking),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun updateFilterButtons() {

        updateButton(
            btnAll,
            selectedFilter == "ALL" &&
                    !advancedFiltersActive
        )

        updateButton(
            btnCar,
            selectedFilter == "CAR"
        )

        updateButton(
            btnMotorcycle,
            selectedFilter == "MOTORCYCLE"
        )

        updateButton(
            btnFree,
            selectedFilter == "FREE"
        )

        updateButton(
            btnPaid,
            selectedFilter == "PAID"
        )

        btnAdvancedFilters.alpha =
            if (advancedFiltersActive) 1f else 0.85f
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

            button.backgroundTintList =
                ColorStateList.valueOf(
                    getColor(R.color.filter_background)
                )

            button.setTextColor(
                getColor(R.color.secondary_text)
            )
        }
    }

    private fun configurePermissions() {

        if (SessionManager.isAdmin()) {

            btnMenu.visibility = View.VISIBLE

            btnEditParking.visibility = View.VISIBLE

            btnAdvancedFilters.visibility = View.GONE

            layoutQuickFilters.visibility = View.GONE

            layoutActiveFilters.visibility = View.GONE

            selectedFilter = "ALL"

            resetAdvancedFilters()

        } else {

            btnMenu.visibility = View.GONE

            btnEditParking.visibility = View.GONE

            btnAdvancedFilters.visibility = View.VISIBLE

            layoutQuickFilters.visibility = View.VISIBLE

            updateAdvancedFiltersVisibility()
        }
    }

    private fun logout() {

        loadParkingsJob?.cancel()

        resetAdvancedFilters()

        SessionManager.logout()

        Util.openActivity(
            this,
            LoginActivity::class.java
        )

        finish()
    }
}
