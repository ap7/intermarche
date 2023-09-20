package com.intermarche.moninter.ui.account.signup.optins

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.intermarche.moninter.ui.BaseFragment
import com.intermarche.moninter.ui.account.signup.SignUpFlowSharedViewModel
import com.intermarche.moninter.ui.account.signup.SignUpFlowSharedViewModelFactory
import com.intermarche.moninter.ui.account.signup.SignUpStepCompose
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.utils.injector
import kotlinx.coroutines.launch
import proguard.annotation.Keep
import javax.inject.Inject

class SignUpOptinsFragment : BaseFragment() {

    @Inject
    lateinit var activityViewModelFactory: SignUpFlowSharedViewModelFactory
    private val activityViewModel by activityViewModels<SignUpFlowSharedViewModel> {
        activityViewModelFactory
    }

    private val viewModelFactory: SignUpOptinsViewModelFactory = SignUpOptinsViewModelFactory()
    private val viewModel by viewModels<SignUpOptinsViewModel> { viewModelFactory }

    private val optinsSignupEvent: (OptinsSignUpSingleEvent) -> Unit = {
        when (it) {
            OptinsSignUpSingleEvent.Back -> {
                findNavController().popBackStack()
            }

            OptinsSignUpSingleEvent.Validate -> {
                viewModel.checkOptinsValid()
            }

            is OptinsSignUpSingleEvent.UpdateOptinCheckbox -> {
                viewModel.updateCheckboxType(it.type)
            }

            OptinsSignUpSingleEvent.ExpandCustomComm -> {
                viewModel.expandCustomComm()
            }

            is OptinsSignUpSingleEvent.UpdatePhoneNumber -> {
                viewModel.updatePhoneNumber(it.value)
            }

            OptinsSignUpSingleEvent.ReadMoreUnsub -> {
            }

            OptinsSignUpSingleEvent.ReadTOS -> {
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        injector.appComponent().inject(this)
        viewModel.initOptinsState(activityViewModel.signUpFlowState)
        activityViewModel.updateStep(SignUpStepCompose.Optins)
        collectEvents()
        return ComposeView(requireContext()).apply {
            setContent {
                MonInterTheme {
                    SignUpOptinsCompose(
                        stepState = activityViewModel.stepState.collectAsStateWithLifecycle().value,
                        state = viewModel.uiState.collectAsState().value,
                        optinsSignupEvent,
                    )
                }
            }
        }
    }

    private fun collectEvents() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.singleEvent.collect {
                    if (it is SingleEvent.OptinsValidationSuccess) {
                        activityViewModel.updateStateWithOptinsChoice(it.state)
                    }
                }
            }
        }
    }
}

@Keep
sealed class OptinsSignUpSingleEvent {
    data class UpdateOptinCheckbox(val type: OptinsCheckboxType) : OptinsSignUpSingleEvent()
    data class UpdatePhoneNumber(val value: String) : OptinsSignUpSingleEvent()
    object ExpandCustomComm : OptinsSignUpSingleEvent()
    object Validate : OptinsSignUpSingleEvent()
    object ReadMoreUnsub : OptinsSignUpSingleEvent()
    object ReadTOS : OptinsSignUpSingleEvent()
    object Back : OptinsSignUpSingleEvent()
}

@Keep
enum class OptinsCheckboxType {
    ITM_MAIL,
    ITM_SMS,
    PARNTER_MAIL,
    PARTNER_SMS,
    CUSTOM_COMM_OPTOUT,
}
