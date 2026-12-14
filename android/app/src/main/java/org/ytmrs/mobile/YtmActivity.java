package org.ytmrs.mobile;

import android.app.AlertDialog;
import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.WindowManager;
import android.net.Uri;
import android.webkit.CookieManager;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.view.inputmethod.InputMethodManager;

import com.google.androidgamesdk.GameActivity;

public final class YtmActivity extends GameActivity {
    private static final String SIGN_IN_URL =
            "https://accounts.google.com/ServiceLogin?service=youtube&continue=https%3A%2F%2Fmusic.youtube.com%2F";
    private static final int REQUEST_NOTIFICATIONS = 1;
    private boolean notificationPermissionRequested;
    private AlertDialog signInDialog;

    private static native void onSignInResult(String cookies);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
        getWindow().getDecorView().setSystemUiVisibility(0);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            getWindow().setDecorFitsSystemWindows(true);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        onActivityPaused(true);
    }

    @Override
    protected void onResume() {
        super.onResume();
        onActivityPaused(false);
    }

    public void startSignIn() {
        if (signInDialog != null && signInDialog.isShowing()) {
            return;
        }

        WebView signInView = new WebView(this) {
            @Override
            public InputConnection onCreateInputConnection(EditorInfo outAttrs) {
                InputConnection connection = super.onCreateInputConnection(outAttrs);
                if (connection != null) {
                    post(() -> {
                        InputMethodManager inputMethodManager =
                                (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
                        if (inputMethodManager != null) {
                            inputMethodManager.showSoftInput(this, InputMethodManager.SHOW_IMPLICIT);
                        }
                    });
                }
                return connection;
            }
        };
        WebSettings settings = signInView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        signInView.setWebChromeClient(new WebChromeClient());

        boolean[] completed = { false };
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(R.string.sign_in_title)
                .setView(signInView)
                .setNegativeButton(android.R.string.cancel, null)
                .create();
        signInDialog = dialog;
        signInView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                return !"https".equalsIgnoreCase(uri.getScheme())
                        || !HostPolicy.isTrustedHost(uri.getHost());
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                Uri uri = Uri.parse(url);
                if (!"music.youtube.com".equalsIgnoreCase(uri.getHost())) {
                    return;
                }
                String cookies = CookieManager.getInstance().getCookie(url);
                if (HostPolicy.hasYoutubeSessionCookie(cookies)) {
                    CookieManager.getInstance().flush();
                    completed[0] = true;
                    onSignInResult(cookies);
                    dialog.dismiss();
                }
            }
        });
        dialog.setOnDismissListener(ignored -> {
            signInDialog = null;
            if (!completed[0]) {
                onSignInResult(null);
            }
            signInView.destroy();
        });
        dialog.show();
        dialog.getWindow().clearFlags(WindowManager.LayoutParams.FLAG_ALT_FOCUSABLE_IM);
        dialog.getWindow().setSoftInputMode(
                WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE
                        | WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        dialog.getWindow().setLayout(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT);
        signInView.loadUrl(SIGN_IN_URL);
    }

    public void updateMedia(String title, String artist, String album, String cover,
            boolean playing, long positionMs, long durationMs) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                && !notificationPermissionRequested) {
            notificationPermissionRequested = true;
            requestPermissions(new String[] { Manifest.permission.POST_NOTIFICATIONS }, REQUEST_NOTIFICATIONS);
        }
        MediaPlaybackService.publish(this, title, artist, album, cover, playing, positionMs, durationMs);
    }

    public void stopMedia() {
        MediaPlaybackService.stop(this);
    }

    public void updateMediaMetadata(String title, String artist, String album, long durationMs) {
        MediaPlaybackService.updateMetadata(title, artist, album, durationMs);
    }

    public static native void onMediaAction(int action, long positionMs);

    public static native void onActivityPaused(boolean paused);
}
