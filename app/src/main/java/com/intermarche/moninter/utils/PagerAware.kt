package com.intermarche.moninter.utils

/**
 * Interface for elements inside a pager, in order to be notified when page is selected
 */
interface PagerAware {

    /**
     * When page is selected
     */
    fun onPageSelected()
}
