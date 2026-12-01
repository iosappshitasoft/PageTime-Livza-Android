package com.cashgate.chobi.Zego.Screenshare

import android.content.res.Resources
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.WebView
import android.widget.ImageView
import androidx.core.content.ContextCompat
import com.cashgate.chobi.R
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment


class TipsBottomSheetScreenShare : BottomSheetDialogFragment() {

    private lateinit var webView: WebView
    private lateinit var closeBtn: ImageView
    private lateinit var progressBar: android.widget.ProgressBar

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.bottomsheet_tips_screenshare, container, false)

        webView = view.findViewById(R.id.webView)
        closeBtn = view.findViewById(R.id.ivClose)
        progressBar = view.findViewById(R.id.progressBar)

        closeBtn.setOnClickListener { dismiss() }

        setupWebView()

        return view
    }

    private fun setupWebView() {
        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.settings.loadWithOverviewMode = true
        webView.settings.useWideViewPort = true

        webView.setBackgroundColor(
            ContextCompat.getColor(requireContext(), R.color.surface_color)
        )

        webView.webViewClient = object : android.webkit.WebViewClient() {
            override fun onPageStarted(
                view: WebView,
                url: String,
                favicon: android.graphics.Bitmap?
            ) {
                super.onPageStarted(view, url, favicon)
                progressBar.visibility = View.VISIBLE
                webView.visibility = View.INVISIBLE
            }

            override fun onPageFinished(view: WebView, url: String) {
                super.onPageFinished(view, url)
                progressBar.visibility = View.GONE
                webView.visibility = View.VISIBLE
            }

            override fun onReceivedError(
                view: WebView,
                request: android.webkit.WebResourceRequest,
                error: android.webkit.WebResourceError
            ) {
                super.onReceivedError(view, request, error)
                progressBar.visibility = View.GONE
                webView.visibility = View.VISIBLE
            }
        }

        webView.loadUrl("https://d2bocnify50str.cloudfront.net/filter_tips/tip.html")
    }

    override fun onStart() {
        super.onStart()
        val dialog = dialog as BottomSheetDialog
        val bottomSheet =
            dialog.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
        bottomSheet?.let {
            val behavior = BottomSheetBehavior.from(it)
            val screenHeight = Resources.getSystem().displayMetrics.heightPixels
            val halfHeight = (screenHeight * 0.6).toInt()
            it.layoutParams.height = halfHeight
            behavior.state = BottomSheetBehavior.STATE_EXPANDED
            behavior.peekHeight = halfHeight
        }
    }
}