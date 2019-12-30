package com.intermarche.moninter.domain.advertisement

data class AdsEmplacements(
        val boutiques: List<String>?,
        val categories: List<String>?,
        val homepage: List<String>?,
        val promotions: List<String>?
) {
    companion object{
        val PAGE_HOME = "homepage"
        val PAGE_CATEGORIES = "categories"
        val PAGE_BOUTIQUES = "boutiques"
        val PAGE_PROMOTIONS = "promotions"
    }
}

data class LuckyCartAd(
        val action: Action?,
        val campaign: String?,
        val image_url: String?,
        val space: String?
) {
    fun isValid(): Boolean = !image_url.isNullOrEmpty() && !action?.type.isNullOrEmpty() && !action?.ref.isNullOrEmpty()
}

data class Action(
        val ref: String?,
        val type: String?
)