package com.intermarche.moninter.ui.checkout.delivery

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.lifecycle.Observer
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.trackers.google.CHECKOUT_STEP.PARTNER_CHOICE
import com.intermarche.moninter.databinding.ActivityDeliverySevicesProvidersActivtiyBinding
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.checkout.CheckoutFlowActivity
import com.intermarche.moninter.ui.checkout.CheckoutRecapActivity
import com.intermarche.moninter.ui.checkout.CheckoutViewModel
import com.intermarche.moninter.ui.checkout.packages.PackagesSellerActivity
import com.intermarche.moninter.ui.checkout.shipping.CheckoutRecapShippingFragment
import com.intermarche.moninter.ui.recap.RecapAddressActivity
import com.intermarche.moninter.ui.recap.RecapDeliveryDetailsActivity
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class DeliveryServicesProvidersActivity :
    CheckoutFlowActivity(R.layout.activity_delivery_sevices_providers_activtiy) {
    override var id: Int? = null
    override var screenNamesList: List<String>? =
        listOf(DeliveryServicesProvidersActivity::class.java.simpleName)

    companion object {
        fun createIntent(source: Context) = source.intentFor<DeliveryServicesProvidersActivity>()
    }

    @Inject
    override lateinit var viewModel: CheckoutViewModel

    @Inject
    lateinit var viewModelFactory: DeliveryServicesProvidersViewModelFactory

    private lateinit var deliveryServicesProvidersViewModel: DeliveryServicesProvidersViewModel
    override fun injectAndInit(savedInstanceState: Bundle?) {
        injector.checkoutComponent().inject(this)
    }

    private val binding by bind<ActivityDeliverySevicesProvidersActivtiyBinding>(R.id.service_provider_root_view)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        deliveryServicesProvidersViewModel = getViewModel { viewModelFactory.supply() }
        binding.model = deliveryServicesProvidersViewModel
        binding.lifecycleOwner = this

        deliveryServicesProvidersViewModel.nextActivityToDisplay.observe(
            this,
            Observer { goToNextActivity(it) }
        )
    }

    override fun onResume() {
        tagContext.updateCheckoutStep(PARTNER_CHOICE)
        super.onResume()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (resultCode == CheckoutRecapShippingFragment.SHOULD_LAUNCH_STEP_ONE_REQUEST_CODE) {
            setResult(CheckoutRecapShippingFragment.SHOULD_LAUNCH_STEP_ONE_REQUEST_CODE)
            finish()
        } else {
            super.onActivityResult(requestCode, resultCode, data)
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }

    private fun goToNextActivity(type: DeliveryServicesProvidersViewModel.NextActivityType) {
        tagManager.tagEvent(
            this,
            appellant = getString(R.string.interaction_choose_partner_click),
            eventLabel = deliveryServicesProvidersViewModel.chosenPartnerLabel
        )

        val intent = when (type) {
            DeliveryServicesProvidersViewModel.NextActivityType.MKP_PACKAGES_SELLER ->
                PackagesSellerActivity.createIntent(this)
            DeliveryServicesProvidersViewModel.NextActivityType.CHECKOUT_RECAP_ACTIVITY ->
                if (FeatureFlippingConfig.isMkpV2Enabled()) {
                    if (deliveryServicesProvidersViewModel.chooseDeliveryUseCase.isRecapForOneCart()) {
                        RecapAddressActivity.createIntent(this)
                    } else {
                        RecapDeliveryDetailsActivity.createIntent(this)
                    }
                } else {
                    CheckoutRecapActivity.createIntent(this, false)
                }
        }
        goTo(intent, DeliveryMethodsActivity.INSTRUCTIONS_REQUEST_CODE)
    }
}
