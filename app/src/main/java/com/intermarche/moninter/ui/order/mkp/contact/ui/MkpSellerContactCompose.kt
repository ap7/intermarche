package com.intermarche.moninter.ui.order.mkp.contact.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.accompanist.swiperefresh.SwipeRefresh
import com.google.accompanist.swiperefresh.rememberSwipeRefreshState
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.designsystem.atoms.ItmDivider
import com.intermarche.moninter.ui.designsystem.atoms.ItmLoaderLarge
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSR
import com.intermarche.moninter.ui.designsystem.organisms.ErrorState
import com.intermarche.moninter.ui.loading
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import com.intermarche.moninter.ui.State as UiState

@Composable
fun MkpSellerContactCompose(
    uiStateFlow: StateFlow<UiState<UiMkpSellerScreen>>,
    retry: () -> Unit = {},
    errorContent: @Composable () -> Unit = {
        ErrorState(
            titleRef = R.string.order_mkp_contact_seller_error_message,
            onClickPrimaryAction = { retry() },
        )
    },
    content: @Composable (UiMkpSellerScreen) -> Unit = {},
) {
    val uiData: State<UiState<UiMkpSellerScreen>> = uiStateFlow.collectAsStateWithLifecycle()
    MonInterTheme {
        when (val uiState = uiData.value) {
            is UiState.Success -> {
                content(uiState.data)
            }
            is UiState.Error -> errorContent()
            is UiState.Loading -> ItmLoaderLarge()
        }
    }
}

@Composable
fun SellerContactContent(
    data: UiMkpSellerScreen,
    actionEventListener: (MkpSellerContactActionEvent) -> Unit,
    onRefresh: () -> Unit,
) {
    when {
        data.discussions.isEmpty() -> {
            actionEventListener(MkpSellerContactActionEvent.GoToSendMessage(isRoot = true))
        }
        data.discussions.size == 1 -> {
            val discussionId = data.discussions.first().id
            actionEventListener(
                MkpSellerContactActionEvent.GoToMessageList(
                    threadId = discussionId,
                    isRoot = true,
                ),
            )
        }
        else -> {
            DiscussionsListContent(
                uiData = data,
                discussionClickListener = { discussionId ->
                    actionEventListener(
                        MkpSellerContactActionEvent.GoToMessageList(
                            threadId = discussionId,
                        ),
                    )
                },
                onRefresh = onRefresh,
            )
        }
    }
}

@Composable
fun DiscussionsListContent(
    uiData: UiMkpSellerScreen,
    discussionClickListener: (discussionId: String) -> Unit = {},
    onRefresh: () -> Unit = {},
) {
    SwipeRefresh(
        state = rememberSwipeRefreshState(uiData.isRefreshing),
        onRefresh = { onRefresh() },
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
        ) {
            items(
                items = uiData.discussions,
                key = { it.id },
            ) { discussion ->
                DiscussionItemCompose(
                    discussion = discussion,
                    discussionClickListener = discussionClickListener,
                )
                ItmDivider()
            }
        }
    }
}

@Composable
fun DiscussionItemCompose(
    discussion: UiDiscussion,
    discussionClickListener: (discussionId: String) -> Unit = {},
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                discussionClickListener(discussion.id)
            }
            .padding(16.dp),
    ) {
        TextContentMB(labelString = discussion.subject, color = ItmColors.defaultTextColor)
        TextContentSR(
            labelString =
            stringResource(R.string.order_mkp_contact_seller_discussion_date_prefix) +
                " ${discussion.lastModificationDate}",
            color = ItmColors.defaultTextColor,
        )
    }
}

@Preview
@Composable
fun PreviewMkpSellerContactComposeLoading() {
    MkpSellerContactCompose(MutableStateFlow(loading()))
}

@Preview
@Composable
fun PreviewDiscussionItemCompose() {
    MonInterTheme {
        DiscussionItemCompose(
            UiDiscussion(
                id = "id",
                subject = "Title Preview",
                messages = emptyList(),
                lastModificationDate = "23/02/2022",
            ),
        )
    }
}

@Preview
@Composable
fun PreviewDiscussionListContentCompose() {
    MonInterTheme {
        (1..100).map {
            UiDiscussion(
                id = "id",
                subject = "Title Preview",
                messages = listOf(
                    UiMessage(
                        it.toString(),
                        "Sender",
                        "23/02/2022",
                        "Message num $it",
                    ),
                ),
                lastModificationDate = "23/02/2022",
            )
        }.let {
            DiscussionsListContent(UiMkpSellerScreen(isRefreshing = false, discussions = it))
        }
    }
}
