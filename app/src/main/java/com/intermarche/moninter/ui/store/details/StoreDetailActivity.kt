package com.intermarche.moninter.ui.store.details

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.viewModels
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.PrivateStoreException
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.fullStoreName
import com.intermarche.moninter.system.createDialerIntent
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.openCustomTab
import com.intermarche.moninter.ui.product.families.endcaps.RoundModalBottomSheetCompose
import com.intermarche.moninter.ui.product.universes.view.ProductUniversesActivity
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.store.SaveStoreITMCartNotEmptyException
import com.intermarche.moninter.ui.store.data.StoreLocatorNavConstant
import com.intermarche.moninter.ui.store.restricted.PrivateStorePasswordDialogFragment
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.launchProspectus
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject

class StoreDetailActivity :
    BaseActivity(R.layout.generic_compose_view),
    PrivateStorePasswordDialogFragment.Callbacks {

    @Inject
    lateinit var factory: StoreDetailViewModelFactory
    private val viewModel by viewModels<StoreDetailViewModel> { factory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        findViewById<ComposeView>(R.id.compose_view).apply {
            setContent {
                val state = viewModel.state.collectAsStateWithLifecycle().value
                MonInterTheme {
                    StoreDetailScreenCompose(storeDetailUiState = state, onAction = {
                        manageAction(it)
                    })
                }
            }
        }
        collectEvents()
        initBottomSheet()
    }

    private fun manageAction(action: StoreDetailActions) {
        when (action) {
            is StoreDetailActions.CallStore -> {
                startActivity(createDialerIntent(action.phoneNumber))
            }

            is StoreDetailActions.ChangeStore -> {
                tagManager.tagEvent(
                    getString(R.string.interaction_store_locator_detail_choose),
                    "${viewModel.storeId}::${action.store.fullStoreName}",
                )
                viewModel.changeStore(false)
            }

            is StoreDetailActions.GoToStore -> {
                viewModel.goToStore()
            }
            is StoreDetailActions.GoToGasStation -> {
                viewModel.goToGasStation()
            }

            StoreDetailActions.GoToShop -> {
                goTo(
                    ProductUniversesActivity.createIntent(this@StoreDetailActivity),
                )
            }

            StoreDetailActions.OnBackPressed -> {
                setResult(RESULT_CANCELED)
                finish()
            }

            is StoreDetailActions.ChangeBottomSheetState -> {
                viewModel.changeBottomSheetState(
                    isExpanded = action.isExpanded,
                    owner = action.content,
                )
            }

            StoreDetailActions.RetryStoreDetailsCall -> {
                viewModel.fetchStoreDetails()
            }

            is StoreDetailActions.RedirectToServiceUrl -> {
                openCustomTab(action.url)
            }

            is StoreDetailActions.GoToProspectus -> {
                launchProspectus(action.paperEnabled, action.prospectus)
            }

            StoreDetailActions.OnGasPriceInfoClicked -> {
                openCustomTab(getString(R.string.store_detail_gas_update_url))
            }
        }
    }

    private fun initBottomSheet() {
        layoutInflater.inflate(
            R.layout.compose_view_container_full,
            findViewById(R.id.generic_compose_view_container),
            true,
        )
        findViewById<ComposeView>(R.id.compose_view_container).setContent {
            MonInterTheme {
                val state = viewModel.state.collectAsStateWithLifecycle()
                val contentType = viewModel.bottomSheetContent.collectAsStateWithLifecycle(
                    initialValue = null,
                )
                RoundModalBottomSheetCompose(
                    sheetOpeningState = viewModel.bottomSheetState,
                ) {
                    when (contentType.value) {
                        BottomSheetContentType.OPENING_DAYS -> {
                            state.value.storeOpenTillMessageUi?.let {
                                StoreOpeningDaysCompose(
                                    state.value,
                                    onAction = { action ->
                                        manageAction(action)
                                    },
                                )
                            }
                        }

                        BottomSheetContentType.GAS_STATION -> {
                            GasStationDetailsCompose(
                                state.value.gasStationDetailsUi,
                                onAction = { action ->
                                    manageAction(action)
                                },
                            )
                        }

                        BottomSheetContentType.STORE_SERVICES -> {
                            state.value.store?.storeGroupedServices?.let {
                                StoreServicesCompose(
                                    it,
                                ) {
                                    manageAction(it)
                                }
                            }
                        }

                        null -> Unit
                    }
                }
            }
        }
    }

    private fun collectEvents() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.event.collect {
                    when (it) {
                        is StoreDetailUiEvent.LastKnownLocationFetch -> {
                            showMap(it.latLon, it.address)
                        }

                        is StoreDetailUiEvent.ChangeStoreFailure -> {
                            manageStoreChangeError(it.throwable)
                        }

                        is StoreDetailUiEvent.ChangeStoreSuccess -> {
                            onStoreSaved(it.store)
                        }
                    }
                }
            }
        }
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.msgStore.collect {
                    dialog = showAlertDialog {
                        setTitle(R.string.store_detail_msg_store_title)
                        setMessage(it)
                        setPositiveButton(R.string.close_dialog) { dialog, _ -> dialog.dismiss() }
                    }
                }
            }
        }
    }

    private fun manageStoreChangeError(throwable: Throwable) {
        when (throwable) {
            is SaveStoreITMCartNotEmptyException -> {
                showAlertDialog {
                    setTitle(getString(R.string.change_store_dialog_title))
                    setMessage(getString(R.string.change_store_dialog_mesage))
                    setNegativeButton(getString(R.string.change_store_dialog_stay)) { _, i ->
                    }
                    setPositiveButton(getString(R.string.change_store_dialog_change)) { _, _ ->
                        viewModel.changeStore(true)
                    }
                }
            }

            is PrivateStoreException -> {
                PrivateStorePasswordDialogFragment.newInstance(
                    throwable.store,
                ).show(supportFragmentManager, "TAG_PRIVATE_STORE")
            }

            else -> displaySnackbar(
                messageRes = R.string.error_operation_failed,
                duration = Snackbar.LENGTH_LONG,
            )
        }
    }

    private fun showMap(lastKnownLocation: LatLon?, address: Store.Address) {
        val uri = if (lastKnownLocation != null) {
            String.format(
                Locale.ENGLISH,
                "http://maps.google.com/maps?saddr=%f,%f&daddr=%f,%f (%s)",
                lastKnownLocation.latitude,
                lastKnownLocation.longitude,
                address.latLon.latitude,
                address.latLon.longitude,
                address.address,
            )
        } else {
            String.format(
                Locale.ENGLISH,
                "http://maps.google.com/maps?daddr=%f,%f (%s)",
                address.latLon.latitude,
                address.latLon.longitude,
                address.address,
            )
        }
        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(uri)))
    }

    override fun onStoreSaved(store: Store) {
        setResult(
            Activity.RESULT_OK,
            Intent().apply {
                putExtra(
                    StoreLocatorNavConstant.EXTRA_STORE,
                    store,
                )
            },
        )
        finish()
    }
}
