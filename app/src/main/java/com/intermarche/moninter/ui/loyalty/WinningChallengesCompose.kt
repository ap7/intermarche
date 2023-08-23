package com.intermarche.moninter.ui.loyalty

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.BottomSheetScaffold
import androidx.compose.material.BottomSheetState
import androidx.compose.material.BottomSheetValue
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.rememberBottomSheetScaffoldState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.account.LoyaltyStatus
import com.intermarche.moninter.ui.account.management.discount.AccountAdvantagesBottomSheetContent
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.TextContentLB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMSB
import com.intermarche.moninter.ui.designsystem.foundations.TextDisplay
import com.intermarche.moninter.ui.designsystem.foundations.TextTitle2

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun GenericAdvantagesScreen(
    listenerCreate: () -> Unit,
    listenerAssociate: () -> Unit,
    listenerAdvantages: () -> Unit,
) {
    val bottomSheetScaffoldState = rememberBottomSheetScaffoldState(
        bottomSheetState = BottomSheetState(BottomSheetValue.Collapsed),
    )
    BottomSheetScaffold(
        scaffoldState = bottomSheetScaffoldState,
        sheetContent = {
            AccountAdvantagesBottomSheetContent(
                LoyaltyStatus.None,
                { listenerCreate.invoke() },
                { listenerAssociate.invoke() },
                { listenerAdvantages.invoke() },
            )
        },
        sheetPeekHeight = 144.dp,
    ) {
        ChallengesAdvantages()
    }
}

@Composable
fun ChallengesAdvantages() {
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(ItmColors.blueGrey)
            .padding(24.dp),
    ) {
        TextDisplay(labelRes = R.string.winning_challenges_no_card_title)
        val annotatedText = buildAnnotatedString {
            append(stringResource(id = R.string.winning_challenges_no_card_desc1))
            withStyle(style = SpanStyle(color = ItmColors.loyaltyColor)) {
                append(" ${stringResource(id = R.string.winning_challenges_no_card_desc2)}")
            }
            append(" ${stringResource(id = R.string.winning_challenges_no_card_desc3)}")
        }
        TextContentMSB(labelAnnotatedString = annotatedText)
        Spacer(modifier = Modifier.height(1.dp))
        TextTitle2(labelRes = R.string.winning_challenges_no_card_expl)
        listOf(
            R.string.winning_challenges_no_card_expl_1,
            R.string.winning_challenges_no_card_expl_2,
            R.string.winning_challenges_no_card_expl_3,
            R.string.winning_challenges_no_card_expl_4,
        ).forEachIndexed { index, id ->
            ChallengesEntryNoCard(index + 1, id)
        }
    }
}

@Composable
fun ChallengesEntryNoCard(entryNb: Int, textId: Int) {
    Row(
        horizontalArrangement = Arrangement.Absolute.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(end = 32.dp),
    ) {
        TextContentLB(
            entryNb.toString(),
            textAlign = TextAlign.Center,
            color = ItmColors.white,
            modifier = Modifier
                .clip(CircleShape)
                .size(24.dp)
                .background(ItmColors.loyaltyColor),
        )
        TextContentMSB(labelRes = textId)
    }
}

@Preview
@Composable
fun PreviewChallenges() {
    MonInterTheme {
        GenericAdvantagesScreen({}, {}, {})
    }
}
