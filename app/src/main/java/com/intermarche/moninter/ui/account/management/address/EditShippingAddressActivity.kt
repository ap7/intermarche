package com.intermarche.moninter.ui.account.management.address

import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.os.Bundle
import androidx.activity.viewModels
import androidx.compose.material3.SnackbarDuration
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.account.address.UserAddress
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.tools.environmentswitch.UrlEnvConfig
import com.intermarche.moninter.tools.isNetworkAvailable
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.checkout.delivery.DeliveryMethodsActivity
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.openCustomTab
import com.intermarche.moninter.ui.utils.CourbeIsoHelper
import com.intermarche.moninter.ui.utils.SnackBarComposeDataHolder
import com.intermarche.moninter.ui.utils.error.toCommonErrorString
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import kotlinx.coroutines.flow.mapNotNull
import javax.inject.Inject

class EditShippingAddressActivity : BaseActivity(layoutId = R.layout.generic_compose_view) {

    companion object {
        const val INITIAL_ADDRESS_EXTRA = "INITIAL_ADDRESS_EXTRA"
        private const val MAIN_ADDRESS_EXTRA = "MAIN_ADDRESS_EXTRA"
        private const val IS_FROM_CHECKOUT = "IS_FROM_CHECKOUT"
        private const val LATITUDE_QUERY_PARAM = "lat"
        private const val LONGITUDE_QUERY_PARAM = "lng"
        private const val COURBE_ISO_ERROR = "mapError"
        fun createIntent(
            source: Context,
            address: UserAddress? = null,
            isMainAddress: Boolean? = null,
            restrictToCurrentStore: Boolean = false,
            isFromCheckout: Boolean = false,
        ): Intent {
            return if (FeatureFlippingConfig.isAddressRectificationEnabled()) {
                source.intentFor<EditShippingAddressActivity>().apply {
                    address?.let { putExtra(INITIAL_ADDRESS_EXTRA, address) }
                    putExtra(MAIN_ADDRESS_EXTRA, isMainAddress)
                    putExtra(IS_FROM_CHECKOUT, isFromCheckout)
                }
            } else {
                AccountEditShippingAddressActivity.createIntent(
                    source,
                    address,
                    isMainAddress ?: false,
                    restrictToCurrentStore,
                )
            }
        }
    }

    @Inject
    lateinit var editShippingAddressViewModelAssets: EditShippingAddressViewModelAsset

    @Inject
    lateinit var urlEnvConfig: UrlEnvConfig

    val viewModelFactory by lazy {
        EditShippingAddressViewModelFactory(
            editShippingAddressViewModelAssets,
            if (intent.getBooleanExtra(IS_FROM_CHECKOUT, false)) {
                AddressFreeEntryScope.CHECKOUT
            } else {
                AddressFreeEntryScope.ACCOUNT
            },
        )
    }

    private val viewModel: EditShippingAddressViewModel by viewModels {
        viewModelFactory
    }

    override fun onNewIntent(intent: Intent?) {
        intent?.data?.let {
            if (it.encodedPath?.contains(COURBE_ISO_ERROR) == true) {
                viewModel.addressFreeEntryViewModel.onLocationRetrieveError()
            } else {
                viewModel.addressFreeEntryViewModel.onLocationRetrieved(
                    it.getQueryParameter(LATITUDE_QUERY_PARAM).orEmpty(),
                    it.getQueryParameter(LONGITUDE_QUERY_PARAM).orEmpty(),
                )
            }
        }
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)

        viewModel.setInitialState(
            initialAddress = intent.getParcelableExtra(INITIAL_ADDRESS_EXTRA),
            isActiveAddress = intent.getBooleanExtra(MAIN_ADDRESS_EXTRA, false),
        )

        lifecycleScope.launchWhenStarted {
            viewModel.singleEvent.collect {
                when (it) {
                    is EditShippingAddressViewModel.SingleEvent.Finish -> {
                        it.result?.let { setResult(it) }
                        finish()
                    }
                    is EditShippingAddressViewModel.SingleEvent.RetrieveLocation -> {
                        handleCourbeIsoRedirection(it)
                    }
                    else -> {}
                }
            }
        }

        val snackbarMessages = viewModel.singleEvent.mapNotNull {
            if (it is EditShippingAddressViewModel.SingleEvent.ShowError) {
                SnackBarComposeDataHolder(
                    it.throwable.toCommonErrorString(resources, isWriteOperation = true),
                    SnackbarDuration.Long,
                )
            } else {
                null
            }
        }

        findViewById<ComposeView>(R.id.compose_view).setContent {
            MonInterTheme {
                viewModel.apply {
                    val state = state.collectAsStateWithLifecycle()
                    EditShippingAddressCompose(
                        state = state.value,
                        snackbarData = snackbarMessages,
                        onClickBack = ::onClickBack,
                        onAddressChanged = ::onAddressChanged,
                        onChangeLabel = ::onChangeLabel,
                        onSelectIsFlat = ::onSelectIsFlat,
                        onSelectHasElevator = ::onSelectHasElevator,
                        onChangeComment = ::onChangeComment,
                        onChangeDigiCode = ::onChangeDigiCode,
                        onSelectFloorOption = ::onSelectFloorOption,
                        onSelectSuggestion = ::onSelectSuggestion,
                        onSelectSupplement = ::onSelectSupplement,
                        onSelectIsMainAddress = ::onSelectIsMainAddress,
                        onValidate = ::onValidate,
                        onDelete = ::onDelete,
                        onClickAddressInput = ::onClickAddressInput,
                        onClickCloseSuggestions = ::onClickCloseSuggestions,
                        addressFreeEntryViewModel = viewModel.addressFreeEntryViewModel,
                        onDismissRetrieveLocation = { onDismissRetrieveLocation() },
                    )
                }
            }
        }
    }

    override fun onBackPressed() {
        if (viewModel.state.value.showSearchView) {
            viewModel.onClickCloseSuggestions()
        } else {
            super.onBackPressed()
        }
    }

    private fun onDismissRetrieveLocation() {
        finish()
        goTo(
            DeliveryMethodsActivity.createIntent(this@EditShippingAddressActivity)
                .apply {
                    addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                },
        )
    }

    private fun handleCourbeIsoRedirection(
        event: EditShippingAddressViewModel.SingleEvent.RetrieveLocation,
    ) {
        if ((getSystemService(CONNECTIVITY_SERVICE) as ConnectivityManager).isNetworkAvailable()) {
            startCourbeIsoGeolocation(event)
        } else {
            viewModel.addressFreeEntryViewModel.onLocationRetrieveError()
        }
    }

    private fun startCourbeIsoGeolocation(
        locationEvent: EditShippingAddressViewModel.SingleEvent.RetrieveLocation,
    ) {
        openCustomTab(
            url = CourbeIsoHelper.buildCourbeIsoGeolocationMapUri(
                path = urlEnvConfig.courbeIsoCoordinatesUrl,
                address = locationEvent.address,
                zipCode = locationEvent.zipCode,
                city = locationEvent.city,
            ),
        )
    }
}
