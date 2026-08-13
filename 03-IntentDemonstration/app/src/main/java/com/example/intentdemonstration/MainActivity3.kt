package com.example.intentdemonstration

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.BatteryManager
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import java.util.concurrent.TimeUnit

class MainActivity3 : AppCompatActivity() {

    private lateinit var batteryReceiver: BroadcastReceiver

    private val pickAudioLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            val fileName = getFileName(it)
            val intent = Intent(this, DemoService::class.java).apply {
                action = "ACTION_START_NEW_FILE"
                data = it
                putExtra("EXTRA_FILE_NAME", fileName)
            }
            startService(intent)
        }
    }

    private fun getFileName(uri: Uri): String {
        var name = "Unknown Song"
        val cursor = contentResolver.query(uri, null, null, null, null)
        cursor?.use {
            if (it.moveToFirst()) {
                val index = it.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                if (index != -1) {
                    name = it.getString(index)
                }
            }
        }
        return name
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main3)

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            registerForActivityResult(ActivityResultContracts.RequestPermission()) {}.launch(android.Manifest.permission.POST_NOTIFICATIONS)
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.third_main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val tvBatteryLevel: TextView = findViewById(R.id.tvBatteryLevel)
        val tvBatteryStatus: TextView = findViewById(R.id.tvBatteryStatus)

        val btnCamera: Button = findViewById(R.id.btn1)
        val btnPhone: Button = findViewById(R.id.btn2)
        val btnContacts: Button = findViewById(R.id.btn3)
        val btnLogout: Button = findViewById(R.id.btn4)
        val btnStartService: Button = findViewById(R.id.btnStartService)
        val btnStopService: Button = findViewById(R.id.btnStopService)
        val btnStartWorker: Button = findViewById(R.id.btnStartWorker)

        batteryReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
                val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)

                val batteryPct = level * 100 / scale
                tvBatteryLevel.text = "Battery Level: $batteryPct%"

                val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
                val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                        status == BatteryManager.BATTERY_STATUS_FULL

                if (isCharging) {
                    tvBatteryStatus.text = "Battery Status: Charging"
                } else {
                    tvBatteryStatus.text = "Battery Status: Not Charging"
                }
            }
        }

        val batteryFilter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        registerReceiver(batteryReceiver, batteryFilter)


        btnCamera.setOnClickListener {
            val intent = Intent(MediaStore.INTENT_ACTION_VIDEO_CAMERA)
            startActivity(intent)
        }

        btnPhone.setOnClickListener {
            val intent = Intent(Intent.ACTION_DIAL)
            startActivity(intent)
        }

        btnContacts.setOnClickListener {
            val specificContactUri = android.net.Uri.parse("content://contacts/people/")
            val intent = Intent(Intent.ACTION_VIEW, specificContactUri)
            startActivity(intent)
        }

        btnStartService.setOnClickListener {
            pickAudioLauncher.launch("audio/*")
        }

        btnStopService.setOnClickListener {
            val intent = Intent(this, DemoService::class.java).apply {
                action = "ACTION_STOP_MUSIC"
            }
            startService(intent)
            Toast.makeText(this, "Music Stopped", Toast.LENGTH_SHORT).show()
        }

        btnLogout.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
        }

        val inputData = workDataOf("DemoWorkerMessage" to "This is a log message")

/*        Class Work Demonstration

        btnStartWorker.setOnClickListener {

            val workRequest = OneTimeWorkRequestBuilder<DemoWorker>()
//            val workRequest=PeriodicWorkRequestBuilder<DemoWorker>(15, TimeUnit.MINUTES)
                .setInputData(inputData)
                .build()
            val workManager = WorkManager.getInstance(this)
//            workManager.enqueueUniquePeriodicWork("LogWorker", ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE, workRequest)
            workManager.enqueue(workRequest)
        }
 */
        btnStartWorker.setOnClickListener {

            val constraints = androidx.work.Constraints.Builder()
                .setRequiredNetworkType(androidx.work.NetworkType.CONNECTED)
                .build()

            val workRequest = OneTimeWorkRequestBuilder<DemoWorker>()
                .setConstraints(constraints)
                .build()

            val workManager = WorkManager.getInstance(this@MainActivity3)
            workManager.enqueue(workRequest)

            android.widget.Toast.makeText(this@MainActivity3, "Starting Image Download...", android.widget.Toast.LENGTH_SHORT).show()

            workManager.getWorkInfoByIdLiveData(workRequest.id).observe(this@MainActivity3) { workInfo ->
                if (workInfo != null && workInfo.state == androidx.work.WorkInfo.State.SUCCEEDED) {
                    android.widget.Toast.makeText(this@MainActivity3, "Download Finished! Check Gallery.", android.widget.Toast.LENGTH_LONG).show()
                }
                else if (workInfo != null && workInfo.state == androidx.work.WorkInfo.State.FAILED) {
                    android.widget.Toast.makeText(this@MainActivity3, "Download Failed!", android.widget.Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        unregisterReceiver(batteryReceiver)
    }
}