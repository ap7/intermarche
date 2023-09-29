package com.intermarche.moninter.ui.account.management.address

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.material3.SnackbarDuration
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.account.address.AddressAutoComplete
import com.intermarche.moninter.domain.account.address.UserAddress
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.account.management.address.autocomplete.AutoCompleteAddressActivity
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.shared.entities.parcelable
import com.intermarche.moninter.ui.utils.SnackBarComposeDataHolder
import com.intermarche.moninter.ui.utils.error.toCommonErrorString
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.launch
import javax.inject.Inject

class EditShippingAddressActivity : BaseActivity(layoutId = R.layout.generic_compose_view) {

    companion object {
        const val INITIAL_ADDRESS_EXTRA = "INITIAL_ADDRESS_EXTRA"
        private const val MAIN_ADDRESS_EXTRA = "MAIN_ADDRESS_EXTRA"
        private const val IS_FROM_CHECKOUT = "IS_FROM_CHECKOUT"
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

    private val autoCompleteAddressLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            when (it.resultCode) {
                RESULT_OK -> {
                    it.data?.parcelable<AddressAutoComplete>(
                        AutoCompleteAddressActivity.COMPLETE_ADDRESS_KEY,
                    )?.let { completeAddress ->
                        viewModel.updateStateWithAddress(completeAddress)
                    }
                }
            }
        }

    val viewModelFactory by lazy {
        EditShippingAddressViewModelFactory(
            editShippingAddressViewModelAssets,
        )
    }

    private val viewModel: EditShippingAddressViewModel by viewModels {
        viewModelFactory
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)

        viewModel.setInitialState(
            initialAddress = intent.getParcelableExtra(INITIAL_ADDRESS_EXTRA),
            isActiveAddress = intent.getBooleanExtra(MAIN_ADDRESS_EXTRA, false),
        )

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.singleEvent.collect {
                    when (it) {
                        is EditShippingAddressViewModel.SingleEvent.Finish -> {
                            it.result?.let { setResult(it) }
                            finish()
                        }

                        else -> {}
                    }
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
                        onChangeLabel = ::onChangeLabel,
                        onSelectIsFlat = ::onSelectIsFlat,
                        onSelectHasElevator = ::onSelectHasElevator,
                        onChangeComment = ::onChangeComment,
                        onChangeDigiCode = ::onChangeDigiCode,
                        onSelectFloorOption = ::onSelectFloorOption,
                        onSelectSupplement = ::onSelectSupplement,
                        onSelectIsMainAddress = ::onSelectIsMainAddress,
                        onValidate = ::onValidate,
                        onDelete = ::onDelete,
                        onClickAddressInput = {
                            autoCompleteAddressLauncher.launch(
                                AutoCompleteAddressActivity.createIntent(
                                    source = this@EditShippingAddressActivity,
                                    isFromCheckout = true,
                                    inputAddress = viewModel.state.value.addressInput,
                                ),
                            )
                        },
                    )
                }
            }
        }
    }
}
