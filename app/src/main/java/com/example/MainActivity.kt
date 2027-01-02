package com.example

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.net.http.SslError
import android.os.Bundle
import android.os.Message
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.SslErrorHandler
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import com.example.ui.theme.ChianHomesTheme
import java.io.ByteArrayInputStream
import java.io.FilterInputStream
import java.io.IOException
import java.io.InputStream

private const val LOCAL_DOCS_HOST = "local.chianhomes.com"
private const val LOCAL_DOCS_ENTRY_URL = "https://$LOCAL_DOCS_HOST/index.html"
private const val APP_UA_MARKER = "ChianHomesAndroidApp"
private const val WEBVIEW_BG_CREAM = 0xFFFAF6F0.toInt()

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val view = LocalView.current
            if (!view.isInEditMode) {
                SideEffect {
                    val insetsController = WindowCompat.getInsetsController(window, view)
                    insetsController.isAppearanceLightStatusBars = true
                    insetsController.isAppearanceLightNavigationBars = true
                }
            }

            ChianHomesTheme(darkTheme = false) {
                ChianHomesDocsPreview()
            }
        }
    }
}

private class BoundedInputStream(
    input: InputStream,
    private var remaining: Long,
) : FilterInputStream(input) {
    override fun read(): Int {
        if (remaining <= 0L) return -1
        val b = super.read()
        if (b != -1) remaining -= 1L
        return b
    }

    override fun read(b: ByteArray, off: Int, len: Int): Int {
        if (remaining <= 0L) return -1
        val toRead = minOf(len.toLong(), remaining).toInt()
        val count = super.read(b, off, toRead)
        if (count > 0) remaining -= count.toLong()
        return count
    }
}

private fun skipFully(stream: InputStream, bytesToSkip: Long) {
    var left = bytesToSkip
    while (left > 0L) {
        val skipped = stream.skip(left)
        if (skipped > 0L) {
            left -= skipped
        } else {
            if (stream.read() == -1) break
            left -= 1L
        }
    }
}

private fun guessMimeType(path: String): Pair<String, String?> {
    return when (path.substringAfterLast('.', "").lowercase()) {
        "html", "htm" -> "text/html" to "UTF-8"
        "css" -> "text/css" to "UTF-8"
        "js", "mjs" -> "application/javascript" to "UTF-8"
        "json" -> "application/json" to "UTF-8"
        "svg" -> "image/svg+xml" to "UTF-8"
        "png" -> "image/png" to null
        "jpg", "jpeg" -> "image/jpeg" to null
        "webp" -> "image/webp" to null
        "gif" -> "image/gif" to null
        "ico" -> "image/x-icon" to null
        "mp4" -> "video/mp4" to null
        "mp3" -> "audio/mpeg" to null
        "m4a" -> "audio/mp4" to null
        "woff2" -> "font/woff2" to null
        "woff" -> "font/woff" to null
        "ttf" -> "font/ttf" to null
        else -> "application/octet-stream" to null
    }
}

/**
 * Serves files from the bundled workspace `docs/` directory over a virtual HTTPS origin
 * (`https://local.chianhomes.com/...`) with HTTP 206 Range support for local HTML5 video & audio.
 */
private fun serveLocalDocAsset(
    context: Context,
    request: WebResourceRequest,
): WebResourceResponse? {
    val uri = request.url ?: return null
    if (!uri.host.equals(LOCAL_DOCS_HOST, ignoreCase = true)) return null

    val rawPath = uri.path.orEmpty().trimStart('/').ifEmpty { "index.html" }
    val normalizedPath = Uri.decode(rawPath).trimStart('/')
    if (normalizedPath.contains("..")) {
        return WebResourceResponse("text/plain", "UTF-8", 403, "Forbidden", emptyMap(), ByteArrayInputStream(ByteArray(0)))
    }

    val (mimeType, encoding) = guessMimeType(normalizedPath)
    val rangeHeader = request.requestHeaders
        ?.entries
        ?.firstOrNull { it.key.equals("Range", ignoreCase = true) }
        ?.value

    if (!rangeHeader.isNullOrBlank() && rangeHeader.startsWith("bytes=", ignoreCase = true)) {
        try {
            val afd = context.assets.openFd(normalizedPath)
            val totalLen = afd.length
            val spec = rangeHeader.substringAfter("bytes=").substringBefore(",").trim()
            val parts = spec.split("-")
            val start = parts.getOrNull(0)?.toLongOrNull() ?: 0L
            val requestedEnd = parts.getOrNull(1)?.toLongOrNull()
            val end = minOf(requestedEnd ?: (totalLen - 1L), totalLen - 1L)
            if (start in 0L..end && totalLen > 0L) {
                val rangeLen = end - start + 1L
                val stream = afd.createInputStream()
                skipFully(stream, start)
                return WebResourceResponse(
                    mimeType,
                    encoding,
                    206,
                    "Partial Content",
                    mapOf(
                        "Accept-Ranges" to "bytes",
                        "Content-Range" to "bytes $start-$end/$totalLen",
                        "Content-Length" to rangeLen.toString(),
                        "Cache-Control" to "no-cache",
                    ),
                    BoundedInputStream(stream, rangeLen),
                )
            } else {
                afd.close()
            }
        } catch (_: IOException) {
            // Fall through to full 200 OK stream for compressed assets
        }
    }

    return try {
        val headers = mutableMapOf(
            "Accept-Ranges" to "bytes",
            "Cache-Control" to "no-cache",
        )
        runCatching {
            context.assets.openFd(normalizedPath).use { afd ->
                headers["Content-Length"] = afd.length.toString()
            }
        }
        WebResourceResponse(
            mimeType,
            encoding,
            200,
            "OK",
            headers,
            context.assets.open(normalizedPath),
        )
    } catch (_: IOException) {
        WebResourceResponse(
            "text/plain",
            "UTF-8",
            404,
            "Not Found",
            emptyMap(),
            ByteArrayInputStream(ByteArray(0)),
        )
    }
}

private fun shouldStayInWebView(uri: Uri): Boolean {
    val scheme = uri.scheme?.lowercase().orEmpty()
    if (scheme != "http" && scheme != "https") return false
    val host = uri.host?.lowercase().orEmpty()
    return host == LOCAL_DOCS_HOST ||
        host == "chianhomes.com" ||
        host.endsWith(".chianhomes.com") ||
        host == "bookhotel.kiotviet.vn"
}

private fun openExternally(context: Context, uri: Uri) {
    val scheme = uri.scheme?.lowercase().orEmpty()
    try {
        if (scheme == "intent") {
            val intent = Intent.parseUri(uri.toString(), Intent.URI_INTENT_SCHEME)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        } else {
            val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    } catch (_: Exception) {
        // Ignore if no handler app is installed on device
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun ChianHomesDocsPreview() {
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var canGoBack by remember { mutableStateOf(false) }
    var loadProgress by remember { mutableIntStateOf(0) }
    var isLoading by remember { mutableStateOf(true) }

    BackHandler(enabled = canGoBack) {
        webViewRef?.goBack()
    }

    DisposableEffect(Unit) {
        onDispose {
            webViewRef?.destroy()
            webViewRef = null
        }
    }

    val spinTransition = rememberInfiniteTransition(label = "refresh_spin")
    val spinDegrees by spinTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "refresh_angle",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        AndroidView(
            modifier = Modifier
                .fillMaxSize()
                .testTag("chianhomes_webview"),
            factory = { ctx ->
                WebView(ctx).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT,
                    )
                    setBackgroundColor(WEBVIEW_BG_CREAM)

                    settings.apply {
                        javaScriptEnabled = true
                        domStorageEnabled = true
                        databaseEnabled = true
                        allowFileAccess = true
                        loadWithOverviewMode = true
                        useWideViewPort = true
                        setSupportZoom(true)
                        builtInZoomControls = true
                        displayZoomControls = false
                        setSupportMultipleWindows(true)
                        javaScriptCanOpenWindowsAutomatically = true
                        mediaPlaybackRequiresUserGesture = false
                        mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                        cacheMode = WebSettings.LOAD_DEFAULT
                        userAgentString = "$userAgentString $APP_UA_MARKER"
                    }

                    val mainWebView = this
                    CookieManager.getInstance().apply {
                        setAcceptCookie(true)
                        setAcceptThirdPartyCookies(mainWebView, true)
                    }

                    webViewClient = object : WebViewClient() {
                        override fun shouldInterceptRequest(
                            view: WebView?,
                            request: WebResourceRequest?,
                        ): WebResourceResponse? {
                            if (request != null) {
                                val localResponse = serveLocalDocAsset(ctx, request)
                                if (localResponse != null) return localResponse
                            }
                            return super.shouldInterceptRequest(view, request)
                        }

                        override fun shouldOverrideUrlLoading(
                            view: WebView?,
                            request: WebResourceRequest?,
                        ): Boolean {
                            val uri = request?.url ?: return false
                            return if (shouldStayInWebView(uri)) {
                                false
                            } else {
                                openExternally(ctx, uri)
                                true
                            }
                        }

                        override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                            super.onPageStarted(view, url, favicon)
                            isLoading = true
                            canGoBack = view?.canGoBack() == true
                        }

                        override fun onPageFinished(view: WebView?, url: String?) {
                            super.onPageFinished(view, url)
                            isLoading = false
                            loadProgress = 100
                            canGoBack = view?.canGoBack() == true
                        }

                        override fun onReceivedSslError(
                            view: WebView?,
                            handler: SslErrorHandler?,
                            error: SslError?,
                        ) {
                            handler?.cancel()
                        }
                    }

                    webChromeClient = object : WebChromeClient() {
                        override fun onProgressChanged(view: WebView?, newProgress: Int) {
                            super.onProgressChanged(view, newProgress)
                            loadProgress = newProgress
                            isLoading = newProgress in 1..99
                        }

                        override fun onCreateWindow(
                            view: WebView?,
                            isDialog: Boolean,
                            isUserGesture: Boolean,
                            resultMsg: Message?,
                        ): Boolean {
                            val href = view?.hitTestResult?.extra
                            if (!href.isNullOrBlank()) {
                                val uri = Uri.parse(href)
                                if (shouldStayInWebView(uri)) {
                                    mainWebView.loadUrl(href)
                                } else {
                                    openExternally(ctx, uri)
                                }
                                return false
                            }
                            val tempWebView = WebView(ctx).apply {
                                webViewClient = object : WebViewClient() {
                                    override fun shouldOverrideUrlLoading(
                                        popupView: WebView?,
                                        request: WebResourceRequest?,
                                    ): Boolean {
                                        val uri = request?.url ?: return true
                                        if (shouldStayInWebView(uri)) {
                                            mainWebView.loadUrl(uri.toString())
                                        } else {
                                            openExternally(ctx, uri)
                                        }
                                        popupView?.destroy()
                                        return true
                                    }
                                }
                            }
                            val transport = resultMsg?.obj as? WebView.WebViewTransport ?: return false
                            transport.webView = tempWebView
                            resultMsg.sendToTarget()
                            return true
                        }
                    }

                    webViewRef = this
                    loadUrl(LOCAL_DOCS_ENTRY_URL)
                }
            },
            update = { webView ->
                webViewRef = webView
            },
        )

        AnimatedVisibility(
            visible = isLoading && loadProgress in 1..99,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth(),
        ) {
            LinearProgressIndicator(
                progress = { (loadProgress / 100f).coerceIn(0f, 1f) },
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp),
            )
        }

        // Translucent floating Refresh button (48.dp touch target)
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.56f),
            border = BorderStroke(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.50f),
            ),
            shadowElevation = 4.dp,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(end = 14.dp, bottom = 78.dp),
        ) {
            IconButton(
                onClick = {
                    val wv = webViewRef ?: return@IconButton
                    isLoading = true
                    wv.reload()
                },
                modifier = Modifier.testTag("webview_refresh_button"),
            ) {
                Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = stringResource(R.string.cd_webview_refresh),
                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f),
                    modifier = Modifier
                        .size(22.dp)
                        .rotate(if (isLoading) spinDegrees else 0f),
                )
            }
        }
    }
}
