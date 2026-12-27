package com.example.ui.screens

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Bitmap
import android.net.http.SslError
import android.os.Build
import android.view.View
import android.view.ViewGroup
import android.webkit.RenderProcessGoneDetail
import android.webkit.SslErrorHandler
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.ChianCatalog
import com.example.data.LocalizedContent
import com.example.model.BookingRecord
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.MediterraneanOliveDivider
import com.example.ui.components.SectionHeader
import com.example.ui.components.StepperRow
import com.example.ui.components.ThemeToggleButton
import com.example.ui.components.launchDialer
import com.example.ui.components.launchEmail
import com.example.ui.components.launchExternalUri
import com.example.ui.components.launchSms
import com.example.ui.theme.LocalChianColors
import com.example.ui.viewmodel.ChianUiState

const val KIOTVIET_BOOKING_URL = "https://bookhotel.kiotviet.vn/chianhomestayhoalu"
const val KIOTVIET_HOTEL_BOOKING_URL = "https://bookhotel.kiotviet.vn/chianhotel"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingScreen(
    uiState: ChianUiState,
    isDarkMode: Boolean,
    onSelectBookingTab: (Int) -> Unit,
    onSelectRoom: (String) -> Unit,
    onUpdateCheckInDate: (Long) -> Unit,
    onUpdateNights: (Int) -> Unit,
    onUpdateAdults: (Int) -> Unit,
    onUpdateChildren: (Int) -> Unit,
    onToggleAddOn: (String) -> Unit,
    onUpdateGuestName: (String) -> Unit,
    onUpdateGuestPhone: (String) -> Unit,
    onUpdateGuestEmail: (String) -> Unit,
    onUpdateSpecialRequest: (String) -> Unit,
    onSubmitBooking: () -> Unit,
    onDismissConfirmation: () -> Unit,
    onDeleteBooking: (String) -> Unit,
    onToggleLanguage: () -> Unit,
    onToggleTheme: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val l10n = uiState.l10n
    val activeTab = uiState.bookingTabIndex

    Column(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Text(
                    text = l10n.bookingEyebrow,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ThemeToggleButton(
                        isDarkMode = isDarkMode,
                        onToggle = onToggleTheme,
                        contentDescription = if (l10n.isEn) {
                            if (isDarkMode) "Switch to light mode" else "Switch to dark mode"
                        } else {
                            if (isDarkMode) "Chuyển giao diện ban ngày" else "Chuyển giao diện ban đêm"
                        },
                    )
                    LanguageTogglePill(
                        currentLanguage = uiState.language,
                        onToggle = onToggleLanguage,
                    )
                }
            }

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = activeTab == 0,
                    onClick = { onSelectBookingTab(0) },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    icon = {},
                    modifier = Modifier.testTag("booking_tab_kiotviet"),
                ) {
                    Text(
                        text = l10n.tabKiotViet,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                SegmentedButton(
                    selected = activeTab == 1,
                    onClick = { onSelectBookingTab(1) },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                    icon = {},
                    modifier = Modifier.testTag("booking_tab_kiotviet_hotel"),
                ) {
                    Text(
                        text = l10n.tabKiotVietHotel,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        val bookingUrl = if (activeTab == 1) KIOTVIET_HOTEL_BOOKING_URL else KIOTVIET_BOOKING_URL
        val bannerText = if (activeTab == 1) l10n.kiotVietHotelInfoBanner else l10n.kiotVietInfoBanner
        key(bookingUrl) {
            KiotVietBookingWebView(
                bookingUrl = bookingUrl,
                bannerText = bannerText,
                l10n = l10n,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            )
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun KiotVietBookingWebView(
    bookingUrl: String,
    bannerText: String,
    l10n: LocalizedContent,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val semanticColors = LocalChianColors.current
    var loadProgress by remember { mutableIntStateOf(0) }
    var isLoading by remember { mutableStateOf(true) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var webViewKey by remember { mutableIntStateOf(0) }
    var useSoftwareLayer by remember { mutableStateOf(false) }
    var hasAutoRetried by remember { mutableStateOf(false) }
    var rendererCrashed by remember { mutableStateOf(false) }
    var loadErrorMessage by remember { mutableStateOf<String?>(null) }
    var canGoBack by remember { mutableStateOf(false) }

    fun recreateWebView(forceSoftware: Boolean = useSoftwareLayer) {
        destroyWebViewSafely(webViewRef)
        webViewRef = null
        canGoBack = false
        loadErrorMessage = null
        rendererCrashed = false
        loadProgress = 0
        isLoading = true
        useSoftwareLayer = forceSoftware
        webViewKey += 1
    }

    // Pause/resume WebView with Lifecycle to prevent background renderer crashes
    DisposableEffect(lifecycleOwner, webViewRef) {
        val currentWebView = webViewRef
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> runCatching { currentWebView?.onResume() }
                Lifecycle.Event.ON_PAUSE -> runCatching { currentWebView?.onPause() }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Handle hardware/gesture back within KiotViet booking flow
    BackHandler(enabled = canGoBack && !rendererCrashed) {
        webViewRef?.goBack()
    }

    Column(modifier = modifier) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = MaterialTheme.shapes.small,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Verified,
                        contentDescription = null,
                        tint = semanticColors.oliveAccent,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = bannerText,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            if (rendererCrashed || webViewRef == null || loadErrorMessage != null) {
                                recreateWebView(useSoftwareLayer)
                            } else {
                                loadErrorMessage = null
                                webViewRef?.reload()
                            }
                        },
                        modifier = Modifier.testTag("kiotviet_reload_btn"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = l10n.reloadBtn,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    IconButton(
                        onClick = { context.launchExternalUri(bookingUrl) },
                        modifier = Modifier.testTag("kiotviet_open_browser_btn"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.OpenInBrowser,
                            contentDescription = l10n.openBrowserBtn,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        if (!rendererCrashed && loadErrorMessage == null && isLoading && loadProgress in 1..99) {
            LinearProgressIndicator(
                progress = { loadProgress / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp),
                color = MaterialTheme.colorScheme.secondary,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            )
        }

        Box(modifier = Modifier.fillMaxSize()) {
            if (rendererCrashed || loadErrorMessage != null) {
                KiotVietFallbackCard(
                    l10n = l10n,
                    isRendererCrash = rendererCrashed,
                    errorDetail = loadErrorMessage,
                    onRetry = {
                        hasAutoRetried = true
                        recreateWebView(forceSoftware = true)
                    },
                    onOpenBrowser = { context.launchExternalUri(bookingUrl) },
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = 20.dp),
                )
            } else {
                key(webViewKey) {
                    AndroidView(
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("kiotviet_webview"),
                        factory = { ctx ->
                            runCatching {
                                WebView(ctx).apply {
                                    layoutParams = ViewGroup.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                    )
                                    setLayerType(
                                        if (useSoftwareLayer) View.LAYER_TYPE_SOFTWARE else View.LAYER_TYPE_HARDWARE,
                                        null,
                                    )
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                        setRendererPriorityPolicy(WebView.RENDERER_PRIORITY_BOUND, true)
                                    }
                                    settings.apply {
                                        javaScriptEnabled = true
                                        domStorageEnabled = true
                                        databaseEnabled = true
                                        loadsImagesAutomatically = true
                                        loadWithOverviewMode = true
                                        useWideViewPort = true
                                        cacheMode = WebSettings.LOAD_DEFAULT
                                        mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                                        mediaPlaybackRequiresUserGesture = true
                                        setSupportZoom(true)
                                        builtInZoomControls = true
                                        displayZoomControls = false
                                        setSupportMultipleWindows(false)
                                        javaScriptCanOpenWindowsAutomatically = false
                                    }

                                    webChromeClient = object : WebChromeClient() {
                                        override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                            if (view === webViewRef) {
                                                loadProgress = newProgress
                                                if (newProgress >= 100) isLoading = false
                                            }
                                        }
                                    }

                                    webViewClient = object : WebViewClient() {
                                        override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                            if (view === webViewRef) {
                                                isLoading = true
                                                loadErrorMessage = null
                                                canGoBack = view?.canGoBack() == true
                                            }
                                        }

                                        override fun onPageFinished(view: WebView?, url: String?) {
                                            if (view === webViewRef) {
                                                isLoading = false
                                                canGoBack = view?.canGoBack() == true
                                            }
                                        }

                                        override fun onReceivedError(
                                            view: WebView?,
                                            request: WebResourceRequest?,
                                            error: WebResourceError?,
                                        ) {
                                            if (view === webViewRef && request?.isForMainFrame == true) {
                                                isLoading = false
                                                loadErrorMessage = error?.description?.toString()
                                            }
                                        }

                                        override fun onReceivedSslError(
                                            view: WebView?,
                                            handler: SslErrorHandler?,
                                            error: SslError?,
                                        ) {
                                            handler?.cancel()
                                            if (view === webViewRef) {
                                                isLoading = false
                                                loadErrorMessage = if (l10n.isEn) {
                                                    "SSL security certificate error."
                                                } else {
                                                    "Lỗi chứng chỉ bảo mật SSL."
                                                }
                                            }
                                        }

                                        override fun onRenderProcessGone(
                                            view: WebView?,
                                            detail: RenderProcessGoneDetail?,
                                        ): Boolean {
                                            destroyWebViewSafely(view)
                                            if (webViewRef === view) {
                                                webViewRef = null
                                            }
                                            canGoBack = false
                                            isLoading = false
                                            if (!hasAutoRetried) {
                                                hasAutoRetried = true
                                                useSoftwareLayer = true
                                                rendererCrashed = false
                                                loadProgress = 0
                                                webViewKey += 1
                                            } else {
                                                rendererCrashed = true
                                            }
                                            return true
                                        }

                                        override fun shouldOverrideUrlLoading(
                                            view: WebView?,
                                            request: WebResourceRequest?,
                                        ): Boolean {
                                            val uri = request?.url ?: return false
                                            val scheme = uri.scheme?.lowercase().orEmpty()
                                            if (scheme == "http" || scheme == "https") {
                                                return false
                                            }
                                            // Handle banking/QR payment & phone deep links externally
                                            runCatching {
                                                val intent = Intent(Intent.ACTION_VIEW, uri)
                                                ctx.startActivity(intent)
                                            }
                                            return true
                                        }
                                    }

                                    webViewRef = this
                                    loadUrl(bookingUrl)
                                }
                            }.getOrElse { err ->
                                rendererCrashed = true
                                loadErrorMessage = err.localizedMessage
                                isLoading = false
                                View(ctx)
                            }
                        },
                        onRelease = { view ->
                            if (view is WebView) {
                                if (webViewRef === view) {
                                    webViewRef = null
                                }
                                destroyWebViewSafely(view)
                            }
                        },
                    )
                }
            }
        }
    }
}

private fun destroyWebViewSafely(webView: WebView?) {
    if (webView == null) return
    runCatching {
        webView.stopLoading()
        webView.webChromeClient = null
        webView.webViewClient = WebViewClient()
        (webView.parent as? ViewGroup)?.removeView(webView)
        webView.clearHistory()
        webView.removeAllViews()
        webView.destroy()
    }
}

@Composable
private fun KiotVietFallbackCard(
    l10n: LocalizedContent,
    isRendererCrash: Boolean,
    errorDetail: String?,
    onRetry: () -> Unit,
    onOpenBrowser: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.OpenInBrowser,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(36.dp),
            )
            Text(
                text = if (isRendererCrash) {
                    if (l10n.isEn) "Embedded booking view restarted" else "Trình xem đặt phòng tạm gián đoạn"
                } else {
                    if (l10n.isEn) "Unable to load booking page" else "Chưa tải được trang đặt phòng"
                },
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = errorDetail ?: if (l10n.isEn) {
                    "You can open the booking portal directly in your browser to reserve and pay safely, or retry here."
                } else {
                    "Bạn có thể mở trực tiếp trang đặt phòng bằng trình duyệt để đặt & thanh toán ổn định nhất, hoặc thử tải lại."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            MediterraneanOliveDivider(modifier = Modifier.padding(vertical = 2.dp))
            Button(
                onClick = onOpenBrowser,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("kiotviet_fallback_open_browser"),
                shape = MaterialTheme.shapes.small,
            ) {
                Icon(Icons.Filled.OpenInBrowser, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (l10n.isEn) "Open in Browser" else "Mở bằng trình duyệt")
            }
            OutlinedButton(
                onClick = onRetry,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("kiotviet_fallback_retry"),
                shape = MaterialTheme.shapes.small,
            ) {
                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(l10n.reloadBtn, maxLines = 1)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QuickEstimateBookingList(
    uiState: ChianUiState,
    onSwitchToKiotViet: () -> Unit,
    onSelectRoom: (String) -> Unit,
    onUpdateCheckInDate: (Long) -> Unit,
    onUpdateNights: (Int) -> Unit,
    onUpdateAdults: (Int) -> Unit,
    onUpdateChildren: (Int) -> Unit,
    onToggleAddOn: (String) -> Unit,
    onUpdateGuestName: (String) -> Unit,
    onUpdateGuestPhone: (String) -> Unit,
    onUpdateGuestEmail: (String) -> Unit,
    onUpdateSpecialRequest: (String) -> Unit,
    onSubmitBooking: () -> Unit,
    onDismissConfirmation: () -> Unit,
    onDeleteBooking: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val semanticColors = LocalChianColors.current
    val l10n = uiState.l10n
    val draft = uiState.bookingDraft
    var showDatePicker by remember { mutableStateOf(false) }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = draft.checkInMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { onUpdateCheckInDate(it) }
                        showDatePicker = false
                    },
                ) {
                    Text(if (l10n.isEn) "Select" else "Chọn ngày")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(if (l10n.isEn) "Cancel" else "Hủy")
                }
            },
        ) {
            DatePicker(state = datePickerState)
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Surface(
                onClick = onSwitchToKiotViet,
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f),
                border = BorderStroke(1.dp, semanticColors.oliveAccent.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = l10n.bookViaKiotVietHint,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Filled.Verified,
                        contentDescription = null,
                        tint = semanticColors.oliveAccent,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }

        if (draft.latestConfirmedBooking != null) {
            item {
                val confirmed = draft.latestConfirmedBooking
                val messageBody = buildBookingMessage(confirmed)
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("booking_confirmation_card"),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    border = BorderStroke(1.dp, semanticColors.success),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = semanticColors.success,
                                modifier = Modifier.size(26.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = l10n.confirmSlipTitle(confirmed.code),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                )
                                Text(
                                    text = "${confirmed.roomName} • ${l10n.nightValue(confirmed.nights)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = l10n.confirmSlipHint,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Button(
                                onClick = {
                                    context.launchEmail(
                                        email = ChianCatalog.EMAIL_ADDRESS,
                                        subject = "Chian Homes Booking [${confirmed.code}] - ${confirmed.guestName}",
                                        body = messageBody,
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("confirm_send_email"),
                                shape = MaterialTheme.shapes.small,
                            ) {
                                Icon(Icons.Filled.Email, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Email")
                            }
                            OutlinedButton(
                                onClick = { context.launchSms(ChianCatalog.SMS_URI, messageBody) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("confirm_send_sms"),
                                shape = MaterialTheme.shapes.small,
                            ) {
                                Icon(Icons.Filled.Sms, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("SMS")
                            }
                            OutlinedButton(
                                onClick = { context.launchDialer(ChianCatalog.HOTLINE_URI) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("confirm_call"),
                                shape = MaterialTheme.shapes.small,
                            ) {
                                Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (l10n.isEn) "Call" else "Gọi")
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        TextButton(
                            onClick = onDismissConfirmation,
                            modifier = Modifier.align(Alignment.End),
                        ) {
                            Text(l10n.dismissText)
                        }
                    }
                }
            }
        }

        // Step 1: Select Room
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = l10n.step1Room,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    uiState.allRooms.forEach { room ->
                        val selected = room.id == draft.selectedRoomId
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable { onSelectRoom(room.id) }
                                .testTag("booking_select_room_${room.id}"),
                            shape = MaterialTheme.shapes.medium,
                            color = if (selected) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                            } else {
                                MaterialTheme.colorScheme.surface
                            },
                            border = BorderStroke(
                                1.dp,
                                if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                            ),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                RadioButton(
                                    selected = selected,
                                    onClick = { onSelectRoom(room.id) },
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(l10n.roomName(room), style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        text = "${l10n.branchShort(room.branchId)} • ${room.areaSqm}m² • ${l10n.maxGuestsValue(room.maxGuests)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Text(
                                    text = ChianCatalog.formatVnd(room.pricePerNightVnd),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Step 2: Dates & Guests
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = l10n.step2Dates,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = { showDatePicker = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("booking_date_picker_btn"),
                        shape = MaterialTheme.shapes.medium,
                    ) {
                        Icon(Icons.Filled.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("${l10n.checkInLabel}: ${draft.checkInFormatted}  →  ${l10n.checkOutLabel}: ${draft.checkOutFormatted}")
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    StepperRow(
                        title = l10n.nightsLabel,
                        subtitle = l10n.checkInOutHint,
                        valueText = l10n.nightValue(draft.nights),
                        onDecrement = { onUpdateNights(-1) },
                        onIncrement = { onUpdateNights(1) },
                        decrementTag = "booking_nights_minus",
                        incrementTag = "booking_nights_plus",
                        canDecrement = draft.nights > 1,
                        canIncrement = draft.nights < 14,
                    )
                    StepperRow(
                        title = l10n.adultsLabel,
                        subtitle = l10n.adultsHint,
                        valueText = "${draft.adults}",
                        onDecrement = { onUpdateAdults(-1) },
                        onIncrement = { onUpdateAdults(1) },
                        decrementTag = "booking_adults_minus",
                        incrementTag = "booking_adults_plus",
                        canDecrement = draft.adults > 1,
                        canIncrement = draft.adults < 6,
                    )
                    StepperRow(
                        title = l10n.childrenLabel,
                        subtitle = l10n.childrenHint,
                        valueText = "${draft.children}",
                        onDecrement = { onUpdateChildren(-1) },
                        onIncrement = { onUpdateChildren(1) },
                        decrementTag = "booking_children_minus",
                        incrementTag = "booking_children_plus",
                        canDecrement = draft.children > 0,
                        canIncrement = draft.children < 4,
                    )
                }
            }
        }

        // Step 3: Add-on Services
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = l10n.step3AddOns,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    uiState.addOnServices.forEach { service ->
                        val checked = service.id in draft.selectedAddOnIds
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onToggleAddOn(service.id) }
                                .padding(vertical = 6.dp)
                                .testTag("booking_addon_${service.id}"),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = { onToggleAddOn(service.id) },
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(l10n.addOnTitle(service), style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = l10n.addOnDesc(service),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Text(
                                text = "${ChianCatalog.formatVnd(service.priceVnd)}\n${l10n.addOnUnit(service)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
            }
        }

        // Step 4: Guest Info & Price Breakdown
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = l10n.step4Contact,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    OutlinedTextField(
                        value = draft.guestName,
                        onValueChange = onUpdateGuestName,
                        label = { Text(l10n.fullNameLabel) },
                        isError = draft.nameError != null,
                        supportingText = draft.nameError?.let { { Text(l10n.nameValidationErr) } },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("booking_name_input"),
                    )
                    OutlinedTextField(
                        value = draft.guestPhone,
                        onValueChange = onUpdateGuestPhone,
                        label = { Text(l10n.phoneLabel) },
                        isError = draft.phoneError != null,
                        supportingText = draft.phoneError?.let { { Text(l10n.phoneValidationErr) } },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("booking_phone_input"),
                    )
                    OutlinedTextField(
                        value = draft.guestEmail,
                        onValueChange = onUpdateGuestEmail,
                        label = { Text(l10n.emailOptLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("booking_email_input"),
                    )
                    OutlinedTextField(
                        value = draft.specialRequest,
                        onValueChange = onUpdateSpecialRequest,
                        label = { Text(l10n.noteLabel) },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("booking_note_input"),
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "${l10n.roomSubtotalLabel} (${l10n.roomName(uiState.selectedRoom)} × ${l10n.nightValue(draft.nights)})",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = ChianCatalog.formatVnd(uiState.roomSubtotalVnd),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                        if (uiState.addOnsTotalVnd > 0) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "${l10n.addOnsSubtotalLabel} (${draft.selectedAddOnIds.size})",
                                    style = MaterialTheme.typography.bodySmall,
                                )
                                Text(
                                    text = ChianCatalog.formatVnd(uiState.addOnsTotalVnd),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = l10n.grandTotalLabel,
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(
                                text = ChianCatalog.formatVnd(uiState.bookingGrandTotalVnd),
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }

                    Button(
                        onClick = onSubmitBooking,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("booking_submit_button"),
                        shape = MaterialTheme.shapes.medium,
                    ) {
                        Text(l10n.submitSlipBtn, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        if (uiState.savedBookings.isNotEmpty()) {
            item {
                MediterraneanOliveDivider()
                SectionHeader(
                    eyebrow = l10n.savedSlipsEyebrow,
                    title = l10n.savedSlipsTitle,
                )
            }
            items(uiState.savedBookings, key = { it.code }) { record ->
                SavedBookingCard(
                    record = record,
                    l10n = l10n,
                    onDelete = { onDeleteBooking(record.code) },
                    onSendEmail = {
                        context.launchEmail(
                            email = ChianCatalog.EMAIL_ADDRESS,
                            subject = "Chian Homes Booking [${record.code}] - ${record.guestName}",
                            body = buildBookingMessage(record),
                        )
                    },
                )
            }
        }
    }
}

@Composable
private fun SavedBookingCard(
    record: BookingRecord,
    l10n: LocalizedContent,
    onDelete: () -> Unit,
    onSendEmail: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${record.code} • ${record.roomName}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "${record.checkInLabel} → ${record.checkOutLabel} (${l10n.nightValue(record.nights)})",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = "Delete ${record.code}",
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "${record.guestName} • ${record.guestPhone}",
                style = MaterialTheme.typography.bodySmall,
            )
            if (record.selectedAddOnNames.isNotEmpty()) {
                Text(
                    text = record.selectedAddOnNames.joinToString(", "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = ChianCatalog.formatVnd(record.totalVnd),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                OutlinedButton(
                    onClick = onSendEmail,
                    modifier = Modifier.height(48.dp),
                    shape = MaterialTheme.shapes.small,
                ) {
                    Text(l10n.resendEmailBtn)
                }
            }
        }
    }
}

private fun buildBookingMessage(record: BookingRecord): String {
    return buildString {
        appendLine("YÊU CẦU ĐẶT PHÒNG CHIAN HOMES")
        appendLine("Mã phiếu: ${record.code}")
        appendLine("Hạng phòng: ${record.roomName} (${record.branchName})")
        appendLine("Thời gian: ${record.checkInLabel} - ${record.checkOutLabel} (${record.nights} đêm)")
        appendLine("Số khách: ${record.adults} người lớn, ${record.children} trẻ em")
        appendLine("Khách hàng: ${record.guestName}")
        appendLine("Điện thoại: ${record.guestPhone}")
        if (record.guestEmail.isNotBlank()) appendLine("Email: ${record.guestEmail}")
        if (record.selectedAddOnNames.isNotEmpty()) {
            appendLine("Dịch vụ cộng thêm: ${record.selectedAddOnNames.joinToString(", ")}")
        }
        if (record.specialRequest.isNotBlank()) appendLine("Ghi chú: ${record.specialRequest}")
        appendLine("Tổng chi phí dự kiến: ${ChianCatalog.formatVnd(record.totalVnd)}")
    }
}
