package com.intermarche.moninter.ui.order.mkp.contact.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.google.accompanist.swiperefresh.SwipeRefresh
import com.google.accompanist.swiperefresh.rememberSwipeRefreshState
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.designsystem.atoms.ItmDivider
import com.intermarche.moninter.ui.designsystem.atoms.ItmFilledButton
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMR
import com.intermarche.moninter.ui.designsystem.utils.htmlString

@Composable
fun MkpDiscussionSubjectItemCompose(subject: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(16.dp),
    ) {
        TextContentMB(
            stringResource(R.string.order_mkp_contact_seller_subject_prefix),
            color = ItmColors.defaultTextColor,
        )
        TextContentMR(
            labelAnnotatedString = htmlString(subject),
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 8.dp),
            color = ItmColors.defaultTextColor,
        )
    }
}

@Preview
@Composable
fun PreviewMkpDiscussionSubjectCompose() {
    MonInterTheme {
        MkpDiscussionSubjectItemCompose("Subject")
    }
}

@Composable
fun MkpDiscussionMessageItemCompose(message: UiMessage) {
    Column {
        Row(
            Modifier
                .fillMaxWidth()
                .background(ItmColors.blueGrey)
                .padding(16.dp),
        ) {
            TextContentMB(message.senderLabel, color = ItmColors.defaultTextColor)
            TextContentMR(
                labelString = ": " + message.date,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 8.dp),
                color = ItmColors.defaultTextColor,
            )
        }
        TextContentMR(
            labelAnnotatedString = htmlString(message.message),
            color = ItmColors.defaultTextColor,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp),
        )
    }
}

@Preview
@Composable
fun PreviewMkpDiscussionMessageItemCompose() {
    MonInterTheme {
        MkpDiscussionMessageItemCompose(
            UiMessage(
                id = "id",
                senderLabel = "Test Vendeur",
                date = "23/02/2022",
                message = "Message pour le vendeur",
            ),
        )
    }
}

@Composable
fun MkpMessageContentCompose(
    discussion: UiDiscussion,
    isRefreshing: Boolean,
    onRefresh: () -> Unit = {},
    onNewMessage: (threadId: String) -> Unit = {},
) {
    SwipeRefresh(
        state = rememberSwipeRefreshState(isRefreshing),
        onRefresh = { onRefresh() },
    ) {
        Column(Modifier.fillMaxSize()) {
            MkpDiscussionSubjectItemCompose(discussion.subject)
            ItmDivider()
            LazyColumn(
                modifier = Modifier.weight(1f),
                reverseLayout = true,
                verticalArrangement = Arrangement.Top,
            ) {
                items(
                    items = discussion.messages.asReversed(),
                    key = { it.id },
                ) { message ->
                    MkpDiscussionMessageItemCompose(message)
                    ItmDivider()
                }
            }
            ItmDivider()
            ItmFilledButton(
                labelRes = R.string.order_mkp_contact_seller_new_message,
                onClick = { onNewMessage(discussion.id) },
                modifier = Modifier
                    .align(Alignment.End)
                    .padding(16.dp),
            )
        }
    }
}

@Preview
@Composable
fun PreviewMkpMessageContentCompose() {
    MonInterTheme {
        (1..100).map {
            UiMessage(
                id = it.toString(),
                senderLabel = "Sender",
                date = "23/02/2022",
                message = "Message num $it",
            )
        }.let {
            MkpMessageContentCompose(
                discussion = UiDiscussion(
                    id = "id",
                    subject = "subject",
                    messages = it,
                    lastModificationDate = "",
                ),
                isRefreshing = false,
            )
        }
    }
}
