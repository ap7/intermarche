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
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.ui.RouterActivity
import com.intermarche.moninter.ui.shared.views.StoreViewManager
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.injector
import io.reactivex.disposables.CompositeDisposable
import javax.inject.Inject

class DeliveryPickupFragment : Fragment() {

    @Inject lateinit var viewModel: CheckoutViewModel
    private val subtitle by bindView<TextView>(R.id.delivery_pickup_title)

    private lateinit var storeViewManager: StoreViewManager
    private lateinit var slotViewManager: SlotViewManager

    private val disposable = CompositeDisposable()

    companion object {
        fun newInstance() = DeliveryPickupFragment()
    }

    override fun onAttach(context: Context?) {
        super.onAttach(context)
        activity.injector.checkoutComponent().inject(this)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.delivery_pickup_fragment, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        if (viewModel.isSingleMode()) {
            subtitle.text = getString(R.string.delivery_fragment_full_title,
                                      getString(R.string.delivery_pickup_fragment_title),
                                      getString(R.string.delivery_pickup_fragment_subtitle))
        }
        storeViewManager = StoreViewManager(view)
        slotViewManager = SlotViewManager(view.findViewById(R.id.time_slot_detail), viewModel.deliveryMethods[Store.AccessMode.PICKUP]!!) {
            RouterActivity.goTo(activity, DeliverySlotPicker.createIntent(activity))
        }
    }

    override fun onResume() {
        super.onResume()
        disposable += viewModel.observePreferredStore()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe(storeViewManager::bindStore)
    }

    override fun onStop() {
        disposable.clear()
        super.onStop()
    }
}