package com.picxy.browser

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.picxy.browser.ui.theme.PicxyBrowserTheme
import com.picxy.browser.ui.theme.PicxyColors
import org.mozilla.geckoview.GeckoRuntime
import org.mozilla.geckoview.GeckoSession
import org.mozilla.geckoview.GeckoSessionSettings
import org.mozilla.geckoview.GeckoView

class MainActivity : ComponentActivity() {

    private var runtime: GeckoRuntime? = null
    private var session: GeckoSession? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        val rt = GeckoRuntime.create(this)
        val gs = GeckoSession(GeckoSessionSettings.Builder().useTrackingProtection(true).build())
        gs.open(rt)
        runtime = rt
        session = gs
        setContent {
            PicxyBrowserTheme {
                BrowserApp(runtime = rt, session = gs)
            }
        }
    }

    override fun onDestroy() {
        session?.close()
        runtime?.shutdown()
        super.onDestroy()
    }
}

private fun normalizeInput(raw: String): String {
    val t = raw.trim()
    if (t.isEmpty()) return "https://duckduckgo.com"
    if (t.contains(" ") || (!t.contains(".") && !t.contains("://"))) {
        return "https://duckduckgo.com/?q=" + java.net.URLEncoder.encode(t, "UTF-8")
    }
    return if (t.contains("://")) t else "https://$t"
}

@Composable
fun BrowserApp(runtime: GeckoRuntime, session: GeckoSession) {
    val context = LocalContext.current
    var address by remember { mutableStateOf("https://duckduckgo.com") }
    var pageUrl by remember { mutableStateOf("https://duckduckgo.com") }
    var loading by remember { mutableStateOf(false) }
    var canBack by remember { mutableStateOf(false) }
    var canForward by remember { mutableStateOf(false) }

    DisposableEffect(session) {
        session.progressDelegate = object : GeckoSession.ProgressDelegate {
            override fun onPageStart(session: GeckoSession, url: String) {
                loading = true
                pageUrl = url
                address = url
            }

            override fun onPageStop(session: GeckoSession, success: Boolean) {
                loading = false
            }
        }
        session.navigationDelegate = object : GeckoSession.NavigationDelegate {
            override fun onCanGoBack(session: GeckoSession, canGoBack: Boolean) {
                canBack = canGoBack
            }

            override fun onCanGoForward(session: GeckoSession, canGoForward: Boolean) {
                canForward = canGoForward
            }
        }
        onDispose {
            session.progressDelegate = null
            session.navigationDelegate = null
        }
    }

    LaunchedEffect(Unit) {
        session.loadUri("https://duckduckgo.com")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PicxyColors.PureBlack)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CircleCtrl(label = "‹", enabled = canBack) { if (canBack) session.goBack() }
            CircleCtrl(label = "›", enabled = canForward) { if (canForward) session.goForward() }
            OutlinedTextField(
                value = address,
                onValueChange = { address = it },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                keyboardActions = KeyboardActions(onGo = { session.loadUri(normalizeInput(address)) }),
                placeholder = { Text("Search or enter address", color = PicxyColors.TextMuted, style = MaterialTheme.typography.bodyMedium) },
                modifier = Modifier.weight(1f),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = PicxyColors.PureWhite,
                    unfocusedTextColor = PicxyColors.PureWhite,
                    focusedBorderColor = PicxyColors.SubtleBorder,
                    unfocusedBorderColor = PicxyColors.Hairline,
                    cursorColor = PicxyColors.PureWhite,
                    focusedContainerColor = PicxyColors.SurfaceDark,
                    unfocusedContainerColor = PicxyColors.SurfaceDark
                )
            )
            CircleCtrl(label = "↻", enabled = true) { session.loadUri(pageUrl) }
        }

        if (loading) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth().height(2.dp),
                color = PicxyColors.PureWhite,
                trackColor = PicxyColors.SurfaceElevated
            )
        } else {
            Spacer(modifier = Modifier.height(2.dp))
        }

        Box(modifier = Modifier.fillMaxSize().weight(1f)) {
            AndroidView(
                factory = { ctx ->
                    GeckoView(ctx).also { it.setSession(session) }
                },
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
private fun CircleCtrl(label: String, enabled: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(42.dp)
            .clip(CircleShape)
            .background(PicxyColors.SurfaceElevated)
            .clickable(enabled = enabled) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            style = MaterialTheme.typography.titleLarge,
            color = if (enabled) PicxyColors.PureWhite else PicxyColors.TextMuted
        )
    }
}

@Suppress("unused")
private val keepRounded = RoundedCornerShape(16.dp)
