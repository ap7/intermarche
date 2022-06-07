package com.intermarche.moninter.ui.store.storeLocator

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.intermarche.moninter.di.BackgroundDispatcher
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

@Suppress("UnusedPrivateMember")
class StoreLocatorSearchResultViewModel(
    private val searchDelegate: SearchStoreDelegate,
    @BackgroundDispatcher
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel(), SearchStoreDelegate by searchDelegate

class StoreLocatorSearchResultViewModelFactory @AssistedInject constructor(
    @Assisted
    private val searchDelegate: SearchStoreDelegate,
) :
    ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return StoreLocatorSearchResultViewModel(
            searchDelegate = searchDelegate,
        ) as T
    }
}

@AssistedFactory
interface StoreLocatorSearchResultViewModelProvider {
    fun create(searchDelegate: SearchStoreDelegate): StoreLocatorSearchResultViewModelFactory
}
