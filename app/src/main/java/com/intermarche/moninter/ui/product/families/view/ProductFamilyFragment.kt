package com.intermarche.moninter.ui.product.families.view

import android.content.Context
import android.os.Bundle
import android.support.design.widget.Snackbar
import android.support.v4.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.intermarche.moninter.R
import com.intermarche.moninter.data.network.BusinessException
import com.intermarche.moninter.data.network.NetworkUnavailableException
import com.intermarche.moninter.data.network.ServiceUnavailableException
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.product.search.FilterGroup
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ui.product.families.ProductListViewModel
import com.intermarche.moninter.ui.shared.views.product.ProductCellLayout
import com.intermarche.moninter.ui.shared.views.product.ProductListViewManager
import com.intermarche.moninter.ui.widget.EmptyRecyclerView
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.injector
import io.reactivex.Observable
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import io.reactivex.subjects.BehaviorSubject
import org.parceler.Parcels
import timber.log.Timber
import javax.inject.Inject

class ProductFamilyFragment : Fragment(), ProductListViewManager.Callbacks {

    companion object {
        private val ARG_CATEGORY = "x-category"

        fun newInstance(category: ProductCategory) = ProductFamilyFragment().apply {
            arguments = Bundle().apply { putParcelable(ARG_CATEGORY, Parcels.wrap(category)) }
        }
    }

    @Inject lateinit var viewModel: ProductListViewModel

    private val disposables = CompositeDisposable()
    private val filtersObservable = BehaviorSubject.create<Collection<FilterGroup>>()
    private lateinit var parentCategory: ProductCategory

    private lateinit var recyclerView: EmptyRecyclerView
    private lateinit var productListViewManager: ProductListViewManager
    private var delegate: Delegate? = null


    /* ***************** */
    /*     Life cycle    */
    /* ***************** */

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        parentCategory = Parcels.unwrap(arguments.getParcelable(ARG_CATEGORY))
    }

    override fun onAttach(context: Context?) {
        super.onAttach(context)
        activity.injector.appComponent().inject(this)
        delegate = activity as Delegate
    }

    override fun onDetach() {
        delegate = null
        super.onDetach()
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.product_families_fragment, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        recyclerView = view.findViewById(R.id.product_list_recyclerview)
        productListViewManager = ProductListViewManager(recyclerView,
                                                        view.findViewById(R.id.product_list_emptyview),
                                                        view.findViewById(R.id.product_list_header),
                                                        view.findViewById(R.id.product_list_progressbar),
                                                        this,
                                                        sortOrderEnabled = false).apply { onLoading() }
    }

    override fun onResume() {
        super.onResume()
        disposables += viewModel.observeProductList(parentCategory)
                .observeOn(ItmSchedulers.mainThread())
                .subscribe { (results, filters) ->
                    filtersObservable.onNext(filters)
                    productListViewManager.setData(totalItemCount = results.size,
                                                   filterCount = filters.size,
                                                   items = results)
                }

        disposables += viewModel.observeErrors()
                .observeOn(ItmSchedulers.mainThread())
                .subscribe { error ->
                    Timber.w(error)
                    productListViewManager.onError()
                    val message = when (error) {
                        is NetworkUnavailableException, is ServiceUnavailableException -> R.string.error_service_unavailable
                        is BusinessException -> R.string.search_error_business
                        else -> R.string.error_unexpected
                    }

                    activity.displaySnackbar(view = recyclerView,
                                             messageResId = message,
                                             actionResId = R.string.search_snackbar_cta_retry,
                                             duration = Snackbar.LENGTH_INDEFINITE) { snackbar ->
                        snackbar.dismiss()
                        viewModel.retrySearch()
                        productListViewManager.onLoading()
                    }
                }
    }

    override fun onPause() {
        disposables.clear()
        super.onPause()
    }


    /* ***************** */
    /*    View Manager   */
    /* ***************** */

    override fun onShoppingCartClick(model: ProductCellLayout.Model) {
        viewModel.addOrUpdateShoppingCart(model.product, 1)
    }

    override fun onShoppingCartQuantityClick(model: ProductCellLayout.Model) {
        delegate!!.showQuantityPicker(model.product)
    }

    override fun onSortClick() {
        // TODO Not implemented yet
    }

    override fun onFilterClick() {
        delegate!!.showFilters(filtersObservable)
    }


    /* ***************** */
    /*      Delegate     */
    /* ***************** */

    interface Delegate {
        fun showQuantityPicker(product: Product)
        fun showFilters(filtersObservable: Observable<Collection<FilterGroup>>)
    }


    /* ***************** */
    /*      Filters      */
    /* ***************** */

    fun observeFilters(): Observable<Collection<FilterGroup>> = filtersObservable
}