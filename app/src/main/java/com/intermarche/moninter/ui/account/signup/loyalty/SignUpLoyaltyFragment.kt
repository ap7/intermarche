package com.intermarche.moninter.ui.account.signup.loyalty

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.intermarche.moninter.domain.loyalty.LoyaltyTosData
import com.intermarche.moninter.ui.BaseBarCodeScannerActivity
import com.intermarche.moninter.ui.BaseFragment
import com.intermarche.moninter.ui.account.loyalty.LoyaltyTosActivity
import com.intermarche.moninter.ui.account.loyalty.SimpleBarCodeScannerActivity
import com.intermarche.moninter.ui.account.signup.SignUpFlowSharedViewModel
import com.intermarche.moninter.ui.account.signup.SignUpFlowSharedViewModelFactory
import com.intermarche.moninter.ui.account.signup.SignUpStepCompose
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.shared.entities.parcelable
import com.intermarche.moninter.ui.utils.navigateBackWithNavControllerOrCloseHostActivity
import com.intermarche.moninter.utils.injector
import kotlinx.coroutines.launch
import proguard.annotation.Keep
import javax.inject.Inject

class SignUpLoyaltyFragment : BaseFragment() {

    @Inject
    lateinit var activityViewModelFactory: SignUpFlowSharedViewModelFactory
    private val activityViewModel by activityViewModels<SignUpFlowSharedViewModel> {
        activityViewModelFactory
    }

    private val viewModelFactory: SignUpLoyaltyViewModelFactory = SignUpLoyaltyViewModelFactory()
    private val viewModel by viewModels<SignUpLoyaltyViewModel> { viewModelFactory }

    private val tosLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            val tos = it.data?.parcelable<LoyaltyTosData>(LoyaltyTosActivity.TOS_EXTRA_KEY)
            tos?.let { viewModel.updateLoyaltyStateWithCGUResult(true, it) }
        }

    private val cardScannerLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            val code = it.data?.getStringExtra(BaseBarCodeScannerActivity.EXTRA_BARCODE)
            viewModel.checkAndUpdateCardNumber(code ?: "")
        }

    private val loyaltyEvent: (LoyaltySingleEvent) -> Unit = {
        when (it) {
            is LoyaltySingleEvent.OnLoyaltyChoice -> {
                viewModel.updateLoyaltyChoice(it.uiLoyaltyChoiceState)
            }

            LoyaltySingleEvent.ScanCard -> {
                cardScannerLauncher.launch(
                    SimpleBarCodeScannerActivity.createIntent(requireActivity(), null),
                )
            }

            LoyaltySingleEvent.ShowCGU -> {
                tosLauncher.launch(
                    LoyaltyTosActivity.createIntent(source = requireActivity(), withResult = true),
                )
            }

            is LoyaltySingleEvent.OnCheckCGU -> {
                viewModel.updateLoyaltyStateWithCGUResult(it.value)
            }

            is LoyaltySingleEvent.OnCardNumberChange -> {
                viewModel.checkAndUpdateCardNumber(it.number)
            }
        }
    }

    private val loyaltySignupEvent: (LoyaltySignUpSingleEvent) -> Unit = {
        when (it) {
            LoyaltySignUpSingleEvent.Back -> {
                navigateBackWithNavControllerOrCloseHostActivity()
            }

            LoyaltySignUpSingleEvent.Validate -> {
                viewModel.checkLoyaltyValid()
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        injector.appComponent().inject(this)
        viewModel.initLoyaltyState(activityViewModel.signUpFlowState.loyaltyChoice)
        activityViewModel.updateStep(SignUpStepCompose.Loyalty)
        collectEvents()
        return ComposeView(requireContext()).apply {
            setContent {
                MonInterTheme {
                    SignUpLoyaltyCompose(
                        stepState = activityViewModel.stepState.collectAsStateWithLifecycle().value,
                        cardUiState = viewModel.observeState(),
                        event = loyaltyEvent,
                        onUserAction = loyaltySignupEvent,
                    )
                }
            }
        }
    }

    private fun collectEvents() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.singleEvent.collect {
                    when (it) {
                        SingleEvent.LoyaltyValidationSuccess -> {
                            viewModel.getSelectedChoice()?.let {
                                activityViewModel.updateStateWithLoyaltyChoice(it)
                                findNavController().navigate(
                                    SignUpLoyaltyFragmentDirections.fromLoyaltyToOptins(),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Keep
sealed class LoyaltySignUpSingleEvent {
    object Validate : LoyaltySignUpSingleEvent()
    object Back : LoyaltySignUpSingleEvent()
}
