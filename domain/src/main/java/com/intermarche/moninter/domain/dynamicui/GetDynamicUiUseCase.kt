package com.intermarche.moninter.domain.dynamicui

import com.intermarche.moninter.utils.Optional
import com.intermarche.moninter.utils.empty
import io.reactivex.Single

class GetDynamicUiUseCase(private val dynamicUiRepository: DynamicUiRepository) {

    fun getCategoryDynamicUi(
        categoryId: String,
        dynamicUiType: DynamicUiType,
    ): Single<Optional<DynamicUiItem>> {
        return dynamicUiRepository.getCategoryDynamicUi(categoryId, dynamicUiType)
            .map { Optional(it) }
            .onErrorReturn { empty() }
    }
}
