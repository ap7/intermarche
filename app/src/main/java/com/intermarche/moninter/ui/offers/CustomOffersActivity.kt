package com.intermarche.moninter.ui.offers

import android.content.Context
import android.os.Bundle
import android.view.MenuItem
import androidx.activity.viewModels
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.GenericActivityNocartComposeBinding
import com.intermarche.moninter.domain.store.shop.PROMOTION_SHOP_ID
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.store.shop.view.ShopActivity
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject
import timber.log.Timber

class CustomOffersActivity :
    NavigableActivity(R.layout.generic_activity_nocart_compose, Type.ACCOUNT) {

    companion object {
        fun createIntent(source: Context) = source.intentFor<CustomOffersActivity>()
    }

    @Inject
    lateinit var viewModelFactory: CustomOffersViewModelFactory
    private val viewModel by viewModels<CustomOffersViewModel> { viewModelFactory }

    private val bindings by bind<GenericActivityNocartComposeBinding>(R.id.generic_layout_compose)

    private val listenerCustomOffers: (action: CustomOffersAction) -> Unit = {
        when (it) {
            CustomOffersAction.ClickOffer -> {
                Timber.d("Redirect in future US")
            }
            CustomOffersAction.SeePromotions -> {
                goTo(
                    ShopActivity.createIntent(
                        this,
                        PROMOTION_SHOP_ID,
                        contextType = Type.ACCOUNT
                    )
                )
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        bindings.genericComposeView.setContent {
            MonInterTheme {
                CustomOffersScreen(viewModel, listenerCustomOffers)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.getCustomOffersData()
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) onBackPressed()
        return super.onOptionsItemSelected(item)
    }
}

sealed class CustomOffersAction {
    object ClickOffer : CustomOffersAction()
    object SeePromotions : CustomOffersAction()
}
