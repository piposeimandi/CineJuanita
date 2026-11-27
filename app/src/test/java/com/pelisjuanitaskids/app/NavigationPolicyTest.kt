package com.pelisjuanitaskids.app

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NavigationPolicyTest {

    @Test
    fun allowsExactHostHttps() {
        assertTrue(NavigationPolicy.isAllowed("https://pelisjuanita.com/"))
        assertTrue(NavigationPolicy.isAllowed("https://pelisjuanita.com/movies/"))
        assertTrue(NavigationPolicy.isAllowed("https://image.tmdb.org/t/p/w300/x.jpg"))
    }

    @Test
    fun blocksUnknownHost() {
        assertFalse(NavigationPolicy.isAllowed("https://evil.com/"))
        assertFalse(NavigationPolicy.isAllowed("https://google.com/"))
    }

    @Test
    fun blocksSubdomainNotExplicitlyAllowed() {
        assertFalse(NavigationPolicy.isAllowed("https://cdn.pelisjuanita.com/"))
        assertFalse(NavigationPolicy.isAllowed("https://x.image.tmdb.org/"))
    }

    @Test
    fun blocksMaliciousSuffixHost() {
        // dominio-permitido.example.malicioso.test
        assertFalse(NavigationPolicy.isAllowed("https://pelisjuanita.com.evil.test/"))
    }

    @Test
    fun blocksQueryParamTrick() {
        assertFalse(NavigationPolicy.isAllowed("https://evil.test/?next=pelisjuanita.com"))
    }

    @Test
    fun blocksNonHttpsSchemes() {
        assertFalse(NavigationPolicy.isAllowed("javascript:alert(1)"))
        assertFalse(NavigationPolicy.isAllowed("file:///etc/passwd"))
        assertFalse(NavigationPolicy.isAllowed("content://com.example/x"))
        assertFalse(NavigationPolicy.isAllowed("intent://x"))
        assertFalse(NavigationPolicy.isAllowed("data:text/html,hi"))
        assertFalse(NavigationPolicy.isAllowed("http://pelisjuanita.com/"))
    }

    @Test
    fun blocksUserInfoTrick() {
        assertFalse(NavigationPolicy.isAllowed("https://pelisjuanita.com@evil.com/"))
    }

    @Test
    fun blocksBlankAndNull() {
        assertFalse(NavigationPolicy.isAllowed(null))
        assertFalse(NavigationPolicy.isAllowed(""))
        assertFalse(NavigationPolicy.isAllowed("   "))
    }

    @Test
    fun allowsApprovedPlayerHosts() {
        assertTrue(NavigationPolicy.isAllowed("https://vsembed.su/embed/movie?tmdb=1"))
        assertTrue(NavigationPolicy.isAllowed("https://bluebellandbramble.space/pl/x"))
        assertTrue(NavigationPolicy.isAllowed("https://stellarconductornexus.com/embed/movie/1"))
    }

    @Test
    fun blocksTrackingHosts() {
        assertFalse(NavigationPolicy.isAllowed("https://s10.histats.com/js15_as.js"))
        assertFalse(NavigationPolicy.isAllowed("https://static.cloudflareinsights.com/beacon.min.js"))
        assertFalse(NavigationPolicy.isAllowed("https://acscdn.com/script/aclib.js"))
    }

    @Test
    fun resourceAllowsUnknownHttpsHost() {
        assertTrue(NavigationPolicy.isResourceAllowed("https://some-random-cdn.example/video.mp4"))
    }

    @Test
    fun resourceBlocksKnownTrackers() {
        assertFalse(NavigationPolicy.isResourceAllowed("https://s10.histats.com/js15_as.js"))
        assertFalse(NavigationPolicy.isResourceAllowed("https://static.cloudflareinsights.com/beacon.min.js"))
    }

    @Test
    fun resourceBlocksNonHttps() {
        assertFalse(NavigationPolicy.isResourceAllowed("http://example.com/x"))
        assertFalse(NavigationPolicy.isResourceAllowed("javascript:alert(1)"))
    }
}