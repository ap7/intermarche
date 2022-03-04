package com.intermarche.moninter.ui.shared.retailmedia

import android.view.View
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.cart.CartType
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.retailmedia.RetailMediaAdFormat
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ui.favourite.FavouriteProductsViewModel
import com.intermarche.moninter.ui.shared.views.product.RetailFormatInteractionListener
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.ui.utils.toColor
import io.reactivex.Observable
import io.reactivex.disposables.CompositeDisposable

@Suppress("LongParameterList")
abstract class RetailFormatViewModel(
    val retailMediaAdFormat: RetailMediaAdFormat,
    val shoppingCart: ShoppingCart,
    val onlinePreferences: OnlinePreferences,
    var retailFormatInteractionListener: RetailFormatInteractionListener?,
    val tagManager: TagManager,
    var productListener: FavouriteProductsViewModel.ProductRegularListener?,
    val fromCalled: TagManager.RetailMediaFromCalled
) : AutobindedViewModel {
    val compositeDisposable = CompositeDisposable()
    val bannerBackground = retailMediaAdFormat.retailMediaAd.bannerImageUrl
    val brandImageUrl = retailMediaAdFormat.retailMediaAd.brandImageUrl
    val redirectionText = retailMediaAdFormat.retailMediaAd.retailMediaPlacement.callToAction?.text
    val redirectionTextColor =
        retailMediaAdFormat.retailMediaAd.retailMediaPlacement.callToAction?.textColor.toColor(
            android.graphics.Color.WHITE
        )
    val redirectionBackground =
        retailMediaAdFormat.retailMediaAd.retailMediaPlacement.callToAction?.backgroundColor.toColor()

    fun onRedirectionClicked(view: View) {
        retailMediaAdFormat.retailMediaAd.retailMediaPlacement.callToAction?.shopId?.let {
            tagManager.sendRetailMediaClick(
                view.context,
                retailMediaAdFormat.retailMediaAd,
                from = fromCalled
            )
            retailFormatInteractionListener?.onRedirectionClicked(it)
        }
    }

    fun mapWithSoppingCartAndAccount(): Observable<Pair<Collection<ShoppingCart.Item>, Boolean>> {
        return Observable.combineLatest(
            shoppingCart.observeItems(CartType.ALL).distinctUntilChanged(),
            onlinePreferences.observeAccount().map { it.isPresent }.distinctUntilChanged()
        ) { items, isUserConnect ->
            Pair(items, isUserConnect)
        }.subscribeOn(ItmSchedulers.io())
    }

    fun dispose() {
        retailFormatInteractionListener = null
        productListener = null
        compositeDisposable.clear()
    }
}
