package com.intermarche.moninter.domain.loyalty

import com.google.common.truth.Truth
import com.intermarche.moninter.domain.utils.Now
import com.intermarche.moninter.domain.utils.TestNow
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import io.reactivex.Completable
import org.junit.Before
import org.junit.Test
import org.threeten.bp.LocalDate

class VerifyLoyaltyCardUseCaseTest {

    private lateinit var useCase: VerifyLoyaltyCardUseCase
    private lateinit var now: Now
    private lateinit var repository: LoyaltyRepository

    @Before
    fun before() {
        repository = mock()
        now = TestNow()
        useCase = VerifyLoyaltyCardUseCase(repository, now)
    }

    @Test
    fun should_execute() {
        // Given
        val completable = Completable.complete()
        val quadruplet = Quadruplet("card number", "first name", "last name", LocalDate.now())
        given(repository.verifyLoyaltyCard(quadruplet, now.zonedDateTime())).willReturn(completable)
        // Then
        Truth.assertThat(useCase.execute(quadruplet)).isEqualTo(completable)
    }
}
