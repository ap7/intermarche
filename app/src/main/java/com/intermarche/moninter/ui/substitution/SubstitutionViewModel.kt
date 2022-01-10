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
import androidx.recyclerview.widget.DividerItemDecoration
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.core.decorateLabel
import com.intermarche.moninter.core.decoratePrice
import com.intermarche.moninter.core.decoratePriceBeforeDiscount
import com.intermarche.moninter.core.toPricePerUnitLabel
import com.intermarche.moninter.core.toVolumeLabel
import com.intermarche.moninter.domain.cart.CartType.ITM
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.cart.isSubstituteAll
import com.intermarche.moninter.domain.cart.substitutables
import com.intermarche.moninter.domain.product.benefit
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.product.category.ProductCategoryRepository
import com.intermarche.moninter.domain.product.getIdProduct
import com.intermarche.moninter.domain.product.hasUnitDiscount
import com.intermarche.moninter.domain.product.isAvailable
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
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
import com.intermarche.moninter.utils.safeGet
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.Observables
import io.reactivex.rxkotlin.plusAssign
import java.util.Currency
import java.util.Locale
import timber.log.Timber

class SubstitutionViewModel(
    private val resources: AndroidResources,
    private val shoppingCart: ShoppingCart,
    private val productCategoryRepository: ProductCategoryRepository,
    private val locale: Locale = countryLocale
) : ViewModel(), LifecycleObserver {

    private val compositeDisposable = CompositeDisposable()

    // ================================================
    // Exposed data
    // ================================================
    val viewModels = ObservableArrayList<AutobindedViewModel>()
    val emptyStateViewModel = ObservableField<EmptyStateViewModel>()

    private val isSubstituteAll = ObservableBoolean()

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
                updateContent(it, shoppingCart.isCartSubtitutionAccepted().safeGet() ?: true)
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
                                    R.string.universe_products_list_header, universe.name,
                                    it.size
                                )
                            )
                        )
                        addAll(it.toProductViewModel(headerViewModel.isAuthorisedToReplacedOn))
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
                        addAll(productsWithoutUniverses.toProductViewModel(headerViewModel.isAuthorisedToReplacedOn))
                    }
                }
            }
            return resultList
        }
    }

    fun saveSubstitutionStatus(tagProductsSubstitution: ((Pair<Int, Int>) -> Unit)) {
        val lastStatusOfCartSubstitution = shoppingCart.isCartSubtitutionAccepted().safeGet()
            ?: true
        val newStatusOfCartSubstitution = headerViewModel.isAuthorisedToReplacedOn.get()

        if (lastStatusOfCartSubstitution == newStatusOfCartSubstitution) {

            if (lastStatusOfCartSubstitution) {
                syncProductsSubstition(tagProductsSubstitution)
            } else {
                _onSustitutionSyncEnd.value = true
            }
        } else {
            if (newStatusOfCartSubstitution) {
                shoppingCart.updateCartSubstitution(newStatusOfCartSubstitution, false)
                syncProductsSubstition(tagProductsSubstitution)
            } else {
                shoppingCart.updateCartSubstitution(newStatusOfCartSubstitution, true)
                _onSustitutionSyncEnd.value = true
            }
        }
    }

    private fun syncProductsSubstition(tagProductsSubstitution: ((Pair<Int, Int>) -> Unit)) {
        val substitutableProductViewModels =
            viewModels.filterIsInstance<SubstitutableProductViewModel>()
                .filter { it.isSubstitutable }
        if (substitutableProductViewModels.isEmpty()) {
            _onSustitutionSyncEnd.value = true
        } else {
            val productsSubstitutionStatus = substitutableProductViewModels.map {
                Pair(it.cartItem.product.getIdProduct(), it.isChecked.get())
            }
            shoppingCart.updateSubstitutionStatus(productsSubstitutionStatus) {
                tagProductsSubstitution.invoke(
                    Pair(
                        substitutableProductViewModels.count { it.isChecked.get() },
                        substitutableProductViewModels.size
                    )
                )
                shoppingCart.syncCart()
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

    private fun List<Item>.toProductViewModel(susbtitionCart: ObservableBoolean): List<SubstitutableProductViewModel> {
        return this.map {
            SubstitutableProductViewModel(
                cartItem = it,
                locale = locale,
                currency = currency,
                resources = resources,
                isSustitutionEnabled = susbtitionCart,
                onCheckChange = {
                    val countChecked = viewModels.filterIsInstance<SubstitutableProductViewModel>()
                        .count { it.isSubstitutable && it.isChecked.get() }
                    val isAllChecked = viewModels.filterIsInstance<SubstitutableProductViewModel>()
                        .filter { it.isSubstitutable }
                        .all { it.isSubstitutable && it.isChecked.get() }
                    headerViewModel.isSubstituteAll.set(isAllChecked)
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

    fun supplyItemDecoration(context: Context): List<DividerItemDecoration> {
        return listOf(DividerItemDecoration(context, DividerItemDecoration.VERTICAL))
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
    private val initialAcceptedSubstationCount: Int,
    val hasSubstitutableProduct: Boolean,
    private val resources: AndroidResources,
    private val onSubstituteAllClicked: (Boolean) -> Unit,
    override val layout: Int = R.layout.substitution_header_item,
    private val isCartSubstitutionEnabled: Boolean,
    override val variable: Int = BR.model
) : AutobindedViewModel {

    val isAuthorisedToReplacedOn =
        ObservableBoolean(if (!FeatureFlippingConfig.isSubstitutionV2Enabled()) true else isCartSubstitutionEnabled)
    val isAuthorisedToReplacedVisible = FeatureFlippingConfig.isSubstitutionV2Enabled()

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
    val isSustitutionEnabled: ObservableBoolean = ObservableBoolean(true),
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
    val description: CharSequence = product.decorateLabel
    val price: CharSequence = product.decoratePrice(resources, locale)
    val priceOrigin: CharSequence? = if (product.hasUnitDiscount) {
        product.decoratePriceBeforeDiscount(
            locale,
            currency,
            1
        )
    } else null

    val pricePerUnit: CharSequence? = product.toPricePerUnitLabel(locale)
    val benefit: UiBenefit? = product.benefit?.toUiBenefit(resources, locale, currency)
    val hasBenefit: Boolean = product.benefit != null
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
        if (!isSubstitutable || !isSustitutionEnabled.get()) return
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
    private val productCategoryRepository: ProductCategoryRepository
) {
    fun supply() = SubstitutionViewModel(
        resources = resources,
        shoppingCart = shoppingCart,
        productCategoryRepository = productCategoryRepository
    )
}
