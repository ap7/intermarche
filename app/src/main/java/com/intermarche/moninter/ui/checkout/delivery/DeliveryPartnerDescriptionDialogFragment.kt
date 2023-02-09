package com.intermarche.moninter.ui.checkout.delivery

import android.os.Bundle
import android.view.ContextThemeWrapper
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.ui.shared.views.loadUrl
import com.intermarche.moninter.ui.utils.requiredArguments
import kotlinx.android.synthetic.main.partner_description_dialog_layout.*

class DeliveryPartnerDescriptionDialogFragment : DialogFragment() {

    private var pickedPartner: DeliveryMethod.ServiceProviderMetaData? = null
    private var deliveryRule: String? = null

    companion object {
        const val TAG_DELIVERY_PARTNER_DESC_DIALOG = "TAG_DELIVERY_PARTNER_DESC_DIALOG"
        private const val PARTNER_ARG = "PARTNER_ARG"
        private const val DELIVERY_RULE_ARG = "DELIVERY_RULE_ARG"
        fun newInstance(
            pickedPartner: DeliveryMethod.ServiceProviderMetaData,
            deliveryRule: String? = null
        ) = DeliveryPartnerDescriptionDialogFragment().apply {
            arguments = Bundle().apply {
                putParcelable(PARTNER_ARG, pickedPartner)
                putString(DELIVERY_RULE_ARG, deliveryRule)
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val contextThemeWrapper =
            ContextThemeWrapper(activity, R.style.AppTheme)
        return inflater.cloneInContext(contextThemeWrapper)
            .inflate(R.layout.partner_description_dialog_layout, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        requiredArguments {
            pickedPartner = getParcelable(PARTNER_ARG)
            deliveryRule = getString(DELIVERY_RULE_ARG)
        }
        pickedPartner?.let {
            partner_dialog_image.loadUrl(it.image)
            partner_dialog_desc.text = it.description
            deliveryRule?.let { rule ->
                delivery_rule_text.text = rule
            }
            close_popup_button.setOnClickListener {
                dismiss()
            }
        } ?: dismiss()
    }

    override fun onResume() {
        super.onResume()
        dialog?.window?.apply {
            setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            setGravity(Gravity.CENTER)
        }
    }
}
