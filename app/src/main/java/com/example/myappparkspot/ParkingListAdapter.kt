package com.example.myappparkspot

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.myappparkspot.domain.model.Parking
import com.example.myappparkspot.domain.model.ParkingType
import com.example.myappparkspot.domain.model.VehicleType

class ParkingListAdapter(private var parkings: List<Parking>) :
    RecyclerView.Adapter<CustomViewHolder>() {

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): CustomViewHolder {

        val itemView = LayoutInflater.from(parent.context)
            .inflate(
                R.layout.activity_parking_item,
                parent,
                false
            )

        return CustomViewHolder(itemView)
    }

    override fun onBindViewHolder(
        holder: CustomViewHolder,
        position: Int
    ) {
        val item = parkings[position]
        holder.bind(item)
    }

    override fun getItemCount(): Int {
        return parkings.size
    }
}

class CustomViewHolder(view: View) :
    RecyclerView.ViewHolder(view) {

    val tvName = view.findViewById<TextView>(R.id.txtName_Item)
    val tvAddress = view.findViewById<TextView>(R.id.txtAddress_Item)
    val tvVehicleType = view.findViewById<TextView>(R.id.txtVehicleType_Item)
    val tvPrice = view.findViewById<TextView>(R.id.txtPrice_Item)
    val imgParking = view.findViewById<ImageView>(R.id.imgParking_Item)

    fun bind(parking: Parking) {

        val context = itemView.context

        tvName.text = parking.name
        tvAddress.text = parking.address

        tvVehicleType.text = when (parking.vehicleType) {
            VehicleType.CAR -> context.getString(R.string.car)
            VehicleType.MOTORCYCLE -> context.getString(R.string.motorcycle)
            VehicleType.BOTH -> context.getString(R.string.car_and_motorcycle)
        }

        if (parking.parkingType == ParkingType.FREE) {

            tvPrice.text = context.getString(R.string.free)
            tvPrice.setBackgroundResource(R.drawable.bg_free_chip)
            tvPrice.setTextColor(android.graphics.Color.parseColor("#16A13A"))

        } else {

            tvPrice.text = context.getString(
                R.string.parking_hourly_price,
                parking.pricePerHour
            )
            tvPrice.setBackgroundResource(R.drawable.bg_price_chip)
            tvPrice.setTextColor(
                context.getColor(R.color.primary_blue)
            )
        }

        imgParking.setImageResource(R.mipmap.ic_launcher)
    }
}
