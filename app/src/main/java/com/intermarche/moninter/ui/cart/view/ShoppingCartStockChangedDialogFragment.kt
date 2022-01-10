package com.intermarche.moninter.ui.cart.view

import android.content.DialogInterface
import android.content.DialogInterface.OnDismissListener
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.DialogFragment
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.ShoppingCartStockChangedDialogBinding
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.shared.viewmodel.ProductItemViewModel
import com.intermarche.moninter.ui.shared.views.product.toCellModel
import com.intermarche.moninter.utils.countryLocale
import com.intermarche.moninter.utils.toJavaArrayList

class ShoppingCartStockChangedDialogFragment : DialogFragment() {

    lateinit var binding: ShoppingCartStockChangedDialogBinding
    lateinit var viewModel: ShoppingCartStockChangedDialogViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val items = arguments?.getParcelableArrayList<ShoppingCart.Item>(ITEMS_KEY)
        activity?.applicationContext?.let { context ->
            viewModel = ShoppingCartStockChangedDialogViewModel(
                items?.map {
                    ProductItemViewModel(
                        cellModel = it.product.toCellModel(
                            it,
                            locale = countryLocale,
                            resources = AndroidResources(context)
                        ),
                        expandedViews = mutableSetOf(),
                        resources = AndroidResources(context),
                        readOnly = true,
                        listener = null,
                        isEditable = false
                    )
                } ?: emptyList()
            )
        } ?: kotlin.run {
            dismiss()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = DataBindingUtil.inflate(
            inflater,
            R.layout.shopping_cart_stock_changed_dialog,
            container,
            false
        )
        return binding.root
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        if (::binding.isInitialized && ::viewModel.isInitialized) {
            binding.model = viewModel
            binding.dialogButton?.setOnClickListener {
                dismiss()
            }
        } else {
            dismiss()
        }
    }

    override fun onResume() {
        super.onResume()
        dialog?.window?.apply {
            setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            setGravity(Gravity.CENTER)
        }
    }

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        (activity as? OnDismissListener)?.onDismiss(dialog)
    }

    companion object {
        const val ITEMS_KEY = "item_key"
        fun newInstance(items: List<ShoppingCart.Item>): ShoppingCartStockChangedDialogFragment {
            val newFragment = ShoppingCartStockChangedDialogFragment()
            val bundle = Bundle()
            bundle.putParcelableArrayList(ITEMS_KEY, items.toJavaArrayList())
            newFragment.arguments = bundle
            return newFragment
        }
    }
}

data class ShoppingCartStockChangedDialogViewModel(val items: List<ProductItemViewModel>)
