package com.intermarche.moninter.ui.stickers

import android.view.View
import androidx.core.text.isDigitsOnly
import androidx.databinding.ObservableBoolean
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.Factory
import androidx.lifecycle.map
import com.intermarche.moninter.R
import com.intermarche.moninter.core.analytics.TagManager
import com.intermarche.moninter.domain.stickers.StickersOperation
import com.intermarche.moninter.domain.stickers.StickersUseCase
import com.intermarche.moninter.domain.stickers.StickersUseCase.RecipientCardInvalidException
import com.intermarche.moninter.domain.stickers.StickersUseCase.RecipientCardIsSenderException
import com.intermarche.moninter.domain.stickers.StickersUseCase.RecipientCardUnknownException
import com.intermarche.moninter.domain.stickers.StickersUseCase.StickerQuantityExceededException
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.system.event.LiveEvent
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign

class ShareStickersViewModel(
    private val model: StickersOperation,
    private val stickersUseCase: StickersUseCase,
    private val tagManager: TagManager,
) : ViewModel() {

    val actionFinishSuccess = LiveEvent<Pair<Int, String>>()
    val actionFinishError = LiveEvent<Int>()

    val error = LiveEvent<Pair<Int, String?>>()

    val isLoaderVisible = ObservableBoolean(false)

    val title = model.title
    val shortName = model.shortName
    val periodStart: String = model.startDate
    val periodEnd: String = model.earnEndDate
    val logoUrl = model.logoUrl

    val count: String = model.balance.toString()
    val countLabelRes = if (model.balance <= 1) {
        R.string.stickers_item_counter_label_one
    } else {
        R.string.stickers_item_counter_label
    }

    var recipientCardNumber = MutableLiveData<String>()

    var recipientCardError = recipientCardNumber.map {
        if (it.length != 19 || !it.isDigitsOnly()) {
            R.string.stickers_share_error_card_format
        } else {
            null
        }
    }

    var stickersQuantity = MutableLiveData<String>()
    var stickersQuantityError = stickersQuantity.map {
        try {
            if (it.toInt() <= 0) {
                R.string.stickers_share_error_quantity_zero
            } else {
                null
            }
        } catch (e: Exception) {
            R.string.stickers_share_error_quantity_format
        }
    }

    var consent = MutableLiveData<Boolean>(false)

    var isCTAActive = MediatorLiveData<Boolean>()

    init {
        isCTAActive.addSource(recipientCardNumber) { updateFormValid() }
        isCTAActive.addSource(stickersQuantity) { updateFormValid() }
        isCTAActive.addSource(consent) { updateFormValid() }
    }

    private val compositeDisposable = CompositeDisposable()

    fun onClickGiveStickers(view: View?) {
        view?.context?.let {
            tagManager.tagEvent(
                it.getString(R.string.interaction_stickers_share),
                "$shortName ::$stickersQuantity",
            )
        }
        if (isCTAActive.value == true && !isLoaderVisible.get()) {
            val quantity = stickersQuantity.value?.toInt()
            val recipientCardNumber = recipientCardNumber.value
            val consent = consent.value

            if (quantity != null && recipientCardNumber != null && consent != null) {
                isLoaderVisible.set(true)
                compositeDisposable += stickersUseCase.shareStickers(
                    operation = model,
                    recipientCardNumber = recipientCardNumber,
                    stickersQty = quantity,
                    recipientOptIn = consent,
                )
                    .subscribeOn(ItmSchedulers.io())
                    .observeOn(ItmSchedulers.mainThread())
                    .doFinally { isLoaderVisible.set(false) }
                    .subscribe({
                        actionFinishSuccess.pushEvent(
                            if (quantity > 1) {
                                R.string.stickers_share_done
                            } else {
                                R.string.stickers_share_done_one
                            }
                                to quantity.toString(),
                        )
                    }, {
                        when (it) {
                            is RecipientCardUnknownException -> error.pushEvent(
                                R.string.stickers_share_error_card_unknown to recipientCardNumber,
                            )

                            is RecipientCardInvalidException -> error.pushEvent(
                                R.string.stickers_share_error_card_invalid to recipientCardNumber,
                            )

                            is RecipientCardIsSenderException -> error.pushEvent(
                                R.string.stickers_share_error_card_recipient_is_sender to null,
                            )

                            is StickerQuantityExceededException -> error.pushEvent(
                                R.string.stickers_share_error_quantity_exceeded to null,
                            )

                            else -> actionFinishError.pushEvent(R.string.stickers_share_error_send)
                        }
                    })
            }
        }
    }

    private fun updateFormValid() {
        val valid =
            !recipientCardNumber.value.isNullOrBlank() && recipientCardError.value == null &&
                !stickersQuantity.value.isNullOrBlank() && stickersQuantityError.value == null &&
                consent.value == true
        isCTAActive.value = valid
    }
}

class ShareStickersViewModelFactoryBuilder(
    private val stickersUseCase: StickersUseCase,
    private val tagManager: TagManager,
) {
    fun build(operation: StickersOperation?): Factory {
        return object : Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return operation?.let {
                    ShareStickersViewModel(
                        it,
                        stickersUseCase,
                        tagManager,
                    )
                } as T
            }
        }
    }
}
