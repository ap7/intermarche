package com.intermarche.moninter.ui.recommendation

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.ActivityRecommendationBinding
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.recommendation.RecommendationScope.PRODUCT
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.BaseShoppingCartToolbarActivity
import com.intermarche.moninter.ui.favourite.ChooseBetweenShoppingListsDialogFragment
import com.intermarche.moninter.ui.favourite.ListItemViewModel
import com.intermarche.moninter.ui.favourite.displayConfirmationSnackBar
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerDialog.OnDialogInteractionListener
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class RecommendationActivity : BaseShoppingCartToolbarActivity(R.layout.activity_recommendation), OnDialogInteractionListener, ChooseBetweenShoppingListsDialogFragment.ChooseBetweenShoppingListsDialogFragmentCallback {

    companion object {
        private const val PRODUCT_KEY = "product"
        fun createIntent(source: Activity, product: Product): Intent {
            return source.intentFor<RecommendationActivity>().apply {
                putExtra(PRODUCT_KEY, product)
            }
        }
    }

    @Inject lateinit var viewModelFactory: RecommendationMainViewModelFactoryBuilder
    val viewModel by viewModels<RecommendationMainViewModel> {
        viewModelFactory.build(intent.getParcelableExtra(PRODUCT_KEY))
    }

    override val bindings: ActivityRecommendationBinding by bind(R.id.recommendation_root)


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        initToolbar()
        displayUpAsBack(true)
        showTitle(true)

        bindings.model = viewModel
        bindings.lifecycleOwner = this

        supportFragmentManager.beginTransaction()
                .replace(R.id.list_recommendation_fragment, RecommendationProductListFragment.newInstance(viewModel.productId?:"", PRODUCT))
                .commit()
        toolbar?.setNavigationOnClickListener { finish() }


    }


    override fun onQuantityItemPicked(product: Product, newQuantity: Int, oldQuantity: Int, offerId: String?) {
        viewModel.updateItemQuantity(product, newQuantity, oldQuantity, offerId = offerId)
    }

    override fun onAddToListSuccess(shoppingListItem: ListItemViewModel) {
        displayConfirmationSnackBar(this, shoppingListItem)
    }
}

