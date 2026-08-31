package com.example.fragmentsdemo

import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment

class MainActivity : AppCompatActivity() {

    private lateinit var myReceiver: MyReceiver

    var isLoggedIn = false
    var loggedInUsername = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        myReceiver = MyReceiver()
        val filter = IntentFilter(Intent.ACTION_AIRPLANE_MODE_CHANGED)
        registerReceiver(myReceiver, filter)

        val btnNav1 = findViewById<Button>(R.id.btnNav1)
        val btnNav2 = findViewById<Button>(R.id.btnNav2)
        val btnNav3 = findViewById<Button>(R.id.btnNav3)
        val btnNav4 = findViewById<Button>(R.id.btnNav4)

        if (savedInstanceState == null) {
            switchToFragment(LoginFragment())
        }

        btnNav1.setOnClickListener {
            switchToFragment(LoginFragment())
        }

        btnNav2.setOnClickListener {
            if (isLoggedIn) {
                val bund = Bundle()
                bund.putString("username", loggedInUsername)
                bund.putString("pwd", "0987")
                val frag = StatusFragment()
                frag.arguments = bund
                switchToFragment(frag)
            } else {
                switchToFragment(StatusFragment())
            }
        }

        btnNav3.setOnClickListener {
            if (isLoggedIn) {
                switchToFragment(DashboardFragment())
            } else {
                Toast.makeText(this, "Please login first!", Toast.LENGTH_SHORT).show()
                switchToFragment(LoginFragment())
            }
        }

        btnNav4.setOnClickListener {
            if (isLoggedIn) {
                switchToFragment(DemoFragment())
            } else {
                Toast.makeText(this, "Please login first!", Toast.LENGTH_SHORT).show()
                switchToFragment(LoginFragment())
            }
        }
    }

    fun switchToFragment(fragment: Fragment) {
        val ft = supportFragmentManager.beginTransaction()
        ft.replace(R.id.fcv, fragment)
        ft.commit()
    }

    override fun onDestroy() {
        super.onDestroy()
        unregisterReceiver(myReceiver)
    }
}