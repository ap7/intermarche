package com.intermarche.moninter.ui.prospectus

import android.content.Context
import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.DividerItemDecoration.VERTICAL
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.store.StoreNotSelectedException
import com.intermarche.moninter.domain.store.prospectus.ProspectusFilters
import com.intermarche.moninter.domain.store.prospectus.ProspectusProducts
import com.intermarche.moninter.domain.store.prospectus.ProspectusProviderUseCase
import com.intermarche.moninter.domain.store.prospectus.ProspectusUniverse
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ui.shared.viewmodel.ActionViewModel
import com.intermarche.moninter.ui.shared.viewmodel.EmptyStateViewModel
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import java.util.concurrent.atomic.AtomicReference

class ProspectusProductListViewModel(
    private val prospectusId: Int,
    private val prospectusProviderUseCase: ProspectusProviderUseCase,
    val filtersViewModel: ProspectusProductFiltersViewModel,
    private val userStoresManager: UserStoresManager
) {

    fun getLayoutManager(context: Context) =
        LinearLayoutManager(context, RecyclerView.VERTICAL, false)

    fun getDecorations(context: Context) = listOf(DividerItemDecoration(context, VERTICAL))

    val prospectusSortedItems = ObservableArrayList<AutobindedViewModel>()

    val isLoading = ObservableBoolean(false)

    val emptyState = ObservableField<EmptyStateViewModel>()

    /* *********************************************
     * Lifecycle
     * *********************************************/
    init {
        filtersViewModel.onFiltersChange = ::onFiltersChange
    }

    private val compositeDisposable = CompositeDisposable()

    fun refreshData() {
        loadProductsAndFilters()
    }

    fun manageProductsList(prospectusProducts: ProspectusProducts?) {

        prospectusProducts?.let {
            onResult(it)
        } ?: onError(Throwable("no prospectus products for list"))
    }

    private fun onFiltersChange(brands: Set<String>, universes: Set<ProspectusUniverse>) {
        loadProductsAndFilters(brands, universes)
    }

    fun tearDown() {
        compositeDisposable.clear()
    }

    /* *********************************************
     * Internal
     * *********************************************/
    private val lastProducts = AtomicReference<ProspectusProducts>()

    private fun loadProductsAndFilters(
        brands: Set<String> = emptySet(),
        universes: Set<ProspectusUniverse> = emptySet()
    ) {
        compositeDisposable.clear()
        compositeDisposable += userStoresManager.observeStoreStatus()
            .flatMapSingle { storeStatus ->
                when (storeStatus) {
                    is StorePresent -> prospectusProviderUseCase.getProspectusProductsAndFilters(
                        storeStatus.store.id,
                        prospectusId,
                        universes = universes.map { it.id },
                        brands = brands.toList()
                    )
                    else -> throw StoreNotSelectedException()
                }
            }
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .doOnSubscribe { isLoading.set(true) }
            .subscribe(::onResult, ::onError)
    }

    private fun onResult(prospectusProducts: ProspectusProducts) {
        isLoading.set(false)
        lastProducts.set(prospectusProducts)
        prospectusSortedItems.clear()

        filtersViewModel.filters = ProspectusFilters(
            brands = prospectusProducts.filters
                .filter { it.type == Query.Filter.Type.BRAND }.map { it.name },
            universes = prospectusProducts.filters
                .filter { it.type == Query.Filter.Type.UNIVERSE }
                .map { ProspectusUniverse(id = it.id.toInt(), name = it.name) }
        )

        if (prospectusProducts.products.isEmpty()) {
            emptyState.set(EmptyStateViewModel(titleRes = R.string.prospectus_products_empty))
        } else {
            emptyState.set(null)
            val elementsPerUniverse = prospectusProducts.products.groupBy { it.universeId }
            if (elementsPerUniverse.size == 1) {
                prospectusSortedItems.addAll(
                    elementsPerUniverse.values.first().map { ProspectusProductViewModel(it) }
                )
            } else {
                elementsPerUniverse.values.forEach { universeItems ->
                    prospectusSortedItems.add(
                        ProspectusProductHeaderViewModel(
                            universeItems.first().universe,
                            universeItems.size
                        )
                    )
                    prospectusSortedItems.addAll(universeItems.map { ProspectusProductViewModel(it) })
                }
            }
        }
    }

    private fun onError(throwable: Throwable) {
        isLoading.set(false)
        prospectusSortedItems.clear()
        emptyState.set(
            EmptyStateViewModel(
                titleRes = throwable.toCommonErrorStringRes(false),
                actions = listOf(
                    ActionViewModel(
                        actionRes = R.string.retry,
                        isPrimary = false,
                        onClick = { refreshData() }
                    )
                )
            )
        )
    }
}

class ProspectusProductHeaderViewModel(
    universe: String?,
    count: Int,
    override val layout: Int = R.layout.prospectus_product_header,
    override val variable: Int = BR.model
) : AutobindedViewModel {
    val title: String = universe?.let { "$universe ($count)" } ?: ""
}
