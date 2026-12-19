package com.picxy.browser

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.picxy.browser.ui.glass.ProvideGlassBackdrop
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.picxy.browser.ui.theme.PicxyBrowserTheme
import com.picxy.browser.ui.glass.GlassChip
import com.picxy.browser.ui.theme.PicxyColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.mozilla.geckoview.GeckoRuntime
import org.mozilla.geckoview.GeckoSession
import org.mozilla.geckoview.GeckoSessionSettings
import org.mozilla.geckoview.GeckoView

/** One browser tab: its own GeckoSession + observable per-tab state. */
class BrowserTab(val id: Long, val session: GeckoSession) {
    var url by mutableStateOf(BrowserLogic.HOME_URL)
    var title by mutableStateOf("")
    var loading by mutableStateOf(false)
    var canBack by mutableStateOf(false)
    var canForward by mutableStateOf(false)
    var isPrivate by mutableStateOf(false)
    val displayTitle: String get() = (if (isPrivate) "\uD83D\uDD76\uFE0F " else "") + title.ifBlank { url }
}

enum class BrowserOverlay { NONE, HISTORY, BOOKMARKS }

class MainActivity : ComponentActivity() {

    private var runtime: GeckoRuntime? = null
    private val openSessions = mutableListOf<GeckoSession>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        val rt = GeckoRuntime.create(this)
        runtime = rt
        setContent {
            PicxyBrowserTheme {
                val picxyBackdrop = rememberLayerBackdrop {
                    drawRect(PicxyColors.PureBlack)
                    drawContent()
                }
                ProvideGlassBackdrop(picxyBackdrop) {
                    Box(Modifier.fillMaxSize().layerBackdrop(picxyBackdrop)) {
                        BrowserApp(
                            runtime = rt,
                            onSessionCreated = { openSessions.add(it) }
                        )
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        openSessions.forEach { runCatching { it.close() } }
        openSessions.clear()
        runtime?.shutdown()
        runtime = null
        super.onDestroy()
    }
}

@Composable
fun BrowserApp(runtime: GeckoRuntime, onSessionCreated: (GeckoSession) -> Unit) {
    val context = LocalContext.current
    val store = remember { BrowserStore(context) }
    val scope = rememberCoroutineScope()
    val tabs = remember { mutableStateListOf<BrowserTab>() }
    var activeId by remember { mutableStateOf<Long?>(null) }
    var nextId by remember { mutableStateOf(1L) }
    var address by remember { mutableStateOf(BrowserLogic.HOME_URL) }
    var overlay by remember { mutableStateOf(BrowserOverlay.NONE) }
    var history by remember { mutableStateOf(store.loadHistory()) }
    var bookmarks by remember { mutableStateOf(store.loadBookmarks()) }
    var findVisible by remember { mutableStateOf(false) }
    var findQuery by remember { mutableStateOf("") }


    val activeTab = tabs.find { it.id == activeId }

    fun runFind(backwards: Boolean) {
        val tab = activeTab ?: return
        if (findQuery.isBlank()) return
        // Fire-and-forget: GeckoView renders the highlight itself.
        tab.session.finder.find(
            findQuery,
            if (backwards) GeckoSession.FINDER_FIND_BACKWARDS else GeckoSession.FINDER_FIND_FORWARD
        )
    }

    fun attachDelegates(tab: BrowserTab) {
        tab.session.progressDelegate = object : GeckoSession.ProgressDelegate {
            override fun onPageStart(session: GeckoSession, url: String) {
                tab.loading = true
                tab.url = url
            }

            override fun onPageStop(session: GeckoSession, success: Boolean) {
                tab.loading = false
                if (success && tab.url.isNotBlank()) {
                    val entry = HistoryEntry(tab.url, tab.displayTitle, System.currentTimeMillis())
                    scope.launch(Dispatchers.IO) {
                        val next = BrowserLogic.pushHistory(store.loadHistory(), entry)
                        store.saveHistory(next)
                        history = next
                        if (!tab.isPrivate) store.saveLastUrl(tab.url)
                    }
                }
            }
        }
        tab.session.navigationDelegate = object : GeckoSession.NavigationDelegate {
            override fun onCanGoBack(session: GeckoSession, canGoBack: Boolean) {
                tab.canBack = canGoBack
            }

            override fun onCanGoForward(session: GeckoSession, canGoForward: Boolean) {
                tab.canForward = canGoForward
            }
        }
        tab.session.contentDelegate = object : GeckoSession.ContentDelegate {
            override fun onTitleChange(session: GeckoSession, title: String?) {
                tab.title = title ?: ""
            }
        }
    }

    fun loadIntoActive(raw: String) {
        val tab = activeTab ?: return
        tab.session.loadUri(BrowserLogic.normalizeInput(raw))
    }

    fun selectTab(id: Long) {
        activeId = id
        val tab = tabs.find { it.id == id } ?: return
        address = tab.url
    }

    fun newTab(url: String = BrowserLogic.HOME_URL, privateMode: Boolean = false) {
        val settingsBuilder = GeckoSessionSettings.Builder().useTrackingProtection(true)
        if (privateMode) settingsBuilder.usePrivateMode(true)
        val settings = settingsBuilder.build()
        val session = GeckoSession(settings)
        session.open(runtime)
        onSessionCreated(session)
        val tab = BrowserTab(nextId++, session)
        tab.isPrivate = privateMode
        attachDelegates(tab)
        tabs.add(tab)
        activeId = tab.id
        address = url
        session.loadUri(url)
    }

    fun closeTab(tab: BrowserTab) {
        if (tabs.size <= 1) return
        val idx = tabs.indexOf(tab)
        tabs.remove(tab)
        runCatching { tab.session.close() }
        if (activeId == tab.id) {
            val next = tabs.getOrNull(idx.coerceAtMost(tabs.lastIndex)) ?: tabs.last()
            selectTab(next.id)
        }
    }

    // initial tab — restore last non-private page
    LaunchedEffect(Unit) {
        if (tabs.isEmpty()) {
            val restored = runCatching { store.loadLastUrl() }.getOrNull()
            newTab(restored?.takeIf { it.startsWith("http") } ?: BrowserLogic.HOME_URL)
        }
    }

    // keep the URL field in sync with the active tab (but not while typing — address
    // only changes here when the page URL changes or the tab switches)
    LaunchedEffect(activeId, activeTab?.url) {
        val tab = activeTab ?: return@LaunchedEffect
        address = tab.url
    }

    DisposableEffect(Unit) {
        onDispose {
            tabs.forEach { runCatching { it.session.close() } }
            tabs.clear()
        }
    }

    // back: close overlay first, else navigate the active session
    BackHandler(enabled = overlay != BrowserOverlay.NONE) { overlay = BrowserOverlay.NONE }
    BackHandler(enabled = overlay == BrowserOverlay.NONE && activeTab?.canBack == true) {
        activeTab?.session?.goBack()
    }

    Box(modifier = Modifier.fillMaxSize().background(PicxyColors.PureBlack)) {
        Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
            // ── top bar ──
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircleCtrl(label = "‹", enabled = activeTab?.canBack == true) { activeTab?.session?.goBack() }
                CircleCtrl(label = "›", enabled = activeTab?.canForward == true) { activeTab?.session?.goForward() }
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                    keyboardActions = KeyboardActions(onGo = { loadIntoActive(address) }),
                    placeholder = {
                        Text("Search or enter address", color = PicxyColors.TextMuted, style = MaterialTheme.typography.bodyMedium)
                    },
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
                val starred = activeTab != null && BrowserLogic.isBookmarked(bookmarks, activeTab.url)
                CircleCtrl(label = if (starred) "★" else "☆", enabled = activeTab != null) {
                    val tab = activeTab ?: return@CircleCtrl
                    val next = BrowserLogic.toggleBookmark(
                        bookmarks,
                        BookmarkEntry(tab.url, tab.displayTitle)
                    )
                    bookmarks = next
                    scope.launch(Dispatchers.IO) { store.saveBookmarks(next) }
                }
                CircleCtrl(label = "↻", enabled = activeTab != null) {
                    activeTab?.let { it.session.loadUri(it.url) }
                }
            }

            if (activeTab?.loading == true) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth().height(2.dp),
                    color = PicxyColors.PureWhite,
                    trackColor = PicxyColors.SurfaceElevated
                )
            } else {
                Spacer(modifier = Modifier.height(2.dp))
            }

            // ── tab strip ──
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEach { tab ->
                    val isActive = tab.id == activeId
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isActive) PicxyColors.SurfaceElevated else PicxyColors.SurfaceDark)
                            .clickable { selectTab(tab.id) }
                            .padding(start = 12.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            tab.displayTitle,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.width(96.dp),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isActive) PicxyColors.PureWhite else PicxyColors.TextSecondary
                        )
                        if (tabs.size > 1) {
                            Text(
                                "✕",
                                style = MaterialTheme.typography.labelSmall,
                                color = PicxyColors.TextMuted,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { closeTab(tab) }
                                    .padding(4.dp)
                            )
                        }
                    }
                }
                CircleCtrl(label = "+", enabled = true) { newTab() }
                TextChip(label = "Private") { newTab(privateMode = true) }
                TextChip(label = "Find") { findVisible = !findVisible }
                TextChip(label = "History") { overlay = BrowserOverlay.HISTORY }
                TextChip(label = "Bookmarks") { overlay = BrowserOverlay.BOOKMARKS }
            }

            // ── find-in-page bar ──
            if (findVisible) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = findQuery,
                        onValueChange = {
                            findQuery = it
                            runFind(backwards = false)
                        },
                        singleLine = true,
                        placeholder = { Text("Find in page", color = PicxyColors.TextMuted) },
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = PicxyColors.PureWhite,
                            unfocusedTextColor = PicxyColors.PureWhite,
                            focusedBorderColor = PicxyColors.OffWhite,
                            unfocusedBorderColor = PicxyColors.Hairline,
                            cursorColor = PicxyColors.PureWhite,
                            focusedContainerColor = PicxyColors.SurfaceDark,
                            unfocusedContainerColor = PicxyColors.SurfaceDark
                        )
                    )
                    TextChip(label = "↑") { runFind(backwards = true) }
                    TextChip(label = "↓") { runFind(backwards = false) }
                    TextChip(label = "✕") {
                        activeTab?.session?.finder?.clear()
                        findVisible = false
                        findQuery = ""
                    }
                }
            }

            // ── content ──
            Box(modifier = Modifier.fillMaxSize()) {
                if (activeTab != null) {
                    AndroidView(
                        factory = { ctx -> GeckoView(ctx) },
                        update = { gv ->
                            if (gv.tag !== activeTab.session) {
                                gv.setSession(activeTab.session)
                                gv.tag = activeTab.session
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }

                when (overlay) {
                    BrowserOverlay.HISTORY -> UrlListView(
                        title = "History",
                        rows = history.map { Triple(it.title, it.url, BrowserLogic.formatHistoryTime(it.ts)) },
                        onOpen = { url -> overlay = BrowserOverlay.NONE; loadIntoActive(url) },
                        onClear = {
                            history = emptyList()
                            scope.launch(Dispatchers.IO) { store.saveHistory(emptyList()) }
                        },
                        onClose = { overlay = BrowserOverlay.NONE }
                    )
                    BrowserOverlay.BOOKMARKS -> UrlListView(
                        title = "Bookmarks",
                        rows = bookmarks.map { Triple(it.title, it.url, "") },
                        onOpen = { url -> overlay = BrowserOverlay.NONE; loadIntoActive(url) },
                        onDelete = { url ->
                            bookmarks = bookmarks.filterNot { it.url == url }
                            scope.launch(Dispatchers.IO) { store.saveBookmarks(bookmarks) }
                        },
                        onClose = { overlay = BrowserOverlay.NONE }
                    )
                    BrowserOverlay.NONE -> {}
                }
            }
        }
    }
}

@Composable
private fun UrlListView(
    title: String,
    rows: List<Triple<String, String, String>>,
    onOpen: (String) -> Unit,
    onClear: (() -> Unit)? = null,
    onDelete: ((String) -> Unit)? = null,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PicxyColors.PureBlack)
            .padding(top = 4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title, style = MaterialTheme.typography.titleLarge, color = PicxyColors.PureWhite)
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                if (onClear != null) {
                    Text("Clear", color = PicxyColors.TextSecondary, modifier = Modifier.clickable { onClear() })
                }
                Text("✕", color = PicxyColors.PureWhite, modifier = Modifier.clickable { onClose() })
            }
        }
        if (rows.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Nothing here yet", color = PicxyColors.TextMuted, style = MaterialTheme.typography.bodyLarge)
            }
        } else {
            LazyColumn(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp)) {
                items(rows, key = { it.second }) { (rowTitle, url, meta) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(PicxyColors.SurfaceDark)
                            .clickable { onOpen(url) }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(rowTitle, maxLines = 1, overflow = TextOverflow.Ellipsis, color = PicxyColors.PureWhite, style = MaterialTheme.typography.titleMedium)
                            Text(url, maxLines = 1, overflow = TextOverflow.Ellipsis, color = PicxyColors.TextSecondary, style = MaterialTheme.typography.labelSmall)
                        }
                        if (meta.isNotEmpty()) {
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(meta, color = PicxyColors.TextMuted, style = MaterialTheme.typography.labelSmall)
                        }
                        if (onDelete != null) {
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                "✕",
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { onDelete(url) }
                                    .padding(6.dp),
                                color = PicxyColors.TextMuted
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TextChip(label: String, onClick: () -> Unit) {
    GlassChip(label = label, onClick = onClick)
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
