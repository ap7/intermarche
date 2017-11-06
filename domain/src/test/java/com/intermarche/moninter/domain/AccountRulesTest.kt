package com.intermarche.moninter.domain

import com.google.common.truth.Truth
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.fullName
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import org.junit.Test

class AccountRulesTest {

    @Test
    fun should_display_firstName_lastName_space_separated() {
        // Given
        val account = mock<Account>()
        given(account.firstName).willAnswer { "foo" }
        given(account.lastName).willAnswer { "bar" }
        // Then
        Truth.assertThat(account.fullName).isEqualTo("foo bar")
    }
}