package com.example.fragmentsdemo

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment

class DemoSubFragment : Fragment() {
    var frag_id = 0

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val count = arguments?.getString("count").toString()
        if (count != "null") {
            frag_id = count.toInt()
        }

        val str_frag = frag_id.toString()
        val view = inflater.inflate(R.layout.fragment_demo_sub, container, false)

        val to_set = view.findViewById<TextView>(R.id.fragTextView)
        to_set.text = "Fragment $str_frag"

        Log.d("Fragment Log", "Created Fragment Count: $count")

        return view
    }
}