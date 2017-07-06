package com.intermarche.moninter.ui.store

import android.R.layout
import android.database.MatrixCursor
import android.provider.BaseColumns
import android.support.v4.widget.CursorAdapter
import android.support.v4.widget.SimpleCursorAdapter
import android.support.v7.widget.SearchView
import android.support.v7.widget.SearchView.OnQueryTextListener
import android.view.View
import android.view.View.OnFocusChangeListener
import com.intermarche.moninter.R
import com.intermarche.moninter.utils.findById
import com.intermarche.moninter.utils.inputMethodManager
import kotlin.LazyThreadSafetyMode.NONE

class SearchLayoutManager(private val rootView: View) {

    private val searchView = rootView.findById<SearchView>(R.id.store_locator_toolbar_searchview)

    private val suggestionsAdapter: SimpleCursorAdapter by lazy(NONE) {
        val from = arrayOf("text")
        val to = intArrayOf(android.R.id.text1)
        SimpleCursorAdapter(rootView.context, layout.simple_spinner_dropdown_item, null, from, to, CursorAdapter.FLAG_REGISTER_CONTENT_OBSERVER)
    }

    var onQueryTextListener: OnQueryTextListener? = null
    var onFocusChangeListener: OnFocusChangeListener? = null

    init {
        searchView.suggestionsAdapter = suggestionsAdapter

        searchView.setOnSuggestionListener(object : SearchView.OnSuggestionListener {

            override fun onSuggestionClick(position: Int): Boolean {
                val cursor = searchView.suggestionsAdapter.cursor.apply { moveToPosition(position) }
                searchView.setQuery(cursor.getString(cursor.getColumnIndex("text")), false)
                return true
            }

            override fun onSuggestionSelect(position: Int) = true
        })

//            if (hasFocus) storeListLayoutManager.state = BottomSheetBehavior.STATE_HIDDEN
        searchView.setOnQueryTextFocusChangeListener { v, hasFocus -> onFocusChangeListener?.onFocusChange(v, hasFocus) }
        //                viewModel.newAutoCompleteQuery(text)
        searchView.setOnQueryTextListener(object : OnQueryTextListener {
            override fun onQueryTextSubmit(text: String) = onQueryTextListener?.onQueryTextSubmit(text) ?: true
            override fun onQueryTextChange(text: String) = onQueryTextListener?.onQueryTextChange(text) ?: true
        })
    }

    fun setPredictions(predictions: List<PlaceSearch.AutocompletePrediction>) {
        val cursor = MatrixCursor(arrayOf(BaseColumns._ID, "text")).apply {
            predictions.forEachIndexed { index, prediction -> addRow(arrayOf(index, prediction.fullText)) }
        }
        suggestionsAdapter.changeCursor(cursor)
    }

    fun clearFocus() {
        searchView.windowToken?.let { rootView.context.inputMethodManager.hideSoftInputFromWindow(it, 0) }
        searchView.clearFocus()
    }

    fun requestFocus() {
        searchView.requestFocus()
        rootView.context.inputMethodManager.showSoftInput(searchView, 0)
//        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE)
    }

    fun setText(searchText: String){
        searchView.setQuery(searchText, false)
    }
}