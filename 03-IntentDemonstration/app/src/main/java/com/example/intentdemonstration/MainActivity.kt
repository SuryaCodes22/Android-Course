package com.example.intentdemonstration

import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.intentdemonstration.MainActivity2
import kotlin.jvm.java

class MainActivity : AppCompatActivity() {
    private lateinit var myReceiver: MyReceiver

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val usernameField: EditText = findViewById(R.id.username)
        val pwdField: EditText = findViewById(R.id.pwd)
        val loginBtn: Button = findViewById(R.id.btnLogin)
        val clearBtn: Button = findViewById(R.id.btnClear)

        clearBtn.setOnClickListener {
            usernameField.text.clear()
            pwdField.text.clear()
        }

        loginBtn.setOnClickListener {
            val username = usernameField.text.toString()
            val pwd = pwdField.text.toString()

            if (username.isEmpty() && pwd.isEmpty()) {
                usernameField.error = "Username is required"
                pwdField.error = "Password is required"
            } else if (username.isEmpty()) {
                usernameField.error = "Username is required"
            } else if (pwd.isEmpty()) {
                pwdField.error = "Password is required"
            } else {
                val intent = Intent(this, MainActivity2::class.java)
                intent.putExtra("username", username)
                intent.putExtra("pwd", pwd)
                startActivity(intent)
            }
        }

        myReceiver = MyReceiver()
        val filter = IntentFilter(Intent.ACTION_AIRPLANE_MODE_CHANGED)
        registerReceiver(myReceiver, filter)
    }

    override fun onDestroy() {
        super.onDestroy()
        unregisterReceiver(myReceiver)
    }
}