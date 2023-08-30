package com.intermarche.moninter.ui.cart.advertising

import android.graphics.Color.parseColor
import com.intermarche.moninter.core.analytics.TagManager
import com.intermarche.moninter.domain.DisabledException
import com.intermarche.moninter.domain.advertisement.TensionCartUseCase
import com.intermarche.moninter.domain.cart.SynchronizedItems
import com.intermarche.moninter.tools.consent.ConsentManager
import com.intermarche.moninter.tools.consent.Vendors
import com.intermarche.moninter.ui.product.productcell.CellProductCartRendering
import com.intermarche.moninter.ui.product.productcell.ProductCellViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber

class TensionCartViewModel(
    private val tensionCartUseCase: TensionCartUseCase,
    private val viewModelScope: CoroutineScope,
    private val consentManager: ConsentManager,
    private val tagManager: TagManager,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) {
    private val _state = MutableStateFlow<BannerWithProductsUiState?>(null)
    val state: StateFlow<BannerWithProductsUiState?> = _state

    private var listenRefresh: Boolean = true
    private var job: Job? = null

    fun onNewCartsInfo(carts: SynchronizedItems.FilledSynchronizedItems) {
        if (!listenRefresh) return

        val oldJob = job
        job = viewModelScope.launch(backgroundDispatcher) {
            tensionCartUseCase.updateBanner(carts, consentManager.checkVendor(Vendors.LUCKY_CART))
                .onFailure { throwable ->
                    Timber.e(throwable)
                    when {
                        throwable is DisabledException -> {
                            _state.update { null }
                            oldJob?.cancel()
                            job = null
                        }
                        _state.value == null -> {
                            listenRefresh = false
                        }
                        else -> {
                            job = oldJob
                        }
                    }
                }.onSuccess {
                    oldJob?.cancel()
                }.getOrNull()?.collect { banner ->
                    _state.update {
                        BannerWithProductsUiState(
                            backgroundUrl = banner.backgroundUrl,
                            backgroundColor = parseColor(banner.backgroundColor),
                            items = banner.suggestedItems.map {
                                ProductCellViewModel(
                                    product = it.product,
                                    quantity = it.quantityIncrementCount,
                                    isConnected = banner.isUserConnected,
                                    cartRendering = CellProductCartRendering.CART,
                                )
                            },
                        )
                    }
                }
        }
    }

    fun onItemsPrinted() {
        viewModelScope.launch(Dispatchers.IO) {
            tagManager.tagEcommerceLuckyCartProductImpression(
                items = state.value?.items?.map { it.item } ?: emptyList(),
            )
        }
    }
}
