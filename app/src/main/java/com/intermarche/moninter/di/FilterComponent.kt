package com.intermarche.moninter.di

import com.intermarche.moninter.domain.product.FiltrableProductListUseCase
import com.intermarche.moninter.ui.shared.views.product.filter.FiltersFragment
import com.intermarche.moninter.ui.shared.views.product.filter.Mode
import dagger.BindsInstance
import dagger.Subcomponent

@FilterScope
@Subcomponent(modules = [(FilterModule::class)])
interface FilterComponent {
    fun inject(filtersFragment: FiltersFragment)

    @Subcomponent.Builder
    interface Builder {
        @BindsInstance
        fun bindFiltrableProductListUseCase(
            filtrableProductListUseCase: FiltrableProductListUseCase,
        ): Builder

        @BindsInstance
        fun bindMode(mode: Mode): Builder
        fun build(): FilterComponent
    }
}
