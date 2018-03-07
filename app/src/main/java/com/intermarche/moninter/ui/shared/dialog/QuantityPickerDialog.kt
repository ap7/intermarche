package com.intermarche.moninter.ui.shared.dialog

import android.content.Context
import android.graphics.Typeface
import android.os.Bundle
import android.support.v4.app.DialogFragment
import android.support.v4.app.FragmentActivity
import android.support.v7.widget.DividerItemDecoration
import android.support.v7.widget.LinearLayoutManager
import android.support.v7.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.ui.shared.dialog.QuantityContent.Item
import com.intermarche.moninter.ui.shared.dialog.QuantityRecyclerViewAdapter.OnQuantityPickerListener
import com.intermarche.moninter.ui.shared.views.SmoothScrollLinearLayoutManager
import com.intermarche.moninter.utils.FontProvider
import com.intermarche.moninter.utils.FontProvider.FontType
import com.intermarche.moninter.utils.toJavaArrayList
import com.intermarche.moninter.utils.unsafeLazy


class QuantityPickerDialog : DialogFragment(), OnQuantityPickerListener {

    interface OnDialogInteractionListener {
        fun onQuantityItemPicked(product: Product, newQuantity: Int, oldQuantity: Int)
    }

    private lateinit var product: Product
    private var selectedQuantityIncrementCount: Int = 0

    private val adapter by unsafeLazy { QuantityRecyclerViewAdapter(activity, selectedQuantityIncrementCount).apply { setOnQuantityPickListener(this@QuantityPickerDialog) } }

    private var listener: OnDialogInteractionListener? = null
    private lateinit var recyclerView: RecyclerView
    private lateinit var quantityContent: QuantityContent

    companion object {
        private val TAG = QuantityPickerDialog::class.java.canonicalName
        private const val STATE_RECYCLERVIEW = "STATE_RECYCLERVIEW"
        private const val STATE_ADAPTER = "STATE_ADAPTER"
        private const val ARG_PRODUCT = "product"
        private const val ARG_PRODUCT_QUANTITY_SELECTED = "quantity_selected"

        private fun newInstance(product: Product, quantityIncrementCount: Int?): QuantityPickerDialog {
            val fragment = QuantityPickerDialog()

            fragment.arguments = Bundle().apply {
                putParcelable(ARG_PRODUCT, product)
                putInt(ARG_PRODUCT_QUANTITY_SELECTED, quantityIncrementCount ?: 0)
            }
            return fragment
        }


        fun show(activity: FragmentActivity, product: Product, quantityIncrementCount: Int?) {

            val ft = activity.supportFragmentManager.beginTransaction()
            val prev = activity.supportFragmentManager.findFragmentByTag(TAG)
            if (prev != null) {
                ft.remove(prev)
            }
            ft.commit()

            val newFragment = newInstance(product, quantityIncrementCount)
            newFragment.show(activity.supportFragmentManager, TAG)
        }

    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (arguments != null) {
            product = arguments.getParcelable(ARG_PRODUCT)
            selectedQuantityIncrementCount = arguments.getInt(ARG_PRODUCT_QUANTITY_SELECTED)

        }
    }

    override fun onResume() {
        super.onResume()
        val metrics = resources.displayMetrics
        val width = (metrics.widthPixels * 0.65f).toInt()
        val height = (metrics.heightPixels * 0.69f).toInt()
        dialog.window.setLayout(width, height)
    }


    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.search_quantiy_picker_dialog, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        product.stock.let {
            if (it < 10) {
                val msg = resources.getQuantityString(R.plurals.quantity_picker_insufficient_stock, it, it)
                view.findViewById<TextView>(R.id.search_quantity_picker_msg)?.apply {
                    visibility = View.VISIBLE
                    text = msg
                    typeface = FontProvider.getFont(context, FontType.OPENSANS, Typeface.BOLD) ?: typeface
                }
            }

        }
        view.findViewById<ImageView>(R.id.search_quantity_picker_cancel)?.apply {
            setOnClickListener {
                this@QuantityPickerDialog.dismiss()
            }
        }

        view.findViewById<RecyclerView>(R.id.search_quantity_picker_recylcerview)?.apply {
            val context = this.context
            recyclerView = this
            val items = quantityContent.getItems(product)
            this@QuantityPickerDialog.adapter.setData(items)

            layoutManager = SmoothScrollLinearLayoutManager(context, LinearLayoutManager.VERTICAL, false)
            adapter = this@QuantityPickerDialog.adapter

            addItemDecoration(DividerItemDecoration(context, DividerItemDecoration.VERTICAL))
            smoothScrollToPosition(selectedQuantityIncrementCount)
        }
    }

    override fun onQuantityItemPicked(item: Item) {
        listener?.onQuantityItemPicked(product, item.units, selectedQuantityIncrementCount)
        dismiss()
    }

    override fun onCancelClicked() {
        dismiss()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putParcelable(STATE_RECYCLERVIEW, recyclerView.layoutManager.onSaveInstanceState())
        outState.putParcelableArrayList(STATE_ADAPTER, adapter.onSaveInstanceState().toJavaArrayList())
    }

    override fun onViewStateRestored(savedInstanceState: Bundle?) {
        super.onViewStateRestored(savedInstanceState)
        if (savedInstanceState != null) {
            adapter.onRestoreInstanceState(savedInstanceState.getParcelableArrayList<Item>(STATE_ADAPTER))
            recyclerView.layoutManager.onRestoreInstanceState(savedInstanceState.getParcelable(STATE_RECYCLERVIEW))
        }
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        if (context is OnDialogInteractionListener) {
            listener = context
        } else {
            throw RuntimeException(context.toString() + " must implement OnQuantityPickerListener")
        }
        quantityContent = QuantityContent(context.applicationContext)
    }

    override fun onDetach() {
        super.onDetach()
        listener = null
    }

}
