package com.intermarche.moninter.ui.communities.budget.attachment

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material3.Card
import androidx.compose.material3.Divider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.communities.CommunitiesConditionsText
import com.intermarche.moninter.ui.communities.CommunityAttachmentState
import com.intermarche.moninter.ui.communities.budget.CommunityBudgetAction
import com.intermarche.moninter.ui.designsystem.atoms.ItmFilledButton
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors.blueGrey
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors.defaultTextColor
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors.grey50
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors.outline
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMR
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSR
import com.intermarche.moninter.ui.designsystem.foundations.TextTitle2

@Composable
fun CommunityBudgetAttachmentScreen(
    uiAttachmentState: CommunityAttachmentState,
    listenerAction: (action: CommunityBudgetAction) -> Unit,
) {
    Column(
        modifier = Modifier
            .background(blueGrey)
            .fillMaxWidth()
            .fillMaxHeight()
            .verticalScroll(rememberScrollState()),
    ) {
        Card(
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.padding(16.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
            ) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Image(
                        painterResource(R.drawable.ic_community_budget),
                        null,
                        modifier = Modifier
                            .size(40.dp),
                    )
                }
                Spacer(modifier = Modifier.height(44.dp))
                TextTitle2(
                    labelRes = R.string.community_family_attachment_title,
                )
                Spacer(modifier = Modifier.height(16.dp))
                TextContentMR(
                    stringResource(
                        id = R.string.communities_budget_attachment_info1,
                    ),
                    modifier = Modifier.padding(start = 8.dp),
                )
                Spacer(modifier = Modifier.height(12.dp))
                TextContentSB(
                    stringResource(id = R.string.communities_budget_attachment_ratio_help),
                    modifier = Modifier
                        .padding(start = 28.dp)
                        .clickable {
                            listenerAction.invoke(CommunityBudgetAction.HelpRatio)
                        },
                )
                Spacer(modifier = Modifier.height(12.dp))
                TextContentMR(
                    stringResource(
                        id = R.string.communities_budget_attachment_info2,
                    ),
                    modifier = Modifier.padding(start = 8.dp),
                )
                Spacer(modifier = Modifier.height(40.dp))
                Row(
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .border(
                                width = 2.dp,
                                color = defaultTextColor,
                                shape = RoundedCornerShape(8.dp),
                            )
                            .clickable {
                                listenerAction.invoke(CommunityBudgetAction.UploadFile)
                            }
                            .width(184.dp)
                            .padding(8.dp),
                    ) {
                        Image(
                            painterResource(R.drawable.ic_community_upload),
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        TextContentMB(
                            labelString = stringResource(
                                id = R.string.community_family_attachment_upload_cta,
                            ),
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                TextContentSR(
                    stringResource(
                        id = R.string.community_family_attachment_upload_allowed,
                    ),
                )
                Spacer(modifier = Modifier.height(32.dp))
                uiAttachmentState.attachmentsInfos.forEachIndexed { index, pair ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth(),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(grey50)
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                        ) {
                            Column(modifier = Modifier.align(Alignment.CenterStart)) {
                                TextContentSB(pair.first, modifier = Modifier.padding(end = 104.dp))
                                Spacer(modifier = Modifier.height(8.dp))
                                TextContentSB(
                                    pair.second.toString() +
                                        stringResource(
                                            R.string.community_family_attachment_size_suffix,
                                        ),
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.align(Alignment.CenterEnd),
                            ) {
                                Image(
                                    painterResource(R.drawable.ic_community_attachment_doc),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clickable {
                                            listenerAction.invoke(
                                                CommunityBudgetAction.SeeFile(index),
                                            )
                                        },
                                )
                                Spacer(modifier = Modifier.width(32.dp))
                                Image(
                                    painterResource(R.drawable.ic_community_attachment_del),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clickable {
                                            listenerAction.invoke(
                                                CommunityBudgetAction.DeleteFile(index),
                                            )
                                        },
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
                uiAttachmentState.errorWording?.let {
                    Spacer(modifier = Modifier.height(16.dp))
                    TextContentSR(
                        stringResource(id = it),
                        color = ItmColors.errorColor,
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                } ?: kotlin.run {
                    Spacer(modifier = Modifier.height(32.dp))
                }
                Divider(color = outline, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(24.dp))
                ItmFilledButton(
                    labelString = stringResource(id = R.string.community_family_attachment_valid_cta),
                    enabled = uiAttachmentState.validateEnabled,
                    isLoading = uiAttachmentState.loading,
                    onClick = { listenerAction.invoke(CommunityBudgetAction.SubscribeBudget) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        CommunitiesConditionsText(
            uiAttachmentState.conditionsExtended,
            R.string.community_baby_conditions_explanation,
            {
                listenerAction.invoke(CommunityBudgetAction.ExtendConditionsText)
            },
            {
                listenerAction.invoke(CommunityBudgetAction.ClickConditionsLink)
            },
        )
        TextContentSR(
            stringResource(R.string.community_family_attachment_valid_cta_conditions),
            modifier = Modifier.padding(16.dp),
        )
        Spacer(modifier = Modifier.height(24.dp))
        TextContentSB(
            stringResource(R.string.community_family_attachment_valid_cta_conditions_link),
            modifier = Modifier
                .padding(horizontal = 40.dp)
                .clickable {
                    listenerAction.invoke(CommunityBudgetAction.CGU)
                },
        )
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Preview
@Composable
fun PreviewAttachmentChild() {
    CommunityBudgetAttachmentScreen(
        CommunityAttachmentState(),
    ) {
        // Nothing
    }
}
