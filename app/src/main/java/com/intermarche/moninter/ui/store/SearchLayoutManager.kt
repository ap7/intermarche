package com.intermarche.moninter.ui.store

import android.R.layout
import android.database.Cursor
import android.database.MatrixCursor
import android.provider.BaseColumns
import android.view.View
import android.view.View.OnFocusChangeListener
import androidx.appcompat.widget.SearchView
import androidx.appcompat.widget.SearchView.OnQueryTextListener
import androidx.cursoradapter.widget.CursorAdapter
import androidx.cursoradapter.widget.SimpleCursorAdapter
import com.intermarche.moninter.domain.store.storeLocator.PlaceSearch
import com.intermarche.moninter.utils.inputMethodManager
import com.intermarche.moninter.utils.unsafeLazy

class SearchLayoutManager(private val rootView: View, private val searchView: SearchView) {

    private val suggestionsAdapter: SimpleCursorAdapter by unsafeLazy {
        val from = arrayOf("fullText")
        val to = intArrayOf(android.R.id.text1)
        SimpleCursorAdapter(
            rootView.context,
            layout.simple_spinner_dropdown_item,
            null,
            from,
            to,
            CursorAdapter.FLAG_REGISTER_CONTENT_OBSERVER,
        )
    }

    var onQueryListener: OnQueryListener? = null
    var onFocusChangeListener: OnFocusChangeListener? = null

    init {
        searchView.suggestionsAdapter = suggestionsAdapter

        searchView.setOnSuggestionListener(object : SearchView.OnSuggestionListener {

            override fun onSuggestionClick(position: Int): Boolean {
                val cursor = searchView.suggestionsAdapter.cursor.apply { moveToPosition(position) }
                val query = cursor.use {
                    PlaceQuery(
                        id = it.getString(it.getColumnIndex("id")),
                        fullText = it.getString(it.getColumnIndex("fullText")),
                    )
                }
                setQuery(query.fullText)
                return onQueryListener?.onQuerySubmit(query) ?: true
            }

            override fun onSuggestionSelect(position: Int) = true
        })

        searchView.setOnQueryTextFocusChangeListener { v, hasFocus ->
            onFocusChangeListener?.onFocusChange(
                v,
                hasFocus,
            )
        }
        searchView.setOnQueryTextListener(object : OnQueryTextListener {
            override fun onQueryTextSubmit(text: String): Boolean {
                if (suggestionsAdapter.count <= 0) return false
                val query = (suggestionsAdapter.getItem(0) as Cursor).let {
                    PlaceQuery(
                        id = it.getString(it.getColumnIndex("id")),
                        fullText = it.getString(it.getColumnIndex("fullText")),
                    )
                }

                setQuery(query.fullText)
                return onQueryListener?.onQuerySubmit(query) ?: true
            }

            override fun onQueryTextChange(text: String) =
                onQueryListener?.onTextChange(text) ?: true
        })
    }

    fun setPredictions(predictions: List<PlaceSearch.AutocompletePrediction>) {
        val cursor = MatrixCursor(arrayOf(BaseColumns._ID, "id", "fullText")).apply {
            predictions.forEachIndexed { index, (placeId, fullText) ->
                addRow(
                    arrayOf(
                        index,
                        placeId,
                        fullText,
                    ),
                )
            }
        }
        suggestionsAdapter.changeCursor(cursor)
    }

    fun clearFocus() {
        searchView.windowToken?.let {
            rootView.context.inputMethodManager.hideSoftInputFromWindow(
                it,
                0,
            )
        }
        searchView.clearFocus()
    }

    fun requestFocus() {
        searchView.requestFocus()
        rootView.context.inputMethodManager.showSoftInput(searchView, 0)
    }

    fun setQuery(query: String) {
        searchView.setQuery(query, false)
    }

    interface OnQueryListener {
        fun onQuerySubmit(query: PlaceQuery): Boolean
        fun onTextChange(text: String): Boolean
    }

    data class PlaceQuery(val id: String?, val fullText: String, val primaryText: String = "")
}
