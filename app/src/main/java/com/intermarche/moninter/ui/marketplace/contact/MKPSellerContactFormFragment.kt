package com.intermarche.moninter.ui.marketplace.contact

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.addCallback
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.BaseFragment
import com.intermarche.moninter.ui.marketplace.contact.MkpSellerContactFormViewModel.ContactFormAction
import com.intermarche.moninter.ui.marketplace.contact.ui.ContactFormScreen
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.utils.hideKeyboard
import com.intermarche.moninter.utils.injector
import javax.inject.Inject

class MKPSellerContactFormFragment : BaseFragment() {

    private val args by navArgs<MKPSellerContactFormFragmentArgs>()
    var errorDialog: Dialog? = null

    companion object {
        const val SUBJECT_MAX_LENGTH = 100
        const val MESSAGE_MIN_LENGTH = 3
        const val MESSAGE_MAX_LENGTH = 2000
    }

    @Inject
    lateinit var viewModelFactoryProvider: MkpSellerContactViewModelFactoryProvider
    private val activityViewModel by activityViewModels<MkpSellerContactViewModel> {
        viewModelFactoryProvider.create(orderId = args.orderId)
    }

    @Inject
    lateinit var mkpSellerContactFormViewModelFactory: MkpSellerContactFormViewModelFactory
    private val mkpSellerContactFormViewModel by viewModels<MkpSellerContactFormViewModel> {
        mkpSellerContactFormViewModelFactory
    }

    private val actionListener: (ContactFormAction) -> Unit = {
        when (it) {
            is ContactFormAction.SendMessage -> mkpSellerContactFormViewModel.sendMessage(
                orderId = args.orderId,
                sellerId = args.sellerId,
                subject = it.contactState.subject,
                message = it.contactState.message,
                threadId = args.threadId
            )
            is ContactFormAction.ShowErrorDialog -> showSendMessageErrorDialog()
            is ContactFormAction.ChangeSubject -> mkpSellerContactFormViewModel.updateSubject(
                it.subject
            )
            is ContactFormAction.ChangeMessage -> mkpSellerContactFormViewModel.updateMessage(
                it.message
            )
            is ContactFormAction.ShowCreatedDiscussionDetail -> {
                val directions =
                    MKPSellerContactFormFragmentDirections.fromSendMessageToDiscussionDetail(
                        orderId = args.orderId,
                        threadId = it.threadId,
                        sellerId = args.sellerId
                    )
                activityViewModel.fetchCommandDiscussion()
                findNavController().navigate(directions)
            }
        }
    }

    private fun showSendMessageErrorDialog() {
        if (mkpSellerContactFormViewModel.state.value.isError) {
            mkpSellerContactFormViewModel.resetError()
            errorDialog = requireContext().showAlertDialog {
                setTitle(getString(R.string.order_mkp_contact_seller_network_error_dialog_title))
                setMessage(
                    getString(
                        R.string.order_mkp_contact_seller_network_error_dialog_message
                    )
                )
                setPositiveButton(getString(R.string.ok)) { dialog, _ ->
                    dialog.dismiss()
                }
            }
        }
    }

    private fun showBackPressErrorDialog() {
        requireContext().showAlertDialog {
            setTitle(getString(R.string.order_mkp_contact_seller_back_pressed_error_dialog_title))
            setMessage(
                getString(
                    R.string.order_mkp_contact_seller_back_pressed_error_dialog_message
                )
            )
            setPositiveButton(
                getString(
                    R.string
                        .order_mkp_contact_seller_back_pressed_error_dialog_message_positive_button
                )
            ) { dialog, _ ->
                dialog.dismiss()
                goBack()
            }
            setNegativeButton(
                getString(
                    R.string
                        .order_mkp_contact_seller_back_pressed_error_dialog_message_negative_button
                )
            ) { dialog, _ ->
                dialog.dismiss()
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        injector.appComponent().inject(this)
        return ComposeView(requireContext()).apply {
            setContent {
                mkpSellerContactFormViewModel.initForm(
                    isReplyFlow = args.threadId != null,
                    subject = args.subject ?: resources.getString(
                        R.string.order_mkp_contact_seller_default_subject,
                        args.orderId
                    )
                )
                ContactFormScreen(
                    viewModel = mkpSellerContactFormViewModel,
                    action = actionListener
                )
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner) {
            requireActivity().hideKeyboard(view)
            if (shouldShowBackErrorDialog()) {
                showBackPressErrorDialog()
            } else {
                goBack()
            }
        }
    }

    private fun goBack() {
        if (findNavController().popBackStack().not()) {
            requireActivity().finish()
        }
    }

    private fun shouldShowBackErrorDialog() =
        mkpSellerContactFormViewModel.state.value.message.length >= MESSAGE_MIN_LENGTH

    override fun onPause() {
        super.onPause()
        errorDialog?.dismiss()
    }
}
