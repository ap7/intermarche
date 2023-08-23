package com.intermarche.moninter.ui.product.details

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import com.intermarche.moninter.ui.BaseFragmentPagerAdapter

class ProductDetailsFragmentPagerAdapter(
    imageUrls: List<String>?,
    fragmentManager: FragmentManager,
    isClickable: Boolean = true,
    gray: Boolean = false,
) : BaseFragmentPagerAdapter(fragmentManager) {

    val images = imageUrls?.let {
        it.map { imageUrl ->
            ProductDetailsImageFragmentViewHolder(
                imageUrls,
                it.indexOf(imageUrl),
                isClickable,
                gray,
            )
        }
    } ?: listOf(ProductDetailsImageFragmentViewHolder(listOf(), 0, false, gray))

    override fun getItem(position: Int): Fragment =
        ProductDetailsImageFragment.newInstance(images[position])

    override fun getCount() = images.size
}
