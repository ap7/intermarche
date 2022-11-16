package com.intermarche.moninter.ui.account.management.address

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.compose.material3.SnackbarDuration
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.lifecycleScope
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.account.UserAddress
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.utils.SnackBarComposeDataHolder
import com.intermarche.moninter.ui.utils.error.toCommonErrorString
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject
import kotlinx.coroutines.flow.mapNotNull

class EditShippingAddressActivity : BaseActivity(layoutId = R.layout.generic_compose_view) {

    companion object {
        const val INITIAL_ADDRESS_EXTRA = "INITIAL_ADDRESS_EXTRA"
        private const val MAIN_ADDRESS_EXTRA = "MAIN_ADDRESS_EXTRA"
        fun createIntent(
            source: Context,
            address: UserAddress? = null,
            isMainAddress: Boolean? = null,
            restrictToCurrentStore: Boolean = false
        ): Intent {
            return if (FeatureFlippingConfig.isAddressRectificationEnabled()) {
                source.intentFor<EditShippingAddressActivity>().apply {
                    address?.let { putExtra(INITIAL_ADDRESS_EXTRA, address) }
                    putExtra(MAIN_ADDRESS_EXTRA, isMainAddress)
                }
            } else AccountEditShippingAddressActivity.createIntent(
                source,
                address,
                isMainAddress ?: false,
                restrictToCurrentStore
            )
        }
    }

    @Inject
    lateinit var viewModelFactory: EditShippingAddressViewModelFactory

    private val viewModel: EditShippingAddressViewModel by viewModels { viewModelFactory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)

        viewModel.setInitialState(
            initialAddress = intent.getParcelableExtra(INITIAL_ADDRESS_EXTRA),
            isActiveAddress = intent.getBooleanExtra(MAIN_ADDRESS_EXTRA, false)
        )

        lifecycleScope.launchWhenStarted {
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

        val snackbarMessages = viewModel.singleEvent.mapNotNull {
            if (it is EditShippingAddressViewModel.SingleEvent.ShowError) {
                SnackBarComposeDataHolder(
                    it.throwable.toCommonErrorString(resources, isWriteOperation = true),
                    SnackbarDuration.Long
                )
            } else null
        }

        findViewById<ComposeView>(R.id.compose_view).setContent {
            MonInterTheme {
                viewModel.apply {
                    val state = state.collectAsState()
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
                        onDismissAddressNotFoundPopup = ::onDismissAddressNotFoundPopup,
                        onChangeAutocompleteErrorMainAddress = ::onChangeAutocompleteErrorMainAddress,
                        onChangeAutocompleteErrorZipcode = ::onChangeAutocompleteErrorZipcode,
                        onChangeAutocompleteErrorCity = ::onChangeAutocompleteErrorCity,
                        onClickValidateAutocompleteErrorAddress =
                        ::onClickValidateAutocompleteErrorAddress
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
}
