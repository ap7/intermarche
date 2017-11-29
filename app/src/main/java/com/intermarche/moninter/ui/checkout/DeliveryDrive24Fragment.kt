package com.intermarche.moninter.ui.checkout

import android.content.Context
import android.os.Bundle
import android.support.v4.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.fullAddress
import com.intermarche.moninter.domain.store.postCodeCity
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.utils.StoreNameSpanner
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.injector
import io.reactivex.disposables.CompositeDisposable
import javax.inject.Inject

class DeliveryDrive24Fragment : Fragment() {

    @Inject lateinit var viewModel: CheckoutViewModel
    private val subtitle by bindView<TextView>(R.id.delivery_drive24_title)

    private val storeName by bindView<TextView>(R.id.delivery_drive24_store_name)
    private val storeAddress by bindView<TextView>(R.id.delivery_drive24_store_address)
    private val storeCity by bindView<TextView>(R.id.delivery_drive24_store_city)

    private lateinit var disposable: CompositeDisposable

    companion object {
        fun newInstance() = DeliveryDrive24Fragment()
    }

    override fun onAttach(context: Context?) {
        super.onAttach(context)
        activity.injector.checkoutComponent().inject(this)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.delivery_drive24_fragment, container, false)
    }

    override fun onViewCreated(view: View?, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        if (viewModel.isSingleMode()) {
            subtitle.text = getString(R.string.delivery_fragment_full_title,
                                      getString(R.string.delivery_drive24_fragment_title),
                                      getString(R.string.delivery_drive24_fragment_subtitle))
        }
    }

    override fun onResume() {
        super.onResume()
        disposable = CompositeDisposable()
        disposable += viewModel.observePreferredStore().subscribe(this::bindStore)
    }

    private fun bindStore(store: Store) {
        storeName.text = StoreNameSpanner.setSpan(context, store)
        storeAddress.text = store.fullAddress
        storeCity.text = store.postCodeCity
    }

    override fun onStop() {
        disposable.dispose()
        super.onStop()
    }
}