package com.intermarche.moninter.ui.search

import android.graphics.Typeface
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.style.StyleSpan
import com.intermarche.moninter.data.ProductRepository
import com.intermarche.moninter.data.ProductRepository.Query
import com.intermarche.moninter.network.NetworkInfo
import com.intermarche.moninter.network.NetworkInfoService
import com.intermarche.moninter.network.product.Product
import com.jakewharton.rxrelay2.PublishRelay
import io.reactivex.Observable
import io.reactivex.Scheduler
import io.reactivex.Single
import io.reactivex.schedulers.Schedulers
import java.text.NumberFormat
import java.util.Locale

class SearchViewModel(private val networkInfoService: NetworkInfoService,
                      private val productRepository: ProductRepository,
                      locale: Locale) {

    private val priceFormatter = NumberFormat.getCurrencyInstance(locale)
    private val queryRelay = PublishRelay.create<Query>()

    fun observeNetworkInfo(): Single<NetworkInfo> {
        return Single.create<NetworkInfo> { emitter -> emitter.onSuccess(networkInfoService.getNetworkInfo()) }
    }

    fun observeSearchResults(scheduler: Scheduler = Schedulers.io()): Observable<List<Result>> {
        return queryRelay
                .switchMap { query -> productRepository.searchProduct(query).subscribeOn(scheduler).toObservable() }
                .map { products ->
                    products.map {
                        it.toSearchResult(priceFormatter)
                    }
                }
    }

    fun setSearchQuery(pos: Int, query: CharSequence) {
        queryRelay.accept(Query(pos, query.toString()))
    }

    private fun Product.toSearchResult(priceFormatter: NumberFormat): Result {
        val label = SpannableStringBuilder(if (brand != null) "$brand $label" else label).apply {
            setSpan(StyleSpan(Typeface.BOLD), 0, brand?.length ?: label.length, Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
        }
        return Result(label,
                      conditioning,
                      "${priceFormatter.format(price)}",
                      "${priceFormatter.format(price * 1000 / weightVolume)}/${priceType.label}",
                      imageUrl)
    }

    data class Result(val description: CharSequence,
                      val conditioning: CharSequence,
                      val formattedPrice: CharSequence,
                      val formattedWeightVolumePrice: CharSequence,
                      val imageUrl: String)

}