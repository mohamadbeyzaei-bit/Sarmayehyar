package com.sarmayehyar.app;

import android.app.Activity;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Scanner;
import org.json.JSONObject;

public class MainActivity extends Activity {
    private WebView web;
    private String agent;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        web = new WebView(this);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        agent = web.getSettings().getUserAgentString();
        web.setWebViewClient(new WebViewClient());
        web.addJavascriptInterface(this, "Android");
        web.loadUrl("file:///android_asset/index.html");
        setContentView(web);
    }

    private void show(String text) {
        runOnUiThread(() -> Toast.makeText(this, text, Toast.LENGTH_LONG).show());
    }

    @JavascriptInterface
    public void get(String path, int id) {
        new Thread(() -> {
            String body = "";
            try {
                HttpURLConnection c = (HttpURLConnection)
                        new URL("https://cdn.tsetmc.com/api/" + path).openConnection();
                c.setRequestProperty("User-Agent", agent);
                c.setRequestProperty("Accept", "application/json");
                c.setRequestProperty("Origin", "https://www.tsetmc.com");
                c.setRequestProperty("Referer", "https://www.tsetmc.com/");
                c.setConnectTimeout(15000);
                c.setReadTimeout(20000);
                int code = c.getResponseCode();
                java.io.InputStream stream = code >= 200 && code < 400 ? c.getInputStream() : c.getErrorStream();
                if (stream != null) {
                    try (Scanner s = new Scanner(stream, "UTF-8")) {
                        body = s.useDelimiter("\\A").hasNext() ? s.next() : "";
                    }
                }
                c.disconnect();
                if (code < 200 || code >= 400) {
                    show("خطای سرویس بورس: " + code);
                    if (body.isEmpty()) body = "{\"error\":\"HTTP " + code + "\"}";
                }
            } catch (Exception e) {
                body = "{\"error\":" + JSONObject.quote(e.toString()) + "}";
                show("خطا در اتصال بورس: " + e.getMessage());
            }
            String js = "done(" + id + "," + JSONObject.quote(body) + ")";
            runOnUiThread(() -> web.evaluateJavascript(js, null));
        }).start();
    }

    @JavascriptInterface
    public void getCodal(String address, int id) {
        new Thread(() -> {
            String body = "";
            int code = 0;
            try {
                URL target = new URL(address);
                String host = target.getHost().toLowerCase();
                if (!host.equals("search.codal.ir") && !host.equals("www.codal.ir") && !host.equals("codal.ir")) {
                    throw new IllegalArgumentException("دامنه نامعتبر");
                }
                HttpURLConnection c = (HttpURLConnection) target.openConnection();
                c.setRequestProperty("User-Agent", agent);
                c.setRequestProperty("Accept", "application/json, text/html, */*");
                c.setConnectTimeout(20000);
                c.setReadTimeout(30000);
                code = c.getResponseCode();
                java.io.InputStream stream = code >= 200 && code < 400 ? c.getInputStream() : c.getErrorStream();
                if (stream != null) {
                    try (Scanner s = new Scanner(stream, "UTF-8")) {
                        body = s.useDelimiter("\\A").hasNext() ? s.next() : "";
                    }
                }
                c.disconnect();
                if (code < 200 || code >= 400) body = "{\"http_error\":" + code + ",\"body\":" + JSONObject.quote(body) + "}";
            } catch (Exception e) {
                body = "{\"error\":" + JSONObject.quote(e.toString()) + "}";
            }
            final String result = body;
            runOnUiThread(() -> web.evaluateJavascript("doneCodal(" + id + "," + JSONObject.quote(result) + ")", null));
        }).start();
    }

    @Override
    public void onBackPressed() {
        if (web.canGoBack()) web.goBack();
        else super.onBackPressed();
    }
}
