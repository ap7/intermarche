package com.intermarche.moninter.ui.product.details

import android.content.Context
import android.graphics.Rect
import android.view.View
import androidx.databinding.Observable
import androidx.databinding.Observable.OnPropertyChangedCallback
import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.HORIZONTAL
import androidx.recyclerview.widget.RecyclerView.ItemDecoration
import androidx.recyclerview.widget.RecyclerView.LayoutManager
import androidx.recyclerview.widget.RecyclerView.State
import com.intermarche.moninter.BR
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.R.string.local_producer_description
import com.intermarche.moninter.R.string.local_producer_see_all
import com.intermarche.moninter.R.string.local_producer_title
import com.intermarche.moninter.R.string.no_alimentary_section_title
import com.intermarche.moninter.R.string.product_qualification_details_header
import com.intermarche.moninter.app.MonInterApplication.Companion.getStringI18N
import com.intermarche.moninter.domain.product.QualityLabel
import com.intermarche.moninter.domain.product.SORT_TYPE_LABELS.ORDER
import com.intermarche.moninter.domain.product.ScoreLevelsRepository
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import io.reactivex.schedulers.Schedulers
import kotlin.properties.Delegates

abstract class ProductQualificationDetailsViewModel(
    internal val onExpendView: (Boolean) -> Unit,
    internal val onLabelClicked: (Int, Int) -> Unit,
    val onLocalProducerButtonIsClicked: (() -> Unit)?,
    val productId: String
) {
    abstract val sectionTextRes: Int
    abstract val sectionIconRes: Int
    val compositeDisposable = CompositeDisposable()
    val qualityLabelViewModels: ObservableArrayList<QualityLabelViewModel> = ObservableArrayList()
    val visibile: ObservableBoolean = ObservableBoolean(false)
    val labelTitle: ObservableField<String> = ObservableField()
    val descriptionLabel: ObservableField<String> = ObservableField()
    val buttonLocalProductVisibility: ObservableBoolean = ObservableBoolean(false)
    val isExpended: ObservableBoolean = ObservableBoolean(true).apply {
        this.addOnPropertyChangedCallback(object : OnPropertyChangedCallback() {
            override fun onPropertyChanged(sender: Observable?, propertyId: Int) {
                onExpendView(this@apply.get())
            }
        })
    }
    abstract val data: List<QualityLabel>

    fun getLayoutManager(context: Context): LayoutManager {
        return LinearLayoutManager(context, HORIZONTAL, false)
    }

    fun getItemDecoration(): List<ItemDecoration> {
        return listOf<ItemDecoration>(object : ItemDecoration() {
            override fun getItemOffsets(
                outRect: Rect,
                view: View,
                parent: RecyclerView,
                state: State
            ) {
                with(outRect) {
                    val position = parent.getChildAdapterPosition(view)
                    val space =
                        parent.context.resources.getDimensionPixelSize(R.dimen.labels_innit_margin)
                    val lastPosition = (parent.adapter?.itemCount ?: 0) - 1
                    left = if (position == 0) space else space / 2
                    right = if (position == lastPosition) space else space / 2
                    top = 0
                    bottom = 0
                }
            }
        }
        )
    }

    var indexSelected by Delegates.observable<Int?>(null) { _, oldValue, newValue ->
        newValue?.let {
            if (oldValue != null) {

                onLabelClicked(oldValue, newValue)

                qualityLabelViewModels[oldValue]?.selected?.set(false)
            }
            with(data[newValue]) {
                labelTitle.set(display)
                descriptionLabel.set(description)
                seeAllLocalProduct?.let {
                    buttonLocalProductVisibility.set(true)
                } ?: kotlin.run {
                    buttonLocalProductVisibility.set(false)
                }
            }
        }
    }

    fun seeAllLocalProductButton() {
        indexSelected?.let {
            data[it].listenerSeeAllLocalProduct?.invoke()
        }
    }

    fun bindData() {
        data.forEachIndexed { index, labelTitle ->
            qualityLabelViewModels.add(
                QualityLabelViewModel(
                    key = labelTitle.key,
                    imageUrl = labelTitle.picto,
                    isSelectedByDefault = indexSelected == null,
                    onSelected = { key ->
                        indexSelected = index
                    }
                )
            )
            if (indexSelected == null) {
                indexSelected = index
            }
        }
        visibile.set(qualityLabelViewModels.isNotEmpty())
    }

    fun onToggleClicked() {
        isExpended.set(!isExpended.get())
    }
}

class ProductNoAlimentaryLabelViewModel(
    val items: Array<QualityLabel>,
    onExpendView: (Boolean) -> Unit,
    onLabelClicked: (Int, Int) -> Unit,
) : ProductQualificationDetailsViewModel(onExpendView, onLabelClicked, null, "") {
    override val sectionTextRes: Int = no_alimentary_section_title
    override val sectionIconRes: Int = R.drawable.ic_no_alimentary_label_section
    override val data: List<QualityLabel> = items.toList()

    init {
        bindData()
    }
}

class ProductLocalProducerLabelViewModel(
    imageUrl: String,
    onExpendView: (Boolean) -> Unit,
    onLabelClicked: (Int, Int) -> Unit,
    onLocalProducerButtonIsClicked: () -> Unit,
    tagProductId: String,
) : ProductQualificationDetailsViewModel(
    onExpendView,
    onLabelClicked,
    onLocalProducerButtonIsClicked,
    tagProductId
) {
    override val sectionTextRes: Int = product_qualification_details_header
    override val sectionIconRes: Int = R.drawable.ic_labels
    override val data: List<QualityLabel> = listOf(
        QualityLabel(
            1,
            display = getStringI18N(local_producer_title),
            picto = imageUrl,
            order = 0,
            description = getStringI18N(local_producer_description),
            seeAllLocalProduct = getStringI18N(local_producer_see_all),
            listenerSeeAllLocalProduct = onLocalProducerButtonIsClicked
        )
    )

    init {
        bindData()
    }
}

@Suppress("LongParameterList", "MaxLineLength")
class ProductInnitQualificationDetailsViewModel(
    keys: IntArray,
    scoreLevelsRepository: ScoreLevelsRepository,
    onExpendView: (Boolean) -> Unit,
    onLabelClicked: (Int, Int) -> Unit,
    localProductImageUrl: String?,
    onLocalProducerButtonIsClicked: (() -> Unit)?,
    tagProductId: String
) : ProductQualificationDetailsViewModel(
    onExpendView,
    onLabelClicked,
    onLocalProducerButtonIsClicked,
    tagProductId
) {
    override val sectionTextRes: Int = product_qualification_details_header
    override val sectionIconRes: Int = R.drawable.ic_labels

    override val data: MutableList<QualityLabel> = mutableListOf()

    init {
        compositeDisposable += scoreLevelsRepository.getLabelsByKey(keys, ORDER)
            .subscribeOn(Schedulers.io())
            .map { list ->
                list.filterNot { label -> label.description.isNullOrBlank() }.map {
                    it.copy(picto = "${BuildConfig.CDN_URL}${it.picto}.png")
                }
            }
            .observeOn(AndroidSchedulers.mainThread())
            .map {
                data.clear()
                data.addAll(it)
                if (localProductImageUrl != null) {
                    data.add(
                        QualityLabel(
                            1,
                            display = getStringI18N(local_producer_title),
                            picto = localProductImageUrl,
                            order = data.size - 1,
                            description = getStringI18N(local_producer_description),
                            seeAllLocalProduct = getStringI18N(local_producer_see_all),
                            listenerSeeAllLocalProduct = onLocalProducerButtonIsClicked
                        )
                    )
                }
            }
            .subscribe({
                bindData()
            }, {
                visibile.set(false)
            })
    }
}

class QualityLabelViewModel(
    val key: Int,
    val imageUrl: String,
    val onSelected: (Int) -> Unit,
    private val isSelectedByDefault: Boolean = false,
    override val layout: Int = R.layout.product_qualification_item,
    override val variable: Int = BR.model
) : AutobindedViewModel {

    val selected: ObservableBoolean = ObservableBoolean(isSelectedByDefault)
    fun onClicked() {
        if (!selected.get()) {
            selected.set(true)
            onSelected(key)
        }
    }
}
