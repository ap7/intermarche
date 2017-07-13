package com.intermarche.moninter.ui.store

import com.intermarche.moninter.data.store.StoreLight
import java.util.TreeMap

class StoreFilter {


    companion object {
        const val DRIVE_PEDESTRIAN = 1
        const val DRIVE_AUTO = 2
        const val DELIVERY = 4
        const val DRIVE_24 = 8
        const val FUEL = 16
    }

    private val tree = TreeMap<Int, List<StoreLight>>()

    fun resetStores(tree: TreeMap<Int, List<StoreLight>>) {
        this.tree.clear()
        this.tree.putAll(tree)
    }

    fun findStores(filter: Int): Result {
        val pedestrianFilter = tree[DRIVE_PEDESTRIAN or filter]?.let { if (it.isEmpty()) 0 else DRIVE_PEDESTRIAN } ?: 0
        val driveAutoFilter = tree[DRIVE_AUTO or filter]?.let { if (it.isEmpty()) 0 else DRIVE_AUTO } ?: 0
        val deliveryFilter = tree[DELIVERY or filter]?.let { if (it.isEmpty()) 0 else DELIVERY } ?: 0
        val drive24Filter = tree[DRIVE_24 or filter]?.let { if (it.isEmpty()) 0 else DRIVE_24 } ?: 0
        val fuelFilter = tree[FUEL or filter]?.let { if (it.isEmpty()) 0 else FUEL } ?: 0

        return Result(filteredStores = tree[filter] ?: listOf(),
                      activatedFilters = pedestrianFilter or driveAutoFilter or deliveryFilter or drive24Filter or fuelFilter)
    }


    data class Result(val filteredStores: List<StoreLight>,
                      val activatedFilters: Int)
}