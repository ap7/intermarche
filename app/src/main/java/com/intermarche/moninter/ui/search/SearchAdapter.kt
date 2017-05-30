package com.intermarche.moninter.ui.search

import android.content.Context
import android.support.v7.widget.RecyclerView
import android.support.v7.widget.RecyclerView.ViewHolder
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import com.bumptech.glide.Glide
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.search.SearchAdapter.ProductViewHolder
import com.intermarche.moninter.ui.search.SearchViewModel.Result
import com.intermarche.moninter.utils.findById
import com.intermarche.moninter.utils.inflate

class SearchAdapter(private val context: Context) : RecyclerView.Adapter<ProductViewHolder>() {

    private val results = arrayListOf<Result>()

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) = holder.bindProduct(getItem(position))

    override fun getItemCount(): Int = results.size

    override fun onCreateViewHolder(parent: ViewGroup?, viewType: Int) = ProductViewHolder(context.inflate(R.layout.search_result_cell_content, parent))

    fun getItem(position: Int): Result = results[position]

    fun setResults(results: List<Result>) {
        this.results.apply {
            clear()
            addAll(results)
        }
        notifyDataSetChanged()
    }

    class ProductViewHolder(private val view: View) : ViewHolder(view) {
        fun bindProduct(result: Result) {
            view.findById<TextView>(R.id.search_result_cell_description).text = result.description
            view.findById<TextView>(R.id.search_result_cell_conditioning).text = result.conditioning
            view.findById<TextView>(R.id.search_result_cell_price).text = result.formattedPrice
            view.findById<TextView>(R.id.search_result_cell_volume_price).text = result.formattedWeightVolumePrice
            Glide.with(view)
                    .load(result.imageUrl)
                    .into(view.findById(R.id.search_result_cell_image))

        }
    }
}