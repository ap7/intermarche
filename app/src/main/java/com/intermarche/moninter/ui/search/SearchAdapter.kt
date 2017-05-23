package com.intermarche.moninter.ui.search

import android.content.Context
import android.support.v7.widget.RecyclerView
import android.support.v7.widget.RecyclerView.ViewHolder
import android.view.ViewGroup
import android.widget.TextView
import com.intermarche.moninter.ui.search.SearchAdapter.ProductViewHolder
import com.intermarche.moninter.ui.search.SearchViewModel.Result

class SearchAdapter(private val context: Context) : RecyclerView.Adapter<ProductViewHolder>() {

    private val results = arrayListOf<Result>()

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) = holder.bindProduct(getItem(position))

    override fun getItemCount(): Int = results.size

    override fun onCreateViewHolder(parent: ViewGroup?, viewType: Int) = ProductViewHolder(TextView(context))

    fun getItem(position: Int): Result = results[position]


    class ProductViewHolder(private val view: TextView) : ViewHolder(view) {
        fun bindProduct(result: Result) {
            view.text = result.title
        }
    }

    fun setResults(results: List<Result>) {
        this.results.apply {
            clear()
            addAll(results)
        }
        notifyDataSetChanged()
    }
}