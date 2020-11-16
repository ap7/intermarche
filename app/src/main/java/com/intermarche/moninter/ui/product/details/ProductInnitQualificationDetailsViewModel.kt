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
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.InnitLabel
import com.intermarche.moninter.domain.product.SORT_TYPE_LABELS.ORDER
import com.intermarche.moninter.domain.product.ScoreLevelsRepository
import com.intermarche.moninter.domain.product.details.ProductInnitQualification
import com.intermarche.moninter.ui.product.ScoreInnitViewModel.Companion.pictoCDNBaseUrl
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import io.reactivex.schedulers.Schedulers
import kotlin.properties.Delegates

class ProductInnitQualificationDetailsViewModel(labelsKeys: IntArray, private val scoreLevelsRepository: ScoreLevelsRepository, private val onExpendView: (Boolean) -> Unit,private val onLabelClicked:(Int,Int)->Unit){
    val compositeDisposable=CompositeDisposable()
    private val innitLabels: MutableList<InnitLabel> = mutableListOf()
    val visibile : ObservableBoolean = ObservableBoolean(false)
    val innitLabelViewModels  : ObservableArrayList<InnitLabelViewModel>  = ObservableArrayList()
    val labelTitle  :ObservableField<String> = ObservableField()
    val descriptionLabel :ObservableField<String> = ObservableField()
    val isExpended :ObservableBoolean =ObservableBoolean(true)


    fun getLayoutManager(context: Context):LayoutManager{
        return LinearLayoutManager(context, HORIZONTAL, false)
    }

    fun getItemDecoration():List<ItemDecoration>{
        return listOf<ItemDecoration>(object : ItemDecoration() {
            override fun getItemOffsets(outRect: Rect, view: View, parent: RecyclerView, state: State) {
                with(outRect) {
                    val position = parent.getChildAdapterPosition(view)
                    val space = parent.context.resources.getDimensionPixelSize(R.dimen.labels_innit_margin)
                    val lastPosition = (parent.adapter?.itemCount?:0)-1
                    left =if (position==0) space else space/2
                    right = if (position==lastPosition) space else space/2
                    top = 0
                    bottom = 0
                }
            }
        }
        )
    }

    private var indexSelected  by Delegates.observable<Int?>(null){ _, oldValue, newValue ->
        newValue?.let {
            if(oldValue!=null){

                onLabelClicked(oldValue,newValue)

                innitLabelViewModels[oldValue]?.selected?.set(false)
            }
            with( innitLabels[newValue]){
                labelTitle.set(display)
                descriptionLabel.set(description)
            }
        }

    }
    init {

        isExpended.addOnPropertyChangedCallback(object : OnPropertyChangedCallback() {
            override fun onPropertyChanged(sender: Observable?, propertyId: Int) {
                onExpendView(isExpended.get())
            }
        })
        if(labelsKeys.isNotEmpty()){
            compositeDisposable+= scoreLevelsRepository.getLabelsByKey(labelsKeys, ORDER)
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread())
                    .map {

                        innitLabels.clear()
                        innitLabels.addAll(it.filterNot { label -> label.description.isNullOrBlank() })
                    }
                    .subscribe({
                                   innitLabels.forEachIndexed { index, labelTitle ->
                                       innitLabelViewModels.add(InnitLabelViewModel(key = labelTitle.key, imageUrl = "${pictoCDNBaseUrl}/${labelTitle.picto}.png", isSelectedByDefault = indexSelected == null, onSelected = { key ->

                                           indexSelected = index

                                       }))
                                       if (indexSelected == null) {
                                           indexSelected = index
                                       }

                                   }
                                   visibile.set(innitLabelViewModels.isNotEmpty())
                               }, {
                                   visibile.set(false)
                               })
        }}

    fun onToggleClicked(){
        isExpended.set(!isExpended.get())
    }

}

class InnitLabelViewModel(val key: Int, val imageUrl: String, val onSelected: (Int) -> Unit, private val isSelectedByDefault: Boolean = false, override val layout: Int = R.layout.product_qualification_item, override val variable: Int = BR.model):AutobindedViewModel{

    val selected :ObservableBoolean = ObservableBoolean(isSelectedByDefault)
    fun onClicked(){
        if (!selected.get()){
            selected.set(true)
            onSelected(key)
        }
    }
}

