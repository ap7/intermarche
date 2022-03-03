package com.intermarche.moninter.ui.marketplace.contact

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.platform.ComposeView
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.intermarche.moninter.ui.BaseFragment
import com.intermarche.moninter.ui.marketplace.contact.MkpSellerContactSendMessageFragmentDirections.Companion.fromSendMessageToDiscussionDetail
import com.intermarche.moninter.ui.shared.composable.MonInterTheme
import com.intermarche.moninter.ui.shared.composable.PrimaryButton
import com.intermarche.moninter.ui.shared.composable.TextContentLB
import com.intermarche.moninter.utils.injector

class MkpSellerContactSendMessageFragment : BaseFragment() {
    private val args by navArgs<MkpSellerContactSendMessageFragmentArgs>()

    // Replace this class with real send message implementation with #CLIENT-763
    // @Inject
    // lateinit var viewModelFactoryProvider: MkpSellerContactViewModelFactoryProvider
    // private val viewModel by activityViewModels<MkpSellerContactViewModel> {
    //     viewModelFactoryProvider.create(orderId = args.orderId)
    // }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        injector.appComponent().inject(this)

        return ComposeView(requireContext()).apply {
            setContent {
                MonInterTheme {
                    Column {
                        TextContentLB(label = "TODO add implementation to send message.")

                        PrimaryButton(label = "Quitter", onClick = { requireActivity().finish() })

                        PrimaryButton(label = "OnMessageSend", onClick = {
                            val directions =
                                fromSendMessageToDiscussionDetail(
                                    orderId = args.orderId,
                                    threadId = args.threadId ?: "Id_Thread",
                                    sellerId = args.sellerId

                                )
                            findNavController().navigate(directions)
                        })
                    }
                }
            }
        }
    }
}
