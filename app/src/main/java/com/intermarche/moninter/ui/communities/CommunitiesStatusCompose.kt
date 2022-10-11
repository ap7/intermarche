package com.intermarche.moninter.ui.communities

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.Card
import androidx.compose.material.Icon
import androidx.compose.material.OutlinedButton
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.community.CommunityStatus
import com.intermarche.moninter.domain.community.CommunityType
import com.intermarche.moninter.ui.designsystem.atoms.PrimaryButton
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors.grey100
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors.grey500
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors.grey900
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors.orange500
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors.red600
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors.white
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMR
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSR
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSSB

val modifierStatus = Modifier
    .fillMaxWidth()
    .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)

@Composable
fun CommunitySubscribeContent(
    uiInfos: CommunitiesUIState,
    listener: (action: CommunitiesAction) -> Unit
) {
    Column(
        modifier = modifierStatus
    ) {
        TextContentSR(labelRes = R.string.communities_conditions)
        Spacer(modifier = Modifier.height(12.dp))
        uiInfos.uiState.conditionsID.forEach {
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
                onClick = { listener.invoke(CommunitiesAction.Subscribe(uiInfos.type)) },
            )
        }
    }
}

@Composable
fun CommunityProcessingContent() {
    Column(
        modifier = modifierStatus
    ) {
        Card(
            shape = RoundedCornerShape(16.dp),
        ) {
            Column(
                modifier = Modifier
                    .background(color = orange500)
                    .padding(horizontal = 16.dp)
            ) {
                TextContentSSB(
                    labelRes = R.string.community_status_processing,
                    color = white,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        TextContentMR(labelRes = R.string.community_status_processing_title)
        TextContentMB(labelRes = R.string.community_status_processing_desc)
    }
}

@Composable
fun CommunityValidatedContent(
    uiInfos: CommunitiesUIState,
    listener: (action: CommunitiesAction) -> Unit
) {
    Column(
        modifier = modifierStatus
    ) {
        Card(
            shape = RoundedCornerShape(16.dp),
        ) {
            Column(
                modifier = Modifier
                    .background(color = ItmColors.green500)
                    .padding(horizontal = 16.dp)
            ) {
                TextContentSSB(
                    labelRes = R.string.community_status_validated,
                    color = white,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
        if (uiInfos.validationDate != null && uiInfos.expirationDate != null) {
            Spacer(modifier = Modifier.height(8.dp))
            TextContentSR(
                stringResource(
                    R.string.community_status_validated_date,
                    uiInfos.validationDate,
                    uiInfos.expirationDate
                ),
                color = grey500
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedButton(
            onClick = { listener.invoke(CommunitiesAction.Products(uiInfos.type)) },
            border = BorderStroke(1.dp, grey900),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = grey900),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.community_status_see_products))
        }
    }
    if (uiInfos.pregnancyOngoing == true) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .background(grey100)
                .padding(12.dp)
        ) {
            Image(
                painterResource(R.drawable.ic_community_infos),
                null,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            TextContentSR(labelRes = R.string.community_status_validated_baby)
        }
    }
}

@Composable
fun CommunityExpireSoonContent(
    uiInfos: CommunitiesUIState,
    listener: (action: CommunitiesAction) -> Unit
) {
    Column(
        modifier = modifierStatus
    ) {
        Card(
            shape = RoundedCornerShape(16.dp),
        ) {
            Column(
                modifier = Modifier
                    .background(color = orange500)
                    .padding(horizontal = 16.dp)
            ) {
                TextContentSSB(
                    labelRes = R.string.community_status_expire_soon,
                    color = white,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
        if (uiInfos.validationDate != null && uiInfos.expirationDate != null) {
            Spacer(modifier = Modifier.height(8.dp))
            TextContentSR(
                stringResource(
                    R.string.community_status_validated_date,
                    uiInfos.validationDate,
                    uiInfos.expirationDate
                ),
                color = grey500
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedButton(
            onClick = { listener.invoke(CommunitiesAction.Extend(uiInfos.type)) },
            border = BorderStroke(1.dp, grey900),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = grey900),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = stringResource(R.string.community_status_expire_soon_extend))
        }
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedButton(
            onClick = { listener.invoke(CommunitiesAction.Products(uiInfos.type)) },
            border = BorderStroke(0.dp, white),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = grey900),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = stringResource(R.string.community_status_see_products))
        }
    }
    uiInfos.remainingDays?.let {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .background(grey100)
                .padding(12.dp)
        ) {
            Image(
                painterResource(R.drawable.ic_community_infos),
                null,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            val wording = if (uiInfos.type == CommunityType.BABY)
                stringResource(R.string.community_status_expire_soon_baby) else
                stringResource(R.string.community_status_expire_soon_remaining, it)
            TextContentSR(wording)
        }
    }
}

@Composable
fun CommunityExpiredContent(
    uiInfos: CommunitiesUIState,
    listener: (action: CommunitiesAction) -> Unit
) {
    Column(
        modifier = modifierStatus
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Card(
                shape = RoundedCornerShape(16.dp),
            ) {
                Column(
                    modifier = Modifier
                        .background(color = red600)
                        .padding(horizontal = 16.dp)
                ) {
                    TextContentSSB(
                        labelRes = R.string.community_status_expired,
                        color = white,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            uiInfos.expirationDate?.let {
                Spacer(modifier = Modifier.width(8.dp))
                TextContentSR(stringResource(R.string.community_status_date_expired, it))
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedButton(
            onClick = { listener.invoke(CommunitiesAction.Extend(uiInfos.type)) },
            border = BorderStroke(1.dp, grey900),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = grey900),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = stringResource(R.string.community_status_expired_extend))
        }
    }
}

@Composable
fun CommunityClosedContent(
    uiInfos: CommunitiesUIState,
    listener: (action: CommunitiesAction) -> Unit,
) {
    Column(
        modifier = modifierStatus
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Card(
                shape = RoundedCornerShape(16.dp),
            ) {
                Column(
                    modifier = Modifier
                        .background(color = ItmColors.red600)
                        .padding(horizontal = 16.dp)
                ) {
                    val wording = when (uiInfos.status) {
                        CommunityStatus.CLOTURE -> {
                            if (uiInfos.expirationDate != null) R.string.community_status_closed
                            else R.string.community_status_invalid
                        }
                        CommunityStatus.DESINSCRIT -> R.string.community_status_terminated
                        else -> R.string.community_status_closed
                    }
                    TextContentSSB(
                        labelRes = wording,
                        color = white,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            uiInfos.cancellationDate?.let {
                Spacer(modifier = Modifier.width(8.dp))
                TextContentSR(stringResource(R.string.community_status_terminated_date, it))
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        uiInfos.refusalExplanation?.let {
            Spacer(modifier = Modifier.width(8.dp))
            TextContentSR(
                labelAnnotatedString = buildAnnotatedString {
                    append(stringResource(R.string.community_status_refusal_reason))
                    pushStyle(SpanStyle(fontWeight = FontWeight.Bold))
                    append(" $it")
                }
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedButton(
            onClick = { listener.invoke(CommunitiesAction.Subscribe(uiInfos.type)) },
            border = BorderStroke(1.dp, grey900),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = grey900),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = stringResource(R.string.community_status_terminated_extend))
        }
    }
    if (uiInfos.expirationDate == null && uiInfos.status != CommunityStatus.DESINSCRIT) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .background(grey100)
                .padding(12.dp)
        ) {
            Image(
                painterResource(R.drawable.ic_community_infos),
                null,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            TextContentSR(labelRes = R.string.community_status_refusal_explanation_text)
        }
    }
}

@Composable
fun CommunityInvalidContent(
    uiInfos: CommunitiesUIState,
    listener: (action: CommunitiesAction) -> Unit
) {
    Column(
        modifier = modifierStatus
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Card(
                shape = RoundedCornerShape(16.dp),
            ) {
                Column(
                    modifier = Modifier
                        .background(color = ItmColors.red600)
                        .padding(horizontal = 16.dp)
                ) {
                    TextContentSSB(
                        labelRes = R.string.community_status_refusal,
                        color = white,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        uiInfos.refusalExplanation?.let {
            Spacer(modifier = Modifier.width(8.dp))
            TextContentSR(
                labelAnnotatedString = buildAnnotatedString {
                    append(stringResource(R.string.community_status_refusal_reason))
                    pushStyle(SpanStyle(fontWeight = FontWeight.Bold))
                    append(" $it")
                }
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedButton(
            onClick = { listener.invoke(CommunitiesAction.Update(uiInfos.type)) },
            border = BorderStroke(1.dp, grey900),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = grey900),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = stringResource(R.string.community_status_refusal_attachment_text))
        }
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .background(grey100)
            .padding(12.dp)
    ) {
        Image(
            painterResource(R.drawable.ic_community_infos),
            null,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        TextContentSR(labelRes = R.string.community_status_refusal_explanation_text)
    }
}
