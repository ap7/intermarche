package com.intermarche.moninter.tools.consent

import androidx.annotation.Keep

@Keep
enum class Purposes(val idPurpose: String) {
    CONTENT_PERSONALIZED("select_personalized_content"),
    CREATE_CONTENT_PROFILE("create_content_profile"),
}
