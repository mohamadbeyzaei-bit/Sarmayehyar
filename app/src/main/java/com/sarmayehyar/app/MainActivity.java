package com.sarmayehyar.app;

import android.app.Activity;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Scanner;
import org.json.JSONObject;

public class MainActivity extends Activity {
    private WebView web;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        web = new WebView(this);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.setWebViewClient(new WebViewClient());
        web.addJavascriptInterface(this, "Android");
        web.loadUrl("file:///android_asset/index.html");
        setContentView(web);
    }

    @JavascriptInterface
    public void get(String path, int id) {
        new Thread(() -> {
            String body = "";
            try {
                HttpURLConnection c = (HttpURLConnection)
                        new URL("https://cdn.tsetmc.com/api/" + path).openConnection();
                c.setRequestProperty("User-Agent", "Mozilla/5.0");
                c.setConnectTimeout(15000);
                c.setReadTimeout(20000);
                try (Scanner s = new Scanner(c.getInputStream(), "UTF-8")) {
                    body = s.useDelimiter("\\A").next();
                }
            } catch (Exception ignored) {
            }
            String js = "done(" + id + "," + JSONObject.quote(body) + ")";
            runOnUiThread(() -> web.evaluateJavascript(js, null));
        }).start();
    }

    @Override
    public void onBackPressed() {
        if (web.canGoBack()) web.goBack();
        else super.onBackPressed();
    }
}
