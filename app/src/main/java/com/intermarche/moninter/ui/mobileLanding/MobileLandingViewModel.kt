package com.intermarche.moninter.ui.mobileLanding

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.graphics.Rect
import android.view.View
import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableInt
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.landing.MobileLandingUseCase
import com.intermarche.moninter.domain.mobileLanding.MobileLandingItem
import com.intermarche.moninter.domain.mobileLanding.MobileLandingItem.Type.BANNER
import com.intermarche.moninter.domain.mobileLanding.MobileLandingItem.Type.Divider
import com.intermarche.moninter.domain.mobileLanding.MobileLandingItem.Type.HEADER
import com.intermarche.moninter.domain.mobileLanding.MobileLandingItem.Type.HEADER_TITLE
import com.intermarche.moninter.domain.mobileLanding.MobileLandingItem.Type.IMAGE
import com.intermarche.moninter.domain.mobileLanding.MobileLandingItem.Type.MORE_MENU
import com.intermarche.moninter.domain.mobileLanding.MobileLandingItem.Type.PARAGRAPH
import com.intermarche.moninter.domain.mobileLanding.MobileLandingItem.Type.PRIMARY_ACTION
import com.intermarche.moninter.domain.mobileLanding.MobileLandingItem.Type.SECONDARY_ACTION
import com.intermarche.moninter.domain.mobileLanding.MobileLandingItem.Type.TITLE
import com.intermarche.moninter.tools.databinding.ObservableString
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.ui.utils.toColor

class MobileLandingViewModelFactory(private val mobileLandingUseCase: MobileLandingUseCase) :
    ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return MobileLandingViewModel(mobileLandingUseCase) as T
    }
}

@Suppress("TooManyFunctions")
class MobileLandingViewModel(private val mobileLandingUseCase: MobileLandingUseCase) : ViewModel() {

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

    val hasStickyItems: ObservableBoolean = ObservableBoolean(false)

    @SuppressLint("CheckResult")
    fun getMobileLandingInfos(key: String) {
        mobileLandingUseCase.getMobileLandingDataByKey(key).subscribe({
            handleMobileLandingResponse(it)
            hasStickyItems.set(it.any { item -> item.isSticky == true })
        }, {
            landingFullyLoaded.value = false
            hasStickyItems.set(false)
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
            title.set(
                listMobileItems.firstOrNull { it.type == TITLE }?.value
                    ?: "",
            )

            getStickyAction(PRIMARY_ACTION)?.let {
                primaryActionText.set(it.value)
                primaryActionTextColor.set(it.colorText?.toColor(Color.BLACK) ?: Color.BLACK)
                primaryActionBackgroundColor.set(it.color?.toColor(Color.BLACK) ?: Color.BLACK)
            }
            getStickyAction(SECONDARY_ACTION)?.let {
                secondaryActionText.set(it.value)
                secondaryActionTextColor.set(it.colorText?.toColor(Color.BLACK) ?: Color.BLACK)
                secondaryActionBackgroundColor.set(it.color?.toColor(Color.BLACK) ?: Color.BLACK)
            }
            prepareListContent()
        }
    }

    fun getItemDecoration(): List<RecyclerView.ItemDecoration> =
        listOf(object : RecyclerView.ItemDecoration() {
            override fun getItemOffsets(
                outRect: Rect,
                view: View,
                parent: RecyclerView,
                state: RecyclerView.State,
            ) {
                super.getItemOffsets(outRect, view, parent, state)
                with(outRect) {
                    val space =
                        parent.context.resources.getDimensionPixelSize(R.dimen.value_8dp)
                    val position = parent.getChildAdapterPosition(view)
                    val lastPosition = (parent.adapter?.itemCount ?: 0) - 1
                    left = if (position == 0) 0 else space
                    right = if (position == 0) 0 else space
                    top = if (position == 0) 0 else space
                    bottom = if (position == lastPosition) 0 else space
                }
            }
        })

    private fun prepareListContent() {
        val listItems = arrayListOf<AutobindedViewModel>()
        listItems.addAll(
            listMobileItems
                .filter {
                    // We filter out those elements as they are not part of
                    // the display (title used for toolbar, moremenu used by
                    // overflow and sticky displayed outside of the recyclerview
                    it.type != TITLE && it.type != MORE_MENU && it.isSticky != true
                }
                .map {
                    when (it.type) {
                        BANNER -> {
                            MobileLandingBannerViewHolder(it, layout = getLayoutId(it.type))
                        }
                        Divider -> {
                            MobileLandingDividerItemViewHolder(it)
                        }
                        else -> {
                            MobileLandingItemViewHolder(
                                it,
                                ::onTileClicked,
                                layout = getLayoutId(it.type),
                            )
                        }
                    }
                },
        )
        mobileLandingContent.addAll(listItems)
        landingFullyLoaded.value = true
    }

    private fun getLayoutId(type: MobileLandingItem.Type): Int {
        return when (type) {
            BANNER -> R.layout.mobile_landing_banner_tile
            HEADER_TITLE -> R.layout.mobile_landing_header_title_tile
            HEADER -> R.layout.mobile_landing_header_tile
            PARAGRAPH -> R.layout.mobile_landing_paragraph_tile
            IMAGE -> R.layout.mobile_landing_image_tile
            PRIMARY_ACTION -> R.layout.mobile_landing_cta_tile
            SECONDARY_ACTION -> R.layout.mobile_landing_link_tile
            TITLE,
            MORE_MENU,
            -> -1
            Divider -> R.layout.mobile_landing_divder
        }
    }

    //region Databinding
    private fun onTileClicked(entry: MobileLandingItem) {
        redirectLivedata.value = entry.actionValue
    }

    fun getLayoutManager(context: Context) =
        LinearLayoutManager(context, RecyclerView.VERTICAL, false)
    //endregion

    //region Menu and Overflow
    fun getMenuItems(): List<MobileLandingItem> {
        return listMobileItems.filter { it.type == MORE_MENU }
    }

    fun getMenuItemFromName(value: String): MobileLandingItem? {
        return listMobileItems.firstOrNull { it.type == MORE_MENU && it.value.equals(value, true) }
    }
    //endregion

    //region Actions and CTA
    private fun getStickyAction(type: MobileLandingItem.Type): MobileLandingItem? {
        return listMobileItems.firstOrNull { it.isSticky == true && it.type == type }
    }

    fun onPrimaryActionClicked() {
        getStickyAction(PRIMARY_ACTION)?.let {
            redirectLivedata.value = it.actionValue
        }
    }

    fun onSecondaryActionClicked() {
        getStickyAction(SECONDARY_ACTION)?.let {
            redirectLivedata.value = it.actionValue
        }
    }
    //endregion
}
