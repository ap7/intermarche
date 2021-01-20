package com.intermarche.moninter.ui.mobileLanding

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableInt
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.intermarche.moninter.domain.landing.MobileLandingUseCase
import com.intermarche.moninter.domain.mobileLanding.MobileLandingItem
import com.intermarche.moninter.tools.databinding.ObservableString
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.ui.utils.toColor

class MobileLandingViewModelFactory(private val mobileLandingUseCase: MobileLandingUseCase) : ViewModelProvider.Factory {
    override fun <T : ViewModel?> create(modelClass: Class<T>): T {
        return MobileLandingViewModel(mobileLandingUseCase) as T
    }
}

class MobileLandingViewModel(private val mobileLandingUseCase: MobileLandingUseCase) : ViewModel() {

    companion object {
        const val FAQCDNUrl: String = "https://cdn.intermarche.com/faq/"
    }

    private val listMobileItems: ArrayList<MobileLandingItem> = arrayListOf()

    val landingFullyLoaded: MutableLiveData<Boolean> = MutableLiveData()
    val redirectLivedata: MutableLiveData<String> = MutableLiveData()

    val mobileLandingContent = ObservableArrayList<AutobindedViewModel>()
    val title = ObservableString("")

    val primaryActionText = ObservableString("")
    val secondaryActionText = ObservableString("")

    val primaryActionTextColor: ObservableInt = ObservableInt(Color.BLACK)
    val secondaryActionTextColor: ObservableInt = ObservableInt(Color.BLACK)
    val primaryActionBackgroundColor: ObservableInt = ObservableInt(Color.BLACK)
    val secondaryActionBackgroundColor: ObservableInt = ObservableInt(Color.BLACK)

    @SuppressLint("CheckResult")
    fun getMobileLandingInfos(key: String) {
        mobileLandingUseCase.getMobileLandingDataByKey(key).subscribe({
            handleMobileLandingResponse(it)
        }, {
            landingFullyLoaded.value = false
        })
    }

    private fun handleMobileLandingResponse(response: List<MobileLandingItem>) {
        mobileLandingContent.clear()
        listMobileItems.clear()
        listMobileItems.addAll(response)

        if (listMobileItems.isEmpty()) {
            landingFullyLoaded.value = false
        } else {
            // We extract the child Title to display it
            title.set(listMobileItems.firstOrNull { MobileLandingType.getEnum(it.type) == MobileLandingType.TITLE }?.value
                    ?: "")

            getStickyAction(MobileLandingType.PRIMARYACTION)?.let {
                primaryActionText.set(it.value)
                primaryActionTextColor.set(it.colorText?.toColor(Color.BLACK) ?: Color.BLACK)
                primaryActionBackgroundColor.set(it.color?.toColor(Color.BLACK) ?: Color.BLACK)
            }
            getStickyAction(MobileLandingType.SECONDARYACTION)?.let {
                secondaryActionText.set(it.value)
                secondaryActionTextColor.set(it.colorText?.toColor(Color.BLACK) ?: Color.BLACK)
                secondaryActionBackgroundColor.set(it.color?.toColor(Color.BLACK) ?: Color.BLACK)
            }
            prepareListContent()
        }
    }

    private fun prepareListContent() {
        val listItems = arrayListOf<AutobindedViewModel>()
        listItems.addAll(listMobileItems
                .filter {
                    // We filter out those elements as they are not part of the display (title used for toolbar, moremenu used by overflow and sticky displayed outside of the recyclerview
                    MobileLandingType.getEnum(it.type) != MobileLandingType.TITLE &&
                            MobileLandingType.getEnum(it.type) != MobileLandingType.MOREMENU &&
                            MobileLandingType.getEnum(it.type) != MobileLandingType.NONE &&
                            it.isSticky != true
                }
                .map {
                    val type = MobileLandingType.getEnum(it.type)
                    if (type == MobileLandingType.BANNER) {
                        MobileLandingBannerViewHolder(it, layout = MobileLandingType.getEnum(it.type).layoutID)
                    } else {
                        MobileLandingItemViewHolder(it, ::onTileClicked, layout = MobileLandingType.getEnum(it.type).layoutID)
                    }
                })
        mobileLandingContent.addAll(listItems)
        landingFullyLoaded.value = true
    }

    //region Databinding
    private fun onTileClicked(entry: MobileLandingItem) {
        redirectLivedata.value = entry.actionValue
    }

    fun getLayoutManager(context: Context) = LinearLayoutManager(context, RecyclerView.VERTICAL, false)
    //endregion

    //region Menu and Overflow
    fun getMenuItems(): List<MobileLandingItem> {
        return listMobileItems.filter { MobileLandingType.getEnum(it.type) == MobileLandingType.MOREMENU }
    }

    fun getMenuItemFromName(value: String): MobileLandingItem? {
        return listMobileItems.firstOrNull { MobileLandingType.getEnum(it.type) == MobileLandingType.MOREMENU && it.value.equals(value, true) }
    }
    //endregion

    //region Actions and CTA
    private fun getStickyAction(type: MobileLandingType): MobileLandingItem? {
        return listMobileItems.firstOrNull { it.isSticky == true && MobileLandingType.getEnum(it.type) == type }
    }

    fun onPrimaryActionClicked() {
        getStickyAction(MobileLandingType.PRIMARYACTION)?.let {
            redirectLivedata.value = it.actionValue
        }
    }

    fun onSecondaryActionClicked() {
        getStickyAction(MobileLandingType.SECONDARYACTION)?.let {
            redirectLivedata.value = it.actionValue
        }
    }
    //endregion
}
