package com.intermarche.moninter.ui.account.communities

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.intermarche.moninter.domain.community.CommunityStatus
import com.intermarche.moninter.domain.community.CommunityType
import com.intermarche.moninter.ui.communities.CommunitiesUIState
import com.intermarche.moninter.ui.communities.CommunitiesUIStateInfos
import com.intermarche.moninter.ui.communities.CommunityCard
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme

val previewData = CommunitiesUIState(
    CommunitiesUIStateInfos.BUDGET,
    CommunityType.LIMITED_BUDGET,
    CommunityStatus.VALIDE,
    "18/07/2023",
    "18/07/1990",
    "18/07/2022",
    null,
    42,
)

@Preview
@Composable
fun PreviewCommuBaby() {
    CommunityCard(
        CommunitiesUIState(
            CommunitiesUIStateInfos.BUDGET,
            CommunityType.LIMITED_BUDGET,
        ),
    ) {
    }
}

@Preview
@Composable
fun PreviewCommuBabyOnGoing() {
    CommunityCard(
        previewData.copy(
            uiState = CommunitiesUIStateInfos.BABY,
            type = CommunityType.BABY,
            status = CommunityStatus.EN_COURS_DE_TRAITEMENT,
            expirationDate = null,
            validationDate = null,
        ),
    ) {}
}

@Preview
@Composable
fun PreviewCommuBabyOnGoingProlong() {
    CommunityCard(
        previewData.copy(
            uiState = CommunitiesUIStateInfos.BABY,
            type = CommunityType.BABY,
            status = CommunityStatus.EN_COURS_DE_TRAITEMENT,
        ),
    ) {}
}

@Preview
@Composable
fun PreviewCommuBudgetOnGoing() {
    CommunityCard(
        previewData.copy(
            status = CommunityStatus.EN_COURS_DE_TRAITEMENT,
            expirationDate = null,
            validationDate = null,
        ),
    ) {}
}

@Preview
@Composable
fun PreviewCommuBudgetOnGoingProlong() {
    CommunityCard(
        previewData.copy(
            status = CommunityStatus.EN_COURS_DE_TRAITEMENT,
        ),
    ) {}
}

@Preview
@Composable
fun PreviewCommuBabyValid() {
    CommunityCard(
        previewData.copy(
            status = CommunityStatus.VALIDE,
        ),
    ) {}
}

@Preview
@Composable
fun PreviewCommuBabyExpireSoon() {
    CommunityCard(
        previewData.copy(
            status = CommunityStatus.ARRIVE_A_EXPIRATION,
        ),
    ) {}
}

@Preview
@Composable
fun PreviewCommuBabyExpired() {
    CommunityCard(
        previewData.copy(
            status = CommunityStatus.EXPIRE,
        ),
    ) {}
}

@Preview
@Composable
fun PreviewCommuBabyTerminated() {
    CommunityCard(
        previewData.copy(
            status = CommunityStatus.DESINSCRIT,
        ),
    ) {}
}

@Preview
@Composable
fun PreviewCommuBabyRefused() {
    CommunityCard(
        previewData.copy(
            status = CommunityStatus.REFUSE,
            expirationDate = null,
            refusalExplanation = "pièce jointe illisible",
        ),
    ) {}
}

@Preview
@Composable
fun PreviewCommuBabyRefusedProlong() {
    CommunityCard(
        previewData.copy(
            status = CommunityStatus.REFUSE,
            refusalExplanation = "pièce jointe illisible",
        ),
    ) {}
}

@Preview
@Composable
fun PreviewCommuBabyClosedRefusalNoExpiration() {
    MonInterTheme {
        CommunityCard(
            previewData.copy(
                status = CommunityStatus.CLOTURE,
                refusalExplanation = "pièce jointe illisible",
                expirationDate = null,
            ),
        ) {}
    }
}

@Preview
@Composable
fun PreviewCommuBabyClosedRefusalValid() {
    CommunityCard(
        previewData.copy(
            status = CommunityStatus.CLOTURE,
            refusalExplanation = "pièce jointe illisible",
            validSubscription = true,
        ),
    ) {}
}

@Preview
@Composable
fun PreviewCommuBabyClosedRefusalInvalid() {
    CommunityCard(
        previewData.copy(
            status = CommunityStatus.CLOTURE,
            refusalExplanation = "pièce jointe illisible",
            validSubscription = false,
        ),
    ) {}
}
