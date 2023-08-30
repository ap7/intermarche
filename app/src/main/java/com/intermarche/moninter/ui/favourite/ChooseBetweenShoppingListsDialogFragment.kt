package com.intermarche.moninter.ui.favourite

import android.content.Context
import android.os.Bundle
import android.view.ContextThemeWrapper
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.FragmentManager
import com.intermarche.moninter.R
import com.intermarche.moninter.core.analytics.TagManager
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.ui.favourite.ChooseBetweenShoppingListsDialogViewModel.ShoppingListChooserPopupListener
import com.intermarche.moninter.ui.favourite.ShoppingListEditTextDialogFragment.PopupContext.CREATE_LIST
import com.intermarche.moninter.ui.utils.requiredArguments
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.injector
import javax.inject.Inject

class ChooseBetweenShoppingListsDialogFragment :
    DialogFragment(),
    ShoppingListChooserPopupListener {

    companion object {
        const val PRODUCT_KEY = "PRODUCT_KEY"
        fun newInstance(product: Product, fragmentManager: FragmentManager) =
            ChooseBetweenShoppingListsDialogFragment().apply {
                arguments = Bundle().apply {
                    putParcelable(PRODUCT_KEY, product)
                }
            }.show(fragmentManager, this::class.java.simpleName)
    }

    @Inject
    lateinit var tagManager: TagManager

    @Inject
    lateinit var factory: ChooseBetweenShoppingListsDialogViewModelFactory
    lateinit var viewModel: ChooseBetweenShoppingListsDialogViewModel
    lateinit var bindings: com.intermarche.moninter.databinding.ShoppingListDialogFragmentBinding
    lateinit var product: Product

    override fun onAttach(context: Context) {
        super.onAttach(context)
        injector.appComponent().inject(this)
        if (context is ChooseBetweenShoppingListsDialogFragmentCallback) {
            chooseBetweenShoppingListsDialogFragmentCallback =
                context
        }
    }

    override fun onDetach() {
        super.onDetach()
        chooseBetweenShoppingListsDialogFragmentCallback = null
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requiredArguments {
            product = this.getParcelable(PRODUCT_KEY)!!
        }
        viewModel = getViewModel {
            factory.supply(product)
        }
    }

    override fun onResume() {
        super.onResume()
        dialog?.window?.apply {
            setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            setGravity(Gravity.CENTER)
        }
        viewModel.listener = this
    }

    override fun onPause() {
        super.onPause()
        viewModel.listener = null
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        val contextThemeWrapper =
            ContextThemeWrapper(activity, R.style.ConstanceTheme)

        bindings = DataBindingUtil.inflate(
            inflater.cloneInContext(contextThemeWrapper),
            R.layout.shopping_list_dialog_fragment,
            container,
            false,
        )
        return bindings.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        bindings.model = viewModel
    }

    override fun closePopup() {
        dismiss()
    }

    override fun onSuccessfullCall(shoppingListItem: ListItemViewModel) {
        closePopup()
        chooseBetweenShoppingListsDialogFragmentCallback?.onAddToListSuccess(shoppingListItem)
    }

    override fun displayListCreationPopup() {
        if (isAdded) {
            ShoppingListEditTextDialogFragment.newInstance(
                fragmentManager = parentFragmentManager,
                popupContext = CREATE_LIST,
                product = product,
            )
        }
    }

    override fun onDestroyView() {
        bindings.addToListButton.dispose()
        super.onDestroyView()
    }

    var chooseBetweenShoppingListsDialogFragmentCallback:
        ChooseBetweenShoppingListsDialogFragmentCallback? =
        null

    interface ChooseBetweenShoppingListsDialogFragmentCallback {
        fun onAddToListSuccess(shoppingListItem: ListItemViewModel)
    }
}
