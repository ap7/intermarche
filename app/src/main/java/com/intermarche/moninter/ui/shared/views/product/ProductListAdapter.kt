package com.intermarche.moninter.ui.shared.views.product

import android.content.Context
import android.os.CountDownTimer
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.compose.ui.platform.ComposeView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.RetailMediaFromCalled
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.databinding.ContributionTileBlocLayoutBinding
import com.intermarche.moninter.databinding.DiptyqueLayoutBinding
import com.intermarche.moninter.databinding.DiptyqueV2LayoutBinding
import com.intermarche.moninter.databinding.EndcapBlocLayoutBinding
import com.intermarche.moninter.databinding.MarroniersLayoutBinding
import com.intermarche.moninter.databinding.ProductListItemOldBinding
import com.intermarche.moninter.databinding.WineProposalBlocLayoutBinding
import com.intermarche.moninter.domain.advertisement.LuckyCartAd
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.details.FlashSale
import com.intermarche.moninter.domain.product.details.FlashSaleType.PLUSIEURS_JOURS
import com.intermarche.moninter.domain.retailmedia.DisplayFormat
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.LuckyCartBannerCompose
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.favourite.FavouriteProductsViewModel
import com.intermarche.moninter.ui.product.productcell.CellProduct
import com.intermarche.moninter.ui.product.productcell.CellProductActions
import com.intermarche.moninter.ui.product.productcell.CellProductRenderChooser
import com.intermarche.moninter.ui.shared.retailmedia.DiptyqueV1ViewModel
import com.intermarche.moninter.ui.shared.retailmedia.DiptyqueV2ViewModel
import com.intermarche.moninter.ui.shared.retailmedia.DiptyqueViewModel
import com.intermarche.moninter.ui.shared.retailmedia.MarronniersViewModel
import com.intermarche.moninter.ui.shared.viewmodel.ContributionTileViewModel
import com.intermarche.moninter.ui.shared.viewmodel.EndCapViewModel
import com.intermarche.moninter.ui.shared.viewmodel.ProductItemViewModel
import com.intermarche.moninter.ui.shared.viewmodel.WineProposalViewModel
import com.intermarche.moninter.ui.shared.views.DisplayRetailMediaCompose
import com.intermarche.moninter.ui.shared.views.product.BannerConfig.DIPTYQUE_BANNER_POSITION
import com.intermarche.moninter.ui.shared.views.product.BannerConfig.DIPTYQUE_BANNER_SEARCH_POSITION
import com.intermarche.moninter.ui.shared.views.product.BannerConfig.DISPLAY_BANNER_POSITION
import com.intermarche.moninter.ui.shared.views.product.BannerConfig.DISPLAY_BANNER_SEARCH_POSITION
import com.intermarche.moninter.ui.shared.views.product.BannerConfig.MARRONIERS_BANNER_POSITION
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.ui.utils.databinding.GenericAutobindedViewHolder
import com.intermarche.moninter.ui.utils.databinding.wording
import com.intermarche.moninter.utils.toCalendar
import com.intermarche.moninter.utils.toJavaArrayList
import org.threeten.bp.ZonedDateTime
import java.util.Calendar

@Suppress("LongParameterList", "TooManyFunctions")
class ProductListAdapter(
    private val context: Context,
    private val listener: (CellProductActions, CellProductModel) -> Unit,
    private val isUserConnected: Boolean,
    private val tagManager: TagManager,
    private val luckyCartClickListener: LuckyCartClickListener,
    private val isSearch: Boolean = false,
    private val onErrorAction: (Int) -> Unit,
    private val resource: AndroidResources = AndroidResources(context),
) : RecyclerView.Adapter<ViewHolder>() {

    enum class ViewType {
        PRODUCT, LUCKY_CART, ALCOHOL_BANNER, DIPTYQUEV1, DISPLAY,
        LOADER, ERROR, DIPTYQUEV2, MARRONNIERS, SEARCH_ERROR_MESSAGE,
        END_CAP_PRODUCT, CONTRIBUTION_TILE, MATCHA_WINE_PROPOSAL
    }

    private var displayedModels: List<ItemListModels> = emptyList()
    private var toDisplayModels: List<ItemListModels> = emptyList()

    private val countDownTimers = ArrayList<CountDownTimer>()

    // Banner position, unreachable by default.
    private var bannerPosition = 100000

    // Banner display period, unreachable by default.
    private var bannerRepeatAfterPosition = Int.MAX_VALUE

    private var luckyCartBanner: LuckyCartAd? = null
    private var containsAlcohol: Boolean = false

    private var diptyqueViewModel: DiptyqueViewModel? = null
    private var marronierViewModel: MarronniersViewModel? = null
    private var displayFormat: DisplayFormat? = null
    private var productNotFoundViewModel: ProductNotFoundViewModel? = null
    private var endCapViewModel: EndCapViewModel? = null
    private var editorialTiles: List<ContributionTileViewModel> = emptyList()
    private var wineProposalViewModel: WineProposalViewModel? = null

    fun setLuckyCartBanner(banner: LuckyCartAd, position: Int, repeatAfter: Int = Int.MAX_VALUE) {
        bannerPosition = position - 1
        bannerRepeatAfterPosition = repeatAfter
        luckyCartBanner = banner
        regenerateListUiData()
    }

    private fun setupLuckyCartBanners(
        models: List<ItemListModels>,
        map: MutableMap<Int, ItemListModels>,
    ) {
        if (models.none { it is LuckyCartBannerModel }) {
            val luckyCartPositions =
                getLuckyCartPositions(models.size, bannerPosition, bannerRepeatAfterPosition)
            luckyCartPositions.forEachIndexed { indexInPositions, valueOfPostion ->
                map[valueOfPostion + indexInPositions] = LuckyCartBannerModel
            }
        }
    }

    fun <T> addBannersToModules(
        positions: List<Int>,
        originalItems: ArrayList<T>,
        itemCreator: () -> T,
    ): ArrayList<T> {
        positions.forEachIndexed { indexInPositions, valueOfPostion ->
            // When we add a banner it shifts the indexes of the products
            // We need to take it in count when we add multiple banners
            originalItems.add(valueOfPostion + indexInPositions, itemCreator.invoke())
        }
        return originalItems
    }

    fun getLuckyCartPositions(size: Int, startPosition: Int, repeatCycle: Int): List<Int> {
        return mutableListOf<Int>().apply {
            var index = 0
            while (index < size) {
                if (index % repeatCycle == startPosition) {
                    add(index)
                }
                index++
            }
        }
    }

    fun setDiptyque(diptyqueViewModel: DiptyqueViewModel?) {
        this.diptyqueViewModel = diptyqueViewModel
        regenerateListUiData()
    }

    fun setDisplay(displayFormat: DisplayFormat?) {
        this.displayFormat = displayFormat
        regenerateListUiData()
    }

    fun updateMarroniersAds(marronniersViewModel: MarronniersViewModel?) {
        this.marronierViewModel = marronniersViewModel
        regenerateListUiData()
    }

    fun updateEndCapProduct(gondolaViewModel: EndCapViewModel?) {
        this.endCapViewModel = gondolaViewModel
        regenerateListUiData()
    }

    fun updateEditorialTiles(editorialTiles: List<ContributionTileViewModel>) {
        this.editorialTiles = editorialTiles
        regenerateListUiData()
    }

    fun updateWineProposal(wineProposalViewModel: WineProposalViewModel?) {
        this.wineProposalViewModel = wineProposalViewModel
        regenerateListUiData()
    }

    private fun regenerateListUiData() {
        updateData(toDisplayModels.filterIsInstance<CellProductModel>(), containsAlcohol)
    }

    fun updateProductNotFound(productNotFoundViewModel: ProductNotFoundViewModel?) {
        this.productNotFoundViewModel = productNotFoundViewModel
        regenerateListUiData()
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        when (holder) {
            is ProductNotFoundViewHolder -> {
                val productNotFoundViewModel = getItem(position)
                if (productNotFoundViewModel is ProductNotFoundViewModel) {
                    holder.bind(productNotFoundViewModel)
                }
            }
            is LuckyCartViewHolder -> {
                holder.bind(luckyCartBanner)
            }
            is ComposeCellProductViewHolder -> {
                val model = getItem(position)
                if (model is CellProductModel) {
                    holder.bind(productModel = model, isUserConnected)
                }
            }
            is GenericAutobindedViewHolder -> {
                val item = getItem(position)
                if (item is CellProductModel) {
                    holder.data = ProductItemViewModel(
                        cellModel = item,
                        resources = resource,
                        isUserConnected = isUserConnected,
                        listener = object :
                            FavouriteProductsViewModel.ProductRegularListener {
                            override fun onShoppingCartClick(
                                model: CellProductModel,
                                auctionId: String?,
                            ) {
                                listener.invoke(CellProductActions.ADD_CART, model)
                            }

                            override fun onShoppingCartQuantityClick(
                                model: CellProductModel,
                                auctionId: String?,
                            ) {
                                listener.invoke(CellProductActions.ADD_CART_QUANTITY, model)
                            }

                            override fun onAddToFavouriteListClick(product: Product) {
                                listener.invoke(CellProductActions.SHOPPING_LIST, item)
                            }

                            override fun onRecommendationClick(product: Product) {
                                listener.invoke(CellProductActions.ALTERNATIVES, item)
                            }

                            override fun onShowDetails(productItemViewModel: ProductItemViewModel) {
                                listener.invoke(CellProductActions.PRODUCT, item)
                            }
                        },
                    )
                } else {
                    (getItem(position) as? AutobindedViewModel)?.let {
                        holder.data = it
                    }
                }
            }
            is DisplayViewHolder -> {
                holder.bind(displayFormat)
            }
            is ErrorHolder -> {
                val errorModel = getItem(position)
                if (errorModel is ErrorListItem) {
                    holder.setErrorMessage(message = errorModel.errorString)
                }
            }
            else -> Unit
        }
    }

    fun getItems() = displayedModels.toList()

    override fun getItemCount(): Int {
        return displayedModels.size
    }

    @Suppress("LongMethod", "CyclomaticComplexMethod")
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val inflater = LayoutInflater.from(context)
        return when (viewType) {
            ViewType.LUCKY_CART.ordinal -> {
                luckyCartBanner?.let {
                    LuckyCartViewHolder(
                        inflater.inflate(
                            R.layout.compose_view_container,
                            parent,
                            false,
                        ),
                        luckyCartClickListener,
                    )
                } ?: createErrorHolder(inflater = inflater, parent = parent)
            }
            ViewType.PRODUCT.ordinal -> {
                if (CellProductRenderChooser.isProductCellRedesignEnabled) {
                    ComposeCellProductViewHolder(
                        inflater.inflate(
                            R.layout.compose_view_container,
                            parent,
                            false,
                        ),
                        listener,
                    )
                } else {
                    GenericAutobindedViewHolder(
                        ProductListItemOldBinding.inflate(
                            inflater,
                            parent,
                            false,
                        ),
                    )
                }
            }
            ViewType.DIPTYQUEV1.ordinal -> {
                GenericAutobindedViewHolder(DiptyqueLayoutBinding.inflate(inflater, parent, false))
            }
            ViewType.DIPTYQUEV2.ordinal -> {
                GenericAutobindedViewHolder(
                    DiptyqueV2LayoutBinding.inflate(
                        inflater,
                        parent,
                        false,
                    ),
                )
            }

            ViewType.ALCOHOL_BANNER.ordinal -> {
                AlcoholBannerViewHolder(
                    inflater.inflate(
                        R.layout.alcohol_banner_layout,
                        parent,
                        false,
                    ),
                )
            }
            ViewType.DISPLAY.ordinal -> {
                displayFormat?.let {
                    DisplayViewHolder(
                        inflater.inflate(
                            R.layout.compose_view_container,
                            parent,
                            false,
                        ),
                        tagManager,
                        fromCalled = if (isSearch) {
                            RetailMediaFromCalled.SEARCH
                        } else {
                            RetailMediaFromCalled.RAYON
                        },
                    )
                } ?: createErrorHolder(inflater = inflater, parent = parent)
            }
            ViewType.LOADER.ordinal -> {
                LoadingHolder(
                    inflater.inflate(
                        R.layout.view_paging_adapter_default_loading,
                        parent,
                        false,
                    ),
                )
            }
            ViewType.MARRONNIERS.ordinal -> {
                GenericAutobindedViewHolder(
                    MarroniersLayoutBinding.inflate(inflater, parent, false),
                )
            }
            ViewType.SEARCH_ERROR_MESSAGE.ordinal -> {
                ProductNotFoundViewHolder(
                    inflater.inflate(
                        R.layout.product_not_found_layout,
                        parent,
                        false,
                    ),
                )
            }
            ViewType.END_CAP_PRODUCT.ordinal -> {
                GenericAutobindedViewHolder(
                    EndcapBlocLayoutBinding.inflate(inflater, parent, false),
                )
            }
            ViewType.CONTRIBUTION_TILE.ordinal -> {
                GenericAutobindedViewHolder(
                    ContributionTileBlocLayoutBinding.inflate(inflater, parent, false),
                )
            }
            ViewType.MATCHA_WINE_PROPOSAL.ordinal -> {
                GenericAutobindedViewHolder(
                    WineProposalBlocLayoutBinding.inflate(inflater, parent, false),
                )
            }
            else -> {
                createErrorHolder(inflater = inflater, parent = parent)
            }
        }
    }

    @Suppress("CyclomaticComplexMethod")
    override fun getItemViewType(position: Int): Int {
        return when (getItem(position)) {
            is CellProductModel -> ViewType.PRODUCT.ordinal
            is LuckyCartBannerModel -> ViewType.LUCKY_CART.ordinal
            is AlcoholBannerModel -> ViewType.ALCOHOL_BANNER.ordinal
            is DiptyqueV1ViewModel -> ViewType.DIPTYQUEV1.ordinal
            is DiptyqueV2ViewModel -> ViewType.DIPTYQUEV2.ordinal
            is DisplayViewModel -> ViewType.DISPLAY.ordinal
            is MarronniersViewModel -> ViewType.MARRONNIERS.ordinal
            is LoaderListItem -> ViewType.LOADER.ordinal
            is ErrorListItem -> ViewType.ERROR.ordinal
            is ProductNotFoundViewModel -> ViewType.SEARCH_ERROR_MESSAGE.ordinal
            is EndCapViewModel -> ViewType.END_CAP_PRODUCT.ordinal
            is ContributionTileViewModel -> ViewType.CONTRIBUTION_TILE.ordinal
            is WineProposalViewModel -> ViewType.MATCHA_WINE_PROPOSAL.ordinal
            else -> -1
        }
    }

    private fun getItem(position: Int): ItemListModels {
        return displayedModels[position]
    }

    @SuppressWarnings("CyclomaticComplexMethod", "LongMethod")
    fun updateData(
        models: List<CellProductModel>,
        containsAlcohol: Boolean = false,
        forceUpdate: Boolean = false,
    ) {
        val updatedModels: ArrayList<ItemListModels> = models.toJavaArrayList()
        this.containsAlcohol = containsAlcohol

// order is important
        val dynamicPositionItems: MutableMap<Int, ItemListModels> = mutableMapOf()
        displayFormat?.let {
            dynamicPositionItems[if (isSearch) DISPLAY_BANNER_SEARCH_POSITION - 1 else DISPLAY_BANNER_POSITION - 1] =
                DisplayViewModel(it)
        }
        diptyqueViewModel?.let {
            val dyptiqueCalculatedPosition = (
                if (isSearch) {
                    DIPTYQUE_BANNER_SEARCH_POSITION
                } else {
                    DIPTYQUE_BANNER_POSITION
                }
                ) - 1
            dynamicPositionItems[dyptiqueCalculatedPosition] = it
        }

        val editorialTilesShiftPosition =
            dynamicPositionItems.size + if (luckyCartBanner != null) 1 else 0

        editorialTiles.firstOrNull()?.let {
            if (models.size >= FIRST_EDITORIAL_TILE_POSITION) {
                dynamicPositionItems[FIRST_EDITORIAL_TILE_POSITION + editorialTilesShiftPosition] =
                    it
            }
        }
        editorialTiles.getOrNull(1)?.let {
            if (models.size >= SECOND_EDITORIAL_TILE_POSITION) {
                dynamicPositionItems[SECOND_EDITORIAL_TILE_POSITION + editorialTilesShiftPosition] =
                    it
            }
        }

        marronierViewModel?.let {
            dynamicPositionItems[MARRONIERS_BANNER_POSITION - 1] = it
        }

        luckyCartBanner?.let {
            setupLuckyCartBanners(updatedModels, dynamicPositionItems)
        }

        if (containsAlcohol) {
            var alcoholBannerPositions = getAlcoholBannerPositions(updatedModels.size) - 1
            while (dynamicPositionItems.containsKey(alcoholBannerPositions)) {
                alcoholBannerPositions++
            }
            dynamicPositionItems[alcoholBannerPositions] =
                AlcoholBannerModel
        }

        dynamicPositionItems.keys.sorted().forEach {
            val itemListModel = dynamicPositionItems[it]
            if (models.size > it + 1 && itemListModel != null) {
                updatedModels.add(it, itemListModel)
            }
        }

        productNotFoundViewModel?.let {
            updatedModels.add(0, it)
        }

        endCapViewModel?.let {
            updatedModels.add(0, it)
        }
        wineProposalViewModel?.let {
            updatedModels.add(0, it)
        }

        toDisplayModels = updatedModels
        if (forceUpdate) {
            notifyDataSetChanged()
        } else {
            DiffUtil.calculateDiff(
                DiffUtilCallBack(
                    newItems = toDisplayModels,
                    oldItems = displayedModels,
                ),
            )
                .dispatchUpdatesTo(this)
        }
        displayedModels = toDisplayModels
    }

    fun getAlcoholBannerPositions(size: Int): Int {
        return if (size > 6) 6 else size
    }

    fun clear() {
        displayedModels.filterIsInstance<AutobindedViewModel>().forEach {
            it.onCleared()
        }
        toDisplayModels.filterIsInstance<AutobindedViewModel>().forEach {
            it.onCleared()
        }
        updateData(listOf())
        clearTimers()
    }

    fun clearTimers() {
        countDownTimers.forEach {
            it.cancel()
        }
        countDownTimers.clear()
    }

    fun setLoader(loading: Boolean, recyclerView: RecyclerView) {
        val models = toDisplayModels.toMutableList()
        models.removeAll { it is LoaderListItem }
        if (loading) {
            models.add(LoaderListItem)
        }

        toDisplayModels = models
        recyclerView.post {
            DiffUtil.calculateDiff(
                DiffUtilCallBack(
                    newItems = toDisplayModels,
                    oldItems = displayedModels,
                ),
            )
                .dispatchUpdatesTo(this)
            displayedModels = toDisplayModels
        }
    }

    fun setError(error: String?, recyclerView: RecyclerView) {
        val models = toDisplayModels.toMutableList()
        models.removeAll { it is ErrorListItem }
        if (error != null) {
            models.add(ErrorListItem(errorString = error))
        }
        toDisplayModels = models
        recyclerView.post {
            DiffUtil.calculateDiff(
                DiffUtilCallBack(
                    newItems = toDisplayModels,
                    oldItems = displayedModels,
                ),
            )
                .dispatchUpdatesTo(this)
            displayedModels = toDisplayModels
        }
    }

    private fun createErrorHolder(
        inflater: LayoutInflater,
        parent: ViewGroup,
    ): RecyclerView.ViewHolder {
        return ErrorHolder(
            itemView = inflater.inflate(
                R.layout.view_paging_adapter_error_message,
                parent,
                false,
            ),
            onRetry = {
                onErrorAction(it.absoluteAdapterPosition)
            },
        )
    }

    /* ******************** */
    /*  ItemCallBacks */
    /* ******************** */

    fun interface LuckyCartClickListener {
        fun onAdClicked(luckyCartAd: LuckyCartAd)
    }

    /* ***************** */
    /*     ViewHolder    */
    /* ***************** */

    class AlcoholBannerViewHolder(val view: View) : ViewHolder(view)
    class ErrorHolder(itemView: View, onRetry: (ErrorHolder) -> Unit) :
        RecyclerView.ViewHolder(itemView) {

        private val errorTextView: TextView = itemView.findViewById(R.id.error_message)
        private val retryButton: Button = itemView.findViewById(R.id.retry_button)

        init {
            retryButton.setOnClickListener {
                onRetry(this)
            }
        }

        fun setErrorMessage(message: CharSequence?) {
            errorTextView.wording = message
        }
    }

    class DisplayViewHolder(
        val view: View,
        val tagManager: TagManager,
        val fromCalled: RetailMediaFromCalled,
    ) : ViewHolder(view) {
        fun bind(displayFormat: DisplayFormat?) {
            (view as? ComposeView)?.setContent {
                DisplayRetailMediaCompose(
                    displayFormat = displayFormat,
                    tagManager = tagManager,
                    fromCalled = fromCalled,
                )
            }
        }
    }

    class ComposeCellProductViewHolder(
        val view: View,
        private val listener: (CellProductActions, CellProductModel) -> Unit,
    ) : ViewHolder(view) {
        fun bind(productModel: CellProductModel, isUserConnected: Boolean) {
            (view as? ComposeView)?.setContent {
                MonInterTheme {
                    CellProduct(productModel, isUserConnected, listener)
                }
            }
        }
    }

    class LuckyCartViewHolder(
        val view: View,
        private val luckyCartClickListener: LuckyCartClickListener,
    ) : ViewHolder(view) {
        fun bind(luckyCartAd: LuckyCartAd?) {
            (view as? ComposeView)?.setContent {
                LuckyCartBannerCompose(
                    luckyCartAd = luckyCartAd,
                    inList = true,
                    onLuckyCartAdCLick = {
                        luckyCartClickListener.onAdClicked(it)
                    },
                )
            }
        }
    }

    class ProductNotFoundViewHolder(
        view: View,
    ) : ViewHolder(view) {
        private val searchErrorMessageTextView: TextView =
            view.findViewById(R.id.search_error_message)

        fun bind(model: ProductNotFoundViewModel) {
            searchErrorMessageTextView.text = searchErrorMessageTextView.resources.getString(
                R.string.product_not_found_desc,
                model.fullStoreName,
            )
        }
    }

    class LoadingHolder(itemView: View) : RecyclerView.ViewHolder(itemView)

    /* ***************** */
    /*      DiffUtil      */
    /* ***************** */
    class DiffUtilCallBack(
        private val oldItems: List<ItemListModels>,
        private val newItems: List<ItemListModels>,
    ) : DiffUtil.Callback() {
        override fun getOldListSize(): Int {
            return oldItems.size
        }

        override fun getNewListSize(): Int {
            return newItems.size
        }

        override fun areItemsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
            val oldItem = oldItems[oldItemPosition]
            val newItem = newItems[newItemPosition]
            return if (newItem is CellProductModel && oldItem is CellProductModel) {
                newItem.product.itemId == oldItem.product.itemId
            } else {
                oldItem == newItem
            }
        }

        override fun areContentsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
            val oldItem = oldItems[oldItemPosition]
            val newItem = newItems[newItemPosition]
            return if (newItem is CellProductModel && oldItem is CellProductModel) {
                newItem.quantity == oldItem.quantity && oldItem.product == newItem.product
            } else {
                oldItem == newItem
            }
        }
    }

    companion object {
        const val FIRST_EDITORIAL_TILE_POSITION = 9
        const val SECOND_EDITORIAL_TILE_POSITION = 34

        fun bindFlashSale(
            hide: () -> Unit,
            show: () -> Unit,
            update: () -> Unit,
            onFinished: () -> Unit,
            expirationDate: ZonedDateTime?,
            flashSale: FlashSale,
        ): CountDownTimer? {
            val endFlashSale = flashSale.endCalendar?.toCalendar()
            val now = Calendar.getInstance()
            return if (flashSale.isValid(expirationDate)) {
                val endDateInMillis =
                    if (flashSale.type == PLUSIEURS_JOURS) {
                        expirationDate?.toCalendar()?.timeInMillis
                    } else {
                        endFlashSale?.timeInMillis
                    }
                if (endDateInMillis == null) {
                    hide.invoke()
                    null
                } else {
                    show.invoke()
                    object : CountDownTimer(endDateInMillis - now.timeInMillis, 1000) {

                        override fun onFinish() {
                            onFinished.invoke()
                        }

                        override fun onTick(millisUntilFinished: Long) {
                            update.invoke()
                        }
                    }.start()
                }
            } else {
                hide.invoke()
                null
            }
        }
    }
}
