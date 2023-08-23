package com.intermarche.moninter.ui.favourite

import android.app.Activity
import android.os.Bundle
import androidx.activity.viewModels
import androidx.lifecycle.Observer
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.FavouriteActivityBinding
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.NavigableShoppingCartToolbarActivity
import com.intermarche.moninter.ui.account.management.offline.OfflineScreenActionDelegate
import com.intermarche.moninter.ui.account.management.offline.OfflineScreenActionDelegateImpl
import com.intermarche.moninter.ui.account.management.offline.OfflineScreenCompose
import com.intermarche.moninter.ui.account.signup.credentials.SignUpCredentialsActivity
import com.intermarche.moninter.ui.favourite.FavouriteCallback.HandleStoreState
import com.intermarche.moninter.ui.favourite.FavouriteCallback.LaunchFavouriteListsActivity
import com.intermarche.moninter.ui.favourite.FavouriteCallback.LaunchFavouriteProductsActivity
import com.intermarche.moninter.ui.favourite.FavouriteCallback.LaunchMemoActivity
import com.intermarche.moninter.ui.favourite.FavouriteCallback.OnChangePdv
import com.intermarche.moninter.ui.favourite.FavouriteCallback.OnSignInClick
import com.intermarche.moninter.ui.favourite.FavouriteCallback.OnSignUpClick
import com.intermarche.moninter.ui.favourite.memo.GroceryMemoActivity
import com.intermarche.moninter.ui.scan.ScanHistoryActivity
import com.intermarche.moninter.ui.splash.view.LoginProvider
import com.intermarche.moninter.ui.store.data.StoreType
import com.intermarche.moninter.ui.store.handleStoreStatus
import com.intermarche.moninter.ui.store.storeLocator.StoreLocatorActivityResultContract
import com.intermarche.moninter.ui.store.storeLocator.StoreLocatorLauncherParams
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.launchSignInFragment
import com.intermarche.moninter.utils.show
import io.reactivex.disposables.CompositeDisposable
import javax.inject.Inject

class FavouriteActivity :
    NavigableShoppingCartToolbarActivity(R.layout.favourite_activity, Type.QUICK_SHOPPING, false),
    OfflineScreenActionDelegate by OfflineScreenActionDelegateImpl() {

    @Inject
    lateinit var favouriteViewModelFactory: FavouriteViewModelFactory

    private val favouriteViewModel: FavouriteViewModel by viewModels { favouriteViewModelFactory }

    var disposable = CompositeDisposable()

    companion object {
        fun createIntent(source: Activity) = source.intentFor<FavouriteActivity>()
    }

    val bindings by bind<FavouriteActivityBinding>(R.id.favourite_activity_layout)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        bindings.model = favouriteViewModel
        favouriteViewModel.callback.observe(
            this,
            Observer {
                when (it) {
                    is HandleStoreState -> handleStoreStatus(it.storeStatus)
                    LaunchFavouriteListsActivity -> goTo(
                        FavouriteShoppingListsActivity.createIntent(
                            this,
                        ),
                    )

                    LaunchFavouriteProductsActivity -> goTo(
                        FavouriteProductsActivity.createIntent(
                            this,
                        ),
                    )

                    OnChangePdv -> goTo(
                        StoreLocatorActivityResultContract().createIntent(
                            this,
                            StoreLocatorLauncherParams(StoreType.DRIVE),
                        ),
                    )

                    OnSignInClick -> {
                        launchSignInFragment()
                    }

                    OnSignUpClick -> goTo(SignUpCredentialsActivity.createIntent(this))
                    LaunchMemoActivity -> goTo(GroceryMemoActivity.createIntent(this))
                    FavouriteCallback.LaunchScanHistoryActivity -> goTo(
                        ScanHistoryActivity.createIntent(
                            this,
                        ),
                    )
                }
            },
        )
    }

    override fun onResume() {
        super.onResume()
        if (!favouriteViewModel.isConnected) {
            if (FeatureFlippingConfig.isSocialLoginWithGoogleEnabled() ||
                FeatureFlippingConfig.isSocialLoginWithAppleEnabled()
            ) {
                bindings.offlineScreenCompose.apply {
                    setContent {
                        OfflineScreenCompose(
                            providers = listOf(
                                LoginProvider.Google(),
                                LoginProvider.Apple(),
                                LoginProvider.ITM(),
                            ).filter { it.isActivated },
                            onUserAction = {
                                handleActions(
                                    this@FavouriteActivity,
                                    it,
                                    tagManager = tagManager,
                                )
                            },
                        )
                    }
                    show()
                }
            } else {
                bindings.offlineScreenCompose.go()
                favouriteViewModel.showNotConnectedEmptyState()
            }
        } else {
            bindings.offlineScreenCompose.go()
            favouriteViewModel.observeStoreState()
        }
    }
}
