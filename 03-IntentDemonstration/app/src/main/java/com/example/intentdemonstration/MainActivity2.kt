package com.example.intentdemonstration

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.intentdemonstration.MainActivity3

class MainActivity2 : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main2)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.second_main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val welcomeTextView: TextView = findViewById(R.id.welcomeText)
        val btnOk: Button = findViewById(R.id.btnOk)

        val username = intent.getStringExtra("username")
        val pwd = intent.getStringExtra("pwd")

        val regUsername = "surya"
        val regPwd = "0987"

        if (username == regUsername && pwd == regPwd) {
            welcomeTextView.text = "$username : Login Successful"
            btnOk.setOnClickListener {
                val intent = Intent(this, MainActivity3::class.java)
                startActivity(intent)
            }
        } else {
            welcomeTextView.text = "$username: Login Failed"
            btnOk.setOnClickListener {
                val intent = Intent(this, MainActivity::class.java)
                startActivity(intent)
            }
        }

    }
}