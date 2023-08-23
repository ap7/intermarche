package com.intermarche.moninter.ui.order.mkp.contact

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.navigation.navOptions
import com.intermarche.moninter.ui.BaseFragment
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.order.mkp.contact.MkpSellerContactDiscussionsListFragmentDirections.Companion.fromListDiscussionsToDetail
import com.intermarche.moninter.ui.order.mkp.contact.MkpSellerContactDiscussionsListFragmentDirections.Companion.fromListDiscussionsToSendMessage
import com.intermarche.moninter.ui.order.mkp.contact.ui.MkpSellerContactActionEvent
import com.intermarche.moninter.ui.order.mkp.contact.ui.MkpSellerContactActionEvent.GoToMessageList
import com.intermarche.moninter.ui.order.mkp.contact.ui.MkpSellerContactActionEvent.GoToSendMessage
import com.intermarche.moninter.ui.order.mkp.contact.ui.MkpSellerContactCompose
import com.intermarche.moninter.ui.order.mkp.contact.ui.SellerContactContent
import com.intermarche.moninter.utils.injector
import javax.inject.Inject

class MkpSellerContactDiscussionsListFragment : BaseFragment() {

    private val args by navArgs<MkpSellerContactDiscussionsListFragmentArgs>()

    @Inject
    lateinit var viewModelFactoryProvider: MkpSellerContactViewModelFactoryProvider
    private val viewModel by activityViewModels<MkpSellerContactViewModel> {
        viewModelFactoryProvider.create(orderId = args.orderId)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        injector.appComponent().inject(this)
        return ComposeView(requireContext()).apply {
            setContent {
                MonInterTheme {
                    MkpSellerContactCompose(
                        uiStateFlow = viewModel.uiState,
                        retry = { viewModel.load() },
                    ) {
                        SellerContactContent(data = it, actionEventListener = ::handleActionEvent) {
                            viewModel.refresh()
                        }
                    }
                }
            }
        }
    }

    private fun handleActionEvent(event: MkpSellerContactActionEvent) {
        val direction = when (event) {
            is GoToMessageList -> fromListDiscussionsToDetail(
                orderId = args.orderId,
                sellerId = args.sellerId,
                threadId = event.threadId,
            )
            is GoToSendMessage -> {
                fromListDiscussionsToSendMessage(
                    orderId = args.orderId,
                    sellerId = args.sellerId,
                    threadId = event.threadId,
                )
            }
        }

        val navOption = event.takeIf { it.isRoot }?.let {
            navOptions {
                popUpTo(findNavController().graph.startDestinationId) {
                    inclusive = true
                }
            }
        }

        findNavController().navigate(
            direction,
            navOption,
        )
    }
}
