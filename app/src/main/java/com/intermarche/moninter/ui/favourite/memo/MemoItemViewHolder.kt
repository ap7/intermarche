package com.intermarche.moninter.ui.favourite.memo

import android.view.View
import androidx.databinding.BaseObservable
import androidx.databinding.Observable
import androidx.databinding.Observable.OnPropertyChangedCallback
import androidx.databinding.ObservableBoolean
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.favourite.memo.MemoItem
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import timber.log.Timber

data class MemoItemViewHolder(val memoItem: MemoItem,
                              override val layout: Int = R.layout.grocery_memo_item,
                              override val variable: Int = BR.model,
                              private val onChecked: (MemoItem) -> Unit,
                              private val onSelectedItemChanged: () -> Unit,
                              private val isAlreadySelected: Boolean) :
        AutobindedViewModel, BaseObservable() {

    val done: ObservableBoolean = ObservableBoolean(memoItem.done)
    val isSelected: ObservableBoolean = ObservableBoolean(isAlreadySelected)
            .apply {
                addOnPropertyChangedCallback(object : OnPropertyChangedCallback() {
                    override fun onPropertyChanged(sender: Observable?, propertyId: Int) {
                        onSelectedItemChanged()
                    }

                })
            }

    fun onClicked(@Suppress("UNUSED_PARAMETER") view: View) {
        done.set(!done.get())
    }


    init {
        done.addOnPropertyChangedCallback(object : Observable.OnPropertyChangedCallback() {
            override fun onPropertyChanged(sender: Observable?, propertyId: Int) {
                Timber.e("checked update")
                onChecked(memoItem.copy(done = done.get()))
                if (isSelected.get()) {
                    isSelected.set(false)
                }
            }

        })
    }
}
