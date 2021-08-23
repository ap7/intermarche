package com.intermarche.moninter.ui.product.universes.view

import androidx.databinding.ObservableField
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

class ListViewTypeChooserViewHolder(val pdvName : String, var isGrid : Boolean, val onChange : (Boolean) -> Unit, override val layout: Int = R.layout.list_show_type_chooser_section, override val variable: Int = BR.model) : AutobindedViewModel {

    val image = ObservableField(getImage())

    fun onChangeViewClick() {
        isGrid = !isGrid
        image.set(getImage())
        onChange.invoke(isGrid)
    }

    private fun getImage() = if (isGrid) R.drawable.ic_prospectus_sort_list else R.drawable.ic_prospectus_grid

}