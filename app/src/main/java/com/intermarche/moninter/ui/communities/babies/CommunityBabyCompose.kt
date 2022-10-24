package com.intermarche.moninter.ui.communities.babies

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Card
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.communities.CommunitiesConditionsText
import com.intermarche.moninter.ui.designsystem.atoms.ItmCheckBox
import com.intermarche.moninter.ui.designsystem.atoms.PrimaryButton
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors.blueGrey
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors.grey600
import com.intermarche.moninter.ui.designsystem.foundations.TextContentLR
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSR
import com.intermarche.moninter.ui.designsystem.foundations.TextTitle2
import com.intermarche.moninter.ui.designsystem.molecules.ItmOutlinedTextField

@Composable
fun CommunityBabyActivity(
    viewModel: CommunityBabyViewModel,
    listenerCommunitiesAction: (action: CommunityBabyAction) -> Unit
) {
    val uiStateFamily = viewModel.editingBaby.collectAsState()

    CommunityBabyScreen(uiStateFamily.value, listenerCommunitiesAction)
}

@Composable
fun CommunityBabyScreen(
    uiState: CommunityBabyDetailsUiState,
    listenerAction: (action: CommunityBabyAction) -> Unit
) {
    Column(
        modifier = Modifier
            .background(blueGrey)
            .fillMaxWidth()
            .fillMaxHeight()
            .verticalScroll(rememberScrollState())
    ) {
        Card(
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Image(
                        painterResource(R.drawable.ic_community_baby),
                        null,
                        modifier = Modifier
                            .size(40.dp)
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                TextTitle2(stringResource(id = R.string.community_baby_title))
                Spacer(modifier = Modifier.height(24.dp))
                TextContentSR(
                    stringResource(id = R.string.community_baby_mandatory),
                    color = grey600,
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(24.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable {
                        listenerAction.invoke(CommunityBabyAction.UpdatePregnancy)
                    }
                ) {
                    ItmCheckBox(
                        checked = uiState.ongoingPregnancy,
                        onCheckedChange = {
                            listenerAction.invoke(CommunityBabyAction.UpdatePregnancy)
                        }
                    )
                    TextContentLR(
                        stringResource(id = R.string.community_baby_pregnancy_check)
                    )
                }
                Spacer(modifier = Modifier.height(24.dp))
                ItmOutlinedTextField(
                    value = uiState.babyName,
                    onValueChange = {
                        listenerAction.invoke(CommunityBabyAction.UpdateBabyName(it))
                    },
                    labelRes = R.string.community_baby_baby_hint,
                    modifier = Modifier.fillMaxWidth(),
                    isError = uiState.nameError,
                    errorMessageRes = R.string.community_baby_error,
                    imeAction = ImeAction.Done
                )
                if (uiState.ongoingPregnancy) {
                    TextContentSR(
                        stringResource(id = R.string.community_baby_optional),
                        color = grey600,
                        modifier = Modifier.padding(start = 16.dp, top = 4.dp)
                    )
                }
                Spacer(modifier = Modifier.height(44.dp))
                Box {
                    val hint = if (uiState.ongoingPregnancy) R.string.community_baby_pregnancy_date
                    else R.string.community_baby_birth_date
                    ItmOutlinedTextField(
                        value = uiState.babyBirthDate,
                        onValueChange = {},
                        labelRes = hint,
                        modifier = Modifier.fillMaxWidth(),
                        isError = uiState.dateErrorMessage != null,
                        errorMessageRes = uiState.dateErrorMessage
                            ?: R.string.community_family_child_error,
                    )
                    Spacer(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(64.dp)
                            .clickable {
                                listenerAction.invoke(CommunityBabyAction.DisplayDate)
                            }
                    )
                }
                Spacer(modifier = Modifier.height(44.dp))
                val wording = if (uiState.update) R.string.community_family_attachment_update_cta
                else R.string.community_family_attachment_valid_cta
                PrimaryButton(
                    labelRes = wording,
                    onClick = {
                        listenerAction.invoke(CommunityBabyAction.ValidBaby)
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        CommunitiesConditionsText(
            uiState.conditionsExtended,
            R.string.community_baby_conditions_explanation, {
                listenerAction.invoke(CommunityBabyAction.ExtendConditionsText)
            }, {
            listenerAction.invoke(CommunityBabyAction.ClickConditionsLink)
        }
        )
        TextContentSR(
            stringResource(R.string.community_family_attachment_valid_cta_conditions),
            modifier = Modifier.padding(16.dp)
        )
        Spacer(modifier = Modifier.height(24.dp))
        TextContentSB(
            stringResource(R.string.community_family_attachment_valid_cta_conditions_link),
            modifier = Modifier
                .padding(horizontal = 40.dp)
                .clickable {
                    listenerAction.invoke(CommunityBabyAction.SeeCGU)
                }
        )
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Preview
@Composable
fun PreviewBaby() {
    CommunityBabyScreen(
        CommunityBabyDetailsUiState()
    ) {
        // Later
    }
}

@Preview
@Composable
fun PreviewBabyExtended() {
    CommunityBabyScreen(
        CommunityBabyDetailsUiState(conditionsExtended = true)
    ) { }
}
