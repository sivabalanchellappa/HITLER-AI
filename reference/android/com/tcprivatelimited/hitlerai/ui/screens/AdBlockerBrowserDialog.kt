package com.tcprivatelimited.hitlerai.ui.screens

import android.annotation.SuppressLint
import android.webkit.CookieManager
import android.webkit.PermissionRequest
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Computer
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.tcprivatelimited.hitlerai.ui.theme.LocalWorkspacePreset
import com.tcprivatelimited.hitlerai.ui.theme.StatusGreen
import java.io.ByteArrayInputStream
import java.net.URLEncoder
import java.util.Locale

const val SHIELD_HUB_URL = "hub://shield"

private const val DESKTOP_USER_AGENT =
    "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Safari/537.36"

enum class ShieldCategory(val title: String) {
    STREAMING("Streaming & OTT"),
    MUSIC_VIDEO("Music & Video"),
    SOCIAL("Social & Messaging"),
    CODING_DESIGN("Coding & Design")
}

data class ShieldAppShortcut(
    val id: String,
    val label: String,
    val badgeText: String,
    val url: String,
    val category: ShieldCategory,
    val accentColor: Color,
    val preferDesktopMode: Boolean = false,
    val hostPatterns: List<String> = emptyList()
)

val adBlockerShieldShortcuts: List<ShieldAppShortcut> = listOf(
    // Streaming & OTT
    ShieldAppShortcut(
        id = "netflix",
        label = "Netflix",
        badgeText = "N",
        url = "https://www.netflix.com",
        category = ShieldCategory.STREAMING,
        accentColor = Color(0xFFE50914),
        hostPatterns = listOf("netflix.com")
    ),
    ShieldAppShortcut(
        id = "prime_video",
        label = "Amazon Prime",
        badgeText = "P",
        url = "https://www.primevideo.com",
        category = ShieldCategory.STREAMING,
        accentColor = Color(0xFF00A8E1),
        hostPatterns = listOf("primevideo.com", "amazon.com", "amazon.in")
    ),
    ShieldAppShortcut(
        id = "disney_plus",
        label = "Disney+",
        badgeText = "D+",
        url = "https://www.disneyplus.com",
        category = ShieldCategory.STREAMING,
        accentColor = Color(0xFF1A6BFF),
        hostPatterns = listOf("disneyplus.com")
    ),
    ShieldAppShortcut(
        id = "zee5",
        label = "ZEE5",
        badgeText = "Z5",
        url = "https://www.zee5.com",
        category = ShieldCategory.STREAMING,
        accentColor = Color(0xFFA855F7),
        hostPatterns = listOf("zee5.com")
    ),
    ShieldAppShortcut(
        id = "sun_nxt",
        label = "Sun Next",
        badgeText = "SN",
        url = "https://www.sunnxt.com",
        category = ShieldCategory.STREAMING,
        accentColor = Color(0xFFF59E0B),
        hostPatterns = listOf("sunnxt.com")
    ),
    ShieldAppShortcut(
        id = "mx_player",
        label = "MX Player",
        badgeText = "MX",
        url = "https://www.mxplayer.in",
        category = ShieldCategory.STREAMING,
        accentColor = Color(0xFF0091FF),
        hostPatterns = listOf("mxplayer.in")
    ),
    ShieldAppShortcut(
        id = "jiohotstar",
        label = "JioHotstar",
        badgeText = "JH",
        url = "https://www.hotstar.com",
        category = ShieldCategory.STREAMING,
        accentColor = Color(0xFF2563EB),
        hostPatterns = listOf("hotstar.com")
    ),
    ShieldAppShortcut(
        id = "sonyliv",
        label = "SonyLIV",
        badgeText = "SL",
        url = "https://www.sonyliv.com",
        category = ShieldCategory.STREAMING,
        accentColor = Color(0xFFEC4899),
        hostPatterns = listOf("sonyliv.com")
    ),
    // Music & Video
    ShieldAppShortcut(
        id = "youtube",
        label = "YouTube",
        badgeText = "YT",
        url = "https://m.youtube.com",
        category = ShieldCategory.MUSIC_VIDEO,
        accentColor = Color(0xFFFF0000),
        hostPatterns = listOf("youtube.com", "youtu.be")
    ),
    ShieldAppShortcut(
        id = "youtube_music",
        label = "YouTube Music",
        badgeText = "YM",
        url = "https://music.youtube.com",
        category = ShieldCategory.MUSIC_VIDEO,
        accentColor = Color(0xFFFF4D4F),
        hostPatterns = listOf("music.youtube.com")
    ),
    ShieldAppShortcut(
        id = "spotify",
        label = "Spotify",
        badgeText = "SP",
        url = "https://open.spotify.com",
        category = ShieldCategory.MUSIC_VIDEO,
        accentColor = Color(0xFF1DB954),
        preferDesktopMode = true,
        hostPatterns = listOf("spotify.com")
    ),
    // Social & Messaging
    ShieldAppShortcut(
        id = "whatsapp",
        label = "WhatsApp",
        badgeText = "WA",
        url = "https://web.whatsapp.com",
        category = ShieldCategory.SOCIAL,
        accentColor = Color(0xFF25D366),
        preferDesktopMode = true,
        hostPatterns = listOf("whatsapp.com")
    ),
    ShieldAppShortcut(
        id = "instagram",
        label = "Instagram",
        badgeText = "IG",
        url = "https://www.instagram.com",
        category = ShieldCategory.SOCIAL,
        accentColor = Color(0xFFE1306C),
        hostPatterns = listOf("instagram.com")
    ),
    ShieldAppShortcut(
        id = "snapchat",
        label = "Snapchat",
        badgeText = "SC",
        url = "https://web.snapchat.com",
        category = ShieldCategory.SOCIAL,
        accentColor = Color(0xFFFFFC00),
        preferDesktopMode = true,
        hostPatterns = listOf("snapchat.com")
    ),
    ShieldAppShortcut(
        id = "telegram",
        label = "Telegram",
        badgeText = "TG",
        url = "https://web.telegram.org",
        category = ShieldCategory.SOCIAL,
        accentColor = Color(0xFF26A5E4),
        hostPatterns = listOf("telegram.org", "t.me")
    ),
    ShieldAppShortcut(
        id = "x_social",
        label = "X",
        badgeText = "X",
        url = "https://x.com",
        category = ShieldCategory.SOCIAL,
        accentColor = Color(0xFFE2E8F0),
        hostPatterns = listOf("x.com", "twitter.com")
    ),
    // Coding & Design
    ShieldAppShortcut(
        id = "github",
        label = "GitHub",
        badgeText = "GH",
        url = "https://github.com",
        category = ShieldCategory.CODING_DESIGN,
        accentColor = Color(0xFFA78BFA),
        hostPatterns = listOf("github.com")
    ),
    ShieldAppShortcut(
        id = "vercel",
        label = "Vercel",
        badgeText = "VC",
        url = "https://vercel.com",
        category = ShieldCategory.CODING_DESIGN,
        accentColor = Color(0xFFCBD5E1),
        hostPatterns = listOf("vercel.com")
    ),
    ShieldAppShortcut(
        id = "canva",
        label = "Canva",
        badgeText = "CV",
        url = "https://www.canva.com",
        category = ShieldCategory.CODING_DESIGN,
        accentColor = Color(0xFF06B6D4),
        hostPatterns = listOf("canva.com")
    ),
    ShieldAppShortcut(
        id = "figma",
        label = "Figma",
        badgeText = "FG",
        url = "https://www.figma.com",
        category = ShieldCategory.CODING_DESIGN,
        accentColor = Color(0xFFF43F5E),
        hostPatterns = listOf("figma.com")
    ),
    ShieldAppShortcut(
        id = "web_search",
        label = "Search",
        badgeText = "GO",
        url = "https://duckduckgo.com",
        category = ShieldCategory.CODING_DESIGN,
        accentColor = Color(0xFF10B981),
        hostPatterns = listOf("duckduckgo.com")
    )
)

fun findShieldShortcutForUrl(url: String?): ShieldAppShortcut? {
    val host = try {
        android.net.Uri.parse(url.orEmpty()).host?.lowercase(Locale.US).orEmpty()
    } catch (_: Exception) {
        ""
    }
    if (host.isBlank()) return null
    // Match longer/more specific host patterns first (e.g. music.youtube.com before youtube.com)
    return adBlockerShieldShortcuts
        .flatMap { shortcut -> shortcut.hostPatterns.map { pattern -> shortcut to pattern } }
        .sortedByDescending { it.second.length }
        .firstOrNull { (_, pattern) -> host == pattern || host.endsWith(".$pattern") }
        ?.first
}

private object AdBlockerEngine {
    private val blockedHostSuffixes = setOf(
        "doubleclick.net",
        "googlesyndication.com",
        "googleadservices.com",
        "adservice.google.com",
        "pagead2.googlesyndication.com",
        "imasdk.googleapis.com",
        "google-analytics.com",
        "googletagmanager.com",
        "taboola.com",
        "outbrain.com",
        "amazon-adsystem.com",
        "adnxs.com",
        "adsrvr.org",
        "criteo.com",
        "criteo.net",
        "pubmatic.com",
        "rubiconproject.com",
        "openx.net",
        "casalemedia.com",
        "moatads.com",
        "scorecardresearch.com",
        "quantserve.com",
        "mgid.com",
        "popads.net",
        "popcash.net",
        "propellerads.com",
        "revcontent.com",
        "zedo.com",
        "bidswitch.net",
        "sharethrough.com",
        "smartadserver.com",
        "advertising.com",
        "adcolony.com",
        "applovin.com",
        "unityads.unity3d.com",
        "chartboost.com",
        "vungle.com",
        "inmobi.com",
        "flurry.com",
        "mixpanel.com",
        "hotjar.com",
        "fullstory.com",
        "facebook.net",
        "ads.twitter.com",
        "ads.linkedin.com",
        "ads.pinterest.com",
        "analytics.tiktok.com",
        "ads.instagram.com",
        "tr.snapchat.com",
        "ads-fa.spotify.com",
        "analytics.spotify.com",
        "adeventtracker.spotify.com",
        "adroll.com",
        "yieldmo.com",
        "33across.com",
        "media.net",
        "adsterra.com",
        "exoclick.com",
        "juicyads.com",
        "trafficjunky.net"
    )

    private val blockedPathKeywords = listOf(
        "/ads/",
        "/adserver",
        "/adservice",
        "/pagead",
        "/api/stats/ads",
        "/ptracking",
        "/banner_ad",
        "/popunder",
        "doubleclick",
        "/scevent"
    )

    fun isAdOrTrackerUrl(url: String?, host: String?): Boolean {
        val h = host?.lowercase(Locale.US).orEmpty()
        if (h.isNotEmpty()) {
            if (blockedHostSuffixes.any { suffix -> h == suffix || h.endsWith(".$suffix") }) {
                return true
            }
            if (h.startsWith("ads.") || h.startsWith("ad.") || h.startsWith("adserver.") || h.startsWith("track.")) {
                return true
            }
        }
        val u = url?.lowercase(Locale.US).orEmpty()
        return blockedPathKeywords.any { u.contains(it) }
    }

    fun emptyBlockedResponse(): WebResourceResponse =
        WebResourceResponse("text/plain", "utf-8", ByteArrayInputStream(ByteArray(0)))

    const val COSMETIC_AD_HIDE_JS = """
        (function() {
            try {
                var style = document.getElementById('hitler-ad-shield-style');
                if (!style) {
                    style = document.createElement('style');
                    style.id = 'hitler-ad-shield-style';
                    style.innerHTML = [
                        'ins.adsbygoogle',
                        'iframe[src*="doubleclick"]',
                        'iframe[src*="googlesyndication"]',
                        'ytd-ad-slot-renderer',
                        'ytm-promoted-sparkles-web-renderer',
                        'ytm-promoted-video-renderer',
                        '.ytp-ad-module',
                        '.ytp-ad-overlay-container',
                        '[id*="google_ads"]',
                        '[class*="ad-banner"]',
                        '[class*="ad-slot"]',
                        '[class*="sponsored-ad"]',
                        '[data-ad-slot]'
                    ].join(',') + '{ display: none !important; visibility: hidden !important; height: 0 !important; }';
                    (document.head || document.documentElement).appendChild(style);
                }
            } catch (e) {}
        })();
    """
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun AdBlockerBrowserDialog(
    initialUrl: String,
    adShieldEnabled: Boolean,
    disabledShieldServiceIds: Set<String> = emptySet(),
    onToggleAdShield: (Boolean) -> Unit,
    onToggleServiceShield: (String, Boolean) -> Unit = { _, _ -> },
    onAdBlocked: () -> Unit = {},
    onOpenGlobalShieldSettings: () -> Unit = {},
    onDismiss: () -> Unit
) {
    val preset = LocalWorkspacePreset.current
    val startsOnHub = initialUrl.isBlank() || initialUrl == SHIELD_HUB_URL
    var showHub by remember(initialUrl) { mutableStateOf(startsOnHub) }
    var desktopMode by remember(initialUrl) {
        mutableStateOf(
            adBlockerShieldShortcuts.any {
                it.preferDesktopMode && initialUrl.startsWith(it.url, ignoreCase = true)
            }
        )
    }
    var addressInput by remember(initialUrl) {
        mutableStateOf(if (startsOnHub) "" else normalizeBrowserInput(initialUrl))
    }
    var currentUrl by remember(initialUrl) {
        mutableStateOf(if (startsOnHub) "https://duckduckgo.com" else normalizeBrowserInput(initialUrl))
    }
    var blockedCount by remember { mutableIntStateOf(0) }
    var pageProgress by remember { mutableIntStateOf(0) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var defaultUserAgent by remember { mutableStateOf<String?>(null) }

    val activeService = remember(currentUrl, showHub) {
        if (showHub) null else findShieldShortcutForUrl(currentUrl)
    }
    val activeServiceAllowed = activeService == null || !disabledShieldServiceIds.contains(activeService.id)
    val effectiveShieldActive = adShieldEnabled && activeServiceAllowed

    // Thread-safe mirrors for WebViewClient callbacks (shouldInterceptRequest runs off UI thread)
    val shieldEnabledRef = remember { java.util.concurrent.atomic.AtomicBoolean(adShieldEnabled) }
    val disabledServicesRef = remember { java.util.concurrent.atomic.AtomicReference(disabledShieldServiceIds) }
    val activeServiceIdRef = remember { java.util.concurrent.atomic.AtomicReference<String?>(activeService?.id) }
    shieldEnabledRef.set(adShieldEnabled)
    disabledServicesRef.set(disabledShieldServiceIds)
    activeServiceIdRef.set(activeService?.id)

    fun openUrlInShield(rawUrl: String, forceDesktop: Boolean? = null) {
        val target = normalizeBrowserInput(rawUrl)
        val shouldUseDesktop = forceDesktop ?: desktopMode
        desktopMode = shouldUseDesktop
        currentUrl = target
        addressInput = target
        activeServiceIdRef.set(findShieldShortcutForUrl(target)?.id)
        showHub = false
        webViewRef?.let { view ->
            val ua = if (shouldUseDesktop) DESKTOP_USER_AGENT else (defaultUserAgent ?: view.settings.userAgentString)
            view.settings.userAgentString = ua
            view.settings.useWideViewPort = shouldUseDesktop
            view.settings.loadWithOverviewMode = shouldUseDesktop
            view.loadUrl(target)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(preset.baseColor)
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Top Shield Header + Hub + Global Settings + Desktop Toggle + Shield Switch + Close
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(preset.surfaceColor)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val badgeColor = when {
                    effectiveShieldActive -> StatusGreen
                    adShieldEnabled && !activeServiceAllowed -> Color(0xFFF59E0B)
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }
                val badgeLabel = when {
                    effectiveShieldActive -> "$blockedCount blocked"
                    adShieldEnabled && activeService != null -> "${activeService.label} off"
                    else -> "Shield off"
                }

                Surface(
                    shape = CircleShape,
                    color = if (effectiveShieldActive) StatusGreen.copy(alpha = 0.18f) else preset.elevatedSurfaceColor,
                    modifier = Modifier.border(
                        1.dp,
                        if (effectiveShieldActive) StatusGreen.copy(alpha = 0.65f) else badgeColor.copy(alpha = 0.55f),
                        CircleShape
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Shield,
                            contentDescription = "Ad Blocker Shield",
                            tint = badgeColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = badgeLabel,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = badgeColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                // Home / Shield Hub toggle
                IconButton(
                    onClick = { showHub = !showHub },
                    modifier = Modifier
                        .size(40.dp)
                        .testTag("shield_hub_home_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Home,
                        contentDescription = "Ad Blocker Shield Hub",
                        tint = if (showHub) StatusGreen else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Jump to Global Shield Status dashboard in Settings
                IconButton(
                    onClick = {
                        onDismiss()
                        onOpenGlobalShieldSettings()
                    },
                    modifier = Modifier
                        .size(40.dp)
                        .testTag("shield_open_global_settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Tune,
                        contentDescription = "Global Shield Status settings",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(19.dp)
                    )
                }

                // Desktop Mode toggle (great for WhatsApp Web, Snapchat Web, Spotify Web)
                IconButton(
                    onClick = {
                        val next = !desktopMode
                        desktopMode = next
                        if (!showHub) {
                            webViewRef?.let { view ->
                                view.settings.userAgentString = if (next) DESKTOP_USER_AGENT
                                else (defaultUserAgent ?: view.settings.userAgentString)
                                view.settings.useWideViewPort = next
                                view.settings.loadWithOverviewMode = next
                                view.reload()
                            }
                        }
                    },
                    modifier = Modifier
                        .size(40.dp)
                        .testTag("shield_desktop_mode_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Computer,
                        contentDescription = if (desktopMode) "Disable desktop view" else "Enable desktop view",
                        tint = if (desktopMode) StatusGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(19.dp)
                    )
                }

                Switch(
                    checked = effectiveShieldActive,
                    onCheckedChange = { checked ->
                        if (!showHub && activeService != null && adShieldEnabled) {
                            onToggleServiceShield(activeService.id, checked)
                            webViewRef?.reload()
                        } else {
                            onToggleAdShield(checked)
                        }
                    },
                    modifier = Modifier.testTag("shield_browser_toggle_switch")
                )

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(42.dp)
                        .testTag("close_adblocker_browser_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Close Ad Blocker Browser",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // Address Bar + Navigation Controls
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(preset.surfaceColor)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                IconButton(
                    onClick = {
                        if (!showHub && webViewRef?.canGoBack() == true) {
                            webViewRef?.goBack()
                        } else {
                            showHub = true
                        }
                    },
                    modifier = Modifier.size(38.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = "Back",
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(
                    onClick = { if (!showHub && webViewRef?.canGoForward() == true) webViewRef?.goForward() },
                    modifier = Modifier.size(38.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                        contentDescription = "Forward",
                        modifier = Modifier.size(18.dp)
                    )
                }

                OutlinedTextField(
                    value = addressInput,
                    onValueChange = { addressInput = it },
                    singleLine = true,
                    placeholder = {
                        Text(
                            "Search or open Netflix, Prime, YouTube…",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    shape = CircleShape,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = StatusGreen,
                        unfocusedBorderColor = preset.borderColor
                    ),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                    keyboardActions = KeyboardActions(
                        onGo = { openUrlInShield(addressInput) }
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("adblocker_url_input")
                )

                IconButton(
                    onClick = { if (!showHub) webViewRef?.reload() },
                    modifier = Modifier.size(38.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Refresh,
                        contentDescription = "Reload",
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Quick-Switch Horizontal Strip (all streaming, music, social & coding apps 1 tap away)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(preset.surfaceColor)
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                adBlockerShieldShortcuts.forEach { app ->
                    val isCurrent = !showHub && currentUrl.startsWith(app.url, ignoreCase = true)
                    Surface(
                        shape = CircleShape,
                        color = if (isCurrent) app.accentColor.copy(alpha = 0.22f) else preset.elevatedSurfaceColor,
                        modifier = Modifier
                            .clip(CircleShape)
                            .border(
                                width = 1.dp,
                                color = if (isCurrent) app.accentColor else preset.borderColor.copy(alpha = 0.55f),
                                shape = CircleShape
                            )
                            .clickable {
                                openUrlInShield(app.url, forceDesktop = app.preferDesktopMode)
                            }
                            .testTag("shield_chip_${app.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(app.accentColor)
                            )
                            Text(
                                text = app.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            if (!showHub && pageProgress in 1..99) {
                LinearProgressIndicator(
                    progress = { pageProgress / 100f },
                    color = StatusGreen,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                )
            }

            // Main Body: Either Ad Blocker Shield Hub OR Live Ad-Blocked WebView
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                // Keep WebView alive once launched so switching back from Hub keeps login session
                if (!showHub || webViewRef != null) {
                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = { ctx ->
                            WebView(ctx).apply {
                                webViewRef = this
                                defaultUserAgent = settings.userAgentString
                                settings.javaScriptEnabled = true
                                settings.domStorageEnabled = true
                                settings.databaseEnabled = true
                                settings.setSupportMultipleWindows(false)
                                settings.mediaPlaybackRequiresUserGesture = true
                                settings.userAgentString = if (desktopMode) DESKTOP_USER_AGENT
                                else (defaultUserAgent ?: settings.userAgentString)
                                settings.useWideViewPort = desktopMode
                                settings.loadWithOverviewMode = desktopMode
                                CookieManager.getInstance().setAcceptCookie(true)
                                CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)

                                webChromeClient = object : WebChromeClient() {
                                    override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                        pageProgress = newProgress
                                    }

                                    override fun onPermissionRequest(request: PermissionRequest?) {
                                        // Deny protected media DRM / EME probes and unrequested hardware access
                                        request?.deny()
                                    }
                                }

                                webViewClient = object : WebViewClient() {
                                    override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                                        super.onPageStarted(view, url, favicon)
                                        if (!url.isNullOrBlank() && url != "about:blank") {
                                            activeServiceIdRef.set(findShieldShortcutForUrl(url)?.id)
                                        }
                                    }

                                    override fun shouldInterceptRequest(
                                        view: WebView?,
                                        request: WebResourceRequest?
                                    ): WebResourceResponse? {
                                        val activeId = activeServiceIdRef.get()
                                        val isServiceProtected = activeId == null ||
                                            !disabledServicesRef.get().contains(activeId)
                                        if (shieldEnabledRef.get() && isServiceProtected) {
                                            val reqUri = request?.url
                                            if (AdBlockerEngine.isAdOrTrackerUrl(reqUri?.toString(), reqUri?.host)) {
                                                view?.post {
                                                    blockedCount += 1
                                                    onAdBlocked()
                                                }
                                                return AdBlockerEngine.emptyBlockedResponse()
                                            }
                                        }
                                        return super.shouldInterceptRequest(view, request)
                                    }

                                    override fun onPageFinished(view: WebView?, url: String?) {
                                        super.onPageFinished(view, url)
                                        if (!url.isNullOrBlank() && url != "about:blank") {
                                            addressInput = url
                                            currentUrl = url
                                            activeServiceIdRef.set(findShieldShortcutForUrl(url)?.id)
                                        }
                                        val activeId = activeServiceIdRef.get()
                                        val isServiceProtected = activeId == null ||
                                            !disabledServicesRef.get().contains(activeId)
                                        if (shieldEnabledRef.get() && isServiceProtected) {
                                            view?.evaluateJavascript(AdBlockerEngine.COSMETIC_AD_HIDE_JS, null)
                                        }
                                    }

                                    override fun onRenderProcessGone(
                                        view: WebView?,
                                        detail: RenderProcessGoneDetail?
                                    ): Boolean {
                                        return true
                                    }
                                }

                                if (!showHub) {
                                    loadUrl(currentUrl)
                                }
                            }
                        },
                        onRelease = { view ->
                            view.onPause()
                            view.stopLoading()
                            view.loadUrl("about:blank")
                            view.removeAllViews()
                            view.destroy()
                        }
                    )
                }

                if (showHub) {
                    AdBlockerShieldHubView(
                        adShieldEnabled = adShieldEnabled,
                        disabledShieldServiceIds = disabledShieldServiceIds,
                        blockedCount = blockedCount,
                        onOpenShortcut = { shortcut ->
                            openUrlInShield(shortcut.url, forceDesktop = shortcut.preferDesktopMode)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun AdBlockerShieldHubView(
    adShieldEnabled: Boolean,
    disabledShieldServiceIds: Set<String>,
    blockedCount: Int,
    onOpenShortcut: (ShieldAppShortcut) -> Unit
) {
    val preset = LocalWorkspacePreset.current
    val grouped = remember {
        ShieldCategory.entries.map { cat ->
            cat to adBlockerShieldShortcuts.filter { it.category == cat }
        }
    }
    val protectedCount = adBlockerShieldShortcuts.count { !disabledShieldServiceIds.contains(it.id) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(preset.baseColor),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = preset.surfaceColor,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 1.dp,
                        color = if (adShieldEnabled) StatusGreen.copy(alpha = 0.55f) else preset.borderColor,
                        shape = RoundedCornerShape(20.dp)
                    )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(StatusGreen.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Shield,
                            contentDescription = null,
                            tint = StatusGreen,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Ad Blocker Shield Hub",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (adShieldEnabled) {
                                "$protectedCount/${adBlockerShieldShortcuts.size} services shielded ($blockedCount blocked). Tap the tune icon above for Global Shield Status."
                            } else {
                                "Global Shield is paused. Toggle the switch above to enable ad & tracker blocking."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        grouped.forEach { (category, apps) ->
            item(key = "cat_${category.name}") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = category.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    val rows = apps.chunked(3)
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        rows.forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                rowItems.forEach { app ->
                                    val serviceActive = adShieldEnabled && !disabledShieldServiceIds.contains(app.id)
                                    ShieldHubAppTile(
                                        shortcut = app,
                                        shieldActive = serviceActive,
                                        onClick = { onOpenShortcut(app) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                repeat(3 - rowItems.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShieldHubAppTile(
    shortcut: ShieldAppShortcut,
    shieldActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val preset = LocalWorkspacePreset.current
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = preset.surfaceColor,
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .border(
                1.dp,
                if (shieldActive) shortcut.accentColor.copy(alpha = 0.48f) else preset.borderColor.copy(alpha = 0.6f),
                RoundedCornerShape(18.dp)
            )
            .clickable(onClick = onClick)
            .testTag("shield_tile_${shortcut.id}")
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(if (shieldActive) StatusGreen else MaterialTheme.colorScheme.outline)
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(shortcut.accentColor.copy(alpha = if (shieldActive) 0.2f else 0.1f))
                        .border(
                            1.dp,
                            shortcut.accentColor.copy(alpha = if (shieldActive) 0.55f else 0.25f),
                            RoundedCornerShape(14.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = shortcut.badgeText,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (shieldActive) shortcut.accentColor else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = shortcut.label,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

private fun normalizeBrowserInput(raw: String): String {
    val trimmed = raw.trim()
    if (trimmed.isBlank() || trimmed == SHIELD_HUB_URL) return "https://duckduckgo.com"
    if (trimmed.startsWith("http://", ignoreCase = true) || trimmed.startsWith("https://", ignoreCase = true)) {
        return trimmed
    }
    if (!trimmed.contains(" ") && trimmed.contains(".")) {
        return "https://$trimmed"
    }
    return "https://duckduckgo.com/?q=${URLEncoder.encode(trimmed, "UTF-8")}"
}
