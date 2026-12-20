package com.replit.quadwebview

import android.annotation.SuppressLint
import android.app.Activity
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.TextView
import androidx.webkit.ProfileStore
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature

class MainActivity : Activity() {

    private data class BrowserPane(
        val address: EditText,
        val go: Button,
        val reload: ImageButton,
        val container: FrameLayout,
        var webView: WebView? = null,
    )

    private val panes = mutableListOf<BrowserPane>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        panes += createPane(R.id.pane_1)
        panes += createPane(R.id.pane_2)
        panes += createPane(R.id.pane_3)
        panes += createPane(R.id.pane_4)
        panes += createPane(R.id.pane_5)
        panes += createPane(R.id.pane_6)

        val scroll = findViewById<View>(R.id.panes_scroll)
        val originalGrid = findViewById<View>(R.id.original_grid)
        val additionalGrid = findViewById<View>(R.id.additional_grid)
        scroll.post {
            val viewportHeight = scroll.height
            if (viewportHeight > 0) {
                originalGrid.layoutParams = originalGrid.layoutParams.apply {
                    height = viewportHeight
                }
                additionalGrid.layoutParams = additionalGrid.layoutParams.apply {
                    height = viewportHeight / 2
                }
            }
        }

        /*
         * WebView.setDataDirectorySuffix() is process-wide and can only be set
         * once per process. It cannot provide six different data directories
         * to six WebViews inside this one Activity.
         *
         * Putting each WebView in an android:process would not solve the layout:
         * an Activity's child views cannot live in another process, and each
         * process would render a separate window. AndroidX WebKit's MULTI_PROFILE
         * API keeps all six sessions isolated in this same Activity.
         */
        if (!WebViewFeature.isFeatureSupported(WebViewFeature.MULTI_PROFILE)) {
            showProfileUnavailableState()
            return
        }

        panes.forEachIndexed { index, pane ->
            setupWebView(pane, index)
        }
    }

    private fun createPane(paneId: Int): BrowserPane {
        val pane = findViewById<FrameLayout>(paneId)
        val toolbar = LinearLayoutFactory.createToolbar(this, pane)
        val address = toolbar.address
        val go = toolbar.go
        val reload = toolbar.reload

        pane.addView(
            toolbar.root,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                dp(42),
            ),
        )

        val webContainer = FrameLayout(this)
        pane.addView(
            webContainer,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT,
            ).apply {
                topMargin = dp(42)
            },
        )

        val browserPane = BrowserPane(address, go, reload, webContainer)
        go.setOnClickListener { loadFromAddress(browserPane) }
        reload.setOnClickListener { browserPane.webView?.reload() }
        address.setOnEditorActionListener { _, actionId, event ->
            val submitted = actionId == EditorInfo.IME_ACTION_GO ||
                actionId == EditorInfo.IME_ACTION_SEARCH ||
                (event?.keyCode == KeyEvent.KEYCODE_ENTER &&
                    event.action == KeyEvent.ACTION_DOWN)
            if (submitted) {
                loadFromAddress(browserPane)
            }
            submitted
        }
        return browserPane
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun setupWebView(pane: BrowserPane, index: Int) {
        val webView = WebView(this)

        // Each WebView receives its own persistent AndroidX WebKit Profile.
        // Cookies, localStorage, cache and other profile data are not shared.
        val profileName = "quadrant-${index + 1}"
        ProfileStore.getInstance().getOrCreateProfile(profileName)
        WebViewCompat.setProfile(webView, profileName)

        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            setSupportZoom(true)
            builtInZoomControls = true
            displayZoomControls = false
            useWideViewPort = true
            loadWithOverviewMode = true
            cacheMode = WebSettings.LOAD_DEFAULT
        }

        webView.webViewClient = object : WebViewClient() {
            override fun onPageStarted(view: WebView, url: String?, favicon: Bitmap?) {
                super.onPageStarted(view, url, favicon)
                if (!url.isNullOrBlank()) {
                    pane.address.setText(url)
                    pane.address.setSelection(pane.address.length())
                }
            }

            override fun shouldOverrideUrlLoading(
                view: WebView,
                request: WebResourceRequest,
            ): Boolean {
                // Returning false keeps links inside this pane.
                return false
            }

            @Suppress("DEPRECATION")
            override fun shouldOverrideUrlLoading(view: WebView, url: String): Boolean {
                return false
            }
        }

        pane.webView = webView
        pane.container.addView(
            webView,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT,
            ),
        )
    }

    private fun loadFromAddress(pane: BrowserPane) {
        val input = pane.address.text.toString().trim()
        if (input.isEmpty()) {
            return
        }

        pane.webView?.loadUrl(toNavigableUrl(input))
    }

    private fun toNavigableUrl(input: String): String {
        val hasScheme = Regex("^[a-zA-Z][a-zA-Z0-9+.-]*://").containsMatchIn(input)
        val candidate = if (hasScheme) input else "https://$input"
        val parsed = Uri.parse(candidate)
        val looksLikeUrl = !input.contains(Regex("\\s")) &&
            !parsed.host.isNullOrBlank() &&
            parsed.scheme in setOf("http", "https")

        return if (looksLikeUrl) {
            candidate
        } else {
            "https://www.google.com/search?q=${Uri.encode(input)}"
        }
    }

    private fun showProfileUnavailableState() {
        panes.forEach { pane ->
            pane.go.isEnabled = false
            pane.reload.isEnabled = false
            val message = TextView(this).apply {
                text = getString(R.string.profile_unavailable)
                gravity = Gravity.CENTER
                setTextColor(getColor(R.color.secondary_text))
                textSize = 13f
                setPadding(dp(12), dp(12), dp(12), dp(12))
            }
            pane.container.addView(
                message,
                FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT,
                ),
            )
        }
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    override fun onDestroy() {
        panes.forEach { pane ->
            pane.webView?.apply {
                stopLoading()
                destroy()
            }
            pane.webView = null
        }
        super.onDestroy()
    }
}

private object LinearLayoutFactory {
    data class ToolbarViews(
        val root: android.widget.LinearLayout,
        val address: EditText,
        val go: Button,
        val reload: ImageButton,
    )

    fun createToolbar(
        activity: MainActivity,
        parent: View,
    ): ToolbarViews {
        val toolbar = android.widget.LinearLayout(activity).apply {
            orientation = android.widget.LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(activity.getColor(R.color.toolbar_background))
            setPadding(activity.dpForFactory(4), 0, activity.dpForFactory(2), 0)
        }

        val address = EditText(activity).apply {
            hint = activity.getString(R.string.address_hint)
            textSize = 12f
            setSingleLine(true)
            maxLines = 1
            imeOptions = EditorInfo.IME_ACTION_GO
            inputType = android.text.InputType.TYPE_CLASS_TEXT or
                android.text.InputType.TYPE_TEXT_VARIATION_URI
            setPadding(activity.dpForFactory(6), 0, activity.dpForFactory(4), 0)
        }
        toolbar.addView(
            address,
            android.widget.LinearLayout.LayoutParams(0, dp(activity, 38), 1f).apply {
                marginEnd = dp(activity, 3)
            },
        )

        val go = Button(activity).apply {
            text = activity.getString(R.string.go)
            textSize = 11f
            minWidth = 0
            minimumWidth = 0
            minHeight = 0
            minimumHeight = 0
            setPadding(0, 0, 0, 0)
        }
        toolbar.addView(
            go,
            android.widget.LinearLayout.LayoutParams(dp(activity, 38), dp(activity, 38)).apply {
                marginEnd = dp(activity, 2)
            },
        )

        val reload = ImageButton(activity).apply {
            setImageResource(android.R.drawable.ic_popup_sync)
            contentDescription = activity.getString(R.string.reload)
            minimumWidth = 0
            minimumHeight = 0
            setPadding(0, 0, 0, 0)
            background = null
        }
        toolbar.addView(
            reload,
            android.widget.LinearLayout.LayoutParams(dp(activity, 34), dp(activity, 38)),
        )

        return ToolbarViews(toolbar, address, go, reload)
    }

    private fun dp(activity: MainActivity, value: Int): Int =
        (value * activity.resources.displayMetrics.density).toInt()
}

private fun MainActivity.dpForFactory(value: Int): Int =
    (value * resources.displayMetrics.density).toInt()
