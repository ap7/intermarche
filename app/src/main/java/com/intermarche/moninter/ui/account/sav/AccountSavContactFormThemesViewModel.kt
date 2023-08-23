package com.intermarche.moninter.ui.account.sav

import android.content.Context
import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ViewModel
import androidx.recyclerview.widget.GridLayoutManager
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.sav.ContactFormTheme
import com.intermarche.moninter.domain.sav.SavRepository
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ui.shared.viewmodel.ActionViewModel
import com.intermarche.moninter.ui.shared.viewmodel.EmptyStateViewModel
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import timber.log.Timber

class AccountSavContactFormThemesViewModelFactory(private val savRepository: SavRepository) {
    fun supply(
        onSavContactFormThemeClick: (ContactFormTheme) -> Unit,
        underThemesList: List<ContactFormTheme>?,
    ) = AccountSavContactFormThemesViewModel(
        savRepository,
        onSavContactFormThemeClick,
        underThemesList,
    )
}

class AccountSavContactFormThemesViewModel(
    private val savRepository: SavRepository,
    private val onSavContactFormThemeClick: (ContactFormTheme) -> Unit,
    val underThemesList: List<ContactFormTheme>?,
) : ViewModel(), DefaultLifecycleObserver {

    val savContactFormThemesList = ObservableArrayList<AutobindedViewModel>()

    val isProgressVisible = ObservableBoolean(false)

    val emptyState = ObservableField<EmptyStateViewModel>()

    fun getLayoutManager(context: Context) = GridLayoutManager(context, 2)

    private var compositeDisposable = CompositeDisposable()
    override fun onResume(owner: LifecycleOwner) {
        super.onResume(owner)
        refreshData()
    }

    fun refreshData() {
        underThemesList?.let {
            onThemesSuccess(it)
        } ?: kotlin.run {
            compositeDisposable += savRepository.getContactFormThemes()
                .observeOn(ItmSchedulers.mainThread())
                .subscribeOn(ItmSchedulers.io())
                .doOnSubscribe { isProgressVisible.set(true) }
                .doFinally { isProgressVisible.set(false) }
                .subscribe(::onThemesSuccess, ::onErrorResponse)
        }
    }

    override fun onStop(owner: LifecycleOwner) {
        super.onStop(owner)
        compositeDisposable.clear()
    }

    private fun onThemesSuccess(themesList: List<ContactFormTheme>) {
        emptyState.set(null)
        savContactFormThemesList.clear()
        savContactFormThemesList.addAll(
            themesList.map {
                AccountSavContactFormThemeViewModel(it, ::onThemeClick)
            },
        )
    }

    private fun onThemeClick(contactFormTheme: ContactFormTheme) {
        onSavContactFormThemeClick.invoke(contactFormTheme)
    }

    private fun onErrorResponse(throwable: Throwable) {
        Timber.e(throwable)
        emptyState.set(
            EmptyStateViewModel(
                titleRes = throwable.toCommonErrorStringRes(),
                imageRes = R.drawable.img_warning_connect,
                actions = listOf(
                    ActionViewModel(actionRes = R.string.retry, onClick = ::refreshData),
                ),
            ),
        )
    }
}
