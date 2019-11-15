package com.intermarche.moninter.ui.favourite

import android.text.Editable
import com.intermarche.moninter.domain.favourite.FavouriteListsRepository

class FavouriteListCreationDialogViewModelFactory(val favouriteListsRepository: FavouriteListsRepository) {
    fun supply() = FavouriteListCreationDialogViewModel(favouriteListsRepository = favouriteListsRepository)
}

class FavouriteListCreationDialogViewModel(val favouriteListsRepository: FavouriteListsRepository) : GeneralDialogViewModel() {
    override var popupTitle: String
        get() = TODO("not implemented") //To change initializer of created properties use File | Settings | File Templates.
        set(value) {}
    override var editTextHint: String
        get() = TODO("not implemented") //To change initializer of created properties use File | Settings | File Templates.
        set(value) {}
    override var errorRes: Int
        get() = TODO("not implemented") //To change initializer of created properties use File | Settings | File Templates.
        set(value) {}
    override var showError: Boolean
        get() = TODO("not implemented") //To change initializer of created properties use File | Settings | File Templates.
        set(value) {}
    override var isButtonLoading: Boolean
        get() = TODO("not implemented") //To change initializer of created properties use File | Settings | File Templates.
        set(value) {}
    override var isSubmitButtonEnabled: Boolean
        get() = TODO("not implemented") //To change initializer of created properties use File | Settings | File Templates.
        set(value) {}

    override fun afterTextChanged(text: Editable?) {
        TODO("not implemented") //To change body of created functions use File | Settings | File Templates.
    }

    override fun onSubmitButtonClick() {
        TODO("not implemented") //To change body of created functions use File | Settings | File Templates.
    }

    override fun onCancelButtonClick() {
        TODO("not implemented") //To change body of created functions use File | Settings | File Templates.
    }

}