package com.example.intentdemonstration

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.widget.Toast

class MyReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context?, intent: Intent?) {

        if (intent?.action == Intent.ACTION_AIRPLANE_MODE_CHANGED) {

            val isTurnedOn = intent.getBooleanExtra("state", false)

            if (isTurnedOn) {
                Toast.makeText(context, "Airplane Mode is ON", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "Airplane Mode is OFF", Toast.LENGTH_SHORT).show()
            }
        }
    }
}