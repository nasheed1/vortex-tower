package com.nasheed.vortextower;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

public class MainActivity extends Activity {

    private static final String REMOTE_URL = "https://nasheed1.github.io/vortex-tower/";
    private static final String FALLBACK_URL = "file:///android_asset/index.html";

    private WebView webView;
    private boolean fallbackLoaded = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);

        webView = new WebView(this);
        setContentView(webView);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setMediaPlaybackRequiresUserGesture(false);

        webView.setWebViewClient(new FallbackClient(this));

        // Load the live Pages version first so game updates published to
        // GitHub Pages reach the app automatically; fall back to the
        // bundled copy when the network or the page is unavailable.
        webView.loadUrl(REMOTE_URL);
    }

    // Named nested class (not an anonymous one): the R8/d8 version shipped
    // with build-tools 34.0.0 crashes with an NPE on anonymous WebViewClient
    // classes overriding the WebResourceRequest callbacks.
    private static class FallbackClient extends WebViewClient {
        private final MainActivity owner;

        FallbackClient(MainActivity owner) {
            this.owner = owner;
        }

        @Override
        public void onReceivedError(WebView view, WebResourceRequest request,
                                    WebResourceError error) {
            super.onReceivedError(view, request, error);
            if (request.isForMainFrame()) {
                owner.loadFallback();
            }
        }

        @Override
        public void onReceivedHttpError(WebView view, WebResourceRequest request,
                                        WebResourceResponse errorResponse) {
            super.onReceivedHttpError(view, request, errorResponse);
            if (request.isForMainFrame() && errorResponse.getStatusCode() >= 400) {
                owner.loadFallback();
            }
        }
    }

    private void loadFallback() {
        if (fallbackLoaded) {
            return; // guard: never loop the fallback into itself
        }
        fallbackLoaded = true;
        webView.loadUrl(FALLBACK_URL);
    }

    @Override
    protected void onDestroy() {
        if (webView != null) {
            webView.destroy();
            webView = null;
        }
        super.onDestroy();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            getWindow().getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
        }
    }
}
