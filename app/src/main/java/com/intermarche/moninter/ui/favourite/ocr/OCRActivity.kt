package com.intermarche.moninter.ui.favourite.ocr

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Bundle
import android.provider.MediaStore
import androidx.activity.result.contract.ActivityResultContracts.*
import androidx.activity.viewModels
import androidx.core.app.ActivityCompat
import androidx.core.app.ActivityCompat.checkSelfPermission
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.*
import com.google.mlkit.vision.text.Text
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.ActivityOcrBinding
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.favourite.memo.UserMemoCrudUseCase
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.injector
import kotlinx.android.synthetic.main.activity_ocr.*
import timber.log.Timber
import javax.inject.Inject

class OCRActivity : BaseActivity(layoutId = R.layout.activity_ocr) {

    @Inject
    lateinit var ocrViewModelFactory: OCRViewModelFactory
    val viewModel by viewModels<OCRViewModel> { ocrViewModelFactory }

    val bindings: ActivityOcrBinding by bind(R.id.mainOCRLayout)

    companion object {
        const val REQUEST_CODE = 100
        const val REQUEST_OCR = 1013
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this@OCRActivity)

        bindings.lifecycleOwner = this
        initToolbar()
        showTitle(true)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        bindings.model = viewModel

        checkCameraPermission()

        supportFragmentManager.beginTransaction()
            .replace(R.id.root_fragments, OcrImageFragment.newInstance())
            .commit()

        viewModel.onImageCapturedClicked.observe(this, {
            takePicture()
        })

        viewModel.onRetakeImageClicked.observe(this, {
            takePicture()
        })

        viewModel.onRecognitionCompleted.observe(this, { result ->
            result?.let {
                if (it.isEmpty()) {
                    displaySnackbar(R.string.no_text_found)
                } else {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.root_fragments, OcrResultListFragment())
                        .addToBackStack(null)
                        .commit()
                }
            }
        })

        viewModel.onAddMemoItemClicked.observe(this, {
            viewModel.addItemMemo()
            setResult(RESULT_OK)
            finish()
        })

    }

    private fun takePicture() {
        try {
            startActivityForResult(Intent(MediaStore.ACTION_IMAGE_CAPTURE), REQUEST_CODE)
        } catch (e: ActivityNotFoundException) {
            Timber.e("tag", e.message.toString())
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_CODE) {
            val bitmap = data?.extras?.get("data") as Bitmap
            viewModel.imageResult.set(bitmap)
        }
    }

    private fun checkCameraPermission() {
        if (checkSelfPermission(
                this@OCRActivity,
                Manifest.permission.CAMERA
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            requestCameraPermission()
            return
        }
    }

    private fun requestCameraPermission() {
        when {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED -> {

                displaySnackbar(R.string.ocr_permission_granted_text)
            }
            ActivityCompat.shouldShowRequestPermissionRationale(
                this,
                Manifest.permission.CAMERA
            ) -> {
                displaySnackbar(R.string.ocr_permission_granted_requested_text)
                requestPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
            else -> {
                requestPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }
    }

    private val requestPermissionLauncher =
        registerForActivityResult(RequestPermission()) { isGranted: Boolean ->
            if (isGranted) {
                Timber.i("Permission: ", "Granted")
                finish()
                startActivity(intent)
                overridePendingTransition(0, 0)
            } else {
                Timber.i("Permission: ", "Denied")
                displaySnackbar(R.string.ocr_permission_granted_refused_text)
                finish()
            }
        }
}

fun Text.recognitionProcess(): List<String> {
    val blocks = this.textBlocks

    val list: MutableList<String> = mutableListOf()
    for (i in blocks.indices) {
        val lines = blocks[i].lines
        for (j in lines.indices) {
            val elements = lines[j].elements
            for (k in elements.indices) {
                elements[k].text
                Timber.d(OCRActivity@ this::javaClass.name, elements[k].text)
                list.add(elements[k].text)
                Timber.d(OCRActivity@ this::javaClass.name, list.toString())
            }
        }
    }
    return list.toList()
}
