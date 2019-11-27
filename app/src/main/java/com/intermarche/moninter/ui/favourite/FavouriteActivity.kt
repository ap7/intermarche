package com.intermarche.moninter.ui.favourite

import android.app.Activity
import android.os.Bundle
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.FavouriteActivityBinding
import com.intermarche.moninter.domain.store.user.StoreStatus
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.account.signup.SignUpCredentialsActivity
import com.intermarche.moninter.ui.favourite.FavouriteViewModel.Callback
import com.intermarche.moninter.ui.home.v2.HomeActivity
import com.intermarche.moninter.ui.store.StoreLocatorActivity
import com.intermarche.moninter.ui.store.handleStoreStatus
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.launchSignInFragment
import io.reactivex.disposables.CompositeDisposable
import javax.inject.Inject

class FavouriteActivity : ShoppingCartToolbarActivity(R.layout.favourite_activity, Type.FAVOURITES, true), Callback {


    @Inject lateinit var favouriteViewModelFactory: FavouriteViewModelFactory

    lateinit var favouriteViewModel: FavouriteViewModel

    var disposable = CompositeDisposable()

    companion object {
        fun createIntent(source: Activity) = source.intentFor<FavouriteActivity>()
    }

    private val bindings by bind<FavouriteActivityBinding>(R.id.favourite_activity_layout)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        favouriteViewModel = getViewModel {
            favouriteViewModelFactory.supply()
        }
        bindings.model = favouriteViewModel
        favouriteViewModel.callback = this
    }

    override fun onResume() {
        super.onResume()
        tagManager.sendFavouritesBottomBarNavigationTag()
    }

    override fun onBackPressed() {
        if (isTaskRoot) {
            goTo(HomeActivity.createIntent(this))
            finish()
        } else {
            super.onBackPressed()
        }
    }

    override fun launchFavouriteProductsActivity() {
        goTo(FavouriteProductsActivity.createIntent(this))
    }

    override fun launchFavouriteListsActivity() {
        goTo(FavouriteShoppingListsActivity.createIntent(this))
    }

    override fun onChangePdv() {
        goTo(StoreLocatorActivity.createIntent(this))
    }

    override fun onSignUpClick() {
        goTo(SignUpCredentialsActivity.createIntent(this))
    }

    override fun onSignInClick() {
        launchSignInFragment()
    }

    override fun handleStoreState(storeStatus: StoreStatus) {
        handleStoreStatus(storeStatus)
    }
}