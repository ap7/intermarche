package com.intermarche.moninter.ui.checkout

import android.os.Bundle
import android.support.v4.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.intermarche.moninter.R
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.tools.analytics.TagManager
import com.intermarche.moninter.ui.checkout.CheckoutRecapActivity.OnValidationListener
import com.intermarche.moninter.ui.shared.views.StoreInfoViewManager
import com.intermarche.moninter.ui.shared.views.form.FormValidator
import com.intermarche.moninter.utils.injector
import io.reactivex.disposables.CompositeDisposable
import javax.inject.Inject

open class CheckoutRecapFragment : Fragment(), OnValidationListener {

    @Inject lateinit var viewModel: CheckoutViewModel
    @Inject lateinit var tagManager: TagManager

    protected lateinit var viewManager: CheckoutRecapViewManager

    protected val disposable = CompositeDisposable()

    private val formValidator = FormValidator()

    companion object {

        fun newInstance() = CheckoutRecapFragment()
    }

    /* ******************* */
    /*      Lifecycle      */
    /* ******************* */

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        activity.injector.checkoutComponent().inject(this)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.checkout_recap_fragment, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        formValidator.setFormRootView(view as ViewGroup)
        viewManager = CheckoutRecapViewManager(view = view,
                                               accessMode = viewModel.form.pickedDeliveryMethod!!.accessMode,
                                               timeSlotInfo = viewModel.form.pickedSlot!!,
                                               storeInfoViewManager = StoreInfoViewManager(view),
                                               country = viewModel.form.country,
                                               onSlotRequested = activity::onBackPressed)

        viewModel.form.apply {
            viewManager.bindPhone(phoneNumber = orderPhoneNumber,
                                  onPhoneTextChange = ::orderPhoneNumber::set)

            val isSwitchOn = orderPhoneOptin?.let { it } ?: !orderPhoneNumber.isNullOrBlank()

            viewManager.initSwitch(isSwitchOn, ::orderPhoneOptin::set)

        }

        setUpStoreView()
    }

    override fun onResume() {
        super.onResume()
        initObservers()
    }

    override fun onStop() {
        disposable.clear()
        super.onStop()
    }

    /* ******************* */
    /*       Methods       */
    /* ******************* */

    protected open fun initObservers() {
        disposable += viewModel.observeDriveStore()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe(viewManager::bindStore)
    }

    protected open fun setUpStoreView() {
        viewManager.showStoreView()
    }

    override fun isFormValid() = formValidator.validateForm()
}