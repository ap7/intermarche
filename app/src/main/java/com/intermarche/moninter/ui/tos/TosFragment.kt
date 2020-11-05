package com.intermarche.moninter.ui.tos

import android.os.Bundle
import com.intermarche.moninter.utils.injector
import javax.inject.Inject

class TosFragment : BaseTosFragment<TosViewModel>(){

    @Inject
    lateinit var  viewModelFactory: TosViewModelFactory
    override val viewModel by lazy {
        viewModelFactory.supply()
    }

    override fun inject() {
        injector.appComponent().inject(this)

    }


}