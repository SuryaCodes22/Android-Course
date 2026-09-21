package com.example.layoutsdemonstration

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class GalleryFragment : Fragment() {

    private lateinit var layoutSpinner: Spinner
    private lateinit var layoutRadioGroup: RadioGroup
    private lateinit var layoutCheckboxes: List<CheckBox>
    private val radioBtnIds = listOf(R.id.radio_table, R.id.radio_grid, R.id.radio_hybrid, R.id.radio_recycler)
    private lateinit var tableContainer: ScrollView
    private lateinit var gridContainer: ScrollView
    private lateinit var scrollCardContainer: ScrollView
    private lateinit var galleryRecyclerView: RecyclerView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_gallery, container, false)

        val galleryItems = listOf(
            GalleryItem("Breaking Bad", "2008", R.drawable.img1),
            GalleryItem("Game of Thrones", "2011", R.drawable.img2),
            GalleryItem("Fight Club", "1999", R.drawable.img3),
            GalleryItem("Young Sheldon", "2017", R.drawable.img4),
            GalleryItem("Planet of the Apes", "2014", R.drawable.img5)
        )

        tableContainer = view.findViewById(R.id.tableContainer)
        gridContainer = view.findViewById(R.id.gridContainer)
        scrollCardContainer = view.findViewById(R.id.scrollCardContainer)
        galleryRecyclerView = view.findViewById(R.id.galleryRecyclerView)

        val tableLayout: TableLayout = view.findViewById(R.id.tableLayout)
        val gridLayout: GridLayout = view.findViewById(R.id.gridLayout)
        val cardLinearLayout: LinearLayout = view.findViewById(R.id.cardLinearLayout)

        for (item in galleryItems) {
            populate(inflater, item, R.layout.item_table_row, tableLayout)
            populate(inflater, item, R.layout.item_grid_view, gridLayout)
            populate(inflater, item, R.layout.item_scroll_card, cardLinearLayout)
        }
        galleryRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        galleryRecyclerView.adapter = GalleryAdapter(galleryItems)

        layoutSpinner = view.findViewById(R.id.layoutSpinner)
        val spinnerData = listOf("Table Layout", "Grid Layout", "Card & Scroll View", "Recycle View")
        layoutSpinner.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, spinnerData)

        layoutRadioGroup = view.findViewById(R.id.layoutRadioGroup)
        layoutCheckboxes = listOf(
            view.findViewById(R.id.check_table),
            view.findViewById(R.id.check_grid),
            view.findViewById(R.id.check_hybrid),
            view.findViewById(R.id.check_recycler)
        )
        layoutRadioGroup.setOnCheckedChangeListener { _, checkedId ->
            val index = radioBtnIds.indexOf(checkedId)
            if (index != -1) updateSelection(index, fromRadio = true)
        }

        layoutCheckboxes.forEachIndexed { index, checkBox ->
            checkBox.setOnClickListener { updateSelection(index, fromCheckBox = true) }
        }

        layoutSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                updateSelection(position, fromSpinner = true)
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        layoutRadioGroup.check(R.id.radio_table)

        return view
    }
    private fun populate(inflater: LayoutInflater, item: GalleryItem, layoutId: Int, parent: ViewGroup) {
        val v = inflater.inflate(layoutId, parent, false)
        v.findViewById<ImageView>(R.id.itemImage).setImageResource(item.imageResId)
        v.findViewById<TextView>(R.id.itemTitle).text = item.title
        v.findViewById<TextView>(R.id.itemSubtitle).text = item.subtitle
        parent.addView(v)
    }
    private fun updateSelection(index: Int, fromRadio: Boolean = false, fromCheckBox: Boolean = false, fromSpinner: Boolean = false) {
        if (!fromRadio) layoutRadioGroup.check(radioBtnIds[index])
        if (!fromSpinner) layoutSpinner.setSelection(index)

        layoutCheckboxes.forEachIndexed { i, checkBox ->
            checkBox.isChecked = (i == index)
        }
        tableContainer.visibility = if (index == 0) View.VISIBLE else View.GONE
        gridContainer.visibility = if (index == 1) View.VISIBLE else View.GONE
        scrollCardContainer.visibility = if (index == 2) View.VISIBLE else View.GONE
        galleryRecyclerView.visibility = if (index == 3) View.VISIBLE else View.GONE
    }
}