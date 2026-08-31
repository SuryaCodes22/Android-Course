package com.example.fragmentsdemo

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import androidx.fragment.app.Fragment

class LoginFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_login, container, false)

        val usernameField: EditText = view.findViewById(R.id.username)
        val pwdField: EditText = view.findViewById(R.id.pwd)
        val loginBtn: Button = view.findViewById(R.id.btnLogin)
        val clearBtn: Button = view.findViewById(R.id.btnClear)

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
                val bund = Bundle()
                bund.putString("username", username)
                bund.putString("pwd", pwd)

                val frag = StatusFragment()
                frag.arguments = bund

                (activity as? MainActivity)?.switchToFragment(frag)
            }
        }

        return view
    }
}