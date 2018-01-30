package com.intermarche.moninter.di

import com.intermarche.moninter.domain.loyalty.LoyaltyRepository
import com.intermarche.moninter.domain.loyalty.VerifyLoyaltyCardUseCase
import com.intermarche.moninter.domain.utils.DefaultNow
import com.intermarche.moninter.domain.utils.Now
import dagger.Module
import dagger.Provides


@Module
class DomainModule {

    @Provides
    fun provideNow(): Now = DefaultNow()


    /* ********************** */
    /*         Loyalty        */
    /* ********************** */

    @Provides
    fun provideVerifyLoyaltyCardUseCase(repository: LoyaltyRepository,
                                        now: Now): VerifyLoyaltyCardUseCase {
        return VerifyLoyaltyCardUseCase(repository, now)
    }
}