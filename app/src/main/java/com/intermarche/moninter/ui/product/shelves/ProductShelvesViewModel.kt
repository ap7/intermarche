package com.intermarche.moninter.ui.product.shelves

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.di.BackgroundDispatcher
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.product.category.ProductCategoryRepository
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.product.shelves.view.ShelvesUiData
import com.intermarche.moninter.ui.product.shelves.view.retrieveNavigationMedia
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx2.asFlow

@Suppress("LongParameterList")
class ProductShelvesViewModelFactory(
    private val repository: ProductCategoryRepository,
) {
    fun supply(parentCategory: ProductCategory) = ProductShelvesViewModel(
        repository = repository,
        parentCategory = parentCategory,
    )
}

class ProductShelvesViewModel(
    private val repository: ProductCategoryRepository,
    parentCategory: ProductCategory,
    @BackgroundDispatcher
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel() {

    private val _state = MutableStateFlow<State<ShelvesUiData>>(State.Loading())

    val state: StateFlow<State<ShelvesUiData>> = _state

    init {
        updateCurrentCategories(parentCategory)
    }

    private fun updateCurrentCategories(parent: ProductCategory) {
        viewModelScope.launch(backgroundDispatcher) {
            val isShelveAlcoholVisible = parent.isPresentAlcoholProduct == true
            val navigationTiles = parent.retrieveNavigationMedia()

            repository.observeCategories(parent).asFlow()
                .flowOn(backgroundDispatcher)
                .catch {
                    emit(emptyList())
                }
                .onEach { categories ->
                    _state.update {
                        State.Success(
                            data = ShelvesUiData(
                                categories = categories,
                                navigationTiles = navigationTiles,
                                showShelfAlcohol = isShelveAlcoholVisible,
                            ),
                        )
                    }
                }.flowOn(backgroundDispatcher).launchIn(viewModelScope)
        }
    }
}
