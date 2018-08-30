package com.intermarche.moninter.ui.substitution

import android.arch.lifecycle.Lifecycle
import android.arch.lifecycle.LifecycleObserver
import android.arch.lifecycle.MutableLiveData
import android.arch.lifecycle.OnLifecycleEvent
import android.arch.lifecycle.ViewModel
import android.content.Context
import android.databinding.ObservableArrayList
import android.databinding.ObservableBoolean
import android.databinding.ObservableField
import android.support.v7.widget.AppCompatCheckBox
import android.support.v7.widget.DividerItemDecoration
import android.view.View
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.core.decorateLabel
import com.intermarche.moninter.core.decoratePrice
import com.intermarche.moninter.core.decoratePriceBeforeDiscount
import com.intermarche.moninter.core.toPricePerUnitLabel
import com.intermarche.moninter.core.toVolumeLabel
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCartModel
import com.intermarche.moninter.domain.cart.asObservable
import com.intermarche.moninter.domain.cart.substitutables
import com.intermarche.moninter.domain.product.ProductLocalPreferences
import com.intermarche.moninter.domain.product.benefit
import com.intermarche.moninter.domain.product.category.ProductCategoryRepository
import com.intermarche.moninter.domain.product.hasUnitDiscount
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.cart.UiUniverse
import com.intermarche.moninter.ui.cart.toUiUniverse
import com.intermarche.moninter.ui.shared.viewmodel.ActionViewModel
import com.intermarche.moninter.ui.shared.viewmodel.CollectorViewModel
import com.intermarche.moninter.ui.shared.viewmodel.EmptyStateViewModel
import com.intermarche.moninter.ui.shared.viewmodel.ProductHeaderViewModel
import com.intermarche.moninter.ui.shared.viewmodel.TutorialViewModel
import com.intermarche.moninter.ui.shared.views.benefit.UiBenefit
import com.intermarche.moninter.ui.shared.views.benefit.toUiBenefit
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import com.intermarche.moninter.utils.deleteIf
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.Observables
import timber.log.Timber
import java.util.Currency
import java.util.Locale


class SubstitutionViewModel(
        private val resources: AndroidResources,
        private val productLocalPreferences: ProductLocalPreferences,
        private val shoppingCart: ShoppingCart,
        private val productCategoryRepository: ProductCategoryRepository,
        private val locale: Locale = Locale.getDefault()) : ViewModel(), LifecycleObserver {


    private val compositeDisposable = CompositeDisposable()

    private val shoppingCartDisposable = CompositeDisposable()
    //================================================
    // Exposed data
    //================================================
    val productsViewModel = ObservableArrayList<AutobindedViewModel>()
    val emptyStateViewModel = ObservableField<EmptyStateViewModel>()

    private val isSubstituteAll = ObservableBoolean()
    private val isSubstituteAllLiveData: MutableLiveData<Boolean> = MutableLiveData()
    private val updatedSubstitutions: HashMap<String, Boolean> = hashMapOf()

    init {
        observeShoppingCart()
    }

    private fun observeShoppingCart() {
        clearContent()
        shoppingCartDisposable.clear()
        shoppingCartDisposable += Observables.combineLatest(shoppingCart.asObservable(),
                                                            productCategoryRepository.observeUniverses())
                .map { (products, universes) ->
                    products to universes.map { it.toUiUniverse() }
                }
                .subscribeOn(ItmSchedulers.io())
                .subscribe(::updateContent, ::handleError)

    }

    private lateinit var substitutableItems: List<ShoppingCart.Item>

    private fun updateContent(pair: Pair<ShoppingCartModel, List<UiUniverse>>) {
        clearContent()
        isSubstituteAll.set(shoppingCart.acceptsSubstitution)
        substitutableItems = pair.first.products.substitutables
        substitutableItems.substitutables.forEach { updatedSubstitutions[it.product.ean13] = it.acceptsSubstitution }

        productsViewModel.addAll(computeItemList(pair.first, pair.second))
    }

    private fun computeItemList(shoppingCart: ShoppingCartModel,
                                universes: List<UiUniverse>): MutableList<AutobindedViewModel> {
        val resultList = mutableListOf<AutobindedViewModel>()
        val cartItems = shoppingCart.products
        cartItems.partition { item -> universes.any { it.id == item.product.universeId } }.run {
            val productsGrouped = first.groupBy { it.product.universeId }
            val productsWithoutUniverses = second
            if (!productLocalPreferences.userHasClosedSubstitutionTutorial) {
                resultList.add(TutorialViewModel(titleRes = R.string.substitution_tutorial_title,
                                                 messageRes = R.string.substitution_tutorial_message,
                                                 onDismissListener = ::dismissTutorial))
            }
            resultList.add(SubstitutionHeaderViewModel(substituteAll = isSubstituteAll,
                                                       substitutableCount = cartItems.substitutables.size,
                                                       resources = resources,
                                                       onSubstituteAllClicked = ::updateSubstitutionAll)
            )
            universes.fold(resultList) { acc, universe ->
                //list all products grouped by universe
                acc.apply {
                    productsGrouped[universe.id]?.let {
                        add(ProductHeaderViewModel(resources.getString(R.string.universe_products_list_header, universe.name,
                                                                       it.size)))
                        addAll(it.toProductViewModel())
                    }
                }
            }.apply {
                with(productsWithoutUniverses.size) {
                    if (this > 0) {
                        add(ProductHeaderViewModel(resources.getString(R.string.universe_products_list_header_other_categories,
                                                                       this)))
                        addAll(productsWithoutUniverses.toProductViewModel())
                    }
                }
            }
            return resultList
        }
    }

    fun saveSubstitutionStatus() {
        shoppingCart.updateSubstitutionStatus(updatedSubstitutions.toList())
    }

    private fun updateSubstitutionAll(acceptsSubstitution: Boolean) {
        substitutableItems.forEach { updatedSubstitutions[it.product.ean13] = acceptsSubstitution }
        isSubstituteAllLiveData.postValue(acceptsSubstitution)
        isSubstituteAll.set(acceptsSubstitution)
    }

    private fun onCartItemClick(item: ShoppingCart.Item, acceptsSubstitution: Boolean) {
        updatedSubstitutions[item.product.ean13] = acceptsSubstitution
        isSubstituteAll.set(updatedSubstitutions.all { it.value })
    }

    private fun List<ShoppingCart.Item>.toProductViewModel(): List<ProductViewModel> {
        return this.map {
            ProductViewModel(cartItem = it,
                             substitutionStateFeed = isSubstituteAllLiveData,
                             locale = locale,
                             currency = currency,
                             resources = resources,
                             onCartItemClick = ::onCartItemClick)
        }
    }

    private fun handleError(error: Throwable) {
        productsViewModel.clear()
        Timber.e(error)

        emptyStateViewModel.set(EmptyStateViewModel(titleRes = error.toCommonErrorStringRes(),
                                                    actions = listOf(ActionViewModel(actionRes = R.string.retry,
                                                                                     onClick = { observeShoppingCart() }))))
    }

    fun getShoppingCartItem(ean13: String): ShoppingCart.Item? = shoppingCart[ean13]

    private fun dismissTutorial() {
        productLocalPreferences.userHasClosedSubstitutionTutorial = true
        productsViewModel.deleteIf { it is TutorialViewModel }
    }

    private fun clearContent() {
        emptyStateViewModel.set(null)
        productsViewModel.clear()
    }

    @OnLifecycleEvent(Lifecycle.Event.ON_PAUSE)
    fun clearShoppingCartObserver() {
        shoppingCartDisposable.clear()
    }

    fun supplyItemDecoration(context: Context): List<DividerItemDecoration> {
        return listOf(DividerItemDecoration(context, DividerItemDecoration.VERTICAL))
    }
    //================================================
    // Lifecycle
    //================================================

    override fun onCleared() {
        shoppingCartDisposable.clear()
        compositeDisposable.clear()
        super.onCleared()
    }

}

class SubstitutionHeaderViewModel(val substituteAll: ObservableBoolean,
                                  substitutableCount: Int,
                                  resources: AndroidResources,
                                  val onSubstituteAllClicked: (Boolean) -> Unit,
                                  override val layout: Int = R.layout.substitution_header_item,
                                  override val variable: Int = BR.model) : AutobindedViewModel {
    val title: String = resources.getString(R.string.substitution_all_title, substitutableCount)

    fun onSubstitutionClick(checkBox: View) = onSubstituteAllClicked((checkBox as AppCompatCheckBox).isChecked)
}

class ProductViewModel(private val cartItem: ShoppingCart.Item,
                       val onCartItemClick: (ShoppingCart.Item, Boolean) -> Unit,
                       val substitutionStateFeed: MutableLiveData<Boolean>,
                       locale: Locale,
                       currency: Currency,
                       resources: AndroidResources,
                       override val layout: Int = R.layout.substitution_list_item,
                       override val variable: Int = BR.model) : AutobindedViewModel {

    init {
        substitutionStateFeed.observeForever { isSubstituteAll -> isSubstituteAll?.let { isChecked.set(it) } }
    }

    private val product = cartItem.product

    //================================================
    // Exposed data
    //================================================

    val isSubstitutable = product.isSubstitutable
    val description: CharSequence = product.decorateLabel
    val price: CharSequence = product.decoratePrice(resources, locale)
    val priceOrigin: CharSequence? = if (product.hasUnitDiscount) product.decoratePriceBeforeDiscount(locale,
                                                                                                      currency,
                                                                                                      1) else null
    val pricePerUnit: CharSequence = product.toPricePerUnitLabel(locale)
    val benefit: UiBenefit? = product.benefit?.toUiBenefit(resources, locale, currency)
    val hasBenefit: Boolean = product.benefit != null
    val imageUrl: String? = product.imageUrl
    val volume: String? = product.toVolumeLabel()
    val hasVolume: Boolean? = !product.toVolumeLabel().isNullOrEmpty()
    val conditioning: CharSequence = product.conditioning
    val collectorViewModel: CollectorViewModel? = product.collector?.let { CollectorViewModel(it) }
    val hasCollector = collectorViewModel != null

    var isChecked: ObservableBoolean = ObservableBoolean(cartItem.acceptsSubstitution)

    fun onProductClick() {
        if (!isSubstitutable) return
        (!isChecked.get()).also {
            isChecked.set(it)
            onCartItemClick(cartItem, it)
        }
    }

}

class SubstitutionViewModelFactory(private val resources: AndroidResources,
                                   private val shoppingCart: ShoppingCart,
                                   private val productLocalPreferences: ProductLocalPreferences,
                                   private val productCategoryRepository: ProductCategoryRepository) {
    fun supply() = SubstitutionViewModel(resources = resources,
                                         shoppingCart = shoppingCart,
                                         productCategoryRepository = productCategoryRepository,
                                         productLocalPreferences = productLocalPreferences)
}