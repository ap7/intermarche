package com.intermarche.moninter.ui.home.view

import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.shop.HomeShop
import com.intermarche.moninter.domain.store.shop.HomeShops
import com.intermarche.moninter.ui.shared.views.loadUrl
import com.intermarche.moninter.utils.addView
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.removeOnClickListener
import com.intermarche.moninter.utils.show

class ShopsViewManager(private val view: View,
                       private val onShopSelected: (HomeShop) -> Unit,
                       private val onRetrySelected: () -> Unit,
                       private val onRetryFailed: () -> Unit) {

    private val listContainer by view.bindView<ViewGroup>(R.id.home_shop_list_container)
    private val listView by view.bindView<ViewGroup>(R.id.home_shop_list)
    private val shopPromotion by view.bindView<ImageView>(R.id.home_shop_promotion)
    private val errorImageView by view.bindView<View>(R.id.home_shops_error_image)
    private val errorTextView by view.bindView<View>(R.id.home_shops_error_text)
    private val errorRetryView by view.bindView<View>(R.id.home_shops_error_retry)
    private val loadingView by view.bindView<View>(R.id.home_shops_loading)
    private val allViews by lazy { listOf(listContainer, errorImageView, errorTextView, errorRetryView, loadingView) }


    fun bindShops(homeShops: HomeShops) {
        reset()
        val promotionShop = homeShops.promotionShop

        if (promotionShop == null && homeShops.regularShops.isEmpty()) {
            view.go(animated = true)
            return
        }

        view.show(animated = true)

        if (promotionShop != null) {
            if (homeShops.failedToRefresh) onRetryFailed()
            shopPromotion.setOnClickListener { onShopSelected(promotionShop) }
            shopPromotion.show(animated = true)
        } else {
            shopPromotion.go(animated = true)
        }

        if (homeShops.regularShops.isEmpty()) {
            listContainer.go(animated = true)
        } else {
            listContainer.show(animated = true)
            // Fill views
            homeShops.regularShops.fold(listView.apply { removeAllViews() }) { acc, homeShop ->
                acc.apply {
                    addView(R.layout.home_shop_list_item).also { view -> ShopViewManager(view, homeShop, onShopSelected) }
                }
            }
        }
    }

    fun onLoading() {
        reset()
        loadingView.show()
    }

    fun onError() {
        reset()
        view.apply {
            setOnClickListener { onRetrySelected() }
            isClickable = true
            isFocusable = true
        }
        errorImageView.show()
        errorTextView.show()
        errorRetryView.show()
    }

    private fun reset() {
        allViews.forEach { it.go() }
        view.apply {
            removeOnClickListener()
            isClickable = false
            isFocusable = false
        }
    }
}

private class ShopViewManager(view: View,
                              homeShop: HomeShop,
                              onShopSelected: (HomeShop) -> Unit) {

    private val imageView by view.bindView<ImageView>(R.id.home_shop_image)
    private val titleView by view.bindView<TextView>(R.id.home_shop_title)

    init {
        imageView.loadUrl(homeShop.images.mainImageUrl)
        titleView.text = homeShop.title
        view.setOnClickListener { onShopSelected(homeShop) }
    }
}


