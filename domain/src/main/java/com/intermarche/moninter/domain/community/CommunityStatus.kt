package com.intermarche.moninter.domain.community

import androidx.annotation.Keep
import org.threeten.bp.LocalDate

@Keep
data class CommunitiesStatusResponse(
    val communities: List<CommunityStatusResponse>,
)

@Keep
data class CommunityStatusResponse(
    val communityType: CommunityType,
    val status: CommunityStatus,
    val expirationDate: LocalDate,
    val communityDetails: CommunityDetailsStatusResponse
)

@Keep
data class CommunityDetailsStatusResponse(
    val infantFirstName: String?,
    val infantDueDate: LocalDate?,
    val children: List<CommunityDetailChildrenResponse>?,
)

@Keep
data class CommunityDetailChildrenResponse(
    val firstName: String,
    val lastName: String,
    val birthDate: LocalDate,
)

@Keep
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

@Keep
enum class CommunityType {
    BIG_FAMILY,
    BABY,
    LIMITED_BUDGET
}
