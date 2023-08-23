package com.intermarche.moninter.ui.tos

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.LinearLayout
import android.widget.ProgressBar
import androidx.fragment.app.Fragment
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.intermarche.moninter.R
import com.intermarche.moninter.R.layout
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ui.tos.ToSWebView.OnScrollListener
import com.intermarche.moninter.utils.android.toHtmlSpanned
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.hide
import com.intermarche.moninter.utils.show
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import timber.log.Timber

abstract class BaseTosFragment<T : TosViewModel> : Fragment() {
    private val webView by bindView<ToSWebView>(R.id.loyalty_tos_webview)
    private val errorLayout by bindView<LinearLayout>(R.id.loyalty_tos_error_layout)
    private val loader by bindView<ProgressBar>(R.id.loyalty_tos_loader)
    private val fabScroll by bindView<FloatingActionButton>(R.id.fab_scroll)

    abstract val viewModel: T
    private val compositeDisposable = CompositeDisposable()

    private var scrollListener: OnScrollListener? = null

    abstract fun inject()
    override fun onCreate(savedInstanceState: Bundle?) {
        inject()
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        return inflater.inflate(layout.tos_fragment, container, false)
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        scrollListener = context as? OnScrollListener
    }

    override fun onStop() {
        super.onStop()
        scrollListener = null
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(
                view: WebView,
                request: WebResourceRequest,
            ): Boolean {
                view.loadUrl(request.url.toString())
                return true
            }
        }
        webView.settings.javaScriptEnabled = true
        loadTermsOfUse()
        errorLayout.setOnClickListener { loadTermsOfUse() }
        fabScroll.setOnClickListener { webView.goToBottom() }
    }

    private fun loadTermsOfUse() {
        compositeDisposable += viewModel.observeTermsOfService()
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .doOnSubscribe {
                loader.show()
                errorLayout.hide()
            }
            .doOnSuccess { loader.hide() }
            .subscribe(
                { rawToS ->
                    webView.loadDataWithBaseURL(
                        null,
                        rawToS.toHtmlSpanned().toString(),
                        "text/html",
                        "utf-8",
                        null,
                    )
                    scrollListener?.let {
                        if (isAdded) {
                            webView.setOnScrollListener(it)
                        }
                    }
                },
                {
                    Timber.e("Failed to load Terms of service")
                    loader.hide()
                    errorLayout.show()
                },
            )
    }

    override fun onDestroy() {
        super.onDestroy()
        compositeDisposable.clear()
    }
}
