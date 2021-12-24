package com.intermarche.moninter.ui.account.sav

import android.content.Context
import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.lifecycle.Lifecycle.Event.ON_RESUME
import androidx.lifecycle.Lifecycle.Event.ON_STOP
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.OnLifecycleEvent
import androidx.lifecycle.ViewModel
import androidx.recyclerview.widget.GridLayoutManager
import com.intermarche.moninter.R.drawable
import com.intermarche.moninter.R.string
import com.intermarche.moninter.domain.sav.SavRepository
import com.intermarche.moninter.domain.sav.SavTheme
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ui.account.sav.SavThemeType.APPLICATION
import com.intermarche.moninter.ui.shared.viewmodel.ActionViewModel
import com.intermarche.moninter.ui.shared.viewmodel.EmptyStateViewModel
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import io.reactivex.disposables.Disposable
import timber.log.Timber

class AccountSavThemesViewModelFactory(private val savRepository: SavRepository) {
    fun supply(onSavThemeClick: (SavTheme) -> Unit, openAppSavTheme: Boolean) =
        AccountSavThemesViewModel(savRepository, onSavThemeClick, openAppSavTheme)
}

class AccountSavThemesViewModel(
    private val savRepository: SavRepository,
    private val onSavThemeClick: (SavTheme) -> Unit,
    val openAppSavTheme: Boolean
) : ViewModel(), LifecycleObserver {

    val savThemesList = ObservableArrayList<AutobindedViewModel>()

    val isProgressVisible = ObservableBoolean(false)

    val emptyState = ObservableField<EmptyStateViewModel>()

    fun getLayoutManager(context: Context) = GridLayoutManager(context, 2)

    private lateinit var disposable: Disposable

    @OnLifecycleEvent(ON_RESUME)
    fun onResume() {
        disposable = savRepository.getThemesForSav()
            .observeOn(ItmSchedulers.mainThread())
            .subscribeOn(ItmSchedulers.io())
            .doOnSubscribe { isProgressVisible.set(true) }
            .doFinally { isProgressVisible.set(false) }
            .subscribe(::onThemesSuccess, ::onErrorResponse)
    }

    @OnLifecycleEvent(ON_STOP)
    fun clearDisposable() = disposable.dispose()

    private fun onThemesSuccess(themesList: List<SavTheme>) {
        if (openAppSavTheme) {
            themesList.firstOrNull { it.type == APPLICATION.toString() }?.let {
                onSavThemeClick.invoke(it)
            } ?: kotlin.run {
                displayThemeList(themesList)
            }
        } else {
            displayThemeList(themesList)
        }
    }

    private fun displayThemeList(themesList: List<SavTheme>) {
        emptyState.set(null)
        savThemesList.clear()
        savThemesList.addAll(
            themesList.map {
                AccountSavThemeViewModel(it, ::onThemeClick)
            }
        )
    }

    private fun onThemeClick(savTheme: SavTheme) {
        onSavThemeClick.invoke(savTheme)
    }

    private fun onErrorResponse(throwable: Throwable) {
        Timber.e(throwable)
        emptyState.set(
            EmptyStateViewModel(
                titleRes = throwable.toCommonErrorStringRes(),
                imageRes = drawable.img_warning_connect,
                actions = listOf(
                    ActionViewModel(actionRes = string.retry, onClick = ::onResume)
                )
            )
        )
    }
}
