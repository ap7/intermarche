package com.intermarche.moninter.ui.checkout

import android.content.Context
import android.os.Bundle
import android.support.v4.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.intermarche.moninter.R
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.tools.analytics.TagManager
import com.intermarche.moninter.ui.shared.views.StoreInfoViewManager
import com.intermarche.moninter.utils.injector
import io.reactivex.disposables.CompositeDisposable
import javax.inject.Inject

class CheckoutRecapFragment : Fragment() {

    @Inject lateinit var viewModel: CheckoutViewModel
    @Inject lateinit var tagManager: TagManager

    private lateinit var viewManager: CheckoutRecapViewManager

    private val disposable = CompositeDisposable()

    companion object {

        fun newInstance() = CheckoutRecapFragment()
    }

    override fun onAttach(context: Context?) {
        super.onAttach(context)
        activity.injector.checkoutComponent().inject(this)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.checkout_recap_fragment, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewManager = CheckoutRecapViewManager(view = view,
                                               accessMode = viewModel.form.pickedDeliveryMethod!!.accessMode,
                                               timeSlotInfo = viewModel.form.pickedSlot!!,
                                               storeInfoViewManager = StoreInfoViewManager(view),
                                               onSlotRequested = activity::onBackPressed)

        viewModel.form.apply {
            viewManager.bindPhone(phoneNumber = orderPhoneNumber,
                                  country = country,
                                  onPhoneTextChange = ::orderPhoneNumber::set)

            val isSwitchOn = orderPhoneOptin?.let { it } ?: !orderPhoneNumber.isNullOrBlank()

            viewManager.initSwitch(isSwitchOn, ::orderPhoneOptin::set)

        }

    }

    override fun onResume() {
        super.onResume()
        disposable += viewModel.observeDriveStore()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe(viewManager::bindStore)

    }

    override fun onStop() {
        disposable.clear()
        super.onStop()
    }
}