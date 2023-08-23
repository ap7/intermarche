package com.intermarche.moninter.ui.stickers

import androidx.databinding.ObservableArrayList
import androidx.databinding.library.baseAdapters.BR
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.mobileLanding.MobileLandingItem
import com.intermarche.moninter.domain.mobileLanding.MobileLandingItem.Type.HEADER
import com.intermarche.moninter.domain.mobileLanding.MobileLandingItem.Type.HEADER_TITLE
import com.intermarche.moninter.domain.mobileLanding.MobileLandingItem.Type.IMAGE
import com.intermarche.moninter.domain.mobileLanding.MobileLandingItem.Type.PARAGRAPH
import com.intermarche.moninter.domain.stickers.StickersUseCase
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.tools.databinding.ObservableString
import com.intermarche.moninter.ui.mobileLanding.setSubTextAndReplace
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import timber.log.Timber

class StickersManualViewModel(
    private val parentViewModel: StickersViewModel,
    stickersUseCase: StickersUseCase,
    val isOnboarding: Boolean,
) : ViewModel() {

    val title =
        if (isOnboarding) R.string.stickers_manual_title else R.string.stickers_manual_title2
    val actionIcon = if (isOnboarding) R.drawable.ic_arrow_back else R.drawable.ic_close

    val headerTitle = ObservableString("") // = "VOS VIGNETTES SERONT BIENTÔT DIGITALES."

    val sections = ObservableArrayList<AutobindedViewModel>()

    val actionDismiss = MutableLiveData<Boolean>()

    fun onClickClose() {
        if (isOnboarding) {
            parentViewModel.onClickBack()
        } else {
            actionDismiss.value = true
        }
    }

    fun onClickOk() {
        parentViewModel.hasSeenManual()
        actionDismiss.value = true
    }

    /* *********************************************
     * Lifecycle
     * *********************************************/
    private val compositeDisposable = CompositeDisposable()

    init {
        compositeDisposable += stickersUseCase.getManualContent()
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .subscribe({ dataItems ->
                val first = dataItems.firstOrNull()
                if (first != null && first.type == HEADER_TITLE) {
                    headerTitle.set(first.value)
                }

                sections.addAll(
                    dataItems.mapNotNull {
                        when (it.type) {
                            HEADER -> StickersManualHeaderViewModel(it)
                            PARAGRAPH -> StickersManualParagraphViewModel(it)
                            IMAGE -> StickersManualImageViewModel(it)
                            else -> null
                        }
                    },
                )
            }, {
                Timber.e(it)
                onClickClose()
            })
    }
}

class StickersManualHeaderViewModel(item: MobileLandingItem) : AutobindedViewModel {
    override val layout = R.layout.stickers_manual_item_header
    override val variable = BR.model

    val text = item.value
}

class StickersManualParagraphViewModel(
    val item: MobileLandingItem,
    backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) :
    AutobindedViewModel {
    override val layout = R.layout.stickers_manual_item_paragraph
    override val variable = BR.model
    val text: ObservableString =
        ObservableString(if (item.subTexts.isNullOrEmpty()) addPrefix(item.value) else "")
    private val coroutineScope = CoroutineScope(Dispatchers.Main)

    init {
        coroutineScope.launch {
            val textFormatted = item.setSubTextAndReplace(backgroundDispatcher)
            text.set(
                addPrefix(textFormatted),
            )
        }
    }

    override fun onCleared() {
        coroutineScope.cancel()
        super.onCleared()
    }

    private fun addPrefix(text: String): String = if (item.prefix.isNullOrBlank()) {
        text
    } else {
        "<b>${item.prefix}</b>$text"
    }
}

class StickersManualImageViewModel(item: MobileLandingItem) : AutobindedViewModel {
    override val layout = R.layout.stickers_manual_item_image
    override val variable = BR.model

    val height = item.height
    val imageUrl = "${BuildConfig.CDN_URL}${item.value}"
}
