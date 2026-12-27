package com.soichi.vocalpractice;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.webkit.PermissionRequest;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.HashMap;

public class MainActivity extends Activity {
    static final String ORIGIN = "https://appassets.androidplatform.net/";
    PermissionRequest pending;
    WebView web;

    @Override // android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        getWindow().addFlags(128);
        setVolumeControlStream(3);
        this.web = new WebView(this);
        this.web.setBackgroundColor(Color.rgb(28, 22, 40));
        WebSettings settings = this.web.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setAllowFileAccess(false);
        settings.setTextZoom(100);
        this.web.setWebViewClient(new WebViewClient() {
            @Override // android.webkit.WebViewClient
            public WebResourceResponse shouldInterceptRequest(WebView webView, WebResourceRequest webResourceRequest) {
                String lastPathSegment = webResourceRequest.getUrl().toString().startsWith(MainActivity.ORIGIN) ? webResourceRequest.getUrl().getLastPathSegment() : null;
                HashMap map = new HashMap();
                map.put("Cache-Control", "no-store");
                if (lastPathSegment != null) {
                    try {
                        return new WebResourceResponse(lastPathSegment.endsWith(".html") ? "text/html" : "audio/mpeg", lastPathSegment.endsWith(".html") ? "utf-8" : null, 200, "OK", map, MainActivity.this.getAssets().open(lastPathSegment));
                    } catch (IOException e) {
                    }
                }
                return new WebResourceResponse("text/plain", "utf-8", 404, "Not Found", map, new ByteArrayInputStream(new byte[0]));
            }

            @Override // android.webkit.WebViewClient
            public boolean shouldOverrideUrlLoading(WebView webView, String str) {
                return !str.startsWith(MainActivity.ORIGIN);
            }
        });
        this.web.setWebChromeClient(new WebChromeClient() {
            @Override // android.webkit.WebChromeClient
            public void onPermissionRequest(final PermissionRequest permissionRequest) {
                MainActivity.this.runOnUiThread(new Runnable() {
                    @Override // java.lang.Runnable
                    public void run() {
                        if (permissionRequest.getResources().length == 1 && "android.webkit.resource.AUDIO_CAPTURE".equals(permissionRequest.getResources()[0])) {
                            if (MainActivity.this.checkSelfPermission("android.permission.RECORD_AUDIO") != 0) {
                                MainActivity.this.pending = permissionRequest;
                                MainActivity.this.requestPermissions(new String[]{"android.permission.RECORD_AUDIO"}, 1);
                                return;
                            } else {
                                permissionRequest.grant(permissionRequest.getResources());
                                return;
                            }
                        }
                        permissionRequest.deny();
                    }
                });
            }
        });
        setContentView(this.web);
        this.web.loadUrl("https://appassets.androidplatform.net/index.html");
    }

    @Override // android.app.Activity
    public void onRequestPermissionsResult(int i, String[] strArr, int[] iArr) {
        if (this.pending != null) {
            if (iArr.length <= 0 || iArr[0] != 0) {
                this.pending.deny();
            } else {
                this.pending.grant(this.pending.getResources());
            }
            this.pending = null;
        }
    }

    @Override // android.app.Activity
    protected void onStop() {
        this.web.evaluateJavascript("window.appPause&&appPause()", null);
        super.onStop();
    }

    @Override // android.app.Activity
    protected void onStart() {
        super.onStart();
        if (this.web != null) {
            this.web.evaluateJavascript("window.appResume&&appResume()", null);
        }
    }

    @Override // android.app.Activity
    protected void onDestroy() {
        this.web.destroy();
        super.onDestroy();
    }

    @Override // android.app.Activity
    public void onBackPressed() {
        this.web.evaluateJavascript("window.appBack?appBack():false", new ValueCallback<String>() {
            @Override // android.webkit.ValueCallback
            public void onReceiveValue(String str) {
                if ("true".equals(str)) {
                    return;
                }
                MainActivity.this.moveTaskToBack(true);
            }
        });
    }
}
