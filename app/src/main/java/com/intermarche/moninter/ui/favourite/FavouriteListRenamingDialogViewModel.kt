package com.intermarche.moninter.ui.favourite

import android.content.Context
import android.text.Editable
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.databinding.ObservableInt
import com.intermarche.moninter.R
import com.intermarche.moninter.data.network.CommonConflictFoundException
import com.intermarche.moninter.domain.favourite.FavouriteListsRepository
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import io.reactivex.disposables.CompositeDisposable

class FavouriteListRenamingDialogViewModelFactory(val favouriteListsRepository: FavouriteListsRepository) {
    fun supply(listId: Int) = FavouriteListRenamingDialogViewModel(favouriteListsRepository = favouriteListsRepository, listId = listId)
}

class FavouriteListRenamingDialogViewModel(val favouriteListsRepository: FavouriteListsRepository, val listId: Int) : GeneralEditTextDialogViewModel() {

    private val compositeDisposable = CompositeDisposable()

    private var newListName = ""

    override fun getEditTextHint(context: Context): String {
        return context.resources.getString(R.string.add_shopping_list_popup_hint)
    }

    override fun getSubmitButtonName(context: Context): String {
        return context.resources.getString(R.string.validate)
    }

    override fun getPopupTitle(context: Context): String {
        return context.resources.getString(R.string.rename_shopping_list_popup_title)
    }

    override var errorRes = ObservableInt()
    override var showError = ObservableBoolean(false)
    override var isButtonLoading = ObservableBoolean(false)
    override var isSubmitButtonEnabled = ObservableBoolean(false)
    override var errorText = ObservableField<String>()

    override fun afterTextChanged(text: Editable?) {
        text?.toString()?.let {
            if (it.isEmpty()) {
                isSubmitButtonEnabled.set(false)
            } else {
                newListName = it
                isSubmitButtonEnabled.set(true)
            }
        }
    }

    override fun onSubmitButtonClick() {
        compositeDisposable += favouriteListsRepository.updateNameFavouriteShoppingList(name = newListName, listId = listId)
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .doOnSubscribe {
                    isButtonLoading.set(true)
                }
                .doFinally {
                    isButtonLoading.set(false)
                }
                .subscribe({
                               showError.set(false)
                               callback?.closePopup()
                               callback?.showSuccessfulRenamingSnackbar()
                           }, { throwable ->
                               showError.set(true)
                               if (throwable is CommonConflictFoundException) {
                                   errorText.set(throwable.message)
                               } else errorRes.set(throwable.toCommonErrorStringRes())
                           })
    }

    override fun onCleared() {
        super.onCleared()
        compositeDisposable.clear()
    }

    override fun onCancelButtonClick() {
        callback?.closePopup()
    }
}

