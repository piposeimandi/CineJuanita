package com.pelisjuanitaskids.app

import java.net.URI

/**
 * Central navigation policy. Deny-by-default allowlist of exact hosts.
 * Only HTTPS is permitted. Subdomains are NOT auto-allowed: each host must be
 * listed explicitly.
 */
object NavigationPolicy {

    // Hosts explicitly approved for NAVIGATION (top-level pages and iframes).
    // Keep this list in sync with docs/allowed-domains.md
    val ALLOWED_HOSTS: Set<String> = setOf(
        // Core site
        "pelisjuanita.com",
        // Catalog metadata / thumbnails
        "image.tmdb.org",
        "flagcdn.com",
        // Static assets
        "cdnjs.cloudflare.com",
        "fonts.googleapis.com",
        "fonts.gstatic.com",
        // Subtitles search
        "rest.opensubtitles.org",
        // Player / video delivery (approved)
        "data.vidsrc.sh",
        "cdn.jsdelivr.net",
        "unpkg.com",
        "www.gstatic.com",
        "s-gke-usc1-nssi3-61.firebaseio.com",
        "vidapi.cloud",
        "vsembed.su",
        "stellarconductornexus.com",
        "bluebellandbramble.space",
        "bysesukior.com",
        "vimeus.net",
        "vimeos.net",
        "anal.vimeos.net",
        "voe.sx",
        "ssl.p.jwpcdn.com",
        "entitlements.jwplayer.com",
        "www.youtube.com"
    )

    fun isAllowed(rawUrl: String?): Boolean {
        if (rawUrl.isNullOrBlank()) return false
        val uri = try {
            URI(rawUrl.trim())
        } catch (e: Exception) {
            return false
        }
        val scheme = uri.scheme?.lowercase() ?: return false
        if (scheme != "https") return false

        // Reject any URL that carries userinfo (e.g. https://allowed.com@evil.com/)
        if (!uri.userInfo.isNullOrBlank()) return false

        val host = uri.host?.lowercase()?.trimEnd('.') ?: return false
        if (host.isEmpty()) return false

        // Exact host match only (no subdomain auto-allow).
        return host in ALLOWED_HOSTS
    }

    /**
     * Hosts known to be trackers / ads / analytics. Blocked for sub-resources
     * even in the relaxed (block-known-bad) mode.
     */
    val BLOCKED_HOSTS: Set<String> = setOf(
        "static.cloudflareinsights.com",
        "s10.histats.com",
        "acscdn.com",
        "vidsrc.sh",
        "weekendwoodworkingprojects.com",
        "web-notify-fe723-default-rtdb.firebaseio.com",
        "imasdk.googleapis.com",
        "cd.connatix.com",
        "prd.jwpltx.com",
        "caseyseemavoid.com",
        "phruk.org",
        "static.ads-twitter.com"
    )

    /**
     * Relaxed resource policy: allow any HTTPS sub-resource except known bad hosts.
     * Used for images, scripts, media, etc. (not for top-level navigation).
     */
    fun isResourceAllowed(rawUrl: String?): Boolean {
        if (rawUrl.isNullOrBlank()) return false
        val uri = try {
            URI(rawUrl.trim())
        } catch (e: Exception) {
            return false
        }
        val scheme = uri.scheme?.lowercase() ?: return false
        if (scheme != "https") return false
        if (!uri.userInfo.isNullOrBlank()) return false
        val host = uri.host?.lowercase()?.trimEnd('.') ?: return false
        if (host.isEmpty()) return false
        for (blocked in BLOCKED_HOSTS) {
            if (host == blocked || host.endsWith(".$blocked")) return false
        }
        return true
    }
}