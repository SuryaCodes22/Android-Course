package com.example.fragmentsdemo

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment

class DemoFragment : Fragment() {

    private var counter = 0
    private val fragmentDropdownList = ArrayList<String>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_demo, container, false)

        val b1 = view.findViewById<Button>(R.id.b1)
        val counterView = view.findViewById<TextView>(R.id.counterView)
        val spinnerFragments = view.findViewById<Spinner>(R.id.spinnerFragments)

        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, fragmentDropdownList)
        spinnerFragments.adapter = adapter

        b1.setOnClickListener {
            counter++
            val bund = Bundle()
            bund.putString("count", counter.toString())
            val frag = DemoSubFragment()
            frag.arguments = bund

            val ft = childFragmentManager.beginTransaction()
            ft.replace(R.id.demo_fcv, frag, counter.toString())
            ft.addToBackStack(counter.toString())
            ft.commit()

            Log.d("Fragment Log", "Back Stack Entry Count: ${childFragmentManager.backStackEntryCount}")

            counterView.setText("Counter: " + counter.toString())

            fragmentDropdownList.add(counter.toString())
            adapter.notifyDataSetChanged()
            spinnerFragments.setSelection(fragmentDropdownList.size - 1)
        }

        spinnerFragments.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                if (fragmentDropdownList.size > 0) {

                    val frag_id = fragmentDropdownList.get(position)
                    Log.d("Fragment Log", "Entered Fragment Tag: $frag_id")

                    try {
                        if (frag_id.toInt() <= counter) {
                            var ft = childFragmentManager.beginTransaction()
                            val fragment = childFragmentManager.findFragmentById(R.id.demo_fcv)

                            if (fragment != null) {
                                ft.remove(fragment)
                            }
                            ft.commit()

                            val fr = childFragmentManager.findFragmentByTag(frag_id) as? DemoSubFragment
                            if (fr != null) {
                                ft = childFragmentManager.beginTransaction()
                                if (fr.isAdded) {
                                    ft.replace(R.id.demo_fcv, fr)
                                } else {
                                    ft.add(R.id.demo_fcv, fr, frag_id)
                                }
                                ft.commit()
                                Log.d("Fragment Log", "FRAGMENT $frag_id ADDED. Fragment transaction committed successfully.")
                            } else {
                                Log.e("Fragment Log", "Fragment not found for the given tag.")
                                Toast.makeText(requireContext(), "Fragment not found.", Toast.LENGTH_LONG).show()
                            }
                        } else {
                            Toast.makeText(
                                requireContext(),
                                "Number is greater than the number of fragments created",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    } catch (e: Exception) {
                        Log.e("Req Counter", "Exception occurred: ${e.message}", e)
                        Toast.makeText(requireContext(), "An error occurred: ${e.message}", Toast.LENGTH_LONG).show()
                    }
                    Log.d("Fragment Log", "Back Stack Entry Count: ${childFragmentManager.backStackEntryCount}")
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
            }
        }

        return view
    }
}