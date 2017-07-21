package com.intermarche.moninter.ui.store

import android.content.Context
import android.view.View
import android.view.ViewGroup
import android.widget.BaseExpandableListAdapter
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.utils.inflate


class NonScrollExpandableListViewAdapter(private val context: Context, private val listDataHeader: MutableList<String>,
                                         private val listDataChild: HashMap<String, List<String>>) : BaseExpandableListAdapter() {

    override fun getChild(groupPosition: Int, childPosition: Int) = listDataChild[listDataHeader[groupPosition]]!![childPosition]

    override fun getChildId(groupPosition: Int, childPosition: Int) = childPosition.toLong()

    override fun getChildView(groupPosition: Int, childPosition: Int,
                              isLastChild: Boolean, convertView: View?, parent: ViewGroup): View {
        var view = convertView

        val childText = getChild(groupPosition, childPosition)

        if (view == null) view = context.inflate(R.layout.store_opening_hours_cell, parent, false)

        val dayTextView = view!!.findViewById(R.id.store_opening_hours_cell_day) as TextView
        val hoursTextView = view.findViewById(R.id.store_opening_hours_cell_hours) as TextView

        dayTextView.text = childText
        hoursTextView.text = childText
        return view
    }

    override fun getChildrenCount(groupPosition: Int): Int {
        return listDataChild[listDataHeader[groupPosition]]!!.count()
    }

    override fun getGroup(groupPosition: Int): Any {
        return this.listDataHeader[groupPosition]
    }

    override fun getGroupCount(): Int {
        return this.listDataHeader.size
    }

    override fun getGroupId(groupPosition: Int): Long {
        return groupPosition.toLong()
    }

    override fun getGroupView(groupPosition: Int, isExpanded: Boolean,
                              convertView: View?, parent: ViewGroup): View = convertView ?: context.inflate(R.layout.store_opening_hours_header, parent, false)

    override fun hasStableIds(): Boolean {
        return false
    }

    override fun isChildSelectable(groupPosition: Int, childPosition: Int): Boolean {
        return true
    }
}