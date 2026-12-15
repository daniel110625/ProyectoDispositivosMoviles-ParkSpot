
package com.example.myappparkspot.Util

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import com.example.myappparkspot.R

object Util {

    fun isValidText(value: String): Boolean {
        return value.trim().isNotEmpty()
    }

    fun isValidPrice(price: Double): Boolean {
        return price >= 0
    }

    fun isValidCoordinates(
        latitude: Double,
        longitude: Double
    ): Boolean {

        return latitude in -90.0..90.0 &&
                longitude in -180.0..180.0
    }

    fun openActivity(
        context: Context,
        activity: Class<*>
    ) {

        val intent = Intent(context, activity)

        context.startActivity(intent)
    }

    fun showDialogCondition(
        context: Context,
        questionText: String,
        callback: () -> Unit
    ) {

        val dialogBuilder = AlertDialog.Builder(context)

        dialogBuilder.setMessage(questionText)
            .setCancelable(false)
            .setPositiveButton(
                context.getString(R.string.yes)
            ) { _, _ ->

                callback()
            }
            .setNegativeButton(
                context.getString(R.string.no)
            ) { dialog, _ ->

                dialog.cancel()
            }

        val alert = dialogBuilder.create()

        alert.setTitle(
            context.getString(R.string.confirmation)
        )

        alert.show()
    }

    fun translateSchedule(
        context: Context,
        schedule: String
    ): String {

        return schedule
            .replace(
                "Every day",
                context.getString(R.string.every_day)
            )
            .replace(
                "Open 24 hours",
                context.getString(R.string.open_24_hours)
            )
            .replace(
                "Mon",
                context.getString(R.string.monday_short)
            )
            .replace(
                "Tue",
                context.getString(R.string.tuesday_short)
            )
            .replace(
                "Wed",
                context.getString(R.string.wednesday_short)
            )
            .replace(
                "Thu",
                context.getString(R.string.thursday_short)
            )
            .replace(
                "Fri",
                context.getString(R.string.friday_short)
            )
            .replace(
                "Sat",
                context.getString(R.string.saturday_short)
            )
            .replace(
                "Sun",
                context.getString(R.string.sunday_short)
            )
    }
}
