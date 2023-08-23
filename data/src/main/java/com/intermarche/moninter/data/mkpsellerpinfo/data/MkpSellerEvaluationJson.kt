package com.intermarche.moninter.data.mkpsellerpinfo.data

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.domain.mkpsellerinfo.MkpSellerEvaluation
import com.intermarche.moninter.domain.mkpsellerinfo.MkpSellerEvaluationResult
import com.intermarche.moninter.utils.DateFormatter

@Keep
data class MkpSellerEvaluationRootJson(
    @SerializedName("evaluations") val evaluationJson: List<MkpSellerEvaluationJson>? = emptyList(),
    @SerializedName("totalCount") val totalCount: Int = 0,
)

@Keep
data class MkpSellerEvaluationJson(
    @SerializedName("comment") val comment: String?,
    @SerializedName("grade") val rating: Double?,
    @SerializedName("firstname") val firstName: String?,
    @SerializedName("lastName") val lastName: String?,
    @SerializedName("date") val date: String?,
)

@Suppress("SwallowedException", "TooGenericExceptionCaught")
fun MkpSellerEvaluationJson.toDomaine(): MkpSellerEvaluation? {
    val lastNameSafe = lastName ?: ""
    val name: String = firstName?.let {
        "$it $lastNameSafe"
    } ?: kotlin.run {
        lastNameSafe
    }.trim()
    val formattedDate = date?.let {
        try {
            val localDate = DateFormatter.parse(it, DateFormatter.mkpSellerDateFomatter)
            DateFormatter.format(localDate)
        } catch (e: Throwable) {
            null
        }
    }
    if (rating == null || name.isBlank()) return null
    return MkpSellerEvaluation(
        comment = comment,
        name = name,
        rating = rating,
        date = formattedDate,
    )
}

fun MkpSellerEvaluationRootJson.toMkpSellerEvaluationResult(): MkpSellerEvaluationResult {
    return MkpSellerEvaluationResult(
        totalCount = totalCount,
        evaluations = evaluationJson?.mapNotNull { it.toDomaine() } ?: emptyList(),
        pageCount = evaluationJson?.count() ?: 0,
    )
}
