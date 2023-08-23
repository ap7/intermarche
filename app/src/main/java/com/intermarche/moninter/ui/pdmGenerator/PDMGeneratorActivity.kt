package com.intermarche.moninter.ui.pdmGenerator

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.viewModels
import androidx.core.content.FileProvider
import androidx.lifecycle.Observer
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.PdmGeneratorLayoutBinding
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.utils.error.toCommonErrorString
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.injector
import java.io.File
import javax.inject.Inject

class PDMGeneratorActivity : BaseActivity(layoutId = R.layout.pdm_generator_layout) {

    @Inject
    lateinit var pdmGeneratorViewModelFactory: PDMGeneratorViewModelFactory

    private val viewModel by viewModels<PDMGeneratorViewModel> { pdmGeneratorViewModelFactory }

    private val bindings by bind<PdmGeneratorLayoutBinding>(R.id.pdm_generator_layout)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        setSupportActionBar(toolbar)
        bindings.model = viewModel
        viewModel.successFileCreation.observe(
            this,
            Observer {
                shareFile(file = it)
            },
        )
        viewModel.failedFileCreation.observe(
            this,
            Observer {
                displaySnackbar(
                    messageString = it.toCommonErrorString(resources = resources),
                    duration = Snackbar.LENGTH_LONG,
                )
            },
        )
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }

    private fun shareFile(file: File) {
        val intentShareFile = Intent(Intent.ACTION_SEND)
        if (file.exists()) {
            intentShareFile.type = "text/*"
            intentShareFile.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            val fileURI: Uri = FileProvider.getUriForFile(
                this,
                "${BuildConfig.APPLICATION_ID}.LocalFileProvider",
                file,
            )
            intentShareFile.putExtra(Intent.EXTRA_STREAM, fileURI)
            intentShareFile.putExtra(Intent.EXTRA_SUBJECT, "PDM")
            startActivity(Intent.createChooser(intentShareFile, "partage de fichier"))
        }
    }
}
