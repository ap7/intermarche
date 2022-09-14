package com.intermarche.moninter.domain.community

import org.threeten.bp.LocalDate

data class CommunitiesStatusResponse(
    val communities: List<CommunityStatusResponse>,
)

data class CommunityStatusResponse(
    val communityType: CommunityType,
    val status: CommunityStatus,
    val expirationDate: LocalDate,
    val communityDetails: CommunityDetailsStatusResponse
)

data class CommunityDetailsStatusResponse(
    val infantFirstName: String?,
    val infantDueDate: LocalDate?,
    val children: List<CommunityDetailChildrenResponse>?,
)

data class CommunityDetailChildrenResponse(
    val firstName: String,
    val lastName: String,
    val birthDate: LocalDate,
)

enum class CommunityStatus {
    EN_COURS_DE_TRAITEMENT,
    VALIDE,
    INVALIDE,
    REFUSE,
    CLOTURE,
    EN_COURS_DE_PROLONGATION,
    ARRIVE_A_EXPIRATION,
    EXPIRE,
    DESINSCRIT,
    INCONNU
}

enum class CommunityType {
    BIG_FAMILY,
    BABY,
    LIMITED_BUDGET
}
