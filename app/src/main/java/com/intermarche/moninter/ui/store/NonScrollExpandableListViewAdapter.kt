package com.intermarche.moninter.ui.store

import android.content.Context
import android.view.View
import android.view.ViewGroup
import android.widget.BaseExpandableListAdapter
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.data.store.Store.OpeningHour
import com.intermarche.moninter.utils.inflate

class NonScrollExpandableListViewAdapter(private val context: Context, private val listDataHeader: MutableList<String>,
                                         private val listDataChild: HashMap<Int, List<OpeningHour>>) : BaseExpandableListAdapter() {

    override fun getChild(groupPosition: Int, childPosition: Int) = listDataChild[groupPosition]!![childPosition]

    override fun getChildId(groupPosition: Int, childPosition: Int) = childPosition.toLong()

    override fun getChildView(groupPosition: Int, childPosition: Int,
                              isLastChild: Boolean, convertView: View?, parent: ViewGroup): View {
        var view = convertView

        val openinHour = getChild(groupPosition, childPosition)

        if (view == null) view = context.inflate(R.layout.store_opening_hours_cell, parent, false)

        (view!!.findViewById(R.id.store_opening_hours_cell_day) as TextView)
                .apply { text = openinHour.day }
        (view.findViewById(R.id.store_opening_hours_cell_hours) as TextView)
                .apply { text = context.getString(R.string.store_opening_hours_value, openinHour.from, openinHour.to) }

        return view
    }

    override fun getChildrenCount(groupPosition: Int): Int {
        return listDataChild[groupPosition]!!.count()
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
                              convertView: View?, parent: ViewGroup): View {
        var view = convertView
        if (view == null) {
            view = context.inflate(R.layout.store_opening_hours_header, parent, false)
            (view!!.findViewById(R.id.store_opening_hours_cell_title) as TextView)
                    .apply { text = getGroup(groupPosition) as String }
        }
        return view
    }

    override fun hasStableIds(): Boolean {
        return false
    }

    override fun isChildSelectable(groupPosition: Int, childPosition: Int): Boolean {
        return true
    }
}