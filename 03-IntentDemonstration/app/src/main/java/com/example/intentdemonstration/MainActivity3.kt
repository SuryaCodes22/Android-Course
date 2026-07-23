package com.example.intentdemonstration

import android.content.Intent
import android.os.Bundle
import android.provider.ContactsContract
import android.provider.MediaStore
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity3 : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main3)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.third_main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val btnCamera: Button = findViewById(R.id.btn1)
        val btnPhone: Button = findViewById(R.id.btn2)
        val btnContacts: Button = findViewById(R.id.btn3)
        val btnLogout: Button = findViewById(R.id.btn4)
        val btnStartService: Button = findViewById(R.id.btnStartService)
        val btnStopService: Button = findViewById(R.id.btnStopService)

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
            val intent = Intent(this, DemoService::class.java)
            startService(intent) // Triggers onStartCommand in DemoService
        }

        btnStopService.setOnClickListener {
            val intent = Intent(this, DemoService::class.java)
            stopService(intent) // Triggers onDestroy in DemoService
        }

        btnLogout.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
        }
    }
}