package com.intermarche.moninter.di.marketplace

import com.intermarche.moninter.ui.marketplace.contact.ui.MkpSellerContactUiMapper
import com.intermarche.moninter.ui.marketplace.contact.ui.MkpSellerContactUiMapperImpl
import dagger.Binds
import dagger.Module

@Module
interface MkpSellerContactModule {
    @Binds
    fun bindMkpSellerContactUiMapper(mapper: MkpSellerContactUiMapperImpl): MkpSellerContactUiMapper
}
