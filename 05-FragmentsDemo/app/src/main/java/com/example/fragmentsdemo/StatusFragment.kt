package com.example.fragmentsdemo

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment

class StatusFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_status, container, false)

        val welcomeTextView: TextView = view.findViewById(R.id.welcomeText)
        val btnOk: Button = view.findViewById(R.id.btnOk)

        val username = arguments?.getString("username")
        val pwd = arguments?.getString("pwd")

        val regUsername = "surya"
        val regPwd = "0987"

        if (username == regUsername && pwd == regPwd) {
            (activity as? MainActivity)?.isLoggedIn = true
            (activity as? MainActivity)?.loggedInUsername = username.toString()

            welcomeTextView.setText("$username : Login Successful")
            btnOk.setOnClickListener {
                (activity as? MainActivity)?.switchToFragment(DashboardFragment())
            }
        } else {
            welcomeTextView.text = "$username: Login Failed"
            btnOk.setOnClickListener {
                (activity as? MainActivity)?.switchToFragment(LoginFragment())
            }
        }

        return view
    }
}