package com.intermarche.moninter.ui.search

import android.app.Activity
import android.app.DialogFragment
import android.content.Context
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
import com.intermarche.moninter.utils.inflate
import org.parceler.Parcels
import kotlin.LazyThreadSafetyMode.NONE


class SearchQuantityPickerDialog : DialogFragment(), OnQuantityPickerListener {

    interface OnDialogInteractionListener {
        fun onQuantityItemPicked(quantityItem: Item, position: Int)
    }

    private lateinit var product: Product
    private var position: Int = -1

    private val adapter by lazy(NONE) { QuantityRecyclerViewAdapter(context).apply { setOnQuantityPickListener(this@SearchQuantityPickerDialog) } }

    private var listener: OnDialogInteractionListener? = null
    private lateinit var recyclerView: RecyclerView

    companion object {
        private val TAG = SearchQuantityPickerDialog::class.java.canonicalName
        private const val STATE_RECYCLERVIEW = "STATE_RECYCLERVIEW"
        private const val STATE_ADAPTER = "STATE_ADAPTER"
        private const val ARG_PRODUCT = "product"
        private const val ARG_PRODUCT_POSITION = "position"

        fun newInstance(position: Int, product: Product): SearchQuantityPickerDialog {
            val fragment = SearchQuantityPickerDialog()

            fragment.arguments = Bundle().apply {
                putParcelable(ARG_PRODUCT, Parcels.wrap(product))
                putInt(ARG_PRODUCT_POSITION, position)
            }
            return fragment
        }


        fun show(activity: Activity, position: Int, product: Product) {
            //	    mStackLevel++;

            val ft = activity.fragmentManager.beginTransaction()
            val prev = activity.fragmentManager.findFragmentByTag(TAG)
            if (prev != null) {
                ft.remove(prev)
            }
            ft.addToBackStack(null)
            ft.commit()
            val fm = activity.fragmentManager

            val newFragment = SearchQuantityPickerDialog.newInstance(position, product)
            newFragment.show(fm, TAG)
        }

    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (arguments != null) {
            product = Parcels.unwrap(arguments.getParcelable(ARG_PRODUCT))
            position = arguments.getInt(ARG_PRODUCT_POSITION)
        }
    }

    override fun onResume() {
        super.onResume()
        val metrics = resources.displayMetrics
        val width = (metrics.widthPixels * 0.70f).toInt()
        val height = (metrics.heightPixels * 0.75f).toInt()
//        val width = resources.getDimensionPixelSize(R.dimen.search_product_quantity_dialog_width)
//        val height = resources.getDimensionPixelSize(R.dimen.search_product_quantity_dialog_height)
        dialog.window.setLayout(width, height)
    }


    override fun onCreateView(inflater: LayoutInflater?, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        val view = activity.inflate(R.layout.search_quantiy_picker_dialog, container, false)

        if (product.stock < 10) {
            val msg = resources.getQuantityString(R.plurals.quantity_picker_insufficient_stock, product.stock, product.stock)
            view.findViewById<TextView>(R.id.search_quantity_picker_msg)?.apply {
                visibility = View.VISIBLE
                text = msg
//                typeface = openSansBold ?: typeface
                //                title.apply {
//                    typeface = openSansBold ?: typeface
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
            val items = QuantityContent.getItems(context, product)
            this@SearchQuantityPickerDialog.adapter.setData(items)

            layoutManager = LinearLayoutManager(context)
            adapter = this@SearchQuantityPickerDialog.adapter
            addItemDecoration(DividerItemDecoration(rootView.context, DividerItemDecoration.VERTICAL).apply {
                setDrawable(rootView.context.getDrawable(R.drawable.recyclerview_horizontal_divider))
            })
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
