package com.intermarche.moninter.ui.product.universes.view

import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.featureflipping.LocalFeatureFlipping.isUniversesImagesEnabled
import com.intermarche.moninter.ui.product.universes.UiShop
import com.intermarche.moninter.ui.shared.views.ImageOption
import com.intermarche.moninter.ui.shared.views.loadResource
import com.intermarche.moninter.ui.shared.views.loadUrl
import com.intermarche.moninter.ui.shared.widget.ArrayAdapter
import com.intermarche.moninter.ui.shared.widget.Binder
import com.intermarche.moninter.ui.shared.widget.MixedDelegate
import com.intermarche.moninter.ui.shared.widget.MixedDelegate.Item
import com.intermarche.moninter.ui.shared.widget.ViewHolderDelegate
import com.intermarche.moninter.ui.utils.databinding.wording
import com.intermarche.moninter.ui.widget.EmptyRecyclerView
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.hide
import com.intermarche.moninter.utils.inflateStub
import com.intermarche.moninter.utils.removeOnClickListener
import com.intermarche.moninter.utils.show
import com.intermarche.moninter.utils.unsafeLazy

class ProductUniversesViewManager(view: View,
                                  onCategoryClick: (UiCategory) -> Unit,
                                  onPromotionsClick: (UiShop) -> Unit,
                                  private val onChangeStore: () -> Unit) {

    private val listView by unsafeLazy {
        view.findViewById<EmptyRecyclerView>(R.id.universe_list).apply {
            layoutManager = LinearLayoutManager(context)
            adapter = this@ProductUniversesViewManager.adapter
        }
    }
    private val adapter by unsafeLazy {
        ArrayAdapter<Item>(MixedDelegate(
                Binder(R.id.type_universe_regular,
                       R.layout.product_universes_item,
                       { view -> ItemView(view, onCategoryClick) }),
                Binder(R.id.type_universe_promotions,
                       R.layout.product_universes_item,
                       { view -> PromotionItemView(view, onPromotionsClick) })))
    }
    private val loadingView by unsafeLazy { view.findViewById<View>(R.id.universe_loading) }
    private val emptyView by unsafeLazy { view.findViewById<View>(R.id.universe_empty_view) }
    private val noStoreView by unsafeLazy {
        view.inflateStub<ViewGroup>(R.id.universe_not_ecommerce_stub).apply {
            findViewById<Button>(R.id.change_store_action).setOnClickListener { this@ProductUniversesViewManager.onChangeStore() }
        }
    }

    init {
        listView.emptyView = loadingView
    }

    fun setData(items: List<Item>) {
        resetState()
        listView.emptyView = emptyView
        adapter.setItems(items)
    }

    fun setNotECommerce() {
        resetState()
        listView.emptyView = noStoreView
        adapter.setItems(emptyList())
    }

    private fun resetState() {
        loadingView.hide()
        emptyView.hide()
        noStoreView.hide()
    }

    fun setLoading(isLoading: Boolean) {
        if (isLoading)
            loadingView.show()
        else
            loadingView.hide()
    }


    /* ***************** */
    /*      ItemView     */
    /* ***************** */

    class PromotionItemView(override val view: View,
                            private val onClick: (UiShop) -> Unit) : ViewHolderDelegate<UiShop> {
        private val nameView by view.bindView<TextView>(R.id.universe_name)
        private val imageView by view.bindView<ImageView>(R.id.universe_image)

        override fun bindItem(item: UiShop) {
            item.apply {
                nameView.setText(labelResId)
                nameView.setTextColor(ContextCompat.getColor(view.context, R.color.white))
                val context = imageView.context
                if (imageUrl != null && context != null) {
                    Glide.with(context).load(imageUrl).into(imageView)
                            .onLoadFailed(context.getDrawable(R.drawable.bg_universe_placeholder))

                } else {
                    imageView.loadResource(imageResIdPlaceHolder,
                                           ImageOption.placeholder(R.drawable.bg_universe_placeholder))
                }

                view.setOnClickListener { onClick(this) }
            }
        }

        override fun unbindItem() {
            view.removeOnClickListener()
        }
    }

    class ItemView(override val view: View,
                   private val onClick: (UiCategory) -> Unit) : ViewHolderDelegate<UiCategory> {
        private val nameView by view.bindView<TextView>(R.id.universe_name)
        private val imageView by view.bindView<ImageView>(R.id.universe_image)

        override fun bindItem(item: UiCategory) {
            item.apply {
                nameView.wording = name
                imageView.apply {
                    if (isUniversesImagesEnabled()) {
                        imageUrl?.let { url ->
                            loadUrl(imageUrl, ImageOption.error(imageResId
                                                                        ?: R.drawable.bg_universe_placeholder))
                        }
                                ?: this.setImageDrawable(this.context.getDrawable(imageResId))
                    } else {
                        this.setImageDrawable(this.context.getDrawable(imageResId))
                    }
                }
                view.setOnClickListener { onClick(this) }
            }
        }

        override fun unbindItem() {
            view.removeOnClickListener()
        }
    }

}

