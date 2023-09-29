package com.intermarche.moninter.ui.account.signup.form

import android.app.Activity.RESULT_OK
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.intermarche.moninter.domain.account.address.AddressAutoComplete
import com.intermarche.moninter.ui.BaseFragment
import com.intermarche.moninter.ui.account.management.address.autocomplete.AutoCompleteAddressActivity
import com.intermarche.moninter.ui.account.signup.SignUpFlowSharedViewModel
import com.intermarche.moninter.ui.account.signup.SignUpFlowSharedViewModelFactory
import com.intermarche.moninter.ui.account.signup.SignUpStepCompose
import com.intermarche.moninter.ui.account.signup.credentials.FormItem
import com.intermarche.moninter.ui.account.signup.form.UiData.SignUpFormInteraction
import com.intermarche.moninter.ui.account.signup.legacy.legalSubscriptionBirthDate
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.shared.entities.parcelable
import com.intermarche.moninter.utils.DateFormatter
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.showDatePicker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.threeten.bp.LocalDate
import javax.inject.Inject

class SignUpFormFragment : BaseFragment() {

    private val args by navArgs<SignUpFormFragmentArgs>()

    @Inject
    lateinit var viewModelFactory: SignUpFormViewModelFactory
    private val viewModel by viewModels<SignUpFormViewModel> { viewModelFactory }

    @Inject
    lateinit var activityViewModelFactory: SignUpFlowSharedViewModelFactory
    private val activityViewModel by activityViewModels<SignUpFlowSharedViewModel> {
        activityViewModelFactory
    }

    private val autoCompleteAddressLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            when (it.resultCode) {
                RESULT_OK -> {
                    it.data?.parcelable<AddressAutoComplete>(
                        AutoCompleteAddressActivity.COMPLETE_ADDRESS_KEY,
                    )?.let { completeAddress ->
                        lifecycleScope.launch(Dispatchers.IO) {
                            viewModel.getFields().map {
                                if (it is FormItem.AddressItem) {
                                    val address = it.copy(
                                        value = completeAddress.asTwoLines(),
                                        address = completeAddress,
                                    )
                                    viewModel.checkAndUpdateField(address)
                                }
                            }
                        }
                    }
                }
            }
        }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        injector.appComponent().inject(this)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        viewModel.initStateList(
            listOf(
                FormItem.GenderItem(value = activityViewModel.signUpFlowState.gender),
                FormItem.FirstNameItem(value = activityViewModel.signUpFlowState.firstName),
                FormItem.LastNameItem(value = activityViewModel.signUpFlowState.lastName),
                FormItem.BirthDateItem(
                    value = activityViewModel.signUpFlowState.birthDate?.let {
                        DateFormatter.format(
                            it,
                        )
                    } ?: "",
                    selectedDate = activityViewModel.signUpFlowState.birthDate,
                ),
                FormItem.PhoneItem(value = activityViewModel.signUpFlowState.phoneNumber),
                FormItem.AddressItem(
                    value = activityViewModel.signUpFlowState.address?.asTwoLines() ?: "",
                    address = activityViewModel.signUpFlowState.address,
                ),
            ),
        )
        activityViewModel.updateStep(SignUpStepCompose.Infos)
        return ComposeView(requireContext()).apply {
            setContent {
                MonInterTheme {
                    SignUpFormScreenCompose(
                        formUiState = viewModel.observeState().collectAsStateWithLifecycle().value,
                        stepState = activityViewModel.stepState.collectAsStateWithLifecycle().value,
                        onUserAction = listener,
                    )
                }
            }
        }
    }

    val listener: ((SignUpFormInteraction) -> Unit) = {
        when (it) {
            SignUpFormInteraction.OnBackPressed -> {
                findNavController().navigate(
                    SignUpFormFragmentDirections.fromFormToCredentials(
                        flowType = args.flowType,
                        isFirstStartup = args.isFirstStartup,
                    ),
                )
            }

            is SignUpFormInteraction.OnItemValueChanged -> {
                lifecycleScope.launch(Dispatchers.IO) {
                    viewModel.checkAndUpdateField(it.formItem)
                }
            }

            is SignUpFormInteraction.OpenAddressCompletion -> {
                lifecycleScope.launch(Dispatchers.IO) {
                    viewModel.getFields().firstOrNull { it is FormItem.AddressItem }?.let {
                        autoCompleteAddressLauncher.launch(
                            AutoCompleteAddressActivity.createIntent(
                                source = requireContext(),
                                isFromCheckout = false,
                                inputAddress = (it as FormItem.AddressItem).address?.asOneLine(),
                            ),
                        )
                    }
                }
            }

            is SignUpFormInteraction.ShowDatePicker -> {
                requireContext().showDatePicker(
                    listener = { _, year, month, dayOfMonth ->
                        viewModel.getFields()
                            .firstOrNull { it is FormItem.BirthDateItem }
                            ?.let {
                                val date = LocalDate.of(
                                    year,
                                    month + 1,
                                    dayOfMonth,
                                )
                                val item = (it as FormItem.BirthDateItem).copy(
                                    value = DateFormatter.format(date),
                                    selectedDate = date,
                                )
                                viewModel.checkAndUpdateField(item)
                            }
                    },
                )
            }

            SignUpFormInteraction.ValidateForm -> {
                if (viewModel.validateForm()) {
                    activityViewModel.updateStateWithFormValues(
                        gender = viewModel.getFields()
                            .firstOrNull { it is FormItem.GenderItem }?.value
                            ?: "",
                        firstName = viewModel.getFields()
                            .firstOrNull { it is FormItem.FirstNameItem }?.value
                            ?: "",
                        lastName = viewModel.getFields()
                            .firstOrNull { it is FormItem.LastNameItem }?.value
                            ?: "",
                        birthDate = viewModel.getFields()
                            .firstOrNull { it is FormItem.BirthDateItem }?.let {
                                (it as FormItem.BirthDateItem).selectedDate
                            } ?: legalSubscriptionBirthDate,
                        phoneNumber = viewModel.getFields()
                            .firstOrNull { it is FormItem.PhoneItem }?.value
                            ?: "",
                        address = viewModel.getFields()
                            .firstOrNull { it is FormItem.AddressItem }?.let {
                                (it as FormItem.AddressItem).address
                            } ?: AddressAutoComplete(),
                    )
                    findNavController().navigate(
                        SignUpFormFragmentDirections.fromFormToLoyalty(),
                    )
                }
            }
        }
    }
}
