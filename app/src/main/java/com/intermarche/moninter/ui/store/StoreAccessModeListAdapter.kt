package com.intermarche.moninter.ui.store

import android.content.Context
import android.support.v7.widget.RecyclerView
import android.support.v7.widget.RecyclerView.ViewHolder
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.data.store.Store.ECommerceServices
import com.intermarche.moninter.ui.store.StoreAccessModeListAdapter.ViewType.ACCESS_MODE
import com.intermarche.moninter.ui.store.StoreAccessModeListAdapter.ViewType.HEADER
import com.intermarche.moninter.ui.store.StoreServiceFilter.StoreService
import com.intermarche.moninter.ui.store.StoreServiceFilter.StoreService.FUEL
import com.intermarche.moninter.ui.store.StoreServiceFilter.StoreService.NONE
import com.intermarche.moninter.utils.inflate


class StoreAccessModeListAdapter(private val context: Context, services: ECommerceServices) : RecyclerView.Adapter<ViewHolder>() {

    var data: Array<Pair<StoreService, String>> = services.toArray()
        set(value) {
            field = value
        }

    private enum class ViewType {
        HEADER, ACCESS_MODE
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        when (holder) {
            is AccessModeViewHolder -> holder.view.apply {
                when (data[position - 1].first) {
                    StoreService.DRIVE -> fillHolder(R.drawable.ic_directions_car, "Drive Auto", data[position - 1].second, this)
                    StoreService.DRIVE_PEDESTRIAN -> fillHolder(R.drawable.ic_directions_walk, "Retrait", data[position - 1].second, this)
                    StoreService.DELIVERY -> fillHolder(R.drawable.ic_local_shipping, "Livraison", data[position - 1].second, this)
                    StoreService.DRIVE24 -> fillHolder(R.drawable.ic_local_convenience_store, "Drive 24", data[position - 1].second, this)
                    NONE, FUEL -> return
                }

            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup?, viewType: Int): ViewHolder {
        return when (ViewType.values()[viewType]) {
            HEADER -> HeaderViewHolder(context.inflate(R.layout.store_access_mode_header, parent))
            ACCESS_MODE -> AccessModeViewHolder(context.inflate(R.layout.store_access_mode_cell, parent))
        }
    }

    override fun getItemCount() = data.size + 1

    override fun getItemViewType(position: Int): Int {
        return when (position) {
            0 -> ViewType.HEADER.ordinal
            else -> ViewType.ACCESS_MODE.ordinal
        }
    }


    private fun fillHolder(resourceId: Int, label: String, detail: String, view: View) {
        (view.findViewById(R.id.store_access_mode_cell_title) as TextView).text = label
        (view.findViewById(R.id.store_access_mode_cell_detail) as TextView).text = detail
        (view.findViewById(R.id.store_access_mode_cell_icon) as ImageView).setImageResource(resourceId)
    }

    class HeaderViewHolder(val view: View) : ViewHolder(view)
    class AccessModeViewHolder(val view: View) : ViewHolder(view)

}