package com.intermarche.moninter.ui

import com.google.common.truth.Truth
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.shared.views.form.Field
import com.intermarche.moninter.utils.Either
import org.junit.Test

class NifFieldTest {
    @Test
    fun should_alpha_nif_be_not_valid() {
        Truth.assertThat(
            Field.NifField {
                true
            }.validate("12321qSAD", true),
        )
            .isEqualTo(Either(false, R.string.signup_error_company_id))
    }

    @Test
    fun should_be_ok_when_nif_is_valid_user_no_pro() {
        Truth.assertThat(
            Field.NifField {
                false
            }.validate("287024008", false),
        )
            .isEqualTo(Either.OK)
    }

    @Test
    fun should_be_ko_when_nif_is_not_valid_user_no_pro() {
        Truth.assertThat(
            Field.NifField {
                false
            }.validate("147258369", false),
        )
            .isEqualTo(Either(false, R.string.sigunp_error_nif_not_valide))
    }

    @Test
    fun should_be_ok_when_nif_is_valid_user_pro() {
        Truth.assertThat(
            Field.NifField {
                true
            }.validate("501442600", false),
        )
            .isEqualTo(Either.OK)
    }

    @Test
    fun should_be_ok_when_nif_is_valid_user_pro_2() {
        Truth.assertThat(
            Field.NifField {
                true
            }.validate("504499777", false),
        )
            .isEqualTo(Either.OK)
    }

    @Test
    fun should_be_ko_when_nif_is_not_valid_user_pro() {
        Truth.assertThat(
            Field.NifField {
                true
            }.validate("012345678", false),
        )
            .isEqualTo(Either(false, R.string.sigunp_error_nif_not_valide))
    }
}
