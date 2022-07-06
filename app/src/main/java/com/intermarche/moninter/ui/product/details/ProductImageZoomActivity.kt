package com.intermarche.moninter.ui.product.details

import android.os.Bundle
import android.widget.ImageButton
import androidx.fragment.app.FragmentActivity
import androidx.viewpager.widget.ViewPager
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.pixelcan.inkpageindicator.InkPageIndicator

class ProductImageZoomActivity : BaseActivity(layoutId = R.layout.product_details_image_zoom) {

    companion object {
        private const val EXTRA_IMAGE_URLS = "EXTRA_IMAGE_URLS"
        private const val EXTRA_POSITION = "EXTRA_POSITION"

        fun createIntent(
            source: FragmentActivity,
            imageUrls: Array<String>,
            position: Int,
        ) = source.intentFor<ProductImageZoomActivity>()
            .putExtra(EXTRA_IMAGE_URLS, imageUrls)
            .putExtra(EXTRA_POSITION, position)
    }

    private val pagerIndicator by bindView<InkPageIndicator>(R.id.product_image_pager_indicator)
    private val pagerView by bindView<ViewPager>(R.id.product_image_pager)
    private val closeButton by bindView<ImageButton>(R.id.close_button)
    var imageUrls: List<String>? = null
    var position: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)

        if (intent.hasExtra(EXTRA_IMAGE_URLS)) {
            imageUrls = intent.getStringArrayExtra(EXTRA_IMAGE_URLS)?.asList()
        }

        if (intent.hasExtra(EXTRA_POSITION)) {
            position = intent.getIntExtra(EXTRA_POSITION, 0)
        }

        pagerView.adapter = ProductDetailsFragmentPagerAdapter(
            imageUrls,
            supportFragmentManager,
            isClickable = false,
            gray = false
        )
        imageUrls?.let { if (it.size > 1) pagerIndicator.setViewPager(pagerView) }

        pagerView.currentItem = position

        closeButton.setOnClickListener { onBackPressed() }
    }
}
