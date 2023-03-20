package com.intermarche.moninter.ui.substitution

import android.annotation.SuppressLint
import android.content.Context
import androidx.databinding.Observable
import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.recyclerview.widget.RecyclerView.ItemDecoration
import com.google.android.material.divider.MaterialDividerItemDecoration
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.core.decoratePrice
import com.intermarche.moninter.core.decoratePriceBeforeDiscount
import com.intermarche.moninter.core.toPricePerUnitLabel
import com.intermarche.moninter.core.toVolumeLabel
import com.intermarche.moninter.di.BackgroundDispatcher
import com.intermarche.moninter.domain.cart.CartType.ITM
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.cart.SubstitutionUseCase
import com.intermarche.moninter.domain.cart.isSubstituteAll
import com.intermarche.moninter.domain.cart.substitutables
import com.intermarche.moninter.domain.product.CurrentlyBenefit
import com.intermarche.moninter.domain.product.benefit
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.product.category.ProductCategoryRepository
import com.intermarche.moninter.domain.product.hasUnitDiscount
import com.intermarche.moninter.domain.product.isAvailable
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.shared.viewmodel.ActionViewModel
import com.intermarche.moninter.ui.shared.viewmodel.EmptyStateViewModel
import com.intermarche.moninter.ui.shared.viewmodel.ImportantPictoViewModel
import com.intermarche.moninter.ui.shared.viewmodel.ProductHeaderViewModel
import com.intermarche.moninter.ui.shared.views.benefit.UiBenefit
import com.intermarche.moninter.ui.shared.views.benefit.toUiBenefit
import com.intermarche.moninter.ui.shared.views.product.chooseImportantPictoAsViewModel
import com.intermarche.moninter.ui.shared.views.product.formatOrigin
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import com.intermarche.moninter.utils.android.toCategoryFormat
import com.intermarche.moninter.utils.countryLocale
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.Observables
import io.reactivex.rxkotlin.plusAssign
import java.util.Currency
import java.util.Locale
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber

class SubstitutionViewModel(
    private val resources: AndroidResources,
    private val shoppingCart: ShoppingCart,
    private val productCategoryRepository: ProductCategoryRepository,
    private val substitutionUseCase: SubstitutionUseCase,
    private val locale: Locale = countryLocale,
    @BackgroundDispatcher
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel(), LifecycleObserver {

    private val compositeDisposable = CompositeDisposable()

    // ================================================
    // Exposed data
    // ================================================
    val viewModels = ObservableArrayList<AutobindedViewModel>()
    val emptyStateViewModel = ObservableField<EmptyStateViewModel>()

    private val isSubstituteAll = ObservableBoolean()

    val isLoading = ObservableBoolean(false)

    private val _onSustitutionSyncEnd: MutableLiveData<Boolean> = MutableLiveData()
    val onSustitutionSyncEnd: LiveData<Boolean> = _onSustitutionSyncEnd

    fun observeShoppingCart() {
        clearContent()
        compositeDisposable.clear()
        compositeDisposable += Observables.combineLatest(
            shoppingCart.observeItems(ITM),
            productCategoryRepository.observeUniverses()
        )
            .map { (products, universes) ->
                products to universes
            }
            .subscribeOn(ItmSchedulers.io())
            .subscribe({
                updateContent(it, shoppingCart.isCartSubtitutionAccepted())
            }, ::handleError)
    }

    lateinit var headerViewModel: SubstitutionHeaderViewModel

    private fun updateContent(
        pair: Pair<Collection<Item>, List<ProductCategory>>,
        isCartSubstitutionEnabled: Boolean
    ) {
        clearContent()
        isSubstituteAll.set(pair.first.isSubstituteAll)
        viewModels.addAll(
            computeItemList(
                shoppingCart.getItems().filter { it.product.isAvailable },
                pair.second,
                isCartSubstitutionEnabled
            )
        )
    }

    private fun computeItemList(
        shoppingCart: Collection<Item>,
        universes: List<ProductCategory>,
        isCartSubstitutionEnabled: Boolean
    ): MutableList<AutobindedViewModel> {
        val resultList = mutableListOf<AutobindedViewModel>()
        val cartItems = shoppingCart.filter { it.product.isAvailable }
        cartItems.partition { item -> universes.any { it.id == item.product.universeId } }.run {
            val productsGrouped = first.groupBy { it.product.universeId }
            val productsWithoutUniverses = second
            val substitutableProduct = shoppingCart.substitutables
            headerViewModel = SubstitutionHeaderViewModel(
                isSubstituteAll = isSubstituteAll,
                initialAcceptedSubstationCount = substitutableProduct.filter { it.acceptsSubstitution }.size,
                hasSubstitutableProduct = substitutableProduct.isNotEmpty(),
                resources = resources,
                isCartSubstitutionEnabled = isCartSubstitutionEnabled,
                onSubstituteAllClicked = ::updateSubstitutionAll
            )
            resultList.add(headerViewModel)
            universes.fold(resultList) { acc, universe ->
                // list all products grouped by universe
                acc.apply {
                    productsGrouped[universe.id]?.let {
                        add(
                            ProductHeaderViewModel(
                                resources.getString(
                                    R.string.universe_products_list_header,
                                    universe.name,
                                    it.size
                                )
                            )
                        )
                        addAll(it.toProductViewModel())
                    }
                }
            }.apply {
                with(productsWithoutUniverses.size) {
                    if (this > 0) {
                        add(
                            ProductHeaderViewModel(
                                resources.getString(
                                    R.string.universe_products_list_header_other_categories,
                                    this
                                )
                            )
                        )
                        addAll(productsWithoutUniverses.toProductViewModel())
                    }
                }
            }
            return resultList
        }
    }

    fun saveSubstitutionStatus(tagProductsSubstitution: (Pair<Int, Int>) -> Unit) {
        isLoading.set(true)
        compositeDisposable.clear()

        viewModelScope.launch(backgroundDispatcher) {
            val substitutionStates =
                viewModels.filterIsInstance<SubstitutableProductViewModel>()
                    .filter { it.isSubstitutable }
                    .map { it.cartItem.product to it.isChecked.get() }.toMap()

            substitutionUseCase.updateSubstitutionStatuses(
                headerViewModel.isAuthorisedToReplacedOn.get(),
                substitutionStates
            )

            withContext(Dispatchers.Main) {
                tagProductsSubstitution.invoke(
                    substitutionStates.count { (_, substitutable) -> substitutable }
                        to substitutionStates.size
                )
                _onSustitutionSyncEnd.value = true
            }
        }
    }

    private fun updateSubstitutionAll(acceptsSubstitution: Boolean) {
        if (!acceptsSubstitution) {
            gaEventListener?.sendGaEvent()
        }
        viewModels.filterIsInstance<SubstitutableProductViewModel>().filter { it.isSubstitutable }
            .map {
                it.isChecked.set(acceptsSubstitution)
            }
        headerViewModel.updateProductNumber(
            if (!acceptsSubstitution) 0 else viewModels.filterIsInstance<SubstitutableProductViewModel>()
                .count { it.isSubstitutable }
        )
    }

    private fun List<Item>.toProductViewModel(): List<SubstitutableProductViewModel> {
        return this.map {
            SubstitutableProductViewModel(
                cartItem = it,
                locale = locale,
                currency = currency,
                resources = resources,
                onCheckChange = {
                    val countChecked = viewModels.filterIsInstance<SubstitutableProductViewModel>()
                        .count { it.isSubstitutable && it.isChecked.get() }
                    headerViewModel.updateProductNumber(countChecked)
                }
            )
        }
    }

    private fun handleError(error: Throwable) {
        viewModels.clear()
        Timber.e(error)

        emptyStateViewModel.set(
            EmptyStateViewModel(
                titleRes = error.toCommonErrorStringRes(),
                actions = listOf(
                    ActionViewModel(
                        actionRes = R.string.retry,
                        onClick = { observeShoppingCart() }
                    )
                )
            )
        )
    }

    private fun clearContent() {
        emptyStateViewModel.set(null)
        viewModels.clear()
    }

    fun supplyItemDecoration(context: Context): List<ItemDecoration> {
        return listOf(
            MaterialDividerItemDecoration(
                context,
                MaterialDividerItemDecoration.VERTICAL
            )
        )
    }

    // ================================================
    // Lifecycle
    // ================================================

    override fun onCleared() {
        compositeDisposable.clear()
        super.onCleared()
    }

    var gaEventListener: GaEventListener? = null

    interface GaEventListener {
        fun sendGaEvent()
    }
}

class SubstitutionHeaderViewModel(
    val isSubstituteAll: ObservableBoolean,
    initialAcceptedSubstationCount: Int,
    val hasSubstitutableProduct: Boolean,
    private val resources: AndroidResources,
    private val onSubstituteAllClicked: (Boolean) -> Unit,
    isCartSubstitutionEnabled: Boolean
) : AutobindedViewModel {
    override val layout: Int = R.layout.substitution_header_item
    override val variable: Int = BR.model

    val isAuthorisedToReplacedOn = ObservableBoolean(isCartSubstitutionEnabled)

    init {
        isAuthorisedToReplacedOn.addOnPropertyChangedCallback(object :
                Observable.OnPropertyChangedCallback() {
                override fun onPropertyChanged(sender: Observable?, propertyId: Int) {
                    Timber.e("isAuthorisedToReplacedOn ${isAuthorisedToReplacedOn.get()}")
                    isSubstituteAll.set(isAuthorisedToReplacedOn.get())
                    onCheckAllClicked()
                }
            })
    }

    fun onCheckAllClicked() {
        onSubstituteAllClicked(isSubstituteAll.get())
    }

    val productNumber: ObservableField<String> = ObservableField()

    init {
        updateProductNumber(initialAcceptedSubstationCount)
    }

    fun updateProductNumber(count: Int) {
        when {
            count > 1 -> productNumber.set(
                resources.getString(
                    R.string.substitution_product_number_title,
                    count
                )
            )
            else -> productNumber.set(
                resources.getString(
                    R.string.substitution_product_number_title_singular,
                    count
                )
            )
        }
    }
}

@SuppressLint("CheckResult")
class SubstitutableProductViewModel(
    val cartItem: Item,
    val onCheckChange: () -> Unit,
    locale: Locale,
    currency: Currency,
    resources: AndroidResources,
    override val layout: Int = R.layout.substitution_list_item,
    override val variable: Int = BR.model
) : AutobindedViewModel {

    private val product = cartItem.product

    val origin = product.productOrigin.formatOrigin()

    // ================================================
    // Exposed data
    // ================================================

    val isSubstitutable = product.isSubstitutable
    val description: CharSequence = product.label
    val price: CharSequence = product.decoratePrice(resources, locale)
    val priceOrigin: CharSequence? = if (product.hasUnitDiscount) {
        product.decoratePriceBeforeDiscount(
            locale,
            currency,
            1
        )
    } else null

    val pricePerUnit: CharSequence? = product.toPricePerUnitLabel(locale)
    val benefit: UiBenefit? = when (product.benefit) {
        is CurrentlyBenefit -> null
        else -> product.benefit?.toUiBenefit(resources, locale, currency)
    }
    val hasBenefit: Boolean by lazy { benefit != null }
    val imageUrl: String? = product.imageUrl
    val volume: String? = product.toVolumeLabel()
    val hasVolume: Boolean = !product.toVolumeLabel().isNullOrEmpty()
    val conditioning: CharSequence = product.conditioning ?: ""
    val importantPictoViewModel: ImportantPictoViewModel? =
        product.chooseImportantPictoAsViewModel()

    var isChecked: ObservableBoolean = ObservableBoolean(cartItem.acceptsSubstitution)

    val isCategoryVisible = product.category != null

    fun getProductCategory(context: Context): String {
        return product.category?.toCategoryFormat(context) ?: ""
    }

    fun onProductClick() {
        if (!isSubstitutable) return
        isChecked.set(!isChecked.get())
        onCheckClick()
    }

    fun onCheckClick() {
        onCheckChange()
    }
}

class SubstitutionViewModelFactory(
    private val resources: AndroidResources,
    private val shoppingCart: ShoppingCart,
    private val productCategoryRepository: ProductCategoryRepository,
    private val substitutionUseCase: SubstitutionUseCase
) {
    fun supply() = SubstitutionViewModel(
        resources = resources,
        shoppingCart = shoppingCart,
        productCategoryRepository = productCategoryRepository,
        substitutionUseCase = substitutionUseCase
    )
}
