package com.intermarche.moninter.di

import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ui.account.legal.notice.AccountLegalNoticeViewModelFactory
import com.intermarche.moninter.ui.account.legal.notice.ui.LegalNoticeMapper
import com.intermarche.moninter.ui.account.legal.notice.ui.LegalNoticeMapperImpl
import dagger.Binds
import dagger.Module
import dagger.Provides

@Module
abstract class AccountLegalNoticeModule {

    companion object {
        @Provides
        fun provideAccountLegalNoticeViewModelFactory(
            userStoresManager: UserStoresManager,
            mapper: LegalNoticeMapper,
        ): AccountLegalNoticeViewModelFactory =
            AccountLegalNoticeViewModelFactory(
                userStoresManager = userStoresManager,
                mapper = mapper,
            )
    }

    @Binds
    abstract fun bindLegalNoticeMapper(mapper: LegalNoticeMapperImpl): LegalNoticeMapper
}
