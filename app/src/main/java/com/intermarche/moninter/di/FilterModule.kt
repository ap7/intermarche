package com.intermarche.moninter.di

import com.intermarche.moninter.domain.product.FiltrableProductListUseCase
import com.intermarche.moninter.ui.shared.views.product.filter.FiltersViewModelFactory
import com.intermarche.moninter.ui.shared.views.product.filter.Mode
import dagger.Module
import dagger.Provides

@Module
class FilterModule {
    @Provides
    fun provideFiltersViewModelFactory(
        mode: Mode,
        filtrableProductListUseCase: FiltrableProductListUseCase,
    ): FiltersViewModelFactory {
        return FiltersViewModelFactory(filtrableProductListUseCase, mode)
    }
}
