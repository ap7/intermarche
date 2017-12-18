package com.intermarche.moninter.ui.checkout

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.support.v4.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.checkout.DeliveryMethod
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.ui.shared.views.StoreInfoViewManager
import com.intermarche.moninter.utils.injector
import io.reactivex.disposables.CompositeDisposable
import org.parceler.Parcels
import javax.inject.Inject

class DeliveryDrive24Fragment : Fragment() {

    @Inject lateinit var viewModel: CheckoutViewModel

    private lateinit var viewManager: DeliveryTabViewManager

    private val disposable = CompositeDisposable()


    companion object {
        private val SLOT_PICKER_REQUEST_CODE = Activity.RESULT_FIRST_USER + 1

        fun newInstance() = DeliveryDrive24Fragment()
    }

    override fun onAttach(context: Context?) {
        super.onAttach(context)
        activity.injector.checkoutComponent().inject(this)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.delivery_drive24_fragment, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewManager = DeliveryTabViewManager(view = view,
                                             storeInfoViewManager = StoreInfoViewManager(view),
                                             slotInfoView = SlotInfoView(view.findViewById(R.id.time_slot_detail),
                                                                         viewModel.drive24DeliveryMethod!!) {
                                                 startActivityForResult(DeliverySlotPickerActivity.createIntent(activity, Store.AccessMode.DRIVE24),
                                                                        SLOT_PICKER_REQUEST_CODE)
                                             },
                                             emptyView = EmptyDeliveryView(view.findViewById(R.id.delivery_empty_view),
                                                                           R.drawable.img_drive24, viewModel.drive24DeliveryMethod!!.minAmountLabel()))

        if (viewModel.isDrive24EmptyState) {
            viewManager.showEmptyView()
        } else {
            if (viewModel.isSingleMode) viewManager.setSubtitle(getString(R.string.delivery_fragment_full_title,
                                                                          getString(R.string.delivery_drive24_fragment_title),
                                                                          getString(R.string.delivery_drive24_fragment_subtitle)))
        }
    }

    override fun onResume() {
        super.onResume()
        disposable += viewModel.observeDriveStore()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe(viewManager::bindStore)
        disposable += viewModel.observeSelectedSlot()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe {
                    if (it.method == Store.AccessMode.DRIVE24) {
                        viewManager.bindSlot(it.timeSlot)
                    } else {
                        viewManager.clearSlotView()
                    }
                }
    }

    override fun onStop() {
        disposable.clear()
        super.onStop()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (SLOT_PICKER_REQUEST_CODE == requestCode && Activity.RESULT_OK == resultCode) {
            val pickedTimeSlot = Parcels.unwrap<DeliveryMethod.TimeSlot>(data?.getParcelableExtra(DeliverySlotPickerActivity.EXTRA_RESULT_SLOT))
            viewModel.updateSlot(CheckoutViewModel.TimeSlotInfo(Store.AccessMode.DRIVE24, pickedTimeSlot))
        }
    }
}