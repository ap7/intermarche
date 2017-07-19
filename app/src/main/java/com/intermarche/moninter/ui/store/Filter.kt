package com.intermarche.moninter.ui.store

import com.intermarche.moninter.data.store.StoreLight
import java.util.TreeMap


class StoreServiceFilter(private val algorithm: FilterAlgorithm<StoreCellLayout.Model>) {

    fun add(model: StoreCellLayout.Model) {
        algorithm.add(StoreService.from(model.store), model)
    }

    fun find(services: Array<StoreService>) = algorithm.find(services.fold(0) { mask, service -> mask or service.value })


    fun size(service: StoreService) = algorithm.size(service.value)

    enum class StoreService(val value: Int, val code: String?) {
        NONE(0, null),
        DRIVE(1, "D"),
        DRIVE24(2, "D24"),
        DRIVE_PEDESTRIAN(4, "DP"),
        DELIVERY(8, "LAD"),
        FUEL(16, "CARBURANT");

        companion object {
            fun from(store: StoreLight): Int {
                var mask = 0
                mask = mask or if (store.eCommerceServices.delivery) StoreService.DELIVERY.value else 0
                mask = mask or if (store.eCommerceServices.drive) StoreService.DRIVE.value else 0
                mask = mask or if (store.eCommerceServices.drive24) StoreService.DRIVE24.value else 0
                mask = mask or if (store.eCommerceServices.pickup) StoreService.DRIVE_PEDESTRIAN.value else 0
                mask = mask or if (store.services.find { it.serviceCode == StoreService.FUEL.code } != null) StoreService.FUEL.value else 0
                return mask

            }
        }

    }
}

class FilterAlgorithm<T> {

    private lateinit var filters: Set<Int>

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

    fun find(mask: Int): Result {
        val activatedFilters = filters.fold(0) { result, filter ->
            result or (tree[filter or mask]?.let { if (it.isEmpty()) 0 else filter } ?: 0)
        }
        return Result(filteredStores = tree[mask] ?: listOf(),
                      activatedFilters = activatedFilters)
    }

    fun size(filter: Int) = tree[filter]?.size ?: 0

    inner class Result(val filteredStores: List<T>,
                       val activatedFilters: Int)
}