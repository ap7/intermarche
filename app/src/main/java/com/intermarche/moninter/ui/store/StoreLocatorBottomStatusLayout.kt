package com.intermarche.moninter.ui.store

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.content.Context
import android.util.AttributeSet
import android.view.View
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.store.StoreListHeaderLayout.OnFavoriteClickListener
import com.intermarche.moninter.ui.store.StoreListHeaderLayout.OnFilterClickListener
import com.intermarche.moninter.utils.bindView

class StoreLocatorBottomStatusLayout(context: Context, attrs: AttributeSet? = null) : LinearLayout(context, attrs) {

    private val progressbar by bindView<ProgressBar>(R.id.store_locator_bottom_progressbar)
    private val storeHeaderBottom by bindView<StoreListHeaderLayout>(R.id.store_locator_bottom_status)
    private val loadingView by bindView<TextView>(R.id.store_locator_bottom_loading_text)

    private var isShowing = true

    var onFilterClickListener: OnFilterClickListener?
        get() = storeHeaderBottom.onFilterClickListener
        set(value) {
            storeHeaderBottom.onFilterClickListener = value
        }

    var onFavoriteClickListener: OnFavoriteClickListener?
        get() = storeHeaderBottom.onFavoriteClickListener
        set(value) {
            storeHeaderBottom.onFavoriteClickListener = value
        }

    fun setFavoriteIsLoading(isLoading: Boolean) {
        storeHeaderBottom.favoriteIsLoading = isLoading
    }

    fun setFavoritesAreDisplayed(isDisplayed: Boolean) {
        storeHeaderBottom.favoritesAreDisplayed = isDisplayed
    }

    fun setUserLoggedOn(isLoggedIn: Boolean) {
        storeHeaderBottom.userIsLoggedIn = isLoggedIn
    }


    var isLoading: Boolean = false
        set(value) {
            field = value
            if (value) {
                storeHeaderBottom.visibility = View.GONE
                loadingView.visibility = View.VISIBLE
                progressbar.visibility = View.VISIBLE
            } else {
                storeHeaderBottom.visibility = View.VISIBLE
                loadingView.visibility = View.GONE
                progressbar.visibility = View.GONE
            }
        }


    fun bind(storeCount: Int) {
        storeHeaderBottom.bind(storeCount)
    }

    fun show(duration: Long) {
        visibility = View.VISIBLE
        if (!isShowing) {
            animate()
                    .translationY(0f)
                    .setDuration(duration)
                    .setListener(object : AnimatorListenerAdapter() {
                        override fun onAnimationStart(animation: Animator?) {
                            isShowing = true
                            visibility = View.VISIBLE
                        }
                    })
                    .start()
        }
    }

    fun hide(duration: Long) {
        if (isShowing) {
            animate()
                    .translationY(height.toFloat())
                    .setDuration(duration)
                    .setListener(object : AnimatorListenerAdapter() {
                        override fun onAnimationStart(animation: Animator?) {
                            isShowing = false
                        }

                        override fun onAnimationEnd(animation: Animator?) {
                            visibility = GONE
                        }
                    })
                    .start()
        }

    }
}