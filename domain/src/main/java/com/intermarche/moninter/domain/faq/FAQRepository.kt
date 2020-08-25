package com.intermarche.moninter.domain.faq

import io.reactivex.Single

interface FAQRepository {
    fun getFAQ(): Single<FAQResponse>
 }

