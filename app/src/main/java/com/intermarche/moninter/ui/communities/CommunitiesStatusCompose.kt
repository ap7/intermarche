@file:Suppress("TooManyFunctions")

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
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.community.CommunityStatus
import com.intermarche.moninter.domain.community.CommunityType
import com.intermarche.moninter.ui.designsystem.atoms.ItmFilledButton
import com.intermarche.moninter.ui.designsystem.atoms.SecondaryOutlinedButtonBlack
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors.defaultTextColor
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors.grey100
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors.grey500
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors.warningColor
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors.white
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSR

val modifierStatus = Modifier
    .fillMaxWidth()
    .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)

@Composable
fun CommunitySubscribeContent(
    uiInfos: CommunitiesUIState,
    listener: (action: CommunitiesAction) -> Unit,
) {
    Column(
        modifier = modifierStatus,
    ) {
        TextContentSR(labelRes = R.string.communities_conditions)
        Spacer(modifier = Modifier.height(12.dp))
        uiInfos.uiState.conditionsID.forEach {
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.Top,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(
                    painterResource(R.drawable.ic_check_checked),
                    null,
                    modifier = Modifier
                        .size(12.dp)
                        .padding(top = 4.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                TextContentSR(labelRes = it)
            }
            Spacer(modifier = Modifier.height(4.dp))
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth(),
        ) {
            ItmFilledButton(
                labelRes = R.string.communities_cta,
                onClick = { listener.invoke(CommunitiesAction.Subscribe(uiInfos.type)) },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
fun CommunityStatusDot(color: Color, labelRes: Int) {
    Card(
        shape = RoundedCornerShape(16.dp),
    ) {
        Column(
            modifier = Modifier
                .background(color = color)
                .padding(horizontal = 16.dp),
        ) {
            TextContentSB(
                labelRes = labelRes,
                color = white,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }
    }
}

@Composable
fun CommunityStatusCTA(labelRes: Int, listener: () -> Unit) {
    Spacer(modifier = Modifier.height(16.dp))
    SecondaryOutlinedButtonBlack(
        onClick = { listener.invoke() },
        label = stringResource(labelRes),
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
fun CommunityStatusDate(label: String) {
    Spacer(modifier = Modifier.size(8.dp))
    TextContentSR(label, color = grey500)
}

@Composable
fun CommunityStatusInfosFooter(label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .background(grey100)
            .padding(12.dp),
    ) {
        Image(
            painterResource(R.drawable.ic_community_infos),
            null,
            modifier = Modifier.size(16.dp),
        )
        Spacer(modifier = Modifier.width(16.dp))
        TextContentSR(labelString = label)
    }
}

@Composable
fun CommunityStatusInfosFooter(labelRes: Int) {
    CommunityStatusInfosFooter(stringResource(labelRes))
}

@Composable
fun CommunityProcessingContent(uiInfos: CommunitiesUIState) {
    Column(
        modifier = modifierStatus,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CommunityStatusDot(warningColor, R.string.community_status_processing)
            uiInfos.validationDate?.let {
                CommunityStatusDate(
                    stringResource(R.string.community_status_processing_active_validated, it),
                )
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
        val wording = if (uiInfos.type == CommunityType.BABY) {
            if (uiInfos.expirationDate != null) {
                R.string.community_status_baby_processing_prolong_desc
            } else {
                R.string.community_status_baby_processing_desc
            }
        } else {
            if (uiInfos.expirationDate != null) {
                R.string.community_status_processing_prolong_desc
            } else {
                R.string.community_status_processing_desc
            }
        }
        TextContentMB(labelRes = wording)
    }
    if (uiInfos.expirationDate != null) {
        CommunityStatusInfosFooter(R.string.community_status_processing_active)
    }
}

@Composable
fun CommunityValidatedContent(
    uiInfos: CommunitiesUIState,
    listener: (action: CommunitiesAction) -> Unit,
) {
    Column(
        modifier = modifierStatus,
    ) {
        CommunityStatusDot(ItmColors.positiveColor, R.string.community_status_validated)
        if (uiInfos.validationDate != null && uiInfos.expirationDate != null) {
            CommunityStatusDate(
                stringResource(
                    R.string.community_status_validated_date,
                    uiInfos.validationDate,
                    uiInfos.expirationDate,
                ),
            )
        }
        CommunityStatusCTA(R.string.community_status_see_products) {
            listener.invoke(CommunitiesAction.Products(uiInfos.type))
        }
    }
    if (uiInfos.pregnancyOngoing == true) {
        CommunityStatusInfosFooter(R.string.community_status_validated_baby)
    }
}

@Composable
fun CommunityExpireSoonContent(
    uiInfos: CommunitiesUIState,
    listener: (action: CommunitiesAction) -> Unit,
) {
    Column(
        modifier = modifierStatus,
    ) {
        CommunityStatusDot(ItmColors.warningColor, R.string.community_status_expire_soon)
        if (uiInfos.validationDate != null && uiInfos.expirationDate != null) {
            CommunityStatusDate(
                stringResource(
                    R.string.community_status_validated_date,
                    uiInfos.validationDate,
                    uiInfos.expirationDate,
                ),
            )
        }
        CommunityStatusCTA(R.string.community_status_expire_soon_extend) {
            listener.invoke(CommunitiesAction.Extend(uiInfos.type))
        }
        OutlinedButton(
            onClick = { listener.invoke(CommunitiesAction.Products(uiInfos.type)) },
            border = BorderStroke(0.dp, white),
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = defaultTextColor),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(text = stringResource(R.string.community_status_see_products))
        }
    }
    uiInfos.remainingDays?.let {
        val wording = if (uiInfos.type == CommunityType.BABY) {
            stringResource(R.string.community_status_expire_soon_baby)
        } else {
            stringResource(R.string.community_status_expire_soon_remaining, it)
        }
        CommunityStatusInfosFooter(wording)
    }
}

@Composable
fun CommunityExpiredContent(
    uiInfos: CommunitiesUIState,
    listener: (action: CommunitiesAction) -> Unit,
) {
    Column(
        modifier = modifierStatus,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CommunityStatusDot(ItmColors.errorColor, R.string.community_status_expired)
            uiInfos.expirationDate?.let {
                CommunityStatusDate(stringResource(R.string.community_status_date_expired, it))
            }
        }
        CommunityStatusCTA(R.string.community_status_expired_extend) {
            listener.invoke(CommunitiesAction.Extend(uiInfos.type, true))
        }
    }
}

@Composable
fun CommunityClosedContent(
    uiInfos: CommunitiesUIState,
    listener: (action: CommunitiesAction) -> Unit,
) {
    Column(
        modifier = modifierStatus,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            val wording = when (uiInfos.status) {
                CommunityStatus.CLOTURE -> {
                    if (uiInfos.expirationDate != null) {
                        R.string.community_status_closed
                    } else {
                        R.string.community_status_invalid
                    }
                }
                CommunityStatus.DESINSCRIT -> R.string.community_status_terminated
                else -> R.string.community_status_closed
            }
            CommunityStatusDot(ItmColors.errorColor, wording)
            uiInfos.cancellationDate?.let {
                CommunityStatusDate(stringResource(R.string.community_status_terminated_date, it))
            }
        }
        if (uiInfos.cancellationDate == null &&
            uiInfos.expirationDate != null &&
            uiInfos.validationDate != null
        ) {
            CommunityStatusDate(
                stringResource(
                    R.string.community_status_validated_date,
                    uiInfos.validationDate,
                    uiInfos.expirationDate,
                ),
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        uiInfos.refusalExplanation?.let {
            Spacer(modifier = Modifier.width(8.dp))
            val wordingId = if (uiInfos.expirationDate != null) {
                R.string.community_status_refusal_extend_reason
            } else {
                R.string.community_status_refusal_reason
            }
            TextContentSR(
                labelAnnotatedString = buildAnnotatedString {
                    append(stringResource(wordingId))
                    pushStyle(SpanStyle(fontWeight = FontWeight.Bold))
                    append(" $it")
                },
            )
        }
        CommunityStatusCTA(R.string.community_status_terminated_extend) {
            listener.invoke(CommunitiesAction.Subscribe(uiInfos.type, true))
        }
    }
    if (uiInfos.expirationDate == null && uiInfos.status != CommunityStatus.DESINSCRIT) {
        CommunityStatusInfosFooter(R.string.community_status_refusal_explanation_text)
    }
}

@Composable
fun CommunityInvalidContent(
    uiInfos: CommunitiesUIState,
    listener: (action: CommunitiesAction) -> Unit,
) {
    Column(
        modifier = modifierStatus,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            var color = ItmColors.errorColor
            val wording = if (uiInfos.status == CommunityStatus.REFUSE) {
                R.string.community_status_refusal
            } else {
                when {
                    uiInfos.expirationDate == null -> R.string.community_status_invalid
                    uiInfos.validSubscription == true -> {
                        color = ItmColors.positiveColor
                        R.string.community_status_validated
                    }
                    uiInfos.validSubscription == false -> R.string.community_status_expired
                    else -> R.string.community_status_refusal
                }
            }
            CommunityStatusDot(color, wording)
            if (uiInfos.expirationDate != null &&
                uiInfos.validSubscription != true
            ) {
                CommunityStatusDate(
                    stringResource(
                        R.string.community_status_date_expired,
                        uiInfos.expirationDate,
                    ),
                )
            }
        }
        if (uiInfos.validationDate != null &&
            uiInfos.expirationDate != null &&
            uiInfos.validSubscription == true
        ) {
            CommunityStatusDate(
                stringResource(
                    R.string.community_status_validated_date,
                    uiInfos.validationDate,
                    uiInfos.expirationDate,
                ),
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        uiInfos.refusalExplanation?.let {
            Spacer(modifier = Modifier.width(8.dp))
            val stringId = if (uiInfos.expirationDate != null) {
                R.string.community_status_refusal_extend_reason
            } else {
                R.string.community_status_refusal_reason
            }
            TextContentSR(
                labelAnnotatedString = buildAnnotatedString {
                    append(stringResource(stringId))
                    pushStyle(SpanStyle(fontWeight = FontWeight.Bold))
                    append(" $it")
                },
            )
        }
        val wording = if (uiInfos.status == CommunityStatus.CLOTURE) {
            R.string.community_status_refusal_subscribe_text
        } else {
            R.string.community_status_refusal_attachment_text
        }
        val startOver = uiInfos.status == CommunityStatus.CLOTURE
        CommunityStatusCTA(wording) {
            listener.invoke(CommunitiesAction.Update(uiInfos.type, startOver))
        }
    }
    CommunityStatusInfosFooter(R.string.community_status_refusal_explanation_text)
}
