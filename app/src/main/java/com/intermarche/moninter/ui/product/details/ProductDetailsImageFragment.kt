package com.intermarche.moninter.ui.product.details

import android.os.Bundle
import android.os.Parcelable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.Keep
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.BaseFragment
import com.intermarche.moninter.ui.shared.views.ImageOption
import com.intermarche.moninter.ui.shared.views.loadResource
import com.intermarche.moninter.ui.shared.views.loadUrl
import com.intermarche.moninter.ui.utils.requiredArguments
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import kotlinx.android.parcel.Parcelize
import kotlinx.android.synthetic.main.product_details_header_images.view.*

class ProductDetailsImageFragment : BaseFragment() {

    companion object {
        fun newInstance(viewModel: ProductDetailsImageFragmentViewHolder) =
            ProductDetailsImageFragment().apply {
                arguments = Bundle().apply { putParcelable(VIEW_MODEL, viewModel) }
            }

        private const val VIEW_MODEL = "view model"
    }

    // ================================================
    // Fields
    // ================================================

    var viewModel: ProductDetailsImageFragmentViewHolder? = null

    // ================================================
    // Lifecycle
    // ================================================

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.appComponent().inject(this)
        super.onCreate(savedInstanceState)
        requiredArguments {
            viewModel = getParcelable(VIEW_MODEL)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        val view = inflater.inflate(R.layout.product_details_header_images, container, false)
        viewModel?.let { viewModel ->
            if (viewModel.imageUrls.isEmpty()) {
                view.product_details_image.loadResource(
                    R.drawable.ic_product_error
                )
            } else {
                view.product_details_image.loadUrl(
                    viewModel.imageUrls[viewModel.position],
                    ImageOption.placeholder(R.drawable.bg_product_placeholder),
                    ImageOption.error(R.drawable.ic_product_error)
                )
                if (viewModel.isClickable) {
                    view.setOnClickListener {
                        tagManager.tagImageProductClick()
                        this.activity?.let { it1 ->
                            ProductImageZoomActivity.createIntent(
                                it1,
                                viewModel.imageUrls.toTypedArray(),
                                viewModel.position
                            )
                        }?.let { it2 -> goTo(it2) }
                    }
                }
                view.product_details_image.alpha = if (viewModel.gray) 0.5F else 1.0F
            }
        }

        return view
    }
}

@Parcelize
@Keep
data class ProductDetailsImageFragmentViewHolder(
    val imageUrls: List<String>,
    val position: Int,
    val isClickable: Boolean,
    val gray: Boolean
) : Parcelable
