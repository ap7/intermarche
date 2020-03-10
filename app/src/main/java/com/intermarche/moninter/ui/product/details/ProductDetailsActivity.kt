package com.intermarche.moninter.ui.product.details

import android.app.Activity
import android.app.ActivityOptions
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.view.View.VISIBLE
import android.widget.LinearLayout.SHOW_DIVIDER_NONE
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.widget.Toolbar
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentPagerAdapter
import androidx.viewpager.widget.ViewPager
import com.criteo.storetailsdk.view.managing.StoPageType.StoProductPage
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager.ADD_TO_CART_FROM.SHOPPING_LIST
import com.intermarche.moninter.databinding.ProductDetailsActivityBinding
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.details.ProductDetails
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.tools.featureflipping.LocalFeatureFlipping.isProductDetailsV3Enabled
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.account.management.SignOutViewModel
import com.intermarche.moninter.ui.account.management.SignOutViewModelFactory
import com.intermarche.moninter.ui.cart.view.ShoppingCartActivity
import com.intermarche.moninter.ui.favourite.ChooseBetweenShoppingListsDialogFragment
import com.intermarche.moninter.ui.favourite.ChooseBetweenShoppingListsDialogFragment.ChooseBetweenShoppingListsDialogFragmentCallback
import com.intermarche.moninter.ui.favourite.ListItemViewModel
import com.intermarche.moninter.ui.favourite.displayConfirmationSnackBar
import com.intermarche.moninter.ui.home.v2.HomeActivity
import com.intermarche.moninter.ui.openCustomTab
import com.intermarche.moninter.ui.product.details.OpenedFrom.FROM_CART
import com.intermarche.moninter.ui.product.details.OpenedFrom.FROM_FLAGSHIP
import com.intermarche.moninter.ui.product.details.OpenedFrom.FROM_PRODUCT_FAMILY
import com.intermarche.moninter.ui.product.details.OpenedFrom.FROM_PROMOTION
import com.intermarche.moninter.ui.product.details.OpenedFrom.FROM_SCAN_DEEPLINK
import com.intermarche.moninter.ui.product.details.OpenedFrom.FROM_SEARCH
import com.intermarche.moninter.ui.product.details.ProductDetailsViewModel.Listener
import com.intermarche.moninter.ui.search.view.SearchActivity
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog
import com.intermarche.moninter.ui.shared.views.product.ProductCellLayout
import com.intermarche.moninter.ui.shared.views.product.addToShoppingCart
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.utils.applyDefaultTransitions
import com.intermarche.moninter.utils.android.toHtmlSpanned
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.into
import com.pixelcan.inkpageindicator.InkPageIndicator
import kotlinx.android.synthetic.main.product_details_activity.*
import kotlinx.android.synthetic.main.state_marketplace_dialog.view.*
import timber.log.Timber
import java.lang.Exception
import javax.inject.Inject


class ProductDetailsActivity : BaseActivity(
        layoutId = if (isProductDetailsV3Enabled()) {
            R.layout.product_details_activity_v_3
        } else {
            R.layout.product_details_activity
        }), Listener, QuantityPickerDialog.OnDialogInteractionListener, ChooseBetweenShoppingListsDialogFragmentCallback {


    companion object {

        private const val EXTRA_PRODUCT = "EXTRA_PRODUCT"
        private const val EXTRA_PRODUCTDETAILS = "EXTRA_PRODUCTDETAILS"
        private const val OPENED_FROM = "OPENED_FROM"

        fun createIntent(context: Context, product: Product, from: OpenedFrom?): Intent =
                context.intentFor<ProductDetailsActivity>()
                        .putExtra(EXTRA_PRODUCT, product)
                        .putExtra(OPENED_FROM, from)

        fun createIntent(context: Context, productDetails: ProductDetails): Intent =
                context.intentFor<ProductDetailsActivity>()
                        .putExtra(EXTRA_PRODUCTDETAILS, productDetails)
                        .putExtra(EXTRA_PRODUCT, productDetails.product)
                        .putExtra(OPENED_FROM, FROM_SCAN_DEEPLINK)


        fun makeTransitionAnimations(activity: Activity, view: ProductCellLayout, toolbar: Toolbar): ActivityOptions {
            return activity.run {

                val transitions = listOf(
                        view.descriptionTextView into getString(R.string.shared_elt_description),
                        view.imageView into getString(R.string.shared_elt_product_image),
                        view.priceTextView into getString(R.string.shared_elt_price),
                        view.originPriceTextView into getString(R.string.shared_elt_origin_price),
                        view.volumePriceTextView into getString(R.string.shared_elt_volume_price),
                        view.quantityTextView into getString(R.string.shared_elt_picker_button),
                        view.shoppingCartView into getString(R.string.shared_elt_cart_button),
                        view.volumeTextView into getString(R.string.shared_elt_volume),
                        view.pictogramView into getString(R.string.shared_elt_important_picto),
                        view.conditioningTextView into getString(R.string.shared_elt_conditioning),
                        toolbar into getString(R.string.shared_elt_toolbar)
                ).filter { it.first.visibility == VISIBLE }
                        .toTypedArray()

                ActivityOptions.makeSceneTransitionAnimation(this, *transitions)
            }
        }
    }

    @Inject lateinit var productDetailsViewModelFactory: ProductDetailsViewModelFactory
    private val bindingsLegacy by bind<ProductDetailsActivityBinding>(R.id.product_details_activity_legacy)
    private val bindingsV3 by bind<com.intermarche.moninter.databinding.ProductDetailsActivityV3Binding>(R.id.product_details_activity)
    private lateinit var viewModel: ProductDetailsViewModel
    private var dialog: AlertDialog? = null
    lateinit var product: Product
    var productDetails: ProductDetails? = null
    private val pagerIndicator by bindView<InkPageIndicator>(R.id.product_image_pager_indicator)
    private val pagerView by bindView<ViewPager>(R.id.product_image_pager)

    override fun onCreate(savedInstanceState: Bundle?) {
        this.window.applyDefaultTransitions()
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        if (intent.hasExtra(EXTRA_PRODUCTDETAILS)) {
            productDetails = intent.getParcelableExtra(EXTRA_PRODUCTDETAILS)

        }
        product = intent.getParcelableExtra(EXTRA_PRODUCT)
        tagContext.updatePageBrand(product.brand)
        val openedFrom: OpenedFrom? = intent.getSerializableExtra(OPENED_FROM) as OpenedFrom?

        viewModel = getViewModel { productDetailsViewModelFactory.supply(product, productDetails, tagManager, tagContext) }
        val transition = window.sharedElementEnterTransition
        if (openedFrom?.hasTransition == false) {
            viewModel.initViewModel()
        } else {
            transition.addListener(viewModel)
        }
        if (isProductDetailsV3Enabled()) {
            bindingsV3.model = viewModel

        } else {
            bindingsLegacy.model = viewModel

        }
        when (openedFrom) {
            FROM_SEARCH -> tagManager.sendProductDetailsFromSearch()
            FROM_PRODUCT_FAMILY -> {
                viewModel.storeId.subscribe({
                                                tagManager.sendProductDetailsFromProductsListOfStore(it)
                                            }, {
                                                Timber.e(it.toString())
                                            })
            }
            FROM_PROMOTION -> tagManager.sendProductDetailsFromProductsListInPromotion()
        }

        pagerView.adapter = ProductDetailsFragmentPagerAdapter(viewModel.imageUrls, supportFragmentManager)
        viewModel.imageUrls?.let { if (it.size > 1) pagerIndicator.setViewPager(pagerView) }

    }

    override fun handleBack(intent: Intent) {
        supportFinishAfterTransition()
        super.handleBack(intent)
    }

    override fun onResume() {
        super.onResume()
        tagManager.trackScreenCriteo(StoProductPage, product = product)
        viewModel.listener = this
        tagManager.sendProductDetailECom(this, product, viewModel.currentQuantity.get().toString().toIntOrNull()
                ?: 0)
    }

    override fun onPause() {
        super.onPause()
        viewModel.listener = null
        dialog?.dismiss()
    }

    override fun onSupportNavigateUp(): Boolean {
        if (!isProductDetailsV3Enabled()) {
            bindingsLegacy.infoContainer.showDividers = SHOW_DIVIDER_NONE
        }
        finishAfterTransition()
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            handleBack(HomeActivity.createIntent(this))
        }
        return true
    }

    /* ****************************************
     * ViewModel listeners
     * ****************************************/
    override fun onAddToCart(offerId: String?) {
        addToShoppingCart(product, tagManager = tagManager, action = {
            viewModel.updateItemQuantity(product, it, offerId = offerId)
        }, isLimitationExceeded = viewModel.isProductAdditionLimitExceededForProducts(listOf(product)))
        tagManager.sendAddToCartFromProductDetails(product)
    }

    override fun onGotoShoppingCart() {
        goTo(ShoppingCartActivity.createIntent(this))
    }

    override fun onSearchProduct() {
        goTo(SearchActivity.createIntent(this, query = if (::product.isInitialized) product.label else ""))
    }

    override fun onOpenQuantityPicker(product: Product, quantityIncrementCount: Int, offerId: String?) {
        QuantityPickerDialog.show(this, product, quantityIncrementCount, offerId = offerId)
    }

    override fun onEcoTaxClick() {
        dialog = showAlertDialog {
            setTitle(this@ProductDetailsActivity.resources.getString(R.string.product_details_eco_participaiton_title))
            setMessage(this@ProductDetailsActivity.resources.getString(R.string.product_details_eco_participaiton_message))
            setPositiveButton(R.string.close_dialog) { dialog, _ -> dialog.dismiss() }
        }
    }

    override fun onShowStatePopup() {

        val alertDialogBuilder = AlertDialog.Builder(this)
        val inflater = this.layoutInflater
        val dialogView = inflater.inflate(R.layout.state_marketplace_dialog, null, false)
        alertDialogBuilder.setView(dialogView)
        alertDialogBuilder.setNegativeButton(getString(R.string.close_dialog)) { dialog, which ->
            dialog.dismiss()
        }
        dialogView.message.text = getString(R.string.marketplace_state_guide).toHtmlSpanned()
        alertDialogBuilder.setCancelable(true)
        alertDialogBuilder.show()
    }

    override fun onSimilarOfferUpdated() {
        scroll_view?.smoothScrollTo(0, 0)
    }

    override fun onDetailSellerClick(url: String?) {
        try {
            if (url != null) {
                openCustomTab(url)
            }
        }catch (e:Exception){
            Timber.e(e.toString())
            CrashlyticsExceptionReporter.reportNotFatalException(e,"ProductDetailsActivity onDetailSellerClick")
        }

    }

    /* ****************************************
     * Quantity picker callbacks
     * ****************************************/
    override fun onQuantityItemPicked(product: Product, newQuantity: Int, oldQuantity: Int, offerId: String?) {
        viewModel.updateItemQuantity(product, newQuantity, oldQuantity, offerId = viewModel.currentOfferId)
        tagManager.sendAddToCartECom(product, this, newQuantity, oldQuantity)
        tagManager.sendAdjustAddToCartEvent(oldQuantity, newQuantity)
    }

    override fun onAddToShoppingListClick(product: Product) {
        tagManager.sendAddToCartECom(product, this, 1, 0, form = SHOPPING_LIST)
        tagManager.sendAddToSHoppingListInteractionEvent(this, product.idProduit)
        ChooseBetweenShoppingListsDialogFragment.newInstance(product = product, fragmentManager = supportFragmentManager)
    }

    override fun onAddToListSuccess(shoppingListItem: ListItemViewModel) {
        displayConfirmationSnackBar(this@ProductDetailsActivity, shoppingListItem)
    }

    override fun onGoToProductHeterogeneous(product: Product) {
        goTo(createIntent(this, product = product, from = null))
    }

}


enum class OpenedFrom(val hasTransition: Boolean) {
    FROM_SEARCH(true),
    FROM_PRODUCT_FAMILY(true),
    FROM_SHOP(true),
    FROM_PROMOTION(true),
    FROM_FAVOURITE(true),
    FROM_SCAN_DEEPLINK(false),
    FROM_CART(false),
    FROM_FLAGSHIP(false)
}

class ProductDetailsFragmentPagerAdapter(imageUrls: List<String>?, fragmentManager: FragmentManager) : FragmentPagerAdapter(fragmentManager) {

    val images = imageUrls?.let {
        it.map { imageUrl -> ProductDetailsImageFragmentViewModel(imageUrl) }
    } ?: listOf(ProductDetailsImageFragmentViewModel(""))

    override fun getItem(position: Int): Fragment = ProductDetailsImageFragment.newInstance(images[position])

    override fun getCount() = images.size
}
