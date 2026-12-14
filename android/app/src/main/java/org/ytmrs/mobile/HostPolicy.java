package org.ytmrs.mobile;

import java.util.Locale;

final class HostPolicy {
    private HostPolicy() {}

    static boolean isTrustedHost(String host) {
        if (host == null) {
            return false;
        }
        String normalized = host.toLowerCase(Locale.ROOT);
        return normalized.equals("youtube.com")
                || normalized.endsWith(".youtube.com")
                || normalized.equals("google.com")
                || normalized.endsWith(".google.com");
    }

    static boolean hasYoutubeSessionCookie(String cookieHeader) {
        if (cookieHeader == null) {
            return false;
        }
        for (String cookie : cookieHeader.split(";")) {
            int equals = cookie.indexOf('=');
            if (equals > 0
                    && cookie.substring(0, equals).trim().equals("SAPISID")
                    && !cookie.substring(equals + 1).trim().isEmpty()) {
                return true;
            }
        }
        return false;
    }
}
