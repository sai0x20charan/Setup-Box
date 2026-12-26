package com.charan.setupBox.presentation.movies

import android.graphics.Color
import android.os.SystemClock
import android.util.Log
import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.ViewGroup
import android.webkit.ConsoleMessage
import android.webkit.CookieManager
import android.webkit.JsPromptResult
import android.webkit.JsResult
import android.webkit.PermissionRequest
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color as ComposeColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.delay

@Composable
fun MoviePlayerScreen(
    movieId: Long,
    onExit: () -> Unit
) {
    val context = LocalContext.current

    var containerSize by remember { mutableStateOf(IntSize.Zero) }
    var cursorX by remember { mutableFloatStateOf(0.5f) }
    var cursorY by remember { mutableFloatStateOf(0.5f) }
    var cursorVisible by remember { mutableStateOf(true) }
    var isClicking by remember { mutableStateOf(false) }
    var lastInteractionTime by remember { mutableLongStateOf(System.currentTimeMillis()) }

    val smoothX by animateFloatAsState(
        targetValue = cursorX,
        animationSpec = tween(durationMillis = 60),
        label = "cursorX"
    )
    val smoothY by animateFloatAsState(
        targetValue = cursorY,
        animationSpec = tween(durationMillis = 60),
        label = "cursorY"
    )
    val clickScale by animateFloatAsState(
        targetValue = if (isClicking) 1.45f else 1.0f,
        animationSpec = tween(durationMillis = 120),
        label = "clickScale"
    )

    BackHandler(onBack = onExit)

    LaunchedEffect(lastInteractionTime) {
        cursorVisible = true
        delay(4500)
        cursorVisible = false
    }

    LaunchedEffect(isClicking) {
        if (isClicking) {
            delay(150)
            isClicking = false
        }
    }

    fun dispatchTap(view: WebView, normX: Float, normY: Float) {
        val tx = view.width * normX
        val ty = view.height * normY
        val now = SystemClock.uptimeMillis()
        val down = MotionEvent.obtain(now, now, MotionEvent.ACTION_DOWN, tx, ty, 0)
        val up = MotionEvent.obtain(now, now + 60, MotionEvent.ACTION_UP, tx, ty, 0)
        view.dispatchTouchEvent(down)
        view.dispatchTouchEvent(up)
        down.recycle()
        up.recycle()
    }

    fun dispatchMouseScroll(view: WebView, normX: Float, normY: Float, vScroll: Float) {
        val tx = view.width * normX
        val ty = view.height * normY
        val now = SystemClock.uptimeMillis()
        val props = arrayOf(
            MotionEvent.PointerProperties().apply {
                id = 0
                toolType = MotionEvent.TOOL_TYPE_MOUSE
            }
        )
        val coords = arrayOf(
            MotionEvent.PointerCoords().apply {
                x = tx
                y = ty
                setAxisValue(MotionEvent.AXIS_VSCROLL, vScroll)
            }
        )
        val scrollEvent = MotionEvent.obtain(
            now, now,
            MotionEvent.ACTION_SCROLL,
            1, props, coords,
            0, 0, 1f, 1f, 0, 0,
            InputDevice.SOURCE_MOUSE,
            0
        )
        view.dispatchGenericMotionEvent(scrollEvent)
        scrollEvent.recycle()
        view.scrollBy(0, if (vScroll < 0f) 100 else -100)
    }

    fun handleKeyEvent(wv: WebView, event: KeyEvent): Boolean {
        val step = when {
            event.repeatCount >= 5 -> 0.075f
            event.repeatCount >= 1 -> 0.045f
            else -> 0.025f
        }

        return when (event.keyCode) {
            KeyEvent.KEYCODE_DPAD_LEFT -> {
                if (event.action == KeyEvent.ACTION_DOWN) {
                    cursorX = (cursorX - step).coerceIn(0.01f, 0.99f)
                    lastInteractionTime = System.currentTimeMillis()
                }
                true
            }
            KeyEvent.KEYCODE_DPAD_RIGHT -> {
                if (event.action == KeyEvent.ACTION_DOWN) {
                    cursorX = (cursorX + step).coerceIn(0.01f, 0.99f)
                    lastInteractionTime = System.currentTimeMillis()
                }
                true
            }
            KeyEvent.KEYCODE_DPAD_UP -> {
                if (event.action == KeyEvent.ACTION_DOWN) {
                    if (cursorY <= 0.12f) {
                        dispatchMouseScroll(wv, cursorX, cursorY, vScroll = 1.5f)
                    }
                    cursorY = (cursorY - step).coerceIn(0.01f, 0.99f)
                    lastInteractionTime = System.currentTimeMillis()
                }
                true
            }
            KeyEvent.KEYCODE_DPAD_DOWN -> {
                if (event.action == KeyEvent.ACTION_DOWN) {
                    if (cursorY >= 0.88f) {
                        dispatchMouseScroll(wv, cursorX, cursorY, vScroll = -1.5f)
                    }
                    cursorY = (cursorY + step).coerceIn(0.01f, 0.99f)
                    lastInteractionTime = System.currentTimeMillis()
                }
                true
            }
            KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER -> {
                if (event.action == KeyEvent.ACTION_UP) {
                    lastInteractionTime = System.currentTimeMillis()
                    isClicking = true
                    dispatchTap(wv, cursorX, cursorY)
                }
                true
            }
            KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE,
            KeyEvent.KEYCODE_MEDIA_PLAY,
            KeyEvent.KEYCODE_MEDIA_PAUSE -> {
                if (event.action == KeyEvent.ACTION_UP) {
                    lastInteractionTime = System.currentTimeMillis()
                    isClicking = true
                    dispatchTap(wv, 0.5f, 0.5f)
                }
                true
            }
            else -> false
        }
    }

    val webView = remember(movieId) {
        AdBlockEngine.init(context)
        object : WebView(context) {
            override fun dispatchKeyEvent(event: KeyEvent): Boolean {
                if (handleKeyEvent(this, event)) {
                    return true
                }
                return super.dispatchKeyEvent(event)
            }
        }.apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            setBackgroundColor(Color.BLACK)
            isFocusable = true
            isFocusableInTouchMode = true

            val webViewInstance = this
            CookieManager.getInstance().apply {
                setAcceptCookie(true)
                setAcceptThirdPartyCookies(webViewInstance, true)
            }

            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                mediaPlaybackRequiresUserGesture = false
                mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                useWideViewPort = true
                loadWithOverviewMode = true
                javaScriptCanOpenWindowsAutomatically = false
                setSupportMultipleWindows(false)
                userAgentString = userAgentString.replace("; wv", "")
            }

            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(
                    view: WebView?,
                    request: WebResourceRequest?
                ): Boolean {
                    val req = request ?: return false
                    val urlStr = req.url?.toString()
                    val host = req.url?.host.orEmpty()
                    val blocked = AdBlockEngine.shouldBlock(urlStr, host) ||
                        (req.isForMainFrame && !host.lowercase().contains("cinemaos"))
                    Log.d("PlayerNet", "NAV ${if (blocked) "BLOCK" else "ALLOW"} [main=${req.isForMainFrame}]: $urlStr")
                    return blocked
                }

                override fun shouldInterceptRequest(
                    view: WebView?,
                    request: WebResourceRequest?
                ): WebResourceResponse? {
                    val urlStr = request?.url?.toString()
                    val host = request?.url?.host.orEmpty()
                    val blocked = AdBlockEngine.shouldBlock(urlStr, host)
                    Log.d("PlayerNet", "REQ ${if (blocked) "BLOCK" else "ALLOW"}: $urlStr")
                    if (blocked) {
                        return AdBlockEngine.emptyResponse()
                    }
                    return super.shouldInterceptRequest(view, request)
                }

                override fun onPageFinished(view: WebView?, url: String?) {
                    super.onPageFinished(view, url)
                    view?.evaluateJavascript(
                        """
                        (function() {
                            window.open = function() { return null; };
                            document.addEventListener('click', function(e) {
                                var el = e.target;
                                while (el && el.tagName !== 'A') el = el.parentElement;
                                if (el && el.tagName === 'A') {
                                    var href = (el.getAttribute('href') || '').toLowerCase();
                                    var target = (el.getAttribute('target') || '').toLowerCase();
                                    if (target === '_blank' || (href.startsWith('http') && href.indexOf('cinemaos') === -1)) {
                                        e.preventDefault();
                                        e.stopPropagation();
                                    }
                                }
                            }, true);
                            var style = document.createElement('style');
                            style.innerHTML = 'div[style*="z-index: 2147483647"], iframe[src*="ads"], iframe[src*="pop"], .ad-overlay, .ads-container { display: none !important; pointer-events: none !important; }';
                            document.head && document.head.appendChild(style);
                        })();
                        """.trimIndent(),
                        null
                    )
                    view?.requestFocus()
                }
            }

            webChromeClient = object : WebChromeClient() {
                override fun onCreateWindow(
                    view: WebView?,
                    isDialog: Boolean,
                    isUserGesture: Boolean,
                    resultMsg: android.os.Message?
                ): Boolean = false

                override fun onJsAlert(
                    view: WebView?,
                    url: String?,
                    message: String?,
                    result: JsResult?
                ): Boolean {
                    result?.cancel()
                    return true
                }

                override fun onJsConfirm(
                    view: WebView?,
                    url: String?,
                    message: String?,
                    result: JsResult?
                ): Boolean {
                    result?.cancel()
                    return true
                }

                override fun onJsPrompt(
                    view: WebView?,
                    url: String?,
                    message: String?,
                    defaultValue: String?,
                    result: JsPromptResult?
                ): Boolean {
                    result?.cancel()
                    return true
                }

                override fun onPermissionRequest(request: PermissionRequest?) {
                    val req = request ?: return
                    val mediaResources = req.resources.filter {
                        it == PermissionRequest.RESOURCE_PROTECTED_MEDIA_ID
                    }.toTypedArray()
                    if (mediaResources.isNotEmpty()) {
                        req.grant(mediaResources)
                    } else {
                        req.deny()
                    }
                }

                override fun onConsoleMessage(consoleMessage: ConsoleMessage?): Boolean {
                    consoleMessage?.let {
                        Log.d("MoviePlayer", "JS [${it.messageLevel()}]: ${it.message()}")
                    }
                    return super.onConsoleMessage(consoleMessage)
                }
            }

            loadUrl("https://cinemaos.tech/player/$movieId")
            requestFocus()
        }
    }

    DisposableEffect(webView) {
        onDispose {
            webView.onPause()
            webView.loadUrl("about:blank")
            webView.destroy()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ComposeColor.Black)
            .onSizeChanged { containerSize = it }
            .onPreviewKeyEvent { keyEvent ->
                handleKeyEvent(webView, keyEvent.nativeKeyEvent)
            }
    ) {
        AndroidView(
            factory = { webView },
            modifier = Modifier.fillMaxSize()
        )

        // Stronger, high-visibility D-pad virtual cursor with click pulse
        if (cursorVisible && containerSize.width > 0 && containerSize.height > 0) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(
                    x = size.width * smoothX,
                    y = size.height * smoothY
                )
                drawCircle(
                    color = ComposeColor.Black.copy(alpha = 0.65f),
                    radius = 22f * clickScale,
                    center = center
                )
                drawCircle(
                    color = ComposeColor.White,
                    radius = 17f * clickScale,
                    center = center,
                    style = Stroke(width = 4f)
                )
                drawCircle(
                    color = ComposeColor.White,
                    radius = 5f,
                    center = center
                )
            }
        }
    }
}
