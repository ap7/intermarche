package com.intermarche.moninter.ui.account.sav

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Filter
import android.widget.TextView
import java.text.Normalizer

class StoreAutocompleteAdapter(
    context: Context,
    private val viewResourceId: Int
) :
    ArrayAdapter<String>(context, viewResourceId, arrayListOf()) {

    var stores: List<String> = arrayListOf()

    private var customFilter: Filter = object : Filter() {
        override fun convertResultToString(resultValue: Any): String {
            return resultValue as? String ?: ""
        }

        override fun performFiltering(constraint: CharSequence?): FilterResults {
            val results = FilterResults()

            if (constraint != null) {
                val suggestions: ArrayList<String> = ArrayList()
                for (store in stores) {
                    val normalizedConstraint = Normalizer.normalize(constraint, Normalizer.Form.NFD)
                    val normalizedStore = Normalizer.normalize(store, Normalizer.Form.NFD)
                    if (normalizedStore.contains(normalizedConstraint, true)) {
                        suggestions.add(store)
                    }
                }
                results.values = suggestions
                results.count = suggestions.size
            }
            return results
        }

        override fun publishResults(constraint: CharSequence?, results: FilterResults?) {
            clear()
            if (results != null && results.count > 0) {
                (results.values as? ArrayList<*>)?.filterIsInstance<String>()?.forEach {
                    add(it)
                }
            }
            notifyDataSetChanged()
        }
    }

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: LayoutInflater.from(parent.context).inflate(viewResourceId, null)
        (view?.findViewById<View>(android.R.id.text1) as? TextView)?.text = getItem(position)
        return view
    }

    override fun getFilter(): Filter {
        return customFilter
    }
}
