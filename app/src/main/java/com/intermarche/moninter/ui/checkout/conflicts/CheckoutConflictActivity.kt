package com.intermarche.moninter.ui.checkout.conflicts

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContract
import androidx.lifecycle.Observer
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.divider.MaterialDividerItemDecoration
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.core.analytics.AddToCartFrom
import com.intermarche.moninter.databinding.CheckoutConflictActivityBinding
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.checkout.CheckoutConflicts
import com.intermarche.moninter.domain.checkout.deliveries.Deliveries
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.retailmedia.AdTrackingMetaData
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.cart.UiConflictCartItem
import com.intermarche.moninter.ui.cart.view.CheckoutFooter
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.recommendation.RecommendationActivity
import com.intermarche.moninter.ui.recommendation.RecommendationScreenTag
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog.OnDialogInteractionListener
import com.intermarche.moninter.ui.utils.SwipeDismissCallbacks
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class CheckoutConflictActivity :
    BaseActivity(R.layout.checkout_conflict_activity),
    OnDialogInteractionListener,
    ShouldFinishActivityListener {

    @Inject
    lateinit var vmFactory: CheckoutConflictViewModelFactory
    lateinit var viewModel: CheckoutConflictViewModel
    private val bindings by bind<CheckoutConflictActivityBinding>(R.id.checkout_conflict_activity)
    private var conflictAdapter: CheckoutConflictAdapter? = null

    class ResultContract : ActivityResultContract<Deliveries, Boolean?>() {
        override fun createIntent(context: Context, input: Deliveries): Intent {
            val intent = context.intentFor<CheckoutConflictActivity>()
            intent.putExtra(CHECKOUT_CONFLICTS_PARAM, input.conflict)
            intent.putExtra(DELIVERIES_PARAM, input)
            return intent
        }

        override fun parseResult(resultCode: Int, intent: Intent?): Boolean? {
            return when (resultCode) {
                Activity.RESULT_OK -> true
                CODE_GO_TO_DELIVERY_METHODS -> false
                else -> null
            }
        }
    }
    companion object {
        private const val DELIVERIES_PARAM = "deliveries"
        private const val CHECKOUT_CONFLICTS_PARAM = "checkout_conflicts"
        const val REPLACE_REQUEST_CODE = 170
        private const val CODE_GO_TO_DELIVERY_METHODS = 171
    }

    /* ******************* */
    /*   Quantity Picker   */
    /* ******************* */

    private fun showQuantityPicker(item: Item) = QuantityPickerDialog.show(
        this,
        item.product,
        item.quantityIncrementCount,
        offerId = null,
    )

    override fun onQuantityItemPicked(
        product: Product,
        newQuantity: Int,
        oldQuantity: Int,
        offerId: String?,
        adTrackingMetaData: AdTrackingMetaData?,
        from: AddToCartFrom?,
    ) {
        if (newQuantity == 0) {
            cancellableRemoveFromShoppingCart(product, oldQuantity)
        } else {
            viewModel.updateItemQuantity(product, newQuantity, oldQuantity)
        }
    }

    private fun cancellableRemoveFromShoppingCart(product: Product, oldQuantity: Int) {
        viewModel.updateItemQuantity(product, 0, oldQuantity)
        displaySnackbar(
            messageRes = R.string.shopping_cart_cancel_deletion_message,
            actionLabelRes = R.string.shopping_cart_cancel_deletion_action,
            duration = Snackbar.LENGTH_LONG,
        ) {
            viewModel.updateItemQuantity(product, oldQuantity)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val deliveries = intent?.getParcelableExtra<Deliveries>(DELIVERIES_PARAM)

        val checkoutConflicts: CheckoutConflicts? =
            intent?.getParcelableExtra(CHECKOUT_CONFLICTS_PARAM)

        if (checkoutConflicts != null) {
            supportActionBar?.setDisplayHomeAsUpEnabled(true)
            title = getString(R.string.checkout_conflict_activity)
            injector.appComponent().inject(this)
            viewModel = getViewModel {
                vmFactory.supply(
                    deliveries = deliveries,
                    tagContext = tagContext,
                    conflicts = checkoutConflicts,
                )
            }
            bindings.model = viewModel
            viewModel.shouldFinishActivityListener = this

            viewModel.updateData()

            val itemViewCallbacks = object : CheckOutConflictCallbacks {
                override fun onQuantityClick(item: Item) = showQuantityPicker(item)
                override fun onReplaceClick(item: Item) = replaceProduct(item)
                override fun onDeleteAll() = onDeleteUnavailableItems()
            }

            viewModel.unavailableProductsList.observe(
                this,
                Observer {
                    if (bindings.rcvLstProducts.adapter == null) {
                        conflictAdapter = CheckoutConflictAdapter(it, itemViewCallbacks)
                        bindings.rcvLstProducts.apply {
                            layoutManager = LinearLayoutManager(this@CheckoutConflictActivity)
                            addItemDecoration(
                                MaterialDividerItemDecoration(
                                    context,
                                    MaterialDividerItemDecoration.VERTICAL,
                                ),
                            )
                            ItemTouchHelper(
                                SwipeDismissCallbacks(
                                    context = context,
                                    isDismissable = { position ->
                                        !(
                                            conflictAdapter?.getItem(
                                                position,
                                            )?.isHeaderView
                                            )!!
                                    },
                                    deleteItem = { position ->
                                        if (!(conflictAdapter?.getItem(position)?.isHeaderView)!!) {
                                            conflictAdapter?.let {
                                                onDeleteProduct(
                                                    (
                                                        it.getItem(
                                                            position,
                                                        ) as UiConflictCartItem
                                                        ).cartItem,
                                                )
                                            }
                                            conflictAdapter?.removeItemAt(position)
                                        }
                                    },
                                ),
                            ).attachToRecyclerView(this)
                            adapter = conflictAdapter
                        }
                    } else {
                        conflictAdapter?.updateData(it)
                    }
                },
            )

            val bottomSheetBehaviour = BottomSheetBehavior.from(bindings.shoppingCartV2Footer)

            bindings.shoppingCartV2Footer.setContent {
                val state = viewModel.state.collectAsStateWithLifecycle()
                MonInterTheme {
                    CheckoutFooter(
                        state = state.value.copy(onClick = ::onNextButtonClick),
                        bottomSheetBehaviour = bottomSheetBehaviour,
                    )
                }
            }
        } else {
            finish()
        }
    }

    private fun onDeleteUnavailableItems() {
        val undoRemove = viewModel.deleteUnavailableItems()
        displaySnackbar(
            messageRes = if (undoRemove.size > 1) {
                R.string.shopping_cart_cancel_deletion_message_list
            } else {
                R.string.shopping_cart_cancel_deletion_message
            },
            actionLabelRes = R.string.shopping_cart_cancel_deletion_action,
            duration = Snackbar.LENGTH_LONG,
        ) {
            viewModel.addListOfProductToCart(undoRemove)
        }

        finishActivity()
    }

    private fun replaceProduct(shoppingCartItem: Item) {
        tagManager.tagEvent(
            appellant = getString(R.string.interaction_cart_replace_product),
            eventLabel = shoppingCartItem.product.idProduit,
        )
        goTo(
            RecommendationActivity.createIntent(
                this,
                shoppingCartItem.product,
                isReplaceScope = true,
                RecommendationScreenTag.CART,
            ),
            REPLACE_REQUEST_CODE,
        )
    }

    private fun onDeleteProduct(shoppingCartItem: Item) {
        cancellableRemoveFromShoppingCart(
            shoppingCartItem.product,
            shoppingCartItem.quantityIncrementCount,
        )
    }

    private fun onNextButtonClick() {
        viewModel.unavailableProductsList.value?.filterIsInstance<UiConflictCartItem>()
            ?.map { it.cartItem.product.idProduit }?.map {
                tagManager.tagEvent(
                    appellant = getString(R.string.interaction_cart_continue_without_replace),
                    eventLabel = it,
                )
            }
        when (val redirection = viewModel.getRedirectionOnActionButton()) {
            is ToDeliveryMethods -> {
                finishActivity(
                    code = CODE_GO_TO_DELIVERY_METHODS,
                    intent = Intent().putExtra(DELIVERIES_PARAM, redirection.deliveries),
                )
            }
            is ToShoppingCart -> {
                onDeleteUnavailableItems()
            }
            is Undefined -> {
                finishActivity()
            }
        }
    }

    private fun finishActivity(code: Int = Activity.RESULT_OK, intent: Intent = Intent()) {
        setResult(code, intent)
        finish()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        when (requestCode) {
            REPLACE_REQUEST_CODE -> {
                if (resultCode != Activity.RESULT_OK) return
                viewModel.updateData()
                displaySnackbar(
                    messageRes = R.string.product_replace_success,
                    duration = Snackbar.LENGTH_LONG,
                )
            }
        }
    }

    override fun onShouldFinishActivity() {
        finishActivity()
    }
}
