package com.intermarche.moninter.ui.communities.families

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
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.designsystem.atoms.ItmFilledButton
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors.blueGrey
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSR
import com.intermarche.moninter.ui.designsystem.foundations.TextTitle2
import com.intermarche.moninter.ui.designsystem.molecules.ItmOutlinedTextField

@Composable
fun CommunityFamilyEdit(
    uiState: CommunityChildUiState,
    listenerAction: (action: CommunityFamilyAction) -> Unit,
) {
    Box(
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
                        painterResource(R.drawable.ic_community_family),
                        null,
                        modifier = Modifier
                            .size(40.dp),
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                TextTitle2(
                    labelRes = uiState.readableNameID,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(24.dp))
                if (uiState.optionalChild) {
                    TextContentMB(
                        stringResource(id = R.string.community_family_child_title_alternate),
                    )
                } else {
                    TextContentMB(
                        stringResource(
                            id = R.string.community_family_child_title,
                            stringResource(uiState.readableNameID).lowercase(),
                        ),
                    )
                }
                Spacer(modifier = Modifier.height(24.dp))
                TextContentSR(labelRes = R.string.community_family_child_mandatory)
                Spacer(modifier = Modifier.height(24.dp))
                ItmOutlinedTextField(
                    value = uiState.name,
                    onValueChange = {
                        listenerAction.invoke(CommunityFamilyAction.UpdateChildName(it))
                    },
                    labelRes = R.string.community_family_child_name,
                    modifier = Modifier.fillMaxWidth(),
                    isError = uiState.nameError,
                    errorMessageRes = R.string.community_family_child_error,
                    imeAction = ImeAction.Next,
                )
                Spacer(modifier = Modifier.height(48.dp))
                ItmOutlinedTextField(
                    value = uiState.firstName,
                    onValueChange = {
                        listenerAction.invoke(CommunityFamilyAction.UpdateChildFirstname(it))
                    },
                    labelRes = R.string.community_family_child_firstname,
                    modifier = Modifier.fillMaxWidth(),
                    isError = uiState.firstNameError,
                    errorMessageRes = R.string.community_family_child_error,
                    imeAction = ImeAction.Done,
                )
                Spacer(modifier = Modifier.height(48.dp))
                Box {
                    ItmOutlinedTextField(
                        value = uiState.birthDate,
                        onValueChange = {},
                        labelRes = R.string.community_family_child_birthdate,
                        modifier = Modifier.fillMaxWidth(),
                        isError = uiState.birthDateError,
                        errorMessageRes = R.string.community_family_child_error,
                    )
                    Spacer(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(64.dp)
                            .clickable {
                                listenerAction.invoke(CommunityFamilyAction.DisplayDate)
                            },
                    )
                }
                Spacer(modifier = Modifier.height(24.dp))
                ItmFilledButton(
                    labelRes = R.string.community_family_child_validate,
                    onClick = {
                        listenerAction.invoke(CommunityFamilyAction.ValidEditChild)
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Preview
@Composable
fun PreviewEditChild() {
    CommunityFamilyEdit(
        CommunityChildUiState(
            R.string.community_family_child_first,
            false,
            "Lamure",
            false,
            "",
            false,
            "18/07/1990",
            false,
        ),
    ) {
    }
}
