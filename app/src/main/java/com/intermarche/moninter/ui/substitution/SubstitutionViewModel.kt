package com.intermarche.moninter.ui.substitution

import android.content.Context
import android.view.View
import androidx.appcompat.widget.AppCompatCheckBox
import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.lifecycle.LifecycleObserver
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
import com.intermarche.moninter.domain.product.ProductLocalPreferences
import com.intermarche.moninter.domain.product.benefit
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.product.category.ProductCategoryRepository
import com.intermarche.moninter.domain.product.getIdProduct
import com.intermarche.moninter.domain.product.hasUnitDiscount
import com.intermarche.moninter.domain.product.isAvailable
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.shared.viewmodel.ActionViewModel
import com.intermarche.moninter.ui.shared.viewmodel.EmptyStateViewModel
import com.intermarche.moninter.ui.shared.viewmodel.ImportantPictoViewModel
import com.intermarche.moninter.ui.shared.viewmodel.ProductHeaderViewModel
import com.intermarche.moninter.ui.shared.viewmodel.TutorialViewModel
import com.intermarche.moninter.ui.shared.views.benefit.UiBenefit
import com.intermarche.moninter.ui.shared.views.benefit.toUiBenefit
import com.intermarche.moninter.ui.shared.views.product.chooseImportantPictoAsViewModel
import com.intermarche.moninter.ui.shared.views.product.formatOrigin
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import com.intermarche.moninter.utils.android.toCategoryFormat
import com.intermarche.moninter.utils.deleteIf
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.Observables
import io.reactivex.subjects.PublishSubject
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
    //================================================
    // Exposed data
    //================================================
    val productsViewModel = ObservableArrayList<AutobindedViewModel>()
    val emptyStateViewModel = ObservableField<EmptyStateViewModel>()

    private val isSubstituteAll = ObservableBoolean()
    private val isSubstituteAllLiveSubject = PublishSubject.create<Boolean>()
    private val updatedSubstitutions: HashMap<String, Boolean> = HashMap()


    fun observeShoppingCart() {
        clearContent()
        compositeDisposable.clear()
        compositeDisposable += Observables.combineLatest(shoppingCart.observeItems(ITM),
                                                         productCategoryRepository.observeUniverses())
                .map { (products, universes) ->
                    products to universes
                }
                .subscribeOn(ItmSchedulers.io())
                .subscribe(::updateContent, ::handleError)

    }

    private lateinit var substitutableItems: List<Item>

    private fun updateContent(pair: Pair<Collection<Item>, List<ProductCategory>>) {
        clearContent()
        isSubstituteAll.set(pair.first.isSubstituteAll)
        substitutableItems = pair.first.substitutables
        substitutableItems.substitutables.forEach { updatedSubstitutions[it.product.getIdProduct()] = it.acceptsSubstitution }

        productsViewModel.addAll(computeItemList(shoppingCart.getItems().filter { it.product.isAvailable }, pair.second))
    }

    private fun computeItemList(shoppingCart: Collection<Item>,
                                universes: List<ProductCategory>): MutableList<AutobindedViewModel> {
        val resultList = mutableListOf<AutobindedViewModel>()
        val cartItems = shoppingCart.filter { it.product.isAvailable }
        cartItems.partition { item -> universes.any { it.id == item.product.universeId } }.run {
            val productsGrouped = first.groupBy { it.product.universeId }
            val productsWithoutUniverses = second
            if (!productLocalPreferences.userHasClosedSubstitutionTutorial) {
                resultList.add(TutorialViewModel(titleRes = R.string.substitution_tutorial_title,
                                                 messageRes = R.string.substitution_tutorial_message,
                                                 onDismissListener = ::dismissTutorial))
            }
            resultList.add(SubstitutionHeaderViewModel(isSubstituteAll = isSubstituteAll,
                                                       substitutableCount = shoppingCart.substitutables.filter { it.acceptsSubstitution }.size,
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

    fun saveSubstitutionStatus(tagProductsSubstitution: ((Pair<Int, Int>) -> Unit)) {
        val substitutionList = updatedSubstitutions.toList()
        tagProductsSubstitution.invoke(Pair(substitutionList.filter { it.second }.size, substitutionList.size))
        shoppingCart.updateSubstitutionStatus(substitutionList)
    }

    private fun updateSubstitutionAll(acceptsSubstitution: Boolean) {
        if (!acceptsSubstitution) {
            gaEventListener?.sendGaEvent()
        }
        substitutableItems.forEach {
            if (updatedSubstitutions[it.product.getIdProduct()] == null) {
                updatedSubstitutions[it.product.getIdProduct()] = acceptsSubstitution
            } else {
                updatedSubstitutions[it.product.getIdProduct()] = acceptsSubstitution
            }
        }
        isSubstituteAllLiveSubject.onNext(acceptsSubstitution)
        isSubstituteAll.set(acceptsSubstitution)
        productsViewModel.filterIsInstance<SubstitutionHeaderViewModel>().firstOrNull()?.updateTitle(updatedSubstitutions.values.count { it })
    }

    private fun onCartItemClick(item: Item, acceptsSubstitution: Boolean) {
        updatedSubstitutions[item.product.getIdProduct()] = acceptsSubstitution
        isSubstituteAll.set(updatedSubstitutions.all { it.value })
        productsViewModel.filterIsInstance<SubstitutionHeaderViewModel>().firstOrNull()?.updateTitle(updatedSubstitutions.values.count { it })
    }

    private fun List<Item>.toProductViewModel(): List<SubstitutableProductViewModel> {
        return this.map {
            SubstitutableProductViewModel(cartItem = it,
                                          substituteAllFeed = isSubstituteAllLiveSubject,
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

    private fun dismissTutorial() {
        productLocalPreferences.userHasClosedSubstitutionTutorial = true
        productsViewModel.deleteIf { it is TutorialViewModel }
    }

    private fun clearContent() {
        emptyStateViewModel.set(null)
        productsViewModel.clear()
    }

    fun supplyItemDecoration(context: Context): List<DividerItemDecoration> {
        return listOf(DividerItemDecoration(context, DividerItemDecoration.VERTICAL))
    }

    //================================================
    // Lifecycle
    //================================================

    override fun onCleared() {
        compositeDisposable.clear()
        isSubstituteAllLiveSubject.onComplete()
        super.onCleared()
    }


    var gaEventListener: GaEventListener? = null

    interface GaEventListener {
        fun sendGaEvent()
    }

}

class SubstitutionHeaderViewModel(val isSubstituteAll: ObservableBoolean,
                                  private val substitutableCount: Int,
                                  private val resources: AndroidResources,
                                  private val onSubstituteAllClicked: (Boolean) -> Unit,
                                  override val layout: Int = R.layout.substitution_header_item,
                                  override val variable: Int = BR.model) : AutobindedViewModel {

    val title: ObservableField<String> = ObservableField()

    init {
        updateTitle(substitutableCount)
    }

    fun updateTitle(count: Int) = title.set(resources.getString(R.string.substitution_all_title, count))


    fun onSubstitutionClick(checkBox: View) = onSubstituteAllClicked((checkBox as AppCompatCheckBox).isChecked)
}

class SubstitutableProductViewModel(private val cartItem: Item,
                                    val onCartItemClick: (Item, Boolean) -> Unit,
                                    val substituteAllFeed: PublishSubject<Boolean>,
                                    locale: Locale,
                                    currency: Currency,
                                    resources: AndroidResources,
                                    override val layout: Int = R.layout.substitution_list_item,
                                    override val variable: Int = BR.model) : AutobindedViewModel {

    init {
        substituteAllFeed.subscribe(
                {
                    isChecked.set(it)
                },
                {
                    Timber.e(it)
                    CrashlyticsExceptionReporter.reportNotFatalException(it, "${this::class.java.simpleName}.substituteAllFeed()")
                })

    }

    private val product = cartItem.product

    val origin = product.productOrigin.formatOrigin()

    //================================================
    // Exposed data
    //================================================

    val isSubstitutable = if (product.benefits.isEmpty()) product.isSubstitutable else false
    val description: CharSequence = product.decorateLabel
    val price: CharSequence = product.decoratePrice(resources, locale)
    val priceOrigin: CharSequence? = if (product.hasUnitDiscount) product.decoratePriceBeforeDiscount(locale,
                                                                                                      currency,
                                                                                                      1) else null

    val pricePerUnit: CharSequence? = product.toPricePerUnitLabel(locale)
    val benefit: UiBenefit? = product.benefit?.toUiBenefit(resources, locale, currency)
    val hasBenefit: Boolean = product.benefit != null
    val imageUrl: String? = product.imageUrl
    val volume: String? = product.toVolumeLabel()
    val hasVolume: Boolean? = !product.toVolumeLabel().isNullOrEmpty()
    val conditioning: CharSequence = product.conditioning ?: ""
    val importantPictoViewModel: ImportantPictoViewModel? = product.chooseImportantPictoAsViewModel()

    var isChecked: ObservableBoolean = ObservableBoolean(cartItem.acceptsSubstitution)

    val isCategoryVisible = product.category!=null

    fun getProductCategory(context: Context):String{
        return product.category?.toCategoryFormat(context)?:""
    }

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