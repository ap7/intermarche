package com.intermarche.moninter.ui.account.legal.notice.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Card
import androidx.compose.material.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.State as UiState
import com.intermarche.moninter.ui.designsystem.atoms.ItmLoaderLarge
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.loading
import com.intermarche.moninter.ui.toState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

@Composable
fun LegalNoticeCompose(
    uiStateFlow: StateFlow<UiState<List<LegalNoticeItem>>>,
    actionListener: (LegalNoticeAction) -> Unit = {}
) {
    val uiData: State<UiState<List<LegalNoticeItem>>> = uiStateFlow.collectAsState()
    MonInterTheme {
        when (val uiState = uiData.value) {
            is UiState.Success -> LegalNoticeContent(uiState.data, actionListener)
            else -> ItmLoaderLarge()
        }
    }
}

@Composable
fun LegalNoticeContent(
    legalNoticeItems: List<LegalNoticeItem>,
    actionListener: (LegalNoticeAction) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ItmColors.blueGrey)
    ) {
        Column(
            modifier = Modifier
                .weight(1F, true)
                .verticalScroll(rememberScrollState())
        ) {
            legalNoticeItems.forEach { entry ->
                LegalNoticeItemContent(icon = entry.icon, title = entry.title) {
                    actionListener(entry.action)
                }
            }
        }

        Image(
            painter = painterResource(id = R.drawable.fruits),
            contentScale = ContentScale.FillWidth,
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight(),
            contentDescription = null
        )
    }
}

@Composable
fun LegalNoticeItemContent(
    @DrawableRes icon: Int,
    @StringRes title: Int,
    onClick: (() -> Unit) = {}
) {
    Card(
        elevation = 2.dp,
        backgroundColor = ItmColors.white,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .defaultMinSize(minHeight = 124.dp)
            .padding(top = 24.dp, start = 24.dp, end = 24.dp)
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.padding(vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val titleText = stringResource(title)
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(color = ItmColors.grey50, shape = CircleShape)
            ) {
                Image(
                    painter = painterResource(id = icon),
                    contentDescription = titleText,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
            Text(
                text = titleText,
                style = MaterialTheme.typography.displaySmall,
                modifier = Modifier.padding(start = 72.dp, end = 72.dp, top = 8.dp),
                textAlign = TextAlign.Center,
                fontSize = 18.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Preview
@Composable
fun PreviewLegalNoticeItem() {
    MonInterTheme {
        LegalNoticeItemContent(
            icon = R.drawable.ic_account_legal_notice_fidelity_card,
            title = R.string.account_legal_notice_cgu_fid_title
        )
    }
}

@Preview
@Composable
fun PreviewLegalNoticeLoadingCompose() {
    LegalNoticeCompose(MutableStateFlow(loading()))
}

@Preview
@Composable
fun PreviewLegalNoticeContentCompose() {
    (0..100).map {
        LegalNoticeItem(
            icon = R.drawable.ic_account_legal_notice_form,
            title = R.string.account_legal_notice_cgv_title,
            action = LegalNoticeAction.NavigateToWebTab(
                "",
                LegalNoticeAction.WebLegalNoticeType.ITM
            )
        )
    }.let {
        LegalNoticeCompose(MutableStateFlow(it.toState()))
    }
}
