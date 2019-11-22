package com.intermarche.moninter.ui.favourite

import android.content.Context
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.FragmentManager
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.ui.favourite.GeneralDialogViewModel.ShoppingListCreationCallback
import com.intermarche.moninter.ui.favourite.GeneralFormDialogFragment.PopupContext.CREATE_LIST
import com.intermarche.moninter.ui.favourite.GeneralFormDialogFragment.PopupContext.RENAME_LIST
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.injector
import javax.inject.Inject

class GeneralFormDialogFragment : DialogFragment(), ShoppingListCreationCallback {

    @Inject lateinit var favouriteListCreationDialogViewModelFactory: FavouriteListCreationDialogViewModelFactory
    lateinit var bindings: com.intermarche.moninter.databinding.GeneralLayoutDialogFragmentBinding
    lateinit var popupContext: PopupContext
    lateinit var viewModel: GeneralDialogViewModel
    var product: Product? = null

    companion object {
        fun newInstance(fragmentManager: FragmentManager, popupContext: PopupContext, product: Product? = null) = GeneralFormDialogFragment().apply {
            this.popupContext = popupContext
            this.product = product
        }.show(fragmentManager, this::class.java.simpleName)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        bindings = DataBindingUtil.inflate(inflater, R.layout.general_layout_dialog_fragment, container, false)
        return bindings.root
    }

    override fun onAttach(context: Context?) {
        super.onAttach(context)
        injector.appComponent().inject(this)
        if (context is GeneralFormDialogFragmentListener) {
            listener = context
        }
    }

    override fun onDetach() {
        super.onDetach()
        listener = null
    }

    override fun onResume() {
        super.onResume()
        dialog.window?.apply {
            setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            setGravity(Gravity.CENTER)
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = when (popupContext) {
            CREATE_LIST -> getViewModel { favouriteListCreationDialogViewModelFactory.supply() }
            RENAME_LIST -> getViewModel { favouriteListCreationDialogViewModelFactory.supply() }
        }
        bindings.model = viewModel
        viewModel.callback = this
    }

    override fun onDestroy() {
        super.onDestroy()
        viewModel.callback = null
    }

    override fun closePopup() {
        dismiss()
    }

    override fun launchChooseBetweenShoppingListsDialog() {
        product?.let {
            ChooseBetweenShoppingListsDialogFragment.newInstance(product = it, fragmentManager = fragmentManager)
        } ?: listener?.onSuccessfulListCreation()
    }

    enum class PopupContext {
        RENAME_LIST,
        CREATE_LIST
    }

    var listener: GeneralFormDialogFragmentListener? = null

    interface GeneralFormDialogFragmentListener {
        fun onSuccessfulListCreation()
    }
}