package com.intermarche.moninter.ui.offers

import android.content.Context
import android.os.Bundle
import android.view.MenuItem
import androidx.activity.viewModels
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager.PDMData.CUSTOM_OFFERS_ALL
import com.intermarche.moninter.analytics.TagManager.PDMData.CUSTOM_OFFERS_EMPTY
import com.intermarche.moninter.analytics.TagManager.PDMData.CUSTOM_OFFERS_ERROR
import com.intermarche.moninter.analytics.TagManager.PDMData.CUSTOM_OFFERS_FAV
import com.intermarche.moninter.analytics.TagManager.PDMData.CUSTOM_OFFERS_FAV_EMPTY
import com.intermarche.moninter.databinding.GenericActivityNocartComposeBinding
import com.intermarche.moninter.domain.store.shop.PROMOTION_SHOP_ID
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.account.management.discount.AccountAdvantagesActivity
import com.intermarche.moninter.ui.account.management.preferences.NotificationsActivity
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.store.shop.view.ShopActivity
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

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
            is CustomOffersAction.ClickOffer -> {
                tagManager.sendOfferDetailClick(it.offer.title)
                goTo(CustomOfferProductsActivity.createIntent(this, it.offer))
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
            is CustomOffersAction.ClickFavorite -> {
                viewModel.favoriteOffer(it.offer)
            }
            CustomOffersAction.SeenLastFavOffer -> {
                viewModel.loadMoreFav()
            }
            CustomOffersAction.SeenLastOffer -> {
                viewModel.loadMore()
            }
            CustomOffersAction.RetryFavOffers, CustomOffersAction.RetryOffers -> {
                viewModel.initOffersData()
            }
            CustomOffersAction.ChangedPrefs -> {
                goTo(intentFor<NotificationsActivity>())
            }
        }
    }

    private val listenerTracking: (action: CustomOffersTracking) -> Unit = {
        viewModel.storeLastScreenView(it.key)
        tagManager.tagScreenView(it.key)
        if (viewModel.canTagOffersCount()) {
            tagManager.sendOffersCount(viewModel.maxOffers.toString())
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        bindings.genericComposeView.setContent {
            MonInterTheme {
                CustomOffersScreen(viewModel, listenerCustomOffers, listenerTracking)
            }
        }
        viewModel.trackingScreen.observe(this) {
            listenerTracking.invoke(it)
        }
        viewModel.trackingInteraction.observe(this) { interaction ->
            when (interaction) {
                is CustomOffersTrackingInteraction.FavInteraction -> {
                    tagManager.sendFavOfferClick(interaction.fav, interaction.brand)
                }
                is CustomOffersTrackingInteraction.OffersLoaded -> {
                    tagManager.sendOffersCount(interaction.nb)
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.initOffersData()
        viewModel.lastScreenView?.let {
            tagManager.tagScreenView(it)
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) onBackPressed()
        return super.onOptionsItemSelected(item)
    }

    override fun onBackPressed() {
        handleBack(AccountAdvantagesActivity.createIntent(this))
    }
}

sealed class CustomOffersAction {
    class ClickOffer(val offer: CustomOfferUIData) : CustomOffersAction()
    class ClickFavorite(val offer: CustomOfferUIData) : CustomOffersAction()
    object SeePromotions : CustomOffersAction()
    object ChangedPrefs : CustomOffersAction()
    object SeenLastOffer : CustomOffersAction()
    object SeenLastFavOffer : CustomOffersAction()
    object RetryOffers : CustomOffersAction()
    object RetryFavOffers : CustomOffersAction()
}

sealed class CustomOffersTracking(val key: String) {
    object AllOffers : CustomOffersTracking(CUSTOM_OFFERS_ALL)
    object NoOffers : CustomOffersTracking(CUSTOM_OFFERS_EMPTY)
    object FavOffers : CustomOffersTracking(CUSTOM_OFFERS_FAV)
    object NoFavOffers : CustomOffersTracking(CUSTOM_OFFERS_FAV_EMPTY)
    object Error : CustomOffersTracking(CUSTOM_OFFERS_ERROR)
}

sealed class CustomOffersTrackingInteraction {
    class FavInteraction(val brand: String, val fav: Boolean) : CustomOffersTrackingInteraction()
    class OffersLoaded(val nb: String) : CustomOffersTrackingInteraction()
}
