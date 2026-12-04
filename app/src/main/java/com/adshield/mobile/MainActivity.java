package com.adshield.mobile;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.ActivityNotFoundException;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.net.Uri;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;
import org.mozilla.geckoview.*;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final String HOME = "https://m.youtube.com/";
    private static GeckoRuntime runtime;
    private GeckoSession session;
    private GeckoView browser;
    private FrameLayout root;
    private TextView message;
    private boolean visible, ready, starting, canBack, full, destroyed;
    private String lastUrl = HOME;
    private AlertDialog signInDialog;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable releaseIdle = () -> {
        if (!visible && !destroyed) closeSession();
    };

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        if (state != null && allowed(state.getString("url"))) lastUrl = state.getString("url");
        getWindow().setStatusBarColor(Color.BLACK);
        getWindow().setNavigationBarColor(Color.BLACK);
        root = new FrameLayout(this);
        root.setBackgroundColor(Color.WHITE);
        message = new TextView(this);
        message.setTextColor(Color.rgb(190, 27, 48));
        message.setTextSize(15);
        message.setGravity(Gravity.CENTER);
        message.setPadding(24,24,24,24);
        message.setText("Opening Utube Basic...");
        root.addView(message, new FrameLayout.LayoutParams(-1,-1));
        setContentView(root);
    }

    private boolean allowed(String url) {
        if (url == null) return false;
        try {
            Uri u = Uri.parse(url);
            String host = u.getHost();
            if (!"https".equalsIgnoreCase(u.getScheme()) || host == null || u.getUserInfo() != null) return false;
            host = host.toLowerCase(Locale.ROOT);
            return host.equals("youtube.com") || host.endsWith(".youtube.com") || host.equals("youtu.be");
        } catch (Exception e) { return false; }
    }

    private boolean googleSignIn(String url) {
        if (url == null) return false;
        try {
            Uri u = Uri.parse(url);
            return "https".equalsIgnoreCase(u.getScheme())
                && "accounts.google.com".equalsIgnoreCase(u.getHost())
                && u.getUserInfo() == null;
        } catch (Exception ignored) { return false; }
    }

    private void offerExternalSignIn() {
        runOnUiThread(() -> {
            if (destroyed || !visible || isFinishing() ||
                (signInDialog != null && signInDialog.isShowing())) return;
            signInDialog = new AlertDialog.Builder(this)
                .setTitle("YouTube account sign-in")
                .setMessage("Utube Basic is independent of YouTube and Google. Google restricts embedded account sign-in. Open the official YouTube website in your browser to use your account. Your browser session stays in that browser; Utube Basic does not copy passwords, cookies or tokens, and its filtering does not apply outside this app.")
                .setNegativeButton("Stay in Utube Basic", null)
                .setPositiveButton("Open browser", (dialog, which) -> {
                    try {
                        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(allowed(lastUrl) ? lastUrl : HOME));
                        intent.addCategory(Intent.CATEGORY_BROWSABLE);
                        startActivity(Intent.createChooser(intent, "Choose your browser"));
                    } catch (ActivityNotFoundException error) {
                        Toast.makeText(this, "No browser available.", Toast.LENGTH_SHORT).show();
                    }
                }).create();
            signInDialog.show();
        });
    }

    private void showMessage(String value, boolean retry) {
        message.setText(value);
        message.setVisibility(View.VISIBLE);
        message.setOnClickListener(retry ? v -> initEngine() : null);
    }

    private void initEngine() {
        if (starting || destroyed || !visible) return;
        if (ready) { openSession(); return; }
        starting = true;
        showMessage("Opening Utube Basic...", false);
        try {
            if (runtime == null) runtime = GeckoRuntime.create(getApplicationContext());
            runtime.getWebExtensionController().ensureBuiltIn(
                "resource://android/assets/extension/", "basic@adshield.local"
            ).then(ext -> {
                runOnUiThread(() -> {
                    if (destroyed) return;
                    starting = false;
                    ready = ext != null;
                    if (!ready) showMessage("Filter initialization failed. Tap to retry.", true);
                    else if (visible) openSession();
                });
                return null;
            }, error -> {
                android.util.Log.e("UtubeBasic", "Filter initialization failed", error);
                runOnUiThread(() -> {
                    if (destroyed) return;
                    starting = false;
                    showMessage("Filter initialization failed. Tap to retry.", true);
                });
                return null;
            });
        } catch (Exception error) {
            starting = false;
            android.util.Log.e("UtubeBasic", "Runtime initialization failed", error);
            showMessage("Could not start browser. Tap to retry.", true);
        }
    }

    private void openSession() {
        if (!visible || !ready || destroyed || session != null) return;
        try {
            browser = new GeckoView(this);
            root.addView(browser, 0, new FrameLayout.LayoutParams(-1,-1));
            GeckoSessionSettings settings = new GeckoSessionSettings.Builder()
                .usePrivateMode(false).suspendMediaWhenInactive(true).build();
            session = new GeckoSession(settings);
            session.setNavigationDelegate(new GeckoSession.NavigationDelegate() {
                @Override public void onCanGoBack(GeckoSession s, boolean value) {
                    if (s == session) canBack = value;
                }
                @Override public void onLocationChange(GeckoSession s, String url,
                    List<GeckoSession.PermissionDelegate.ContentPermission> permissions, Boolean user) {
                    if (s == session && allowed(url)) lastUrl = url;
                }
                @Override public GeckoResult<AllowOrDeny> onLoadRequest(GeckoSession s, LoadRequest r) {
                    if (googleSignIn(r.uri)) {
                        offerExternalSignIn();
                        return GeckoResult.fromValue(AllowOrDeny.DENY);
                    }
                    if (!allowed(r.uri)) return GeckoResult.fromValue(AllowOrDeny.DENY);
                    return null;
                }
                @Override public GeckoResult<GeckoSession> onNewSession(GeckoSession s, String url) {
                    if (s == session && googleSignIn(url)) offerExternalSignIn();
                    else if (s == session && allowed(url)) s.loadUri(url);
                    return null;
                }
            });
            session.setContentDelegate(new GeckoSession.ContentDelegate() {
                @Override public void onFullScreen(GeckoSession s, boolean value) {
                    if (s == session) setFull(value);
                }
            });
            session.open(runtime);
            browser.setSession(session);
            session.setActive(true);
            session.loadUri(lastUrl);
            message.setVisibility(View.GONE);
        } catch (Exception error) {
            android.util.Log.e("UtubeBasic", "Browser session failed", error);
            closeSession();
            showMessage("Could not open YouTube. Tap to retry.", true);
        }
    }

    private void setFull(boolean value) {
        full = value;
        getWindow().getDecorView().setSystemUiVisibility(value
            ? View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
            : 0);
    }

    private void closeSession() {
        GeckoView oldView = browser;
        GeckoSession oldSession = session;
        browser = null;
        session = null;
        canBack = false;
        setFull(false);
        if (oldView != null) {
            oldView.releaseSession();
            root.removeView(oldView);
        }
        if (oldSession != null) oldSession.close();
        if (!destroyed) showMessage("Opening Utube Basic...", false);
    }

    @Override protected void onStart() {
        super.onStart();
        visible = true;
        handler.removeCallbacks(releaseIdle);
        if (session != null) session.setActive(true);
        else if (ready) openSession();
        else initEngine();
    }

    @Override protected void onStop() {
        visible = false;
        if (session != null) {
            session.setActive(false);
            handler.removeCallbacks(releaseIdle);
            if (isFinishing()) closeSession();
            else handler.postDelayed(releaseIdle, 30000);
        }
        super.onStop();
    }

    @Override public void onTrimMemory(int level) {
        super.onTrimMemory(level);
        if (!visible && session != null && (level >= 40 || level == 15)) {
            handler.removeCallbacks(releaseIdle);
            closeSession();
        }
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        state.putString("url", lastUrl);
        super.onSaveInstanceState(state);
    }

    @Override public void onBackPressed() {
        if (session != null && full) { session.exitFullScreen(); return; }
        if (session != null && canBack) { session.goBack(); return; }
        finish();
    }

    @Override protected void onDestroy() {
        destroyed = true;
        if (signInDialog != null) { signInDialog.dismiss(); signInDialog = null; }
        handler.removeCallbacks(releaseIdle);
        closeSession();
        super.onDestroy();
    }
}
