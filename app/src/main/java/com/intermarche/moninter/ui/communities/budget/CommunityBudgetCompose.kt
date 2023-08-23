package com.intermarche.moninter.ui.communities.budget

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.communities.CommunitiesAction
import com.intermarche.moninter.ui.communities.CommunitiesViewModel
import com.intermarche.moninter.ui.communities.CommunityCard
import com.intermarche.moninter.ui.communities.budget.attachment.CommunityBudgetAttachmentScreen
import com.intermarche.moninter.ui.designsystem.atoms.ItmCheckBox
import com.intermarche.moninter.ui.designsystem.atoms.ItmFilledButton
import com.intermarche.moninter.ui.designsystem.atoms.ItmLoaderLarge
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors.blueGrey
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSR
import com.intermarche.moninter.ui.designsystem.foundations.TextTitle2
import com.intermarche.moninter.ui.designsystem.organisms.ErrorState

@Composable
fun CommunityBudgetHubScreen(
    viewModel: CommunitiesViewModel,
    listenerCommunitiesStatus: (action: CommunitiesAction) -> Unit,
) {
    val communityStatus = viewModel.communityBudget.collectAsStateWithLifecycle()
    val status = viewModel.callStatus.collectAsStateWithLifecycle()
    when (status.value) {
        is State.Error -> {
            ErrorState(
                titleRef = R.string.error_title,
                descRef = R.string.error_tech_message,
                onClickPrimaryAction = { listenerCommunitiesStatus.invoke(CommunitiesAction.Retry) },
            )
        }
        is State.Loading -> {
            ItmLoaderLarge(modifier = Modifier.fillMaxSize())
        }
        is State.Success -> {
            Box(
                modifier = Modifier
                    .background(blueGrey)
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                CommunityCard(communityStatus.value, listenerCommunitiesStatus)
            }
        }
    }
}

@Composable
fun CommunityBudgetActivity(
    viewModel: CommunityBudgetViewModel,
    listenerCommunitiesAction: (action: CommunityBudgetAction) -> Unit,
) {
    val formData = viewModel.budgetForm.collectAsStateWithLifecycle()
    val attachmentData = viewModel.attachmentFiles.collectAsStateWithLifecycle()

    when (formData.value.screenState) {
        CommunityBudgetScreenState.CONDITIONS -> {
            CommunityBudgetConditionsScreen(formData.value, listenerCommunitiesAction)
        }
        CommunityBudgetScreenState.ATTACHMENT -> {
            CommunityBudgetAttachmentScreen(attachmentData.value, listenerCommunitiesAction)
        }
    }
}

@Composable
fun CommunityBudgetConditionsScreen(
    uiState: CommunityBudgetDetailsUiState,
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
                Spacer(modifier = Modifier.height(16.dp))
                TextTitle2(stringResource(id = R.string.communities_budget_title_subscription))
                Spacer(modifier = Modifier.height(24.dp))
                ItmCheckBox(
                    checked = uiState.conditionsChecked,
                    onCheckedChange = {
                        if (!uiState.editMode) {
                            listenerAction.invoke(CommunityBudgetAction.UpdateConditionCheckbox)
                        }
                    },
                    labelRes = R.string.communities_budget_title_check,
                    enabled = !uiState.editMode,
                )
                Column(modifier = Modifier.padding(start = 44.dp, top = 8.dp)) {
                    arrayListOf(
                        R.string.communities_budget_title_check_condition_1,
                        R.string.communities_budget_title_check_condition_2,
                        R.string.communities_budget_title_check_condition_3,
                    ).forEach {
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
                }
                if (uiState.conditionsError) {
                    Spacer(modifier = Modifier.height(16.dp))
                    TextContentSR(
                        stringResource(id = R.string.communities_budget_title_check_condition_error),
                        color = ItmColors.errorColor,
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                } else {
                    Spacer(modifier = Modifier.height(32.dp))
                }
                ItmFilledButton(
                    labelRes = R.string.communities_budget_title_check_condition_next,
                    onClick = {
                        listenerAction.invoke(CommunityBudgetAction.ValidConditions)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !uiState.editMode,
                )
            }
        }
    }
}

@Preview
@Composable
fun PreviewBudget() {
    CommunityBudgetConditionsScreen(CommunityBudgetDetailsUiState(true)) {
        // Later
    }
}

@Preview
@Composable
fun PreviewBudgetError() {
    CommunityBudgetConditionsScreen(CommunityBudgetDetailsUiState(false, true)) {
        // Later
    }
}
