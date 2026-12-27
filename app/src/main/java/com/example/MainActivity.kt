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
import android.webkit.WebResourceError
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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import com.example.ui.theme.ChianHomesTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import java.security.cert.CertificateException
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import javax.net.ssl.SSLException

private val CHIAN_CANDIDATE_URLS = listOf(
    "https://chianhomes.com",
    "https://www.chianhomes.com",
    "http://chianhomes.com",
    "http://www.chianhomes.com",
)

private const val APP_UA_MARKER = "ChianHomesAndroidApp"
private const val WEBVIEW_BG_CREAM = 0xFFFAF6F0.toInt()
private const val PROBE_CONNECT_TIMEOUT_MS = 4_500
private const val PROBE_READ_TIMEOUT_MS = 4_500
private const val MAX_PROBE_REDIRECTS = 4
private const val EARLY_VISIBLE_CHECK_MS = 4_000L
private const val ATTEMPT_TIMEOUT_MS = 9_000L
private const val PROBE_FAIL_DELAY_MS = 500L
private const val ROTATE_DELAY_MS = 1_100L
private const val CYCLE_WRAP_DELAY_MS = 2_200L

private sealed interface UrlProbeResult {
    data class Reachable(val resolvedUrl: String) : UrlProbeResult
    data object SslFailure : UrlProbeResult
    data class HttpFailure(val code: Int) : UrlProbeResult
    data object BlankOrErrorPage : UrlProbeResult
    data object NetworkFailure : UrlProbeResult
}

/**
 * Verifies reachability, TLS certificate validity, redirect targets, and non-error HTML on a
 * background thread before handing a URL to Chromium WebView. This prevents Chromium from logging
 * SSL handshake errors (e.g., net_error -200 cert mismatch while DNS/HTTPS is still provisioning)
 * and speeds up automatic failover to a working address.
 */
private suspend fun probeCandidateUrl(initialUrl: String): UrlProbeResult = withContext(Dispatchers.IO) {
    var currentUrl = initialUrl
    var redirects = 0
    while (redirects <= MAX_PROBE_REDIRECTS) {
        var connection: HttpURLConnection? = null
        try {
            val url = URL(currentUrl)
            connection = (url.openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = false
                connectTimeout = PROBE_CONNECT_TIMEOUT_MS
                readTimeout = PROBE_READ_TIMEOUT_MS
                requestMethod = "GET"
                setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android) $APP_UA_MARKER")
                setRequestProperty("Accept", "text/html,application/xhtml+xml,*/*;q=0.8")
            }

            val code = connection.responseCode
            if (code in 300..399) {
                val location = connection.getHeaderField("Location")
                if (location.isNullOrBlank()) {
                    return@withContext UrlProbeResult.HttpFailure(code)
                }
                currentUrl = URL(url, location).toString()
                redirects += 1
                continue
            }

            if (code >= 400) {
                return@withContext UrlProbeResult.HttpFailure(code)
            }

            if (code in 200..299) {
                val snippet = connection.inputStream.use { input ->
                    val buffer = ByteArray(4096)
                    val bytesRead = input.read(buffer)
                    if (bytesRead > 0) String(buffer, 0, bytesRead, Charsets.UTF_8) else ""
                }
                val lower = snippet.lowercase()
                if (
                    snippet.isBlank() ||
                    lower.contains("there isn't a github pages site here") ||
                    lower.contains("site not found")
                ) {
                    return@withContext UrlProbeResult.BlankOrErrorPage
                }
                return@withContext UrlProbeResult.Reachable(currentUrl)
            }

            return@withContext UrlProbeResult.NetworkFailure
        } catch (_: SSLException) {
            return@withContext UrlProbeResult.SslFailure
        } catch (_: CertificateException) {
            return@withContext UrlProbeResult.SslFailure
        } catch (_: Exception) {
            return@withContext UrlProbeResult.NetworkFailure
        } finally {
            connection?.disconnect()
        }
    }
    UrlProbeResult.NetworkFailure
}

/**
 * Evaluates in the loaded WebView DOM to verify that the webpage actually rendered real visible
 * content (and is not a blank/black screen, Chrome error page, or GitHub Pages 404).
 */
private val CHECK_WEB_VISIBLE_JS = """
(function() {
  try {
    var href = String((window.location && window.location.href) || '');
    if (!href || href === 'about:blank' || href.indexOf('chrome-error://') === 0) {
      return 'BLANK_OR_ERROR_URL';
    }
    if (document.readyState !== 'interactive' && document.readyState !== 'complete') {
      return 'NOT_READY';
    }
    var body = document.body;
    if (!body) return 'NO_BODY';
    var title = String(document.title || '').toLowerCase();
    var text = String(body.innerText || body.textContent || '').replace(/\s+/g, ' ').trim();
    var lower = text.toLowerCase();
    if (
      document.getElementById('main-frame-error') ||
      title.indexOf('webpage not available') !== -1 ||
      title.indexOf('site not found') !== -1 ||
      lower.indexOf("there isn't a github pages site here") !== -1 ||
      lower.indexOf('err_name_not_resolved') !== -1 ||
      lower.indexOf('err_connection') !== -1 ||
      lower.indexOf('err_ssl') !== -1 ||
      lower.indexOf('err_cert') !== -1 ||
      lower.indexOf('err_cleartext') !== -1 ||
      lower.indexOf('502 bad gateway') !== -1 ||
      lower.indexOf('503 service unavailable') !== -1 ||
      lower.indexOf('504 gateway timeout') !== -1
    ) {
      return 'ERROR_PAGE';
    }
    var bodyRectH = body.getBoundingClientRect ? Math.round(body.getBoundingClientRect().height) : 0;
    var docH = document.documentElement ? (document.documentElement.scrollHeight || 0) : 0;
    var height = Math.max(body.scrollHeight || 0, docH, bodyRectH);
    var visibleNodes = body.querySelectorAll('h1,h2,h3,p,a,img,svg,main,section,header,nav,button,canvas').length;
    if ((text.length >= 20 || visibleNodes >= 3) && height >= 120) {
      return 'VISIBLE';
    }
    return 'EMPTY_CONTENT';
  } catch (e) {
    return 'JS_ERR';
  }
})();
""".trimIndent()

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
                ChianHomesWebApp()
            }
        }
    }
}

private fun shouldStayInWebView(uri: Uri): Boolean {
    val scheme = uri.scheme?.lowercase().orEmpty()
    if (scheme != "http" && scheme != "https") return false
    val host = uri.host?.lowercase().orEmpty()
    return host == "chianhomes.com" ||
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
fun ChianHomesWebApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var canGoBack by remember { mutableStateOf(false) }
    var loadProgress by remember { mutableIntStateOf(0) }
    var isLoading by remember { mutableStateOf(true) }

    var isPageVerifiedVisible by remember { mutableStateOf(false) }
    var currentUrlIndex by remember { mutableIntStateOf(0) }
    var webLoadToken by remember { mutableIntStateOf(0) }
    var attemptCount by remember { mutableIntStateOf(1) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    val latestTokenRef = remember { AtomicInteger(0) }
    val isVerifiedRef = remember { AtomicBoolean(false) }
    val probeJobRef = remember { arrayOfNulls<Job>(1) }
    val rotateJobRef = remember { arrayOfNulls<Job>(1) }
    val verifyJobRef = remember { arrayOfNulls<Job>(1) }

    lateinit var startCandidateAttempt: (Int, String?, Boolean) -> Unit

    fun scheduleRotateNext(expectedToken: Int, reason: String, customDelayMs: Long? = null) {
        if (expectedToken != latestTokenRef.get() || isVerifiedRef.get()) return
        if (rotateJobRef[0]?.isActive == true) return
        statusMessage = reason
        val nextIndex = (currentUrlIndex + 1) % CHIAN_CANDIDATE_URLS.size
        val delayMs = customDelayMs ?: if (nextIndex == 0) CYCLE_WRAP_DELAY_MS else ROTATE_DELAY_MS
        rotateJobRef[0] = scope.launch {
            delay(delayMs)
            if (expectedToken == latestTokenRef.get() && !isVerifiedRef.get()) {
                startCandidateAttempt(nextIndex, reason, true)
            }
        }
    }

    startCandidateAttempt = { index, reason, incrementAttempt ->
        val wv = webViewRef
        if (wv != null) {
            probeJobRef[0]?.cancel()
            rotateJobRef[0]?.cancel()
            verifyJobRef[0]?.cancel()

            isVerifiedRef.set(false)
            isPageVerifiedVisible = false
            currentUrlIndex = index
            statusMessage = reason
            if (incrementAttempt) {
                attemptCount += 1
            }
            isLoading = true
            loadProgress = 12

            val newToken = latestTokenRef.incrementAndGet()
            val candidateUrl = CHIAN_CANDIDATE_URLS[index]

            // Pre-probe TLS/HTTP before calling WebView.loadUrl to avoid Chromium SSL errors
            probeJobRef[0] = scope.launch {
                val probeResult = probeCandidateUrl(candidateUrl)
                if (newToken != latestTokenRef.get() || isVerifiedRef.get()) return@launch

                when (probeResult) {
                    is UrlProbeResult.Reachable -> {
                        webLoadToken = newToken
                        wv.stopLoading()
                        wv.loadUrl(probeResult.resolvedUrl)
                    }
                    UrlProbeResult.SslFailure -> {
                        val nextIdx = (index + 1) % CHIAN_CANDIDATE_URLS.size
                        val d = if (nextIdx == 0) CYCLE_WRAP_DELAY_MS else PROBE_FAIL_DELAY_MS
                        scheduleRotateNext(
                            expectedToken = newToken,
                            reason = context.getString(R.string.webview_status_ssl),
                            customDelayMs = d,
                        )
                    }
                    is UrlProbeResult.HttpFailure -> {
                        val nextIdx = (index + 1) % CHIAN_CANDIDATE_URLS.size
                        val d = if (nextIdx == 0) CYCLE_WRAP_DELAY_MS else PROBE_FAIL_DELAY_MS
                        scheduleRotateNext(
                            expectedToken = newToken,
                            reason = context.getString(R.string.webview_status_http, probeResult.code),
                            customDelayMs = d,
                        )
                    }
                    UrlProbeResult.BlankOrErrorPage -> {
                        val nextIdx = (index + 1) % CHIAN_CANDIDATE_URLS.size
                        val d = if (nextIdx == 0) CYCLE_WRAP_DELAY_MS else PROBE_FAIL_DELAY_MS
                        scheduleRotateNext(
                            expectedToken = newToken,
                            reason = context.getString(R.string.webview_status_blank),
                            customDelayMs = d,
                        )
                    }
                    UrlProbeResult.NetworkFailure -> {
                        val nextIdx = (index + 1) % CHIAN_CANDIDATE_URLS.size
                        val d = if (nextIdx == 0) CYCLE_WRAP_DELAY_MS else PROBE_FAIL_DELAY_MS
                        scheduleRotateNext(
                            expectedToken = newToken,
                            reason = context.getString(R.string.webview_status_network),
                            customDelayMs = d,
                        )
                    }
                }
            }
        }
    }

    fun checkDomVisible(
        expectedToken: Int,
        rotateIfNotVisible: Boolean,
        failReason: String,
    ) {
        val wv = webViewRef ?: return
        if (expectedToken != latestTokenRef.get() || isVerifiedRef.get()) return
        wv.evaluateJavascript(CHECK_WEB_VISIBLE_JS) { rawResult ->
            if (expectedToken != latestTokenRef.get() || isVerifiedRef.get()) return@evaluateJavascript
            val cleaned = rawResult?.trim()?.trim('"').orEmpty()
            if (cleaned == "VISIBLE") {
                probeJobRef[0]?.cancel()
                rotateJobRef[0]?.cancel()
                verifyJobRef[0]?.cancel()
                isVerifiedRef.set(true)
                isPageVerifiedVisible = true
                isLoading = false
                loadProgress = 100
                statusMessage = null
                canGoBack = wv.canGoBack()
            } else if (rotateIfNotVisible) {
                scheduleRotateNext(expectedToken, failReason)
            }
        }
    }

    fun schedulePostLoadVisibilityChecks(expectedToken: Int) {
        if (expectedToken != latestTokenRef.get() || isVerifiedRef.get()) return
        verifyJobRef[0]?.cancel()
        val blankReason = context.getString(R.string.webview_status_blank)
        verifyJobRef[0] = scope.launch {
            delay(650L)
            checkDomVisible(
                expectedToken = expectedToken,
                rotateIfNotVisible = false,
                failReason = blankReason,
            )
            delay(1_500L)
            checkDomVisible(
                expectedToken = expectedToken,
                rotateIfNotVisible = true,
                failReason = blankReason,
            )
        }
    }

    // Start first URL check as soon as WebView is created
    LaunchedEffect(webViewRef) {
        if (webViewRef != null && latestTokenRef.get() == 0) {
            startCandidateAttempt(0, null, false)
        }
    }

    // Per-WebView-load watchdog: verifies early render and rotates on timeout if still blank
    LaunchedEffect(webLoadToken, isPageVerifiedVisible) {
        if (webLoadToken == 0 || isPageVerifiedVisible) return@LaunchedEffect
        val tokenSnapshot = webLoadToken
        val timeoutReason = context.getString(R.string.webview_status_timeout)
        delay(EARLY_VISIBLE_CHECK_MS)
        if (tokenSnapshot == latestTokenRef.get() && !isVerifiedRef.get()) {
            checkDomVisible(
                expectedToken = tokenSnapshot,
                rotateIfNotVisible = false,
                failReason = timeoutReason,
            )
        }
        delay(ATTEMPT_TIMEOUT_MS - EARLY_VISIBLE_CHECK_MS)
        if (tokenSnapshot == latestTokenRef.get() && !isVerifiedRef.get()) {
            checkDomVisible(
                expectedToken = tokenSnapshot,
                rotateIfNotVisible = true,
                failReason = timeoutReason,
            )
        }
    }

    BackHandler(enabled = canGoBack) {
        webViewRef?.goBack()
    }

    DisposableEffect(Unit) {
        onDispose {
            probeJobRef[0]?.cancel()
            rotateJobRef[0]?.cancel()
            verifyJobRef[0]?.cancel()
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

                        override fun onPageCommitVisible(view: WebView?, url: String?) {
                            super.onPageCommitVisible(view, url)
                            val token = latestTokenRef.get()
                            if (!isVerifiedRef.get()) {
                                checkDomVisible(
                                    expectedToken = token,
                                    rotateIfNotVisible = false,
                                    failReason = ctx.getString(R.string.webview_status_blank),
                                )
                            }
                        }

                        override fun onPageFinished(view: WebView?, url: String?) {
                            super.onPageFinished(view, url)
                            canGoBack = view?.canGoBack() == true
                            val token = latestTokenRef.get()
                            if (isVerifiedRef.get()) {
                                isLoading = false
                                loadProgress = 100
                            } else {
                                schedulePostLoadVisibilityChecks(token)
                            }
                        }

                        override fun onReceivedError(
                            view: WebView?,
                            request: WebResourceRequest?,
                            error: WebResourceError?,
                        ) {
                            super.onReceivedError(view, request, error)
                            if (request?.isForMainFrame == true) {
                                val host = request.url?.host?.lowercase().orEmpty()
                                val isChianHost = host.isEmpty() ||
                                    host == "chianhomes.com" ||
                                    host.endsWith(".chianhomes.com")
                                if (!isVerifiedRef.get() || isChianHost) {
                                    isVerifiedRef.set(false)
                                    isPageVerifiedVisible = false
                                    scheduleRotateNext(
                                        expectedToken = latestTokenRef.get(),
                                        reason = ctx.getString(R.string.webview_status_network),
                                    )
                                }
                            }
                        }

                        override fun onReceivedHttpError(
                            view: WebView?,
                            request: WebResourceRequest?,
                            errorResponse: WebResourceResponse?,
                        ) {
                            super.onReceivedHttpError(view, request, errorResponse)
                            val status = errorResponse?.statusCode ?: 0
                            if (request?.isForMainFrame == true && status >= 400 && !isVerifiedRef.get()) {
                                scheduleRotateNext(
                                    expectedToken = latestTokenRef.get(),
                                    reason = ctx.getString(R.string.webview_status_http, status),
                                )
                            }
                        }

                        override fun onReceivedSslError(
                            view: WebView?,
                            handler: SslErrorHandler?,
                            error: SslError?,
                        ) {
                            // Never bypass SSL verification; cancel securely and rotate to next URL
                            handler?.cancel()
                            if (!isVerifiedRef.get()) {
                                scheduleRotateNext(
                                    expectedToken = latestTokenRef.get(),
                                    reason = ctx.getString(R.string.webview_status_ssl),
                                )
                            }
                        }
                    }

                    webChromeClient = object : WebChromeClient() {
                        override fun onProgressChanged(view: WebView?, newProgress: Int) {
                            super.onProgressChanged(view, newProgress)
                            loadProgress = newProgress
                            if (isVerifiedRef.get()) {
                                isLoading = newProgress in 1..99
                            }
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
                }
            },
            update = { webView ->
                webViewRef = webView
            },
        )

        // Subtle loading bar pinned to top edge once site is visible and navigating
        AnimatedVisibility(
            visible = isPageVerifiedVisible && isLoading && loadProgress in 1..99,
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

        // Warm connecting overlay while rotating through URLs until the webpage is confirmed visible
        AnimatedVisibility(
            visible = !isPageVerifiedVisible,
            enter = fadeIn(animationSpec = tween(220)),
            exit = fadeOut(animationSpec = tween(320)),
            modifier = Modifier.fillMaxSize(),
        ) {
            Surface(
                color = MaterialTheme.colorScheme.background,
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("webview_connecting_overlay"),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 28.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.primary,
                        strokeWidth = 3.dp,
                        modifier = Modifier.size(44.dp),
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = stringResource(R.string.webview_connecting_title),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.webview_connecting_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.widthIn(max = 360.dp),
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = stringResource(
                                    R.string.webview_trying_url,
                                    CHIAN_CANDIDATE_URLS[currentUrlIndex],
                                ),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary,
                                textAlign = TextAlign.Center,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.webview_attempt_count, attemptCount),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            val detail = statusMessage
                            if (!detail.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = detail,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(18.dp))
                    OutlinedButton(
                        onClick = {
                            val nextIndex = (currentUrlIndex + 1) % CHIAN_CANDIDATE_URLS.size
                            startCandidateAttempt(nextIndex, null, true)
                        },
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("webview_skip_next_button"),
                    ) {
                        Text(stringResource(R.string.webview_try_next_now))
                    }
                }
            }
        }

        // Translucent floating Refresh button (48.dp touch target, frosted style)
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
                    if (isPageVerifiedVisible) {
                        isLoading = true
                        wv.reload()
                    } else {
                        val nextIndex = (currentUrlIndex + 1) % CHIAN_CANDIDATE_URLS.size
                        startCandidateAttempt(nextIndex, null, true)
                    }
                },
                modifier = Modifier.testTag("webview_refresh_button"),
            ) {
                Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = stringResource(R.string.cd_webview_refresh),
                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f),
                    modifier = Modifier
                        .size(22.dp)
                        .rotate(if (isLoading || !isPageVerifiedVisible) spinDegrees else 0f),
                )
            }
        }
    }
}
