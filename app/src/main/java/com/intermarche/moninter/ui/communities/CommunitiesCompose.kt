package com.intermarche.moninter.ui.communities

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Divider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.community.CommunityStatus
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.designsystem.atoms.ItmCard
import com.intermarche.moninter.ui.designsystem.atoms.ItmLoaderLarge
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors.blueGrey
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors.grey700
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSR
import com.intermarche.moninter.ui.designsystem.foundations.TextTitle2
import com.intermarche.moninter.ui.designsystem.organisms.ErrorState

const val COMMUNITY_CONDITIONS_MIN_LINES = 2
const val COMMUNITY_CONDITIONS_MAX_LINES = 99

@Composable
fun CommunitiesScreen(
    viewModel: CommunitiesViewModel,
    listenerCommunitiesAction: (action: CommunitiesAction) -> Unit,
) {
    val baby = viewModel.communityBaby.collectAsStateWithLifecycle()
    val family = viewModel.communityFamily.collectAsStateWithLifecycle()
    val status = viewModel.callStatus.collectAsStateWithLifecycle()
    when (status.value) {
        is State.Error -> {
            ErrorState(
                titleRef = R.string.error_title,
                descRef = R.string.error_tech_message,
                onClickPrimaryAction = { listenerCommunitiesAction.invoke(CommunitiesAction.Retry) },
            )
        }
        is State.Loading -> {
            ItmLoaderLarge(modifier = Modifier.fillMaxSize())
        }
        is State.Success -> {
            Communities(baby.value, family.value, listenerCommunitiesAction)
        }
    }
}

@Composable
fun Communities(
    baby: CommunitiesUIState,
    family: CommunitiesUIState,
    listenerCommunitiesAction: (action: CommunitiesAction) -> Unit,
) {
    Box(
        modifier = Modifier
            .background(blueGrey)
            .fillMaxWidth()
            .fillMaxHeight(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            TextContentSR(labelRes = R.string.communities_explanation)
            Spacer(modifier = Modifier.height(16.dp))
            CommunityCard(baby, listenerCommunitiesAction)
            Spacer(modifier = Modifier.height(16.dp))
            CommunityCard(family, listenerCommunitiesAction)
            Spacer(modifier = Modifier.height(24.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { listenerCommunitiesAction.invoke(CommunitiesAction.SeeConditions) },
            ) {
                TextContentSB(
                    labelRes = R.string.communities_consentment_link,
                    modifier = Modifier
                        .padding(horizontal = 24.dp, vertical = 8.dp),
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
            Divider(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(grey700)
                    .padding(16.dp),
            )
            Spacer(modifier = Modifier.height(16.dp))
            baby.uiState.explanationID?.let {
                TextContentSR(labelRes = it)
            }
            family.uiState.explanationID?.let {
                TextContentSR(labelRes = it)
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun CommunityCard(
    infos: CommunitiesUIState,
    listener: (action: CommunitiesAction) -> Unit,
) {
    val cardInfos = infos.uiState
    ItmCard(
        withElevation = false,
        modifier = Modifier,
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            CommunityCardEdit(infos, listener)
            Column(
                modifier = Modifier
                    .fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp, start = 16.dp, end = 16.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Image(
                            painterResource(cardInfos.iconID),
                            null,
                            modifier = Modifier.size(40.dp),
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        TextTitle2(labelRes = cardInfos.titleID)
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    TextContentMB(labelRes = cardInfos.descID)
                    Spacer(modifier = Modifier.height(16.dp))
                }
                infos.status?.let {
                    when (it) {
                        CommunityStatus.EN_COURS_DE_TRAITEMENT -> {
                            CommunityProcessingContent(infos)
                        }
                        CommunityStatus.VALIDE -> {
                            CommunityValidatedContent(infos, listener)
                        }
                        CommunityStatus.ARRIVE_A_EXPIRATION -> {
                            CommunityExpireSoonContent(infos, listener)
                        }
                        CommunityStatus.EXPIRE -> {
                            CommunityExpiredContent(infos, listener)
                        }
                        CommunityStatus.DESINSCRIT -> {
                            CommunityClosedContent(
                                infos,
                                listener,
                            )
                        }
                        CommunityStatus.REFUSE -> {
                            CommunityInvalidContent(infos, listener)
                        }
                        CommunityStatus.CLOTURE -> {
                            CommunityInvalidContent(
                                infos,
                                listener,
                            )
                        }
                        else -> {
                            CommunitySubscribeContent(infos, listener)
                        }
                    }
                } ?: kotlin.run {
                    CommunitySubscribeContent(infos, listener)
                }
            }
        }
    }
}

@Composable
fun CommunityCardEdit(uiState: CommunitiesUIState, listener: (action: CommunitiesAction) -> Unit) {
    if (uiState.status == CommunityStatus.VALIDE) {
        Box(
            contentAlignment = Alignment.TopEnd,
            modifier = Modifier
                .fillMaxWidth(),
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_community_edit),
                contentDescription = null,
                modifier = Modifier
                    .padding(16.dp)
                    .clickable {
                        listener.invoke(CommunitiesAction.Update(uiState.type))
                    },
            )
        }
    }
}

@Composable
fun CommunitiesConditionsText(
    extended: Boolean,
    wording: Int,
    listenerExpand: () -> Unit,
    listenerClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(end = 16.dp)
            .clickable {
                listenerExpand.invoke()
            },
    ) {
        val maxLines = if (extended) {
            COMMUNITY_CONDITIONS_MAX_LINES
        } else {
            COMMUNITY_CONDITIONS_MIN_LINES
        }
        Column {
            TextContentSR(
                stringResource(wording),
                maxLines = maxLines,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .padding(start = 16.dp, end = 32.dp),
            )
            if (extended) {
                TextContentSB(
                    stringResource(R.string.community_family_conditions_explanation_click),
                    modifier = Modifier
                        .padding(start = 16.dp, end = 32.dp)
                        .clickable {
                            listenerClick.invoke()
                        },
                )
            }
        }
        val arrow =
            if (extended) {
                com.intermarche.moninter.design_system.R.drawable.ic_chevron_up
            } else {
                com.intermarche.moninter.design_system.R.drawable.ic_chevron_down
            }
        Image(
            painter = painterResource(arrow),
            contentDescription = null,
            modifier = Modifier.align(Alignment.CenterEnd),
        )
    }
}
