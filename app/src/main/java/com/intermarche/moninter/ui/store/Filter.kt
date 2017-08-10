package com.intermarche.moninter.ui.store

import com.intermarche.moninter.data.store.StoreLight
import java.util.TreeMap


class StoreServiceFilter(private val algorithm: FilterAlgorithm<StoreCellLayout.Model>) {

    fun add(model: StoreCellLayout.Model) {
        algorithm.add(StoreService.from(model.store), model)
    }

    fun find(services: List<StoreService>): Result {
        val filterMask = services.fold(0) { mask, service -> mask or service.value }
        val stores = algorithm.find(filterMask)
        val activatedFilters = StoreService.values().fold(0) { mask, service ->
            mask or if (algorithm.contains(filterMask or service.value)) service.value else 0
        }
        return Result(stores, activatedFilters)
    }


    fun size(service: StoreService) = algorithm.size(service.value)

    enum class StoreService(val value: Int, val code: String?) {
        NONE(0, null),
        DRIVE(1, "D"),
        DRIVE24(2, "D24"),
        DRIVE_PEDESTRIAN(4, "DP"),
        DELIVERY(8, "LAD"),
        FUEL(16, "FUE");

        fun isAvailable(mask: Int): Boolean = value and mask == value

        companion object {
            fun from(store: StoreLight): Int {
                var mask = 0
                store.eCommerceServices?.let {
                    mask = mask or if (it.delivery) StoreService.DELIVERY.value else 0
                    mask = mask or if (it.drive) StoreService.DRIVE.value else 0
                    mask = mask or if (it.drive24) StoreService.DRIVE24.value else 0
                    mask = mask or if (it.pickup) StoreService.DRIVE_PEDESTRIAN.value else 0
                }
                store.services?.let {
                    mask = mask or if (it.find { it.serviceCode == StoreService.FUEL.code } != null) StoreService.FUEL.value else 0
                }
                return mask

            }
        }
    }

    class Result(val filteredStores: List<StoreCellLayout.Model>,
                 val activatedFilters: Int)
}

class FilterAlgorithm<T> {

    private val tree = TreeMap<Int, MutableList<T>>()

    fun add(filter: Int, data: T) {
        (0..filter).fold(tree) { tree, mask ->
            tree.apply {
                if (mask == 0 || filter and mask == mask) {
                    tree[mask] = (tree[mask] ?: mutableListOf<T>()).apply { add(data) }
                }
            }
        }
    }

    fun contains(mask: Int) = tree.contains(mask)

    fun find(mask: Int): List<T> = tree[mask] ?: listOf()

    fun size(filter: Int) = tree[filter]?.size ?: 0

}