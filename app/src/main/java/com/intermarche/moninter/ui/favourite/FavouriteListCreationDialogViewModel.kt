package com.intermarche.moninter.ui.favourite

import android.content.Context
import android.text.Editable
import androidx.databinding.ObservableBoolean
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.ConflictNameSoppingListException
import com.intermarche.moninter.domain.favourite.FavouriteListsRepository
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import io.reactivex.disposables.CompositeDisposable

class FavouriteListCreationDialogViewModelFactory(val favouriteListsRepository: FavouriteListsRepository) {
    fun supply() = FavouriteListCreationDialogViewModel(favouriteListsRepository = favouriteListsRepository)
}

class FavouriteListCreationDialogViewModel(val favouriteListsRepository: FavouriteListsRepository) : ShoppingListEditTextDialogViewModel() {

    private val compositeDisposable = CompositeDisposable()

    private var newListName = ""

    override fun getEditTextHint(context: Context): String {
        return context.resources.getString(R.string.add_shopping_list_popup_hint)
    }

    override fun getSubmitButtonName(context: Context): String {
        return context.resources.getString(R.string.add_shopping_list_popup_submit_button_name)
    }

    override fun getPopupTitle(context: Context): String {
        return context.resources.getString(R.string.add_shopping_list_popup_title)
    }

    override var showError = ObservableBoolean(false)
    override var isButtonLoading = ObservableBoolean(false)
    override var isSubmitButtonEnabled = ObservableBoolean(false)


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
        compositeDisposable += favouriteListsRepository.createNewFavouriteShoppingList(newListName)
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
                               callback?.launchChooseBetweenShoppingListsDialog()
                           }, { throwable ->
                               showError.set(true)
                               handelError(throwable = throwable, editTextValue = newListName)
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
