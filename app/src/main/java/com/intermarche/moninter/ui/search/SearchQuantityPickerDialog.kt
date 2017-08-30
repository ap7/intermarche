package com.intermarche.moninter.ui.search

import android.app.Activity
import android.app.DialogFragment
import android.content.Context
import android.graphics.Typeface
import android.os.Bundle
import android.support.v7.widget.DividerItemDecoration
import android.support.v7.widget.LinearLayoutManager
import android.support.v7.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.data.Product
import com.intermarche.moninter.ui.search.QuantityContent.Item
import com.intermarche.moninter.ui.search.QuantityRecyclerViewAdapter.OnQuantityPickerListener
import com.intermarche.moninter.utils.FontProvider
import com.intermarche.moninter.utils.FontProvider.FontType
import com.intermarche.moninter.utils.inflate
import org.parceler.Parcels
import kotlin.LazyThreadSafetyMode.NONE


class SearchQuantityPickerDialog : DialogFragment(), OnQuantityPickerListener {

    interface OnDialogInteractionListener {
        fun onQuantityItemPicked(quantityItem: Item, position: Int)
    }

    private lateinit var product: Product
    private var position: Int = -1
    private var itemSelected: Int = 0

    private val adapter by lazy(NONE) { QuantityRecyclerViewAdapter(activity, itemSelected).apply { setOnQuantityPickListener(this@SearchQuantityPickerDialog) } }

    private var listener: OnDialogInteractionListener? = null
    private lateinit var recyclerView: RecyclerView

    companion object {
        private val TAG = SearchQuantityPickerDialog::class.java.canonicalName
        private const val STATE_RECYCLERVIEW = "STATE_RECYCLERVIEW"
        private const val STATE_ADAPTER = "STATE_ADAPTER"
        private const val ARG_PRODUCT = "product"
        private const val ARG_PRODUCT_POSITION = "position"
        private const val ARG_PRODUCT_QUANTITY_SELECTED = "quantity_selected"

        private fun newInstance(position: Int, product: Product, quantity: Int?): SearchQuantityPickerDialog {
            val fragment = SearchQuantityPickerDialog()

            fragment.arguments = Bundle().apply {
                putParcelable(ARG_PRODUCT, Parcels.wrap(product))
                putInt(ARG_PRODUCT_POSITION, position)
                putInt(ARG_PRODUCT_QUANTITY_SELECTED, quantity ?: 0)
            }
            return fragment
        }


        fun show(activity: Activity, position: Int, product: Product, quantity: Int?) {

            val ft = activity.fragmentManager.beginTransaction()
            val prev = activity.fragmentManager.findFragmentByTag(TAG)
            if (prev != null) {
                ft.remove(prev)
            }
            ft.commit()

            val newFragment = SearchQuantityPickerDialog.newInstance(position, product, quantity)
            newFragment.show(activity.fragmentManager, TAG)
        }

    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (arguments != null) {
            product = Parcels.unwrap(arguments.getParcelable(ARG_PRODUCT))
            position = arguments.getInt(ARG_PRODUCT_POSITION)
            itemSelected = arguments.getInt(ARG_PRODUCT_QUANTITY_SELECTED)

        }
    }

    override fun onResume() {
        super.onResume()
        val metrics = resources.displayMetrics
        val width = (metrics.widthPixels * 0.65f).toInt()
        val height = (metrics.heightPixels * 0.69f).toInt()
        dialog.window.setLayout(width, height)
    }


    override fun onCreateView(inflater: LayoutInflater?, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        val view = activity.inflate(R.layout.search_quantiy_picker_dialog, container, false)
        product.stock?.let {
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
                this@SearchQuantityPickerDialog.dismiss()
            }
        }

        view.findViewById<RecyclerView>(R.id.search_quantity_picker_recylcerview)?.apply {
            val context = this.context
            recyclerView = this
            var footerQuantityString: String? = null
            product.stock?.let { footerQuantityString = resources.getQuantityString(R.plurals.quantity_picker_insufficient_stock, it, it) }
            val items = QuantityContent.getItems(product, footerQuantityString)
            this@SearchQuantityPickerDialog.adapter.setData(items)

            layoutManager = SmoothScrollLinearLayoutManager(context, LinearLayoutManager.VERTICAL, false)
            adapter = this@SearchQuantityPickerDialog.adapter

            addItemDecoration(DividerItemDecoration(context, DividerItemDecoration.VERTICAL))
            smoothScrollToPosition(itemSelected)
        }
        return view
    }

    override fun onQuantityItemPicked(item: Item) {
        listener?.onQuantityItemPicked(item, position)
        dismiss()
    }

    override fun onCancelClicked() {
        dismiss()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putParcelable(STATE_RECYCLERVIEW, recyclerView.layoutManager.onSaveInstanceState())
        outState.putParcelable(STATE_ADAPTER, adapter.onSaveInstanceState())
    }

    override fun onViewStateRestored(savedInstanceState: Bundle?) {
        super.onViewStateRestored(savedInstanceState)
        if (savedInstanceState != null) {
            adapter.onRestoreInstanceState(savedInstanceState.getParcelable(STATE_ADAPTER))
            recyclerView.layoutManager.onRestoreInstanceState(savedInstanceState.getParcelable(STATE_RECYCLERVIEW))
        }
    }

    override fun onAttach(context: Context?) {
        super.onAttach(context)
        if (context is OnDialogInteractionListener) {
            listener = context
        } else {
            throw RuntimeException(context!!.toString() + " must implement OnQuantityPickerListener")
        }
    }

    override fun onDetach() {
        super.onDetach()
        listener = null
    }

}
