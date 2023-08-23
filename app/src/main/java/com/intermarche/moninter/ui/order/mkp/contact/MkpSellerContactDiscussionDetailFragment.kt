package com.intermarche.moninter.ui.order.mkp.contact

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.BaseFragment
import com.intermarche.moninter.ui.designsystem.atoms.ItmLoaderLarge
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.organisms.ErrorState
import com.intermarche.moninter.ui.order.mkp.contact.MkpSellerContactDiscussionDetailFragmentDirections.Companion.fromDiscussionDetailToSendMessage
import com.intermarche.moninter.ui.order.mkp.contact.ui.MkpMessageContentCompose
import com.intermarche.moninter.ui.order.mkp.contact.ui.MkpSellerContactCompose
import com.intermarche.moninter.utils.injector
import javax.inject.Inject

class MkpSellerContactDiscussionDetailFragment : BaseFragment() {
    private val args by navArgs<MkpSellerContactDiscussionDetailFragmentArgs>()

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
                val retryListener = { viewModel.load() }
                val errorStateContent: @Composable () -> Unit = {
                    ErrorState(
                        titleRef = R.string.order_mkp_contact_seller_error_message,
                        onClickPrimaryAction = { viewModel.load() },
                    )
                }
                MonInterTheme {
                    MkpSellerContactCompose(
                        uiStateFlow = viewModel.uiState,
                        retry = retryListener,
                        errorContent = errorStateContent,
                    ) { uiData ->
                        uiData.discussions.find {
                            it.id == args.threadId
                        }?.let { discussion ->
                            MkpMessageContentCompose(
                                discussion,
                                uiData.isRefreshing,
                                onRefresh = { viewModel.refresh() },
                                onNewMessage = { threadId ->
                                    tagManager.tagReplyToSellerMessage()
                                    findNavController().navigate(
                                        fromDiscussionDetailToSendMessage(
                                            orderId = args.orderId,
                                            sellerId = args.sellerId,
                                            threadId = threadId,
                                            subject = discussion.subject,
                                        ),
                                    )
                                },
                            )
                        } ?: run {
                            if (uiData.isRefreshing) {
                                ItmLoaderLarge()
                            } else {
                                errorStateContent()
                            }
                        }
                    }
                }
            }
        }
    }
}
