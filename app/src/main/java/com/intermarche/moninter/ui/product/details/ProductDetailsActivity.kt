package com.intermarche.moninter.ui.product.details

import android.app.Activity
import android.app.ActivityOptions
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.transition.Transition
import android.view.MenuItem
import android.view.View
import android.view.View.VISIBLE
import android.view.ViewGroup
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.R.string
import com.intermarche.moninter.databinding.ProductDetailsActivityBinding
import com.intermarche.moninter.domain.offers.CustomOffer
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.details.ProductDetails
import com.intermarche.moninter.domain.product.details.SCORE_INNIT_TYPE.STANDARD
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.BaseShoppingCartToolbarActivity
import com.intermarche.moninter.ui.account.management.smartconso.recap.SmartConsoPrefencesRecapActivity
import com.intermarche.moninter.ui.favourite.ChooseBetweenShoppingListsDialogFragment.ChooseBetweenShoppingListsDialogFragmentCallback
import com.intermarche.moninter.ui.favourite.ListItemViewModel
import com.intermarche.moninter.ui.favourite.displayConfirmationSnackBar
import com.intermarche.moninter.ui.home.v2.HomeActivity
import com.intermarche.moninter.ui.product.details.OpenedFrom.FROM_PRODUCT_FAMILY
import com.intermarche.moninter.ui.product.details.OpenedFrom.FROM_PROMOTION
import com.intermarche.moninter.ui.product.details.OpenedFrom.FROM_SCAN_DEEPLINK
import com.intermarche.moninter.ui.product.details.OpenedFrom.FROM_SEARCH
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog
import com.intermarche.moninter.ui.utils.applyDefaultTransitions
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.into
import javax.inject.Inject
import timber.log.Timber

class ProductDetailsActivity :
    BaseShoppingCartToolbarActivity(layoutId = R.layout.product_details_activity),
    QuantityPickerDialog.OnDialogInteractionListener,
    ChooseBetweenShoppingListsDialogFragmentCallback {

    companion object {

        const val ITM_PRODUCT_DETAILS_SCREEN_NAME = "fiche_produit"
        const val MKP_PRODUCT_DETAILS_SCREEN_NAME = "fiche_produit_mkp"
        const val INNIT_PRODUCT_DETAILS_SCREEN_NAME = "fiche_produit_innit"
        const val INNIT_PRODUCT_DETAILS_CUSTOM_SCORE_SCREEN_NAME =
            "fiche_produit_innit_personnalise"
        const val PRODUCT_DETAILS_FRAGMENT_TAG = "ProductDetails"

        private const val AUTH_REQUEST_CODE = 1

        private const val EXTRA_PRODUCT = "EXTRA_PRODUCT"
        private const val EXTRA_PRODUCTDETAILS = "EXTRA_PRODUCTDETAILS"
        private const val OPENED_FROM = "OPENED_FROM"
        private const val EXTRA_UNIVERSE_NAME = "universe_name"
        private const val EXTRA_SHELF_NAME = "shelf_name"
        private const val EXTRA_FAMILY_NAME = "family_name"
        private const val QUANTITY_IN_CART_NAME = "quantity_in_cart_name"
        private const val CUSTOM_OFFER = "custom_offer"

        fun createIntent(
            context: Context,
            product: Product,
            from: OpenedFrom?,
            universeName: String? = null,
            shelfName: String? = null,
            familyName: String? = null,
            quantityTextInitial: String = "",
            customOffer: CustomOffer? = null
        ): Intent =
            context.intentFor<ProductDetailsActivity>()
                .apply {
                    putExtra(EXTRA_PRODUCT, product)
                    putExtra(OPENED_FROM, from)
                    if (universeName != null) putExtra(EXTRA_UNIVERSE_NAME, universeName)
                    if (shelfName != null) putExtra(EXTRA_SHELF_NAME, shelfName)
                    if (familyName != null) putExtra(EXTRA_FAMILY_NAME, familyName)
                    if (customOffer != null) putExtra(CUSTOM_OFFER, customOffer)
                    putExtra(QUANTITY_IN_CART_NAME, quantityTextInitial)
                }

        fun createIntent(context: Context, productDetails: ProductDetails): Intent =
            context.intentFor<ProductDetailsActivity>()
                .putExtra(EXTRA_PRODUCTDETAILS, productDetails)
                .putExtra(EXTRA_PRODUCT, productDetails.product)
                .putExtra(OPENED_FROM, FROM_SCAN_DEEPLINK)

        // TODO: investigate passing image in the bundle may cause the TransactionTooLargeException
        fun makeTransitionAnimations(activity: Activity, viewGroup: ViewGroup): ActivityOptions {
            val ids = listOf(
                R.id.search_result_cell_description,
                R.id.search_result_cell_image,
                R.id.search_result_cell_volume,
                R.id.cart_item_product_quality_picto,
                R.id.search_result_cell_conditioning,
                R.id.tag_unavailable_status_text,
                R.id.search_result_cell_price,
                R.id.search_result_cell_origin_price,
                R.id.search_result_cell_volume_price,
                R.id.search_result_cell_quantity,
                R.id.search_result_cell_cart_button
            )

            return activity.run {
                val views = ArrayList<View?>()
                views.addAll(
                    ids.map {
                        try {
                            viewGroup.findViewById<View>(it)
                        } catch (e: Exception) {
                            null
                        }
                    }
                )
                views.add(
                    try {
                        findViewById<View>(R.id.toolbar)
                    } catch (e: Exception) {
                        null
                    }
                )

                val transitions = views.mapNotNull { view ->
                    if (view != null && view.transitionName != null &&
                        view.visibility == VISIBLE
                    ) {
                        view into view.transitionName
                    } else {
                        null
                    }
                }

                ActivityOptions.makeSceneTransitionAnimation(
                    this,
                    *transitions.toTypedArray()
                )
            }
        }
    }

    @Inject
    lateinit var productDetailsViewModelFactory: ProductDetailsViewModelFactory
    private lateinit var viewModel: ProductDetailsViewModel
    lateinit var product: Product
    private var productDetails: ProductDetails? = null

    private var universeName: String? = null
    private var shelfName: String? = null
    private var familyName: String? = null
    private var customOffer: CustomOffer? = null
    private var sendTag = false
    override val bindings by bind<ProductDetailsActivityBinding>(R.id.product_details_activity)
    private var transition: Transition? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        this.window.applyDefaultTransitions()
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportFragmentManager.beginTransaction()
            .replace(R.id.product_details, ProductDetailsFragment(), PRODUCT_DETAILS_FRAGMENT_TAG)
            .commit()
        if (intent.hasExtra(EXTRA_PRODUCTDETAILS)) {
            productDetails = intent.getParcelableExtra(EXTRA_PRODUCTDETAILS)
        }
        if (intent.hasExtra(EXTRA_UNIVERSE_NAME)) {
            universeName = intent.getStringExtra(EXTRA_UNIVERSE_NAME)
        }
        if (intent.hasExtra(EXTRA_SHELF_NAME)) {
            shelfName = intent.getStringExtra(EXTRA_SHELF_NAME)
        }
        if (intent.hasExtra(EXTRA_FAMILY_NAME)) {
            familyName = intent.getStringExtra(EXTRA_FAMILY_NAME)
        }
        if (intent.hasExtra(CUSTOM_OFFER)) {
            customOffer = intent.getParcelableExtra(CUSTOM_OFFER)
            displaySnackbar(
                messageRes = R.string.advantages_custom_offer_startup_message,
                duration = Snackbar.LENGTH_LONG
            )
        }
        product = intent.getParcelableExtra(EXTRA_PRODUCT) ?: return finish()
        contentSquareScreenName = product.getScoreInnit()?.let {
            if (product.getScoreInnitType() == STANDARD)
                INNIT_PRODUCT_DETAILS_SCREEN_NAME else
                INNIT_PRODUCT_DETAILS_CUSTOM_SCORE_SCREEN_NAME
        }
            ?: if (product.isMarketPlace) MKP_PRODUCT_DETAILS_SCREEN_NAME else ITM_PRODUCT_DETAILS_SCREEN_NAME
        tagContext.updatePageBrand(product.brand)
        val openedFrom: OpenedFrom? = intent.getSerializableExtra(OPENED_FROM) as OpenedFrom?
        transition = window.sharedElementEnterTransition

        viewModel = getViewModel {
            productDetailsViewModelFactory.supply(
                product,
                productDetails,
                tagManager,
                tagContext,
                intent.getStringExtra(QUANTITY_IN_CART_NAME)
                    ?: "",
                openedFrom = openedFrom,
                customOffer = customOffer
            )
        }
        if (openedFrom?.hasTransition != true || savedInstanceState != null) {
            viewModel.initViewModel()
        } else {
            transition?.addListener(viewModel)
        }
        bindings.model = viewModel
        when (openedFrom) {
            FROM_SEARCH -> tagManager.sendProductDetailsFromSearch()
            FROM_PRODUCT_FAMILY -> {
                viewModel.storeId.subscribe({
                    tagManager.sendProductDetailsFromProductsListOfStore(
                        it
                    )
                }, {
                    Timber.e(it.toString())
                })
            }
            FROM_PROMOTION -> tagManager.sendProductDetailsFromProductsListInPromotion()
            OpenedFrom.FROM_SHOP, OpenedFrom.FROM_FAVOURITE, FROM_SCAN_DEEPLINK,
            OpenedFrom.FROM_CART, OpenedFrom.FROM_FLAGSHIP, OpenedFrom.FROM_PROSPECTUS,
            OpenedFrom.FROM_CUSTOM_OFFERS, null -> Unit
        }
        viewModel.onTransitionEnd.observe(this) {
            removeListenerTransition()
        }
    }

    override fun handleBack(intent: Intent) {
        supportFinishAfterTransition()
        super.handleBack(intent)
    }

    override fun onResume() {
        super.onResume()
        if (sendTag) {
            tagManager.sendProductDetailECom(
                product,
                viewModel.currentQuantity.get().toString().toIntOrNull()
                    ?: 0,
                productNutrition = productDetails?.nutrition
            )
        }
    }

    override fun onPause() {
        super.onPause()
        dialog?.dismiss()
    }

    override fun onDestroy() {
        removeListenerTransition()
        super.onDestroy()
    }

    private fun removeListenerTransition() {
        if (transition != null) {
            transition?.removeListener(viewModel)
            transition = null
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == AUTH_REQUEST_CODE && resultCode == Activity.RESULT_OK) {
            goTo(SmartConsoPrefencesRecapActivity.createIntent(this))
        }
    }

    override fun onSupportNavigateUp(): Boolean {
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
     * Quantity picker callbacks
     * ****************************************/
    override fun onQuantityItemPicked(
        product: Product,
        newQuantity: Int,
        oldQuantity: Int,
        offerId: String?,
        auctionId: String?
    ) {
        viewModel.updateItemQuantity(
            product,
            newQuantity,
            oldQuantity,
            offerId = viewModel.currentOfferId
        )
        tagManager.tagAddToCart(
            product,
            newQuantity,
            oldQuantity,
            isInDetails = true,
            productNutrition = productDetails?.nutrition
        )
    }

    override fun onAddToListSuccess(shoppingListItem: ListItemViewModel) {
        displayConfirmationSnackBar(this@ProductDetailsActivity, shoppingListItem)
    }

    /** Enum used to construct the TabItems
     * Since not ALL the sections must be added to the TabLayout, and some of their names are smaller,
     * we manually add a short name and the reference ID of the view it is linked to
     * @see ProductDetailsViewModel.getDisplayConditionForTab() for the display boolean condition
     * Add an Enum entry here if you want another tab
     */
    enum class NavigationTabs(
        private val titleId: Int,
        val viewId: Int,
        var titleTab: String = "",
        var shouldBeDisplayed: Boolean = false
    ) {
        SELLER(string.about_seller_title, R.id.about_seller_title),
        INFOS(string.product_details_section_infos, R.id.section_infos),
        NUTRITION(string.product_details_section_nutrition, R.id.section_nutritions),
        ALTERNATE(string.product_details_section_alternate, R.id.section_alternatives),
        LABELS(string.product_details_section_labels, R.id.section_qualifs),
        INDEXES(string.product_details_section_indexes, R.id.section_qualifs),
        OFFERS(string.similar_offer_title_one, R.id.similar_offer_title);

        fun fetchValues(view: View) {
            titleTab = titleTab.ifBlank { view.context.getString(titleId) }
        }
    }
    //endregion
}

enum class OpenedFrom(val hasTransition: Boolean) {
    FROM_SEARCH(true),
    FROM_PRODUCT_FAMILY(true),
    FROM_SHOP(true),
    FROM_PROMOTION(true),
    FROM_FAVOURITE(true),
    FROM_SCAN_DEEPLINK(false),
    FROM_CART(false),
    FROM_FLAGSHIP(false),
    FROM_PROSPECTUS(false),
    FROM_CUSTOM_OFFERS(false),
}
