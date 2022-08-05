package com.intermarche.moninter.ui.communities

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Card
import androidx.compose.material.Divider
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.designsystem.atoms.PrimaryButton
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors.blueGrey
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors.grey700
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSR
import com.intermarche.moninter.ui.designsystem.foundations.TextTitle2

@Composable
fun CommunitiesScreen(
    viewModel: CommunitiesViewModel,
    listenerCommunitiesAction: (action: CommunitiesAction) -> Unit
) {
    val baby = viewModel.communityBaby.collectAsState(CommunitiesUIState.BABY)
    val family = viewModel.communityFamily.collectAsState(CommunitiesUIState.FAMILY)

    Communities(baby.value, family.value, listenerCommunitiesAction)
}

@Composable
fun Communities(
    baby: CommunitiesUIState,
    family: CommunitiesUIState,
    listenerCommunitiesAction: (action: CommunitiesAction) -> Unit
) {
    Box(
        modifier = Modifier
            .background(blueGrey)
            .fillMaxWidth()
            .fillMaxHeight()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            TextContentSR(labelRes = R.string.communities_explanation)
            CommunityCard(baby) {
                listenerCommunitiesAction.invoke(CommunitiesAction.SubscribeBaby)
            }
            CommunityCard(family) {
                listenerCommunitiesAction.invoke(CommunitiesAction.SubscribeFamily)
            }
            Spacer(modifier = Modifier.height(8.dp))
            TextContentSR(labelRes = R.string.communities_consentment)
            Spacer(modifier = Modifier.height(24.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { listenerCommunitiesAction.invoke(CommunitiesAction.SeeConditions) }
            ) {
                TextContentSB(
                    labelRes = R.string.communities_consentment_link,
                    modifier = Modifier
                        .padding(horizontal = 24.dp, vertical = 8.dp)
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
            Divider(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(grey700)
                    .padding(16.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            baby.explanationID?.let {
                TextContentSR(labelRes = it)
            }
            family.explanationID?.let {
                TextContentSR(labelRes = it)
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun CommunityCard(
    cardInfos: CommunitiesUIState,
    action: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.padding(vertical = 12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Image(
                    painterResource(cardInfos.iconID),
                    null,
                    modifier = Modifier.size(40.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                TextTitle2(labelRes = cardInfos.titleID)
            }
            Spacer(modifier = Modifier.height(16.dp))
            TextContentMB(labelRes = cardInfos.descID)
            Spacer(modifier = Modifier.height(16.dp))
            TextContentSR(labelRes = R.string.communities_conditions)
            Spacer(modifier = Modifier.height(12.dp))
            cardInfos.conditionsID.forEach {
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.Top,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        painterResource(R.drawable.ic_check_checked),
                        null,
                        modifier = Modifier
                            .size(12.dp)
                            .padding(top = 4.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    TextContentSR(labelRes = it)
                }
                Spacer(modifier = Modifier.height(4.dp))
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                PrimaryButton(
                    labelRes = R.string.communities_cta,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        action.invoke()
                    },
                )
            }
        }
    }
}
