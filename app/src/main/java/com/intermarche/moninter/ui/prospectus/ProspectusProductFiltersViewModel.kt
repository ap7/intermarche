package com.intermarche.moninter.ui.prospectus

import androidx.databinding.BaseObservable
import androidx.databinding.Bindable
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.prospectus.ProspectusFilters
import com.intermarche.moninter.domain.store.prospectus.ProspectusUniverse
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

class ProspectusProductFiltersViewModel {

    /* *********************************************
     * Setters
     * *********************************************/
    var listener: Listener? = null

    var filters: ProspectusFilters? = null

    interface Listener {
        fun onShowBrandFilters()
        fun onShowUniverseFilters()
    }

    var onFiltersChange: (Set<String>, Set<ProspectusUniverse>) -> Unit = { _, _ -> }

    /* *********************************************
     * Exposed
     * *********************************************/
    val brands: List<ProspectusFilterViewModel>
        get() = filters?.brands.orEmpty().map { brand ->
            ProspectusFilterViewModel(
                    filterName = brand,
                    isCheckedClosure = { checkedBrands.contains(brand) },
                    onCheckClosure = { isChecked ->
                        if (isChecked) checkedBrands.add(brand) else checkedBrands.remove(brand)
                        onFiltersChange(checkedBrands, checkedUniverses)
                    }
            )
        }

    val universes: List<ProspectusFilterViewModel>
        get() = filters?.universes.orEmpty().map { universe ->
            ProspectusFilterViewModel(
                    filterName = universe.name,
                    isCheckedClosure = { checkedUniverses.contains(universe) },
                    onCheckClosure = { isChecked ->
                        if (isChecked) checkedUniverses.add(universe) else checkedUniverses.remove(universe)
                        onFiltersChange(checkedBrands, checkedUniverses)
                    }
            )
        }

    fun onShowBrandFilters() {
        listener?.onShowBrandFilters()
    }

    fun onShowUniverseFilters() {
        listener?.onShowUniverseFilters()
    }

    /* *********************************************
     * Internal
     * *********************************************/
    private val checkedBrands = HashSet<String>()
    private val checkedUniverses = HashSet<ProspectusUniverse>()

}

/* *********************************************
 * Prospectus filter
 * *********************************************/
class ProspectusFilterViewModel(val filterName: CharSequence,
                                val isCheckedClosure: () -> Boolean,
                                val onCheckClosure: (Boolean) -> Unit,
                                override val layout: Int = R.layout.prospectus_filter_view,
                                override val variable: Int = BR.model) : AutobindedViewModel, BaseObservable() {
    @get:Bindable
    var checked: Boolean
        get() = isCheckedClosure()
        set(value) {
            onCheckClosure(value)
            notifyPropertyChanged(BR.checked)
        }

}
