package com.intermarche.moninter.ui.product.details

import android.app.Activity
import android.app.ActivityOptions
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.view.View.VISIBLE
import android.view.ViewGroup
import androidx.lifecycle.Observer
import com.criteo.storetailsdk.view.managing.StoPageType.StoProductPage
import com.criteo.storetailsdk.view.models.StoFormat
import com.intermarche.moninter.R
import com.intermarche.moninter.R.string
import com.intermarche.moninter.databinding.ProductDetailsActivityBinding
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
        private const val EXTRA_STO_FORMAT = "STO_FORMAT"
        fun createIntent(
            context: Context,
            product: Product,
            from: OpenedFrom?,
            universeName: String? = null,
            shelfName: String? = null,
            familyName: String? = null,
            quantityTextInitial: String = "",
            stoFormat: StoFormat? = null
        ): Intent =
            context.intentFor<ProductDetailsActivity>()
                .apply {
                    putExtra(EXTRA_PRODUCT, product)
                    putExtra(OPENED_FROM, from)
                    if (universeName != null) putExtra(EXTRA_UNIVERSE_NAME, universeName)
                    if (shelfName != null) putExtra(EXTRA_SHELF_NAME, shelfName)
                    if (familyName != null) putExtra(EXTRA_FAMILY_NAME, familyName)
                    if (stoFormat != null) putExtra(EXTRA_STO_FORMAT, stoFormat)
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
                R.id.search_result_cell_unavailable_text,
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
    private var sendTag = false
    override val bindings by bind<ProductDetailsActivityBinding>(R.id.product_details_activity)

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
        product = intent.getParcelableExtra(EXTRA_PRODUCT) ?: return finish()
        contentSquareScreenName = product.getScoreInnit()?.let {
            if (product.getScoreInnitType() == STANDARD) INNIT_PRODUCT_DETAILS_SCREEN_NAME else INNIT_PRODUCT_DETAILS_CUSTOM_SCORE_SCREEN_NAME
        }
            ?: if (product.isMarketPlace) MKP_PRODUCT_DETAILS_SCREEN_NAME else ITM_PRODUCT_DETAILS_SCREEN_NAME
        tagContext.updatePageBrand(product.brand)
        val openedFrom: OpenedFrom? = intent.getSerializableExtra(OPENED_FROM) as OpenedFrom?
        val transition = window.sharedElementEnterTransition

        viewModel = getViewModel {
            productDetailsViewModelFactory.supply(
                product,
                productDetails,
                tagManager,
                tagContext,
                intent.getStringExtra(QUANTITY_IN_CART_NAME)
                    ?: "",
                stoFormat = intent.getSerializableExtra(EXTRA_STO_FORMAT) as? StoFormat,
                openedFrom = openedFrom
            )
        }
        if (openedFrom?.hasTransition != true) {
            viewModel.initViewModel()
        } else {
            transition.addListener(viewModel)
        }
        bindings.model = viewModel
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
        viewModel.alertUserToConnect.observe(
            this,
            Observer {
                if (it == true) {
                    displaySnackbar(string.alert_to_connect_add_to_cart)
                }
            }
        )
    }

    override fun handleBack(intent: Intent) {
        supportFinishAfterTransition()
        super.handleBack(intent)
    }

    override fun onResume() {
        super.onResume()
        tagManager.trackScreenCriteo(
            StoProductPage,
            product = product,
            univers = universeName,
            shelf = universeName,
            family = familyName
        )
        if (sendTag) {
            tagManager.sendProductDetailECom(
                this, product,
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
        offerId: String?
    ) {
        viewModel.updateItemQuantity(
            product,
            newQuantity,
            oldQuantity,
            offerId = viewModel.currentOfferId
        )
        tagManager.sendAddToCartECom(
            product,
            this,
            newQuantity,
            oldQuantity,
            isInDetails = true,
            productNutrition = productDetails?.nutrition
        )
        tagManager.sendAdjustAddToCartEvent(oldQuantity, newQuantity, product.isMarketPlace)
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
        private val viewId: Int,
        var titleTab: String = "",
        var viewAnchor: View? = null,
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
            titleTab = if (titleTab.isBlank()) view.context.getString(titleId) else titleTab
            viewAnchor = view.findViewById(viewId)
        }
    }

    override fun onStop() {
        (supportFragmentManager.findFragmentByTag(PRODUCT_DETAILS_FRAGMENT_TAG) as? ProductDetailsFragment)?.dispose()
        super.onStop()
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
}
