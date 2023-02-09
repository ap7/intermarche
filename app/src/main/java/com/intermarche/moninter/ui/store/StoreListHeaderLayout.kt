package com.intermarche.moninter.ui.store

import android.content.Context
import android.util.AttributeSet
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.utils.databinding.wording
import com.intermarche.moninter.ui.widget.LoadingButton
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.getColorCompat

class StoreListHeaderLayout(context: Context, attrs: AttributeSet? = null) :
    LinearLayout(context, attrs) {

    private val nbResultsTextView by bindView<TextView>(R.id.store_list_header_nb_results)
    private val filterTextView by bindView<TextView>(R.id.store_list_header_filters)
    private val numberFilterTextView by bindView<TextView>(R.id.store_list_header_filtersNumbers)
    private val displayFavoritesButton by bindView<LoadingButton>(R.id.store_list_header_favorites)
    var nbrSelectedFilter: Int = 0

    var onFilterClickListener: OnFilterClickListener? = null
    var onFavoriteClickListener: OnFavoriteClickListener? = null
        set(value) {
            field = value
            displayFavoritesButton.apply {
                visibility = View.VISIBLE
                setOnClickListener {
                    if (!this@StoreListHeaderLayout.favoritesAreDisplayed) {
                        favoriteIsLoading = true
                        setTextColor(context.getColorCompat(R.color.primary))
                        this@StoreListHeaderLayout.favoritesAreDisplayed = true
                        onFavoriteClickListener?.onFavoriteClick(
                            loadingButton = this,
                            loadFavorite = true
                        )
                    } else {
                        this@StoreListHeaderLayout.favoritesAreDisplayed = false
                        setTextColor(context.getColorCompat(R.color.default_text_color))
                        onFavoriteClickListener?.onFavoriteClick(
                            loadingButton = this,
                            loadFavorite = false
                        )
                    }
                }
            }
        }

    var favoriteIsLoading: Boolean = false
        set(value) {
            field = value
            displayFavoritesButton.setLoading(value)
        }

    var favoritesAreDisplayed: Boolean = false
        set(value) {
            field = value
            if (value) {
                displayFavoritesButton.setTextColor(context.getColorCompat(R.color.primary))
            } else {
                displayFavoritesButton.setTextColor(context.getColorCompat(R.color.default_text_color))
            }
        }

    var userIsLoggedIn: Boolean = false
        set(value) {
            field = value
            if (value) displayFavoritesButton.visibility = View.VISIBLE
            else displayFavoritesButton.visibility = View.GONE
        }

    fun bind(resultsCount: Int) {
        nbResultsTextView.wording = context.resources.getQuantityString(
            R.plurals.store_locator_list_header_nb_results,
            resultsCount,
            resultsCount
        )
        if (resultsCount >= 1) {
            filterTextView.apply {
                visibility = View.VISIBLE
                wording = context.resources.getQuantityString(R.plurals.store_locator_filters_nb, 1)
                setOnClickListener { onFilterClickListener?.onFilterClick() }
            }
        }

        if (nbrSelectedFilter == 0) {
            numberFilterTextView.visibility = View.INVISIBLE
        } else {
            numberFilterTextView.visibility = View.VISIBLE
            numberFilterTextView.wording = nbrSelectedFilter.toString()
        }
    }

    interface OnFilterClickListener {
        fun onFilterClick()
    }

    interface OnFavoriteClickListener {
        fun onFavoriteClick(loadingButton: LoadingButton, loadFavorite: Boolean)
    }
}
