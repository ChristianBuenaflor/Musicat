package org.ytmrs.mobile;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public final class MainActivityTest {
    @Test
    public void allowsOnlyYouTubeAndGoogleHosts() {
        assertTrue(HostPolicy.isTrustedHost("music.youtube.com"));
        assertTrue(HostPolicy.isTrustedHost("accounts.google.com"));
        assertFalse(HostPolicy.isTrustedHost("youtube.com.example.org"));
        assertFalse(HostPolicy.isTrustedHost("example.org"));
        assertFalse(HostPolicy.isTrustedHost(null));
    }

    @Test
    public void detectsOnlyNonEmptyYoutubeSessionCookies() {
        assertTrue(HostPolicy.hasYoutubeSessionCookie("SID=abc; SAPISID=secret"));
        assertFalse(HostPolicy.hasYoutubeSessionCookie("NOTSAPISID=secret"));
        assertFalse(HostPolicy.hasYoutubeSessionCookie("SAPISID="));
        assertFalse(HostPolicy.hasYoutubeSessionCookie(null));
    }
}
