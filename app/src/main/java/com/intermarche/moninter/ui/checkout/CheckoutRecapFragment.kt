package com.intermarche.moninter.ui.checkout

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.intermarche.moninter.R
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.ui.checkout.CheckoutRecapActivity.OnValidationListener
import com.intermarche.moninter.ui.checkout.delivery.DeliveryPartnerDescriptionDialogFragment
import com.intermarche.moninter.ui.checkout.delivery.DeliveryPartnerDescriptionDialogFragment.Companion.TAG_DELIVERY_PARTNER_DESC_DIALOG
import com.intermarche.moninter.ui.shared.views.StoreInfoViewManager
import com.intermarche.moninter.ui.shared.views.form.FormValidator
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.injector
import io.reactivex.disposables.CompositeDisposable
import kotlinx.android.synthetic.main.store_description.view.*
import javax.inject.Inject

open class CheckoutRecapFragment : CheckoutFlowFragment(), OnValidationListener {

    @Inject lateinit var viewModel: CheckoutViewModel

    protected lateinit var viewManager: CheckoutRecapViewManager

    protected val disposable = CompositeDisposable()

    private val formValidator = FormValidator()

    companion object {

        fun newInstance() = CheckoutRecapFragment()
    }

    /* ******************* */
    /*      Lifecycle      */
    /* ******************* */

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.checkout_recap_fragment, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.store_locator_store_cell_services.go()
        formValidator.setFormRootView(view as ViewGroup)
        viewManager = CheckoutRecapViewManager(view = view,
                                               accessMode = viewModel.form.pickedDeliveryMethod!!.accessMode,
                                               timeSlotInfo = viewModel.form.pickedSlot!!,
                                               storeInfoViewManager = StoreInfoViewManager(view),
                                               country = viewModel.form.country,
                                               tagManager = tagManager,
                                               pickedDeliveryPartner = viewModel.deliveryServiceProviderPicked,
                                               showPartnerDescDialog = ::showPartnerPopup)

        viewModel.form.apply {
            viewManager.bindPhone(phoneNumber = orderPhoneNumber,
                                  onPhoneTextChange = ::orderPhoneNumber::set)

            val isSwitchOn = orderPhoneOptin?.let { it } ?: !orderPhoneNumber.isNullOrBlank()
            orderPhoneOptin = isSwitchOn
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

    override fun inject() {
        requireActivity().injector.checkoutComponent().inject(this)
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

    private fun showPartnerPopup() {
        viewModel.deliveryServiceProviderPicked?.second?.let {
            tagManager.tagEvent(requireContext(), appellant = getString(R.string.interaction_show_lad_partner_info_popup), eventLabel = "lad::${it.label}")
            fragmentManager?.let { manager ->
                DeliveryPartnerDescriptionDialogFragment.newInstance(pickedPartner = it, deliveryRule = viewModel.getShippingExtraCostViewModel()?.getLabel(requireContext().resources))
                .show(manager, TAG_DELIVERY_PARTNER_DESC_DIALOG)
            }
        }
    }
}
