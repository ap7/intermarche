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
import androidx.compose.material3.Card
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.communities.CommunitiesConditionsText
import com.intermarche.moninter.ui.designsystem.atoms.ItmCheckBox
import com.intermarche.moninter.ui.designsystem.atoms.ItmFilledButton
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors.blueGrey
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors.grey600
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSR
import com.intermarche.moninter.ui.designsystem.foundations.TextTitle2
import com.intermarche.moninter.ui.designsystem.molecules.ItmOutlinedTextField

@Composable
fun CommunityBabyActivity(
    viewModel: CommunityBabyViewModel,
    listenerCommunitiesAction: (action: CommunityBabyAction) -> Unit,
) {
    val uiStateFamily = viewModel.editingBaby.collectAsStateWithLifecycle()

    CommunityBabyScreen(uiStateFamily.value, listenerCommunitiesAction)
}

@Composable
fun CommunityBabyScreen(
    uiState: CommunityBabyDetailsUiState,
    listenerAction: (action: CommunityBabyAction) -> Unit,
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
                        painterResource(R.drawable.ic_community_baby),
                        null,
                        modifier = Modifier
                            .size(40.dp),
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                TextTitle2(stringResource(id = R.string.community_baby_title))
                Spacer(modifier = Modifier.height(24.dp))
                TextContentSR(
                    stringResource(id = R.string.community_baby_mandatory),
                    color = grey600,
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(24.dp))
                ItmCheckBox(
                    checked = uiState.ongoingPregnancy,
                    labelRes = R.string.community_baby_pregnancy_check,
                    enabled = uiState.allowEdition,
                    onCheckedChange = {
                        listenerAction.invoke(CommunityBabyAction.UpdatePregnancy)
                    },
                )
                Spacer(modifier = Modifier.height(24.dp))
                ItmOutlinedTextField(
                    value = uiState.babyName,
                    onValueChange = {
                        listenerAction.invoke(CommunityBabyAction.UpdateBabyName(it))
                    },
                    labelRes = R.string.community_baby_baby_hint,
                    modifier = Modifier.fillMaxWidth(),
                    isError = uiState.nameError,
                    enabled = uiState.allowEdition,
                    errorMessageRes = R.string.community_baby_error,
                    imeAction = ImeAction.Done,
                )
                if (uiState.ongoingPregnancy) {
                    TextContentSR(
                        stringResource(id = R.string.community_baby_optional),
                        color = grey600,
                        modifier = Modifier.padding(start = 16.dp, top = 4.dp),
                    )
                }
                Spacer(modifier = Modifier.height(44.dp))
                Box {
                    val hint = if (uiState.ongoingPregnancy) {
                        R.string.community_baby_pregnancy_date
                    } else {
                        R.string.community_baby_birth_date
                    }
                    ItmOutlinedTextField(
                        value = uiState.babyBirthDate,
                        onValueChange = {},
                        labelRes = hint,
                        enabled = uiState.allowEdition,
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
                                if (uiState.allowEdition) {
                                    listenerAction.invoke(CommunityBabyAction.DisplayDate)
                                }
                            },
                    )
                }
                Spacer(modifier = Modifier.height(44.dp))
                val wording = if (uiState.update) {
                    R.string.community_family_attachment_update_cta
                } else {
                    R.string.community_family_attachment_valid_cta
                }
                ItmFilledButton(
                    labelRes = wording,
                    onClick = {
                        listenerAction.invoke(CommunityBabyAction.ValidBaby)
                    },
                    enabled = uiState.allowEdition,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        CommunitiesConditionsText(
            uiState.conditionsExtended,
            R.string.community_baby_conditions_explanation,
            {
                listenerAction.invoke(CommunityBabyAction.ExtendConditionsText)
            },
            {
                listenerAction.invoke(CommunityBabyAction.ClickConditionsLink)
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
                    listenerAction.invoke(CommunityBabyAction.SeeCGU)
                },
        )
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Preview
@Composable
fun PreviewBaby() {
    MonInterTheme {
        CommunityBabyScreen(
            CommunityBabyDetailsUiState(),
        ) {
            // Later
        }
    }
}

@Preview
@Composable
fun PreviewBabyExtended() {
    MonInterTheme {
        CommunityBabyScreen(
            CommunityBabyDetailsUiState(conditionsExtended = true),
        ) { }
    }
}

@Preview
@Composable
fun PreviewBabyEdit() {
    MonInterTheme {
        CommunityBabyScreen(
            CommunityBabyDetailsUiState(
                babyName = "nom",
                babyBirthDate = "18/07/1990",
                update = true,
            ),
        ) { }
    }
}

@Preview
@Composable
fun PreviewBabyEditDisabled() {
    MonInterTheme {
        CommunityBabyScreen(
            CommunityBabyDetailsUiState(
                babyName = "nom",
                babyBirthDate = "18/07/1990",
                update = true,
                allowEdition = false,
            ),
        ) { }
    }
}
