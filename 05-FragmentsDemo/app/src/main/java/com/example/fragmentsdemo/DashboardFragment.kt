package com.example.fragmentsdemo

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.BatteryManager
import android.os.Bundle
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager

class DashboardFragment : Fragment() {

    private lateinit var batteryReceiver: BroadcastReceiver
    private val pickAudioLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            val fileName = getFileName(it)
            val intent = Intent(requireContext(), DemoService::class.java).apply {
                action = "ACTION_START_NEW_FILE"
                data = it
                putExtra("EXTRA_FILE_NAME", fileName)
            }
            requireContext().startService(intent)
        }
    }

    private fun getFileName(uri: Uri): String {
        var name = "Unknown Song"
        val cursor = requireContext().contentResolver.query(uri, null, null, null, null)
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

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_dashboard, container, false)

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            registerForActivityResult(ActivityResultContracts.RequestPermission()) {}.launch(android.Manifest.permission.POST_NOTIFICATIONS)
        }

        val tvBatteryLevel: TextView = view.findViewById(R.id.tvBatteryLevel)
        val tvBatteryStatus: TextView = view.findViewById(R.id.tvBatteryStatus)
        val btnCamera: Button = view.findViewById(R.id.btn1)
        val btnPhone: Button = view.findViewById(R.id.btn2)
        val btnContacts: Button = view.findViewById(R.id.btn3)
        val btnLogout: Button = view.findViewById(R.id.btn4)
        val btnStartService: Button = view.findViewById(R.id.btnStartService)
        val btnStopService: Button = view.findViewById(R.id.btnStopService)
        val btnStartWorker: Button = view.findViewById(R.id.btnStartWorker)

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
        requireContext().registerReceiver(batteryReceiver, batteryFilter)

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
            val intent = Intent(requireContext(), DemoService::class.java).apply {
                action = "ACTION_STOP_MUSIC"
            }
            requireContext().startService(intent)
            Toast.makeText(requireContext(), "Music Stopped", Toast.LENGTH_SHORT).show()
        }

        btnLogout.setOnClickListener {
            (activity as? MainActivity)?.isLoggedIn = false
            (activity as? MainActivity)?.loggedInUsername = ""

            (activity as? MainActivity)?.switchToFragment(LoginFragment())
        }

        btnStartWorker.setOnClickListener {
            val constraints = androidx.work.Constraints.Builder()
                .setRequiredNetworkType(androidx.work.NetworkType.CONNECTED)
                .build()

            val workRequest = OneTimeWorkRequestBuilder<DemoWorker>()
                .setConstraints(constraints)
                .build()

            val workManager = WorkManager.getInstance(requireContext())
            workManager.enqueue(workRequest)

            Toast.makeText(requireContext(), "Starting Image Download...", Toast.LENGTH_SHORT).show()

            workManager.getWorkInfoByIdLiveData(workRequest.id).observe(viewLifecycleOwner) { workInfo ->
                if (workInfo != null && workInfo.state == androidx.work.WorkInfo.State.SUCCEEDED) {
                    Toast.makeText(requireContext(), "Download Finished! Check Gallery.", Toast.LENGTH_LONG).show()
                }
                else if (workInfo != null && workInfo.state == androidx.work.WorkInfo.State.FAILED) {
                    Toast.makeText(requireContext(), "Download Failed!", Toast.LENGTH_SHORT).show()
                }
            }
        }

        return view
    }

    override fun onDestroyView() {
        super.onDestroyView()
        requireContext().unregisterReceiver(batteryReceiver)
    }
}