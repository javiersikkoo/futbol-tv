package com.venice.futboltv;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    private static final String URL = "https://futbol.jmariscalserrano.workers.dev";
    private WebView web;
    private FrameLayout root, capa;
    private View video;
    private WebChromeClient.CustomViewCallback cb;
    private TextView splash;
    private String modo = "lista";

    public class Puente {
        @JavascriptInterface
        public void setModo(String m) { modo = m; }
    }

    @Override
    protected void onCreate(Bundle st) {
        super.onCreate(st);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        root = new FrameLayout(this);
        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setUseWideViewPort(true);
        s.setLoadWithOverviewMode(true);
        s.setUserAgentString(s.getUserAgentString() + " LaGrada/1.4");
        web.setBackgroundColor(0xFF06080A);
        web.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView v, String u) {
                inmersion();
                if (splash != null) { root.removeView(splash); splash = null; }
            }

            @Override
            public void onReceivedError(WebView v, WebResourceRequest r, android.webkit.WebResourceError e) {
                if (r != null && r.isForMainFrame()) sinRed();
            }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onShowCustomView(View v, CustomViewCallback c) {
                if (video != null) { c.onCustomViewHidden(); return; }
                cb = c;
                video = v;
                capa = new FrameLayout(MainActivity.this);
                capa.setBackgroundColor(Color.BLACK);
                capa.addView(v, new FrameLayout.LayoutParams(-1, -1));
                root.addView(capa, new FrameLayout.LayoutParams(-1, -1));
                web.setVisibility(View.GONE);
            }

            @Override
            public void onHideCustomView() {
                if (video == null) return;
                root.removeView(capa);
                web.setVisibility(View.VISIBLE);
                video = null; capa = null;
                if (cb != null) cb.onCustomViewHidden();
                cb = null;
            }
        });
        web.addJavascriptInterface(new Puente(), "Android");
        root.addView(web, new FrameLayout.LayoutParams(-1, -1));
        splash = new TextView(this);
        splash.setText("LA GRADA");
        splash.setTextColor(0xFFB6F36A);
        splash.setTextSize(30);
        splash.setTypeface(Typeface.DEFAULT_BOLD);
        splash.setLetterSpacing(0.3f);
        splash.setGravity(Gravity.CENTER);
        splash.setBackgroundColor(0xFF06080A);
        root.addView(splash, new FrameLayout.LayoutParams(-1, -1));
        setContentView(root);
        web.loadUrl(URL);
        inmersion();
    }

    private void sinRed() {
        String h = "<html><body style='margin:0;background:#06080a;color:#eaf0f7;font-family:system-ui;height:100vh;display:flex;flex-direction:column;align-items:center;justify-content:center;gap:16px'>"
            + "<div style='font-size:24px;font-weight:900;letter-spacing:3px'>LA <span style='color:#b6f36a'>GRADA</span></div>"
            + "<div style='color:#8b98a9'>Sin conexión.</div>"
            + "<button onclick=\"location.href='" + URL + "'\" style='padding:16px 30px;font:700 18px system-ui;border-radius:12px;border:2px solid #b6f36a;background:#16241a;color:#b6f36a'>Reintentar</button>"
            + "</body></html>";
        web.loadDataWithBaseURL(URL, h, "text/html", "utf-8", null);
    }

    private void inmersion() {
        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
            | View.SYSTEM_UI_FLAG_FULLSCREEN
            | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
            | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
            | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
    }

    @Override
    public void onBackPressed() {
        if (video != null) { web.getWebChromeClient().onHideCustomView(); return; }
        if (!"lista".equals(modo)) {
            web.evaluateJavascript("window.atras&&window.atras()", null);
            return;
        }
        if (web != null && web.canGoBack()) { web.goBack(); return; }
        super.onBackPressed();
    }
}
