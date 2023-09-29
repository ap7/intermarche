package com.intermarche.moninter.ui.account.management.address.autocomplete

import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.os.Bundle
import androidx.activity.viewModels
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.tools.isNetworkAvailable
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.checkout.delivery.DeliveryMethodsActivity
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.openCustomTab
import com.intermarche.moninter.ui.utils.CourbeIsoHelper
import com.intermarche.moninter.ui.utils.error.toCommonErrorString
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import kotlinx.coroutines.launch
import javax.inject.Inject

class AutoCompleteAddressActivity : BaseActivity(R.layout.generic_compose_view) {

    @Inject
    lateinit var factory: AutoCompleteViewModelFactory
    private val viewModel by viewModels<AutoCompleteAddressViewModel> { factory }

    companion object {
        const val IS_FROM_CHECKOUT = "IS_FROM_CHECKOUT"
        private const val LATITUDE_QUERY_PARAM = "lat"
        private const val LONGITUDE_QUERY_PARAM = "lng"
        private const val COURBE_ISO_ERROR = "mapError"
        const val COMPLETE_ADDRESS_KEY = "COMPLETE_ADDRESS_KEY"
        const val INPUT_ADDRESS_KEY = "INPUT_ADDRESS_KEY"
        fun createIntent(
            source: Context,
            isFromCheckout: Boolean = false,
            inputAddress: String? = null,
        ) =
            source.intentFor<AutoCompleteAddressActivity>().apply {
                putExtra(IS_FROM_CHECKOUT, isFromCheckout)
                inputAddress?.let {
                    putExtra(INPUT_ADDRESS_KEY, inputAddress)
                }
            }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        findViewById<ComposeView>(R.id.compose_view).apply {
            setContent {
                MonInterTheme {
                    AutoCompleteAddressScreenCompose(
                        state = viewModel.uiState.collectAsStateWithLifecycle().value,
                        addressFreeEntryViewModel = viewModel.addressFreeEntryViewModel,
                        event = {
                            when (it) {
                                is UserInteractions.OnAddressInputChange -> {
                                    viewModel.onAddressChanged(it.address)
                                }

                                UserInteractions.OnBackPressed -> {
                                    viewModel.onClickCloseSuggestions()
                                }

                                is UserInteractions.OnSelectSuggestion -> {
                                    viewModel.onSelectSuggestion(it.suggestion)
                                }

                                UserInteractions.OnDismissRetrieveLocation -> {
                                    onDismissRetrieveLocation()
                                }
                            }
                        },
                    )
                }
            }
        }
        collectEvents()
    }

    private fun collectEvents() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiEvent.collect {
                    when (it) {
                        is Events.Finish -> {
                            Intent().apply {
                                if (it.result == RESULT_OK) {
                                    viewModel.uiState.value.selectedAddress?.let {
                                        putExtra(COMPLETE_ADDRESS_KEY, it)
                                        setResult(RESULT_OK, this)
                                    } ?: setResult(RESULT_CANCELED)
                                } else {
                                    setResult(RESULT_CANCELED)
                                }
                            }
                            finish()
                        }

                        is Events.RetrieveLocation -> {
                            handleCourbeIsoRedirection(it)
                        }

                        is Events.ShowError -> {
                            displaySnackbar(
                                messageString = it.throwable.toCommonErrorString(
                                    resources,
                                    isWriteOperation = true,
                                ),
                                duration = Snackbar.LENGTH_LONG,
                            )
                        }
                    }
                }
            }
        }
    }

    private fun handleCourbeIsoRedirection(
        event: Events.RetrieveLocation,
    ) {
        if ((getSystemService(CONNECTIVITY_SERVICE) as ConnectivityManager).isNetworkAvailable()) {
            startCourbeIsoGeolocation(event)
        } else {
            viewModel.addressFreeEntryViewModel.onLocationRetrieveError()
        }
    }

    private fun startCourbeIsoGeolocation(
        locationEvent: Events.RetrieveLocation,
    ) {
        openCustomTab(
            url = CourbeIsoHelper.buildCourbeIsoGeolocationMapUri(
                path = viewModel.courbeIsoUrl,
                address = locationEvent.address,
                zipCode = locationEvent.zipCode,
                city = locationEvent.city,
            ),
        )
    }

    private fun onDismissRetrieveLocation() {
        finish()
        goTo(
            DeliveryMethodsActivity.createIntent(this)
                .apply {
                    addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                },
        )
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
}
