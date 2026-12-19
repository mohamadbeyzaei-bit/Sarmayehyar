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

    // سایت‌هایی که برنامه اجازه دارد مستقیم بخواند؛ بقیهٔ مسیرها به API بورس می‌روند
    private static final String[] HOSTS = {
        "tgju.org", "codal.ir", "emofid.com", "mofidfund.com", "databourse.ir",
        "rade.ir", "isignal.ir", "rahavard365.com", "gold-api.com", "moj3.ir"
    };

    private boolean allowed(String path) {
        if (!path.startsWith("https://")) return false;
        try {
            String h = new URL(path).getHost();
            for (String d : HOSTS) if (h.equals(d) || h.endsWith("." + d)) return true;
        } catch (Exception e) { }
        return false;
    }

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
                String url = allowed(path) ? path : "https://cdn.tsetmc.com/api/" + path;
                HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
                c.setRequestProperty("User-Agent", agent);
                c.setRequestProperty("Accept", "application/json, text/plain, text/html, */*");
                c.setRequestProperty("Accept-Language", "fa,en;q=0.8");
                c.setInstanceFollowRedirects(true);
                c.setConnectTimeout(15000);
                c.setReadTimeout(30000);
                int code = c.getResponseCode();
                if (code != 200) show("کد خطا: " + code);
                try (Scanner s = new Scanner(c.getInputStream(), "UTF-8")) {
                    body = s.useDelimiter("\\A").next();
                }
            } catch (Exception e) {
                show("خطا: " + e);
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
