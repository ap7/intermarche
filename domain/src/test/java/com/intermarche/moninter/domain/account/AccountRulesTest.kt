package com.intermarche.moninter.domain.account

import com.google.common.truth.Truth
import com.intermarche.moninter.domain.account.Data.partAccount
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

    @Test
    fun should_france_in_coutries_be_found() {
        // Then
        Truth.assertThat(france).isEqualTo(FRANCE)
    }

    @Test
    fun should_be_mobile_phone() {
        Truth.assertThat("0611111111".isMobilePhone(FRANCE)).isTrue()
        Truth.assertThat("0711111111".isMobilePhone(FRANCE)).isTrue()
        Truth.assertThat("+33611111111".isMobilePhone(ANY_COUNTRY)).isTrue()
    }

    @Test
    fun should_not_be_mobile_phone() {
        Truth.assertThat("0611x11111".isMobilePhone(ANY_COUNTRY)).isFalse()
        Truth.assertThat("0611x11111".isMobilePhone(FRANCE)).isFalse()
        Truth.assertThat("061111111".isMobilePhone(FRANCE)).isFalse()
        Truth.assertThat("06111111111".isMobilePhone(FRANCE)).isFalse()
        Truth.assertThat("0111111111".isMobilePhone(FRANCE)).isFalse()
    }

    @Test
    fun should_account_be_minimal() {
        // Given
        val accountWithoutAddress = partAccount.copy(address = null)
        val accountWithoutPhoneNumber = partAccount.copy(phone = null)
        val accountWithoutGender = partAccount.copy(gender = null)
        val accountWithoutFirstName = partAccount.copy(firstName = null)
        val accountWithoutLastName = partAccount.copy(lastName = null)
        // Then
        Truth.assertThat(accountWithoutAddress.isMinimal).isTrue()
        Truth.assertThat(accountWithoutPhoneNumber.isMinimal).isTrue()
        Truth.assertThat(accountWithoutGender.isMinimal).isTrue()
        Truth.assertThat(accountWithoutFirstName.isMinimal).isTrue()
        Truth.assertThat(accountWithoutLastName.isMinimal).isTrue()
    }

    @Test
    fun should_account_be_complete() {
        // Given
        val account = partAccount
        // Then
        Truth.assertThat(account.isMinimal).isFalse()
    }
}

private val FRANCE = Account.Country("FRA", "France")
private val ANY_COUNTRY = Account.Country("ANY", "Any Country")
