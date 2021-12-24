package com.intermarche.moninter.ui.shared.dialog

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.FragmentActivity
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.criteo.storetailsdk.view.models.StoFormat
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.ui.shared.dialog.QuantityContent.Item
import com.intermarche.moninter.ui.shared.dialog.QuantityRecyclerViewAdapter.OnQuantityPickerListener
import com.intermarche.moninter.ui.shared.views.SmoothScrollLinearLayoutManager
import com.intermarche.moninter.ui.utils.requiredArguments
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.toJavaArrayList
import com.intermarche.moninter.utils.unsafeLazy
import javax.inject.Inject

class QuantityPickerDialog : DialogFragment(), OnQuantityPickerListener {

    interface OnDialogInteractionListener {
        fun onQuantityItemPicked(
            product: Product,
            newQuantity: Int,
            oldQuantity: Int,
            offerId: String? = null
        )
    }

    private lateinit var product: Product
    private var offerId: String? = null
    private var stoFormat: StoFormat? = null
    private var selectedQuantityIncrementCount: Int = 0

    @Inject
    lateinit var tagManager: TagManager
    private val adapter by unsafeLazy {
        QuantityRecyclerViewAdapter(
            requireContext(),
            selectedQuantityIncrementCount
        ).apply {
            setOnQuantityPickListener(this@QuantityPickerDialog)
        }
    }

    private var listener: OnDialogInteractionListener? = null
    private lateinit var recyclerView: RecyclerView
    private lateinit var quantityContent: QuantityContent
    private var isProductReplace: Boolean = false

    companion object {
        private val TAG = QuantityPickerDialog::class.java.canonicalName
        private const val STATE_RECYCLERVIEW = "STATE_RECYCLERVIEW"
        private const val STATE_ADAPTER = "STATE_ADAPTER"
        private const val ARG_PRODUCT = "product"
        private const val ARG_PRODUCT_QUANTITY_SELECTED = "quantity_selected"
        private const val ARG_OFFER_ID = "offer_id"
        private const val IS_PRODUCT_REPLACE = "is_product_replace"
        private const val STO_FORMAT = "sto_format"

        private fun newInstance(
            product: Product,
            quantityIncrementCount: Int?,
            isProductReplace: Boolean,
            offerId: String?,
            stoFormat: StoFormat?
        ): QuantityPickerDialog {
            val fragment = QuantityPickerDialog()

            fragment.arguments = Bundle().apply {
                putParcelable(ARG_PRODUCT, product)
                putInt(ARG_PRODUCT_QUANTITY_SELECTED, quantityIncrementCount ?: 0)
                putBoolean(IS_PRODUCT_REPLACE, isProductReplace)
                offerId?.let {
                    putString(ARG_OFFER_ID, offerId)
                }
                stoFormat?.let {
                    putSerializable(STO_FORMAT, stoFormat)
                }
            }
            return fragment
        }

        fun show(
            activity: FragmentActivity,
            product: Product,
            quantityIncrementCount: Int?,
            isProductReplace: Boolean = false,
            offerId: String?,
            stoFormat: StoFormat?
        ) {

            val ft = activity.supportFragmentManager.beginTransaction()
            val prev = activity.supportFragmentManager.findFragmentByTag(TAG)
            if (prev != null) {
                ft.remove(prev)
            }
            ft.commit()

            val newFragment = newInstance(
                product,
                quantityIncrementCount,
                isProductReplace,
                offerId,
                stoFormat = stoFormat
            )
            newFragment.show(activity.supportFragmentManager, TAG)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        requiredArguments {
            product = getParcelable(ARG_PRODUCT)!!
            offerId = getString(ARG_OFFER_ID, null)
            selectedQuantityIncrementCount = getInt(ARG_PRODUCT_QUANTITY_SELECTED)
            isProductReplace = getBoolean(IS_PRODUCT_REPLACE, false)
            stoFormat = getSerializable(STO_FORMAT) as? StoFormat
        }
    }

    override fun onResume() {
        super.onResume()
        val metrics = resources.displayMetrics
        val width = (metrics.widthPixels * 0.65f).toInt()
        val height = (metrics.heightPixels * 0.69f).toInt()
        dialog?.window?.setLayout(width, height)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.search_quantiy_picker_dialog, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<ImageView>(R.id.search_quantity_picker_cancel)?.apply {
            setOnClickListener {
                this@QuantityPickerDialog.dismiss()
            }
        }

        view.findViewById<RecyclerView>(R.id.search_quantity_picker_recylcerview)?.apply {
            val context = this.context
            recyclerView = this
            val items = quantityContent.getItems(
                product,
                isProductReplace = isProductReplace,
                offerId = offerId
            )
            this@QuantityPickerDialog.adapter.setData(items)

            layoutManager =
                SmoothScrollLinearLayoutManager(context, LinearLayoutManager.VERTICAL, false)
            adapter = this@QuantityPickerDialog.adapter

            addItemDecoration(DividerItemDecoration(context, DividerItemDecoration.VERTICAL))
            smoothScrollToPosition(selectedQuantityIncrementCount)
        }
    }

    override fun onQuantityItemPicked(item: Item) {
        if (stoFormat != null) {
            tagManager.sendProductAddBasketCriteo(
                product,
                stoFormat,
                item.units - selectedQuantityIncrementCount
            )
        }
        listener?.onQuantityItemPicked(product, item.units, selectedQuantityIncrementCount, offerId)
        dismiss()
    }

    override fun onCancelClicked() {
        dismiss()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        recyclerView.layoutManager?.let {
            outState.putParcelable(
                STATE_RECYCLERVIEW,
                it.onSaveInstanceState()
            )
        }
        outState.putParcelableArrayList(
            STATE_ADAPTER,
            adapter.onSaveInstanceState().toJavaArrayList()
        )
    }

    override fun onViewStateRestored(savedInstanceState: Bundle?) {
        super.onViewStateRestored(savedInstanceState)
        if (savedInstanceState != null) {
            savedInstanceState.getParcelableArrayList<Item>(STATE_ADAPTER)
                ?.let { adapter.onRestoreInstanceState(it) }
            recyclerView.layoutManager?.onRestoreInstanceState(
                savedInstanceState.getParcelable(
                    STATE_RECYCLERVIEW
                )
            )
        }
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        if (context is OnDialogInteractionListener) {
            listener = context
        } else {
            throw RuntimeException("$context must implement OnQuantityPickerListener")
        }
        quantityContent = QuantityContent(context.applicationContext)
    }

    override fun onDetach() {
        super.onDetach()
        listener = null
    }
}
