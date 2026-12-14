package de.stingpax.mtgkatzen;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.*;
import android.widget.Toast;
import androidx.webkit.WebViewAssetLoader;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class MainActivity extends Activity {
    private static final String HOST = "appassets.androidplatform.net";
    private static final String START = "https://" + HOST + "/assets/index.html";
    private static final int PICK = 31, SAVE = 32;
    private WebView web;
    private ValueCallback<Uri[]> picker;
    private String pending;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(0xff18251e);
        getWindow().setNavigationBarColor(0xff101713);
        web = new WebView(this);
        setContentView(web);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(true);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        s.setSupportMultipleWindows(false);
        WebViewAssetLoader assets = new WebViewAssetLoader.Builder()
            .addPathHandler("/assets/", new WebViewAssetLoader.AssetsPathHandler(this))
            .build();
        web.setWebViewClient(new WebViewClient() {
            @Override public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                return assets.shouldInterceptRequest(request.getUrl());
            }
            @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri u = request.getUrl();
                if ("https".equals(u.getScheme()) && HOST.equals(u.getHost()) &&
                    "/assets/index.html".equals(u.getPath()) && request.isForMainFrame()) return false;
                if (request.isForMainFrame() && "https".equals(u.getScheme()) &&
                    "scryfall.com".equals(u.getHost())) {
                    try { startActivity(new Intent(Intent.ACTION_VIEW, u)); }
                    catch (Exception e) { Toast.makeText(MainActivity.this,"Kein Browser verfügbar",Toast.LENGTH_SHORT).show(); }
                }
                return true;
            }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback, FileChooserParams params) {
                if (picker != null) picker.onReceiveValue(null);
                picker = callback;
                try {
                    Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                    i.addCategory(Intent.CATEGORY_OPENABLE);
                    i.setType("*/*");
                    startActivityForResult(i, PICK);
                } catch (Exception e) { picker.onReceiveValue(null); picker=null; }
                return true;
            }
        });
        web.addJavascriptInterface(new BackupBridge(), "AndroidBackup");
        web.loadUrl(START);
    }

    private class BackupBridge {
        @JavascriptInterface public void save(String name, String content, String type) {
            if (content == null || content.length() > 25_000_000) return;
            if (!("application/json".equals(type) || "text/markdown;charset=utf-8".equals(type))) return;
            runOnUiThread(() -> {
                if (pending != null) return;
                pending = content;
                Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT);
                i.addCategory(Intent.CATEGORY_OPENABLE);
                i.setType("application/json".equals(type) ? "application/json" : "text/plain");
                i.putExtra(Intent.EXTRA_TITLE, name);
                try { startActivityForResult(i, SAVE); }
                catch (Exception e) { pending=null; Toast.makeText(MainActivity.this,"Export nicht möglich",Toast.LENGTH_LONG).show(); }
            });
        }
    }

    @Override protected void onActivityResult(int requestCode,int resultCode,Intent data) {
        super.onActivityResult(requestCode,resultCode,data);
        if (requestCode == PICK && picker != null) {
            Uri u = resultCode == RESULT_OK && data != null ? data.getData() : null;
            picker.onReceiveValue(u == null ? null : new Uri[]{u});
            picker = null;
        } else if (requestCode == SAVE) {
            String content = pending;
            pending = null;
            if (resultCode != RESULT_OK || data == null || data.getData() == null || content == null) return;
            try (OutputStream out = getContentResolver().openOutputStream(data.getData())) {
                if (out == null) throw new Exception("Ausgabe nicht verfügbar");
                out.write(content.getBytes(StandardCharsets.UTF_8));
                Toast.makeText(this,"Backup gespeichert",Toast.LENGTH_SHORT).show();
            } catch (Exception e) { Toast.makeText(this,"Speichern fehlgeschlagen",Toast.LENGTH_LONG).show(); }
        }
    }
}
