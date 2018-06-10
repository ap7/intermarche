package com.intermarche.moninter.ui.checkout.drive24

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.support.v4.app.Fragment
import android.support.v7.app.AlertDialog
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.tools.analytics.TagManager
import com.intermarche.moninter.tools.analytics.sendMinimumOrderDeliveryMethodMessageView
import com.intermarche.moninter.ui.checkout.CheckoutViewModel
import com.intermarche.moninter.ui.checkout.DeliverySlotPickerActivity
import com.intermarche.moninter.ui.checkout.EmptyDeliveryView
import com.intermarche.moninter.ui.checkout.SlotInfoView
import com.intermarche.moninter.ui.checkout.drive24.cumbersome.CumbersomeViewManager
import com.intermarche.moninter.ui.checkout.minAmountLabel
import com.intermarche.moninter.ui.shared.views.StoreInfoViewManager
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.utils.injector
import io.reactivex.disposables.CompositeDisposable
import javax.inject.Inject

class DeliveryDrive24Fragment : Fragment() {

    interface Callbacks {
        fun onCumbersomeDeletionClicked()
    }

    @Inject lateinit var viewModel: CheckoutViewModel
    @Inject lateinit var tagManager: TagManager

    private lateinit var viewManager: DeliveryTabDrive24ViewManager

    private var callbacks: Callbacks? = null

    private val disposable = CompositeDisposable()

    private var alertDialog: AlertDialog? = null

    companion object {
        private const val SLOT_PICKER_REQUEST_CODE = Activity.RESULT_FIRST_USER + 1

        fun newInstance() = DeliveryDrive24Fragment()
    }

    override fun onAttach(context: Context?) {
        super.onAttach(context)
        activity.injector.checkoutComponent().inject(this)
        if (context is Callbacks) callbacks = context
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.delivery_drive24_fragment, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
       /* viewManager = DeliveryTabDrive24ViewManager(view = view,
                                                    storeInfoViewManager = StoreInfoViewManager(view),
                                                    slotInfoView = SlotInfoView(view.findViewById(R.id.delivery_time_slot_detail),
                                                                                ,
                                                                                viewModel.drive24DeliveryMethod!!,
                                                                                {
                                                                                    startActivityForResult(DeliverySlotPickerActivity.createIntent(activity, Store.AccessMode.DRIVE24),
                                                                                                           SLOT_PICKER_REQUEST_CODE)
                                                                                },
                                                                                ),
                                                    emptyView = EmptyDeliveryView(view.findViewById(R.id.delivery_empty_view),
                                                                                  R.drawable.img_drive24, viewModel.drive24DeliveryMethod!!.minAmountLabel()))*/

        if (viewModel.isDrive24EmptyState) {
            viewManager.showEmptyView()
            viewModel.drive24DeliveryMethod?.apply {
                tagManager.sendMinimumOrderDeliveryMethodMessageView(this, context.getString(R.string.delivery_empty_state_title, this.minAmountLabel()))
            }
        } else {
            if (viewModel.isSingleMode) viewManager.setSubtitle(getString(R.string.delivery_fragment_full_title,
                                                                          getString(R.string.delivery_drive24_fragment_title),
                                                                          getString(R.string.delivery_drive24_fragment_subtitle)))
            initCumbersomeView(view)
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
                        viewManager.bindSlot(it.timeSlot, it.fees)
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
            val pickedTimeSlot = data!!.getParcelableExtra<DeliveryMethod.TimeSlot>(DeliverySlotPickerActivity.EXTRA_RESULT_SLOT)
            viewModel.updateSlot(Store.AccessMode.DRIVE24, pickedTimeSlot)
        }
    }

    override fun onDetach() {
        callbacks = null
        super.onDetach()
    }

    private fun initCumbersomeView(view: View) {
        if (viewModel.cumbersomeProducts.isNotEmpty()) {
            viewManager.cumbersomeViewManager = CumbersomeViewManager(rootView = view.findViewById(R.id.delivery_cumbersome_products_list),
                                                                      products = viewModel.cumbersomeProducts,
                                                                      productCount = viewModel.productCount,
                                                                      onDeleteProductsClicked = { showCumbersomeDeletionDialog() })

            viewManager.showCumbersomeView()
        } else {
            viewManager.hideCumbersomeView()
        }
    }

    private fun showCumbersomeDeletionDialog() {
        alertDialog = context.showAlertDialog {
            setTitle(R.string.delivery_drive24_cumbersome_recap_delete_dialog_title)
            setMessage(R.string.delivery_drive24_cumbersome_recap_delete_dialog_msg)
            setCancelable(false)
            setPositiveButton(R.string.delete) { dialog, _ ->
                callbacks?.onCumbersomeDeletionClicked()
                dialog.dismiss()

            }
            setNegativeButton(R.string.cancel) { dialog, _ -> dialog.dismiss() }
        }
    }
}