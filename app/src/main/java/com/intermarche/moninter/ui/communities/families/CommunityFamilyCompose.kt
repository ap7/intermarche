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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.communities.families.CommunityFamilyViewModel.Companion.MAX_CHILDREN_ALLOWED
import com.intermarche.moninter.ui.designsystem.atoms.ItmCard
import com.intermarche.moninter.ui.designsystem.atoms.ItmFilledButton
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors.blueGrey
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors.errorColor
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSR
import com.intermarche.moninter.ui.designsystem.foundations.TextTitle2

@Composable
fun CommunityFamilyScreen(
    viewModel: CommunityFamilyViewModel,
    listenerCommunitiesAction: (action: CommunityFamilyAction) -> Unit,
) {
    val uiStateFamily = viewModel.communityFamily.collectAsStateWithLifecycle()
    val uiStateChild = viewModel.editingChild.collectAsStateWithLifecycle()

    uiStateChild.value?.let {
        CommunityFamilyEdit(it, listenerCommunitiesAction)
    } ?: run {
        CommunityFamily(uiStateFamily.value, listenerCommunitiesAction)
    }
}

@Composable
fun CommunityFamily(
    uiState: CommunityFamilyUIState,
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
                TextTitle2(stringResource(id = R.string.community_family_signup_title))
                Spacer(modifier = Modifier.height(24.dp))
                TextContentMB(stringResource(id = R.string.community_family_signup_subtitle))
                TextContentSR(stringResource(id = R.string.community_family_signup_minor))
                Spacer(modifier = Modifier.height(8.dp))
                uiState.children.forEachIndexed { index, communityFamilyChildren ->
                    CommunityChildrenDetail(communityFamilyChildren, listenerAction, index)
                    Spacer(modifier = Modifier.height(16.dp))
                }
                Spacer(modifier = Modifier.height(32.dp))
                if (uiState.children.size < MAX_CHILDREN_ALLOWED) {
                    TextContentMB(
                        stringResource(id = R.string.community_family_signup_add),
                        modifier = Modifier
                            .padding(start = 24.dp)
                            .clickable { listenerAction.invoke(CommunityFamilyAction.AddChild) },
                    )
                }
                uiState.errorWording?.let {
                    Spacer(modifier = Modifier.height(32.dp))
                    TextContentSR(
                        stringResource(id = it),
                        color = errorColor,
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                } ?: kotlin.run {
                    Spacer(modifier = Modifier.height(32.dp))
                }
                ItmFilledButton(
                    labelRes = R.string.community_family_signup_continue,
                    onClick = {
                        listenerAction.invoke(CommunityFamilyAction.ValidChildren)
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
fun CommunityChildrenDetail(
    child: CommunityFamilyChildren,
    listenerAction: (action: CommunityFamilyAction) -> Unit,
    index: Int,
) {
    ItmCard(
        modifier = Modifier,
        withElevation = true,
        onClick = {
            listenerAction.invoke(CommunityFamilyAction.EditChild(index))
        },
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
        ) {
            when (child) {
                is CommunityFamilyChildren.CommunityFamilyChildrenUIState -> {
                    Image(
                        painter = painterResource(id = R.drawable.ic_community_check),
                        contentDescription = null,
                        modifier = Modifier
                            .padding(start = 8.dp)
                            .align(Alignment.CenterStart),
                    )
                    Column(
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .padding(start = 32.dp)
                            .align(Alignment.CenterStart),
                    ) {
                        TextContentSB(child.firstName + " " + child.lastName)
                        TextContentSR(child.readableBirthdate)
                    }
                }
                is CommunityFamilyChildren.UnknownChildrenUiState -> {
                    TextContentSB(
                        labelRes = child.labelID,
                        modifier = Modifier
                            .padding(start = 40.dp)
                            .align(Alignment.CenterStart),
                    )
                }
            }
            Row(
                modifier = Modifier
                    .align(Alignment.CenterEnd),
            ) {
                if (child.optional) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_community_child_delete),
                        contentDescription = null,
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .clickable {
                                listenerAction.invoke(CommunityFamilyAction.DeleteChild(index))
                            },
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                }
                if (child.editable) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_community_edit),
                        contentDescription = null,
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .clickable { listenerAction.invoke(CommunityFamilyAction.EditChild(index)) },
                    )
                }
            }
        }
    }
}

@Preview
@Composable
fun PreviewFamily() {
    MonInterTheme {
        CommunityFamily(
            CommunityFamilyUIState(
                arrayListOf(
                    CommunityFamilyChildren.CommunityFamilyChildrenUIState(
                        "Fabien",
                        "Lamure",
                        null,
                        "18/07/1990",
                    ),
                    CommunityFamilyChildren.UnknownChildrenUiState(R.string.community_family_child_second),
                    CommunityFamilyChildren.UnknownChildrenUiState(R.string.community_family_child_third),
                    CommunityFamilyChildren.UnknownChildrenUiState(
                        R.string.community_family_child_other,
                        true,
                    ),
                ),
                R.string.error_length_comment,
            ),
        ) {
            // Later
        }
    }
}
