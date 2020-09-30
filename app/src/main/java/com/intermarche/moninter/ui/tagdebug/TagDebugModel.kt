package com.intermarche.moninter.ui.tagdebug

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagDebug
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

//TAG: pair<date, pair<name, values>>
class TagDebugModel(val tag: Pair<String, Pair<String, List<String>>>, val indicator: String, override val layout: Int = R.layout.item_tag_debug, override val variable: Int = BR.model) : AutobindedViewModel {

    val itemClickLive = MutableLiveData<Pair<String, List<String>>>()

    fun getTitle(): String = "${tag.second.first} ${if (tag.second.second.size == 1) " - ${tag.second.second[0]}" else " : ${tag.second.second.size} items sent"}"
    fun getDetails(): String = tag.first

    fun showDetails() {
        itemClickLive.value = tag.second
    }



}