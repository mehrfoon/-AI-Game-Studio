package com.mehrfoon.businessempire;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.webkit.WebSettings;
import android.webkit.WebChromeClient;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import android.view.Window;
import android.view.WindowManager;

public class MainActivity extends Activity {
    @Override public void onCreate(Bundle savedInstanceState) {
        setRequestedOrientation(android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        getWindow().getDecorView().setSystemUiVisibility(
            android.view.View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
            | android.view.View.SYSTEM_UI_FLAG_FULLSCREEN
            | android.view.View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
            | android.view.View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
            | android.view.View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
            | android.view.View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        );
        WebView view = new WebView(this);
        view.setBackgroundColor(0xFF101820);
        WebSettings settings = view.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setSupportZoom(false);
        view.setOverScrollMode(WebView.OVER_SCROLL_NEVER);
        view.setWebChromeClient(new WebChromeClient());
        view.addJavascriptInterface(new GameStorage(this), "GameStorage");
        view.loadUrl("file:///android_asset/index.html");
        setContentView(view);
    }
    @Override public void onBackPressed() { super.onBackPressed(); }

    // Persist the game independently of WebView's localStorage lifecycle.
    public static class GameStorage {
        private final Context context;
        GameStorage(Context context) { this.context = context.getApplicationContext(); }

        @JavascriptInterface
        public String loadGame() {
            SharedPreferences prefs = context.getSharedPreferences("business_empire_save", Context.MODE_PRIVATE);
            return prefs.getString("save_json", null);
        }

        @JavascriptInterface
        public boolean saveGame(String json) {
            if (json == null || json.length() > 2_000_000) return false;
            SharedPreferences prefs = context.getSharedPreferences("business_empire_save", Context.MODE_PRIVATE);
            return prefs.edit().putString("save_json", json).commit();
        }
    }
}
