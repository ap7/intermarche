package com.intermarche.moninter.ui

import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.ui.shared.views.form.Field.DelegatedField
import com.intermarche.moninter.utils.Either
import org.junit.Test

class DelegatedFieldTest {

    @Test
    fun should_validate_when_delegate_computes_Either_OK() {
        // Given
        val delegateResult = Either.OK
        val field = DelegatedField<Any> { delegateResult }

        // When
        val result = field.validate("dsfkj", false)

        // Then
        assertThat(result).isSameAs(delegateResult)

    }
}