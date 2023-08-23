package com.intermarche.moninter.ui.product.details

import android.content.Context
import android.graphics.Rect
import android.view.View
import androidx.annotation.LayoutRes
import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.domain.DynamicPositionsRepository
import com.intermarche.moninter.domain.cart.CartType
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.getIdProduct
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.favourite.FavouriteProductsViewModel.ProductRegularListener
import com.intermarche.moninter.ui.product.productcell.CellProductRenderChooser
import com.intermarche.moninter.ui.shared.viewmodel.ProductItemViewModel
import com.intermarche.moninter.ui.shared.views.product.toCellModel
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.utils.countryLocale
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import kotlin.properties.Delegates

@Suppress("LongParameterList")
class AlternativeViewModel(
    private val alternativeProductsList: List<Product>,
    private val shoppingCart: ShoppingCart,
    private val resources: AndroidResources,
    dynamicPositionsRepository: DynamicPositionsRepository,
    private var onIncentiveBlockSmartConsoClicked: (() -> Unit)?,
    private val onSwipeItems: () -> Unit,
    val showIncentiveBlock: Boolean,
    private val productListener: ProductRegularListener,
    private val isUserConnected: Boolean,
    val tagManager: TagManager,
) {

    val compositeDisposable = CompositeDisposable()
    var visible: ObservableBoolean = ObservableBoolean(false)

    val items: ObservableArrayList<AutobindedViewModel> = ObservableArrayList()
    private var incentiveBlockPosition by Delegates.notNull<Int>()
    private val isProductCellRedesignEnabled = CellProductRenderChooser.isProductCellRedesignEnabled

    @LayoutRes
    private val productCellLayout: Int =
        if (CellProductRenderChooser.isProductCellRedesignEnabled) {
            R.layout.compose_view_alternative_cell_product_binded
        } else {
            R.layout.product_list_item_old
        }

    fun getAvailableLayoutManager(context: Context) =
        LinearLayoutManager(context, RecyclerView.HORIZONTAL, false)

    fun getItemDecoration(): List<RecyclerView.ItemDecoration> {
        return listOf<RecyclerView.ItemDecoration>(
            object : RecyclerView.ItemDecoration() {
                override fun getItemOffsets(
                    outRect: Rect,
                    view: View,
                    parent: RecyclerView,
                    state: RecyclerView.State,
                ) {
                    if (!isProductCellRedesignEnabled) {
                        with(outRect) {
                            val space =
                                parent.context.resources.getDimensionPixelSize(
                                    R.dimen.labels_innit_margin,
                                )
                            val position = parent.getChildAdapterPosition(view)
                            val lastPosition = (parent.adapter?.itemCount ?: 0) - 1
                            left = if (position == 0) space else space / 2
                            right = if (position == lastPosition) space else space / 2
                            top = 0
                            bottom = 0
                        }
                    }
                }
            },
        )
    }

    val onScrollListener = ObservableField<RecyclerView.OnScrollListener>().apply {
        this.set(object : RecyclerView.OnScrollListener() {

            override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                super.onScrollStateChanged(recyclerView, newState)
                var isScrollStarted = false
                if (newState == RecyclerView.SCROLL_STATE_DRAGGING) isScrollStarted = true
                if (isScrollStarted && newState == RecyclerView.SCROLL_STATE_IDLE) {
                    onSwipeItems.invoke()
                }
            }
        })
    }

    init {
        observeShoppingCartChange()
        compositeDisposable += dynamicPositionsRepository.getSmartConsoIncentiveBlockPortion()
            .map {
                incentiveBlockPosition = it
            }
            .subscribe({
                buildItems()
            }, {
                buildItems()
            })
    }

    private fun observeShoppingCartChange() {
        compositeDisposable.add(
            shoppingCart.observeChanges(CartType.ITM)
                .distinctUntilChanged()
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe({
                    buildItems()
                }, {
                }),
        )
    }

    private fun buildItems() {
        val newItems: MutableList<AutobindedViewModel> = mutableListOf()
        newItems.addAll(
            generateProductItemViewModels(),
        )
        if (showIncentiveBlock) {
            newItems.add(
                if (alternativeProductsList.isNotEmpty()) incentiveBlockPosition else 0,
                IncentiveBlockSmartConso(onIncentiveBlockSmartConsoClicked, tagManager = tagManager),
            )
        }
        if (items.isNotEmpty()) items.clear()
        items.addAll(newItems)
        if (!visible.get() && items.isNotEmpty()) visible.set(true)
    }

    private fun generateProductItemViewModels() = alternativeProductsList.map {
        if (isProductCellRedesignEnabled) {
            ProductItemViewModel(
                cellModel = it.toCellModel(
                    shoppingCart[it.getIdProduct()],
                    countryLocale,
                    resources,
                ),
                resources = resources,
                listener = productListener,
                isUserConnected = isUserConnected,
                isInSlider = true,
                layout = productCellLayout,
            )
        } else {
            ProductItemViewModel(
                it.toCellModel(shoppingCart[it.getIdProduct()], countryLocale, resources),
                resources = resources,
                listener = productListener,
                isUserConnected = isUserConnected,
                layout = R.layout.alternative_product_item_old,
            )
        }
    }

    fun dispose() {
        compositeDisposable.clear()
        onIncentiveBlockSmartConsoClicked = null
    }
}

class IncentiveBlockSmartConso(
    val onIncentiveBlockSmartConsoClicked: (() -> Unit)?,
    override val layout: Int = R.layout.incentive_item_smart_conso_layout,
    override val variable: Int = BR.model,
    val tagManager: TagManager,
) : AutobindedViewModel {

    fun onIncentiveButtonClick(view: View) {
        view?.context?.let {
            tagManager.tagEvent(
                it.getString(R.string.interaction_more_info_innit),
                it.getString(R.string.interaction_score_innit_perso_score_product_detail_suggestion),
            )
        }
        onIncentiveBlockSmartConsoClicked?.invoke()
    }

    override fun isSameItem(other: AutobindedViewModel?): Boolean =
        other is IncentiveBlockSmartConso

    override fun equals(other: Any?): Boolean =
        this === other || (other is IncentiveBlockSmartConso && layout == other.layout)

    override fun hashCode(): Int {
        return layout
    }
}
