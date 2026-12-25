package com.phstudio.freetv.player

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.OnBackPressedCallback
import com.phstudio.freetv.databinding.ActivityHtmlBinding
import com.phstudio.freetv.ui.EdgeToEdgeActivity

class HTMLActivity : EdgeToEdgeActivity() {
    override val videoScreen = true
    private lateinit var binding: ActivityHtmlBinding
    private val webView get() = binding.wvHtml
    private val chrome = VideoChromeClient()
    private var fullscreenView: View? = null
    private val navigateBack = object : OnBackPressedCallback(false) {
        override fun handleOnBackPressed() {
            if (fullscreenView != null) chrome.onHideCustomView()
            else webView.goBack()
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHtmlBinding.inflate(layoutInflater)
        setContentView(binding.root)
        onBackPressedDispatcher.addCallback(this, navigateBack)
        webView.webViewClient = object : WebViewClient() {
            override fun doUpdateVisitedHistory(view: WebView, url: String?, isReload: Boolean) {
                updateBackNavigation()
            }

            override fun onPageFinished(view: WebView, url: String?) {
                updateBackNavigation()
            }
        }
        webView.webChromeClient = chrome
        webView.settings.javaScriptEnabled = true
        if (savedInstanceState == null || webView.restoreState(savedInstanceState) == null) {
            val url = intent.getStringExtra("Url")
            if (url.isNullOrBlank()) finish() else webView.loadUrl(url)
        }
        updateBackNavigation()
    }

    private fun updateBackNavigation() {
        navigateBack.isEnabled = fullscreenView != null || webView.canGoBack()
    }

    private inner class VideoChromeClient : WebChromeClient() {
        private var callback: CustomViewCallback? = null

        override fun onShowCustomView(view: View, customViewCallback: CustomViewCallback) {
            if (fullscreenView != null) {
                customViewCallback.onCustomViewHidden()
                return
            }
            fullscreenView = view
            callback = customViewCallback
            binding.root.addView(view, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
            webView.visibility = View.INVISIBLE
            setFullscreen(true)
            updateBackNavigation()
        }

        override fun onHideCustomView() {
            val view = fullscreenView ?: return
            fullscreenView = null
            binding.root.removeView(view)
            webView.visibility = View.VISIBLE
            setFullscreen(false)
            updateBackNavigation()
            val hidden = callback
            callback = null
            hidden?.onCustomViewHidden()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        webView.saveState(outState)
        super.onSaveInstanceState(outState)
    }

    override fun onResume() {
        super.onResume()
        webView.onResume()
    }

    override fun onPause() {
        webView.onPause()
        super.onPause()
    }

    override fun onDestroy() {
        chrome.onHideCustomView()
        binding.root.removeView(webView)
        webView.stopLoading()
        webView.webChromeClient = null
        webView.destroy()
        super.onDestroy()
    }
}
