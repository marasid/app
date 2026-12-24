package id.maras.superapp;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.graphics.Color;
import android.graphics.Insets;
import android.graphics.drawable.Icon;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.webkit.CookieManager;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import android.window.OnBackInvokedCallback;
import android.window.OnBackInvokedDispatcher;
import java.util.ArrayList;
import java.util.List;

public final class MainActivity extends Activity {
    private static final String EXTRA_ROUTE = "maras_route";
    private static final int PICK_FILE = 421;
    private WebView web;
    private ProgressBar progress;
    private LinearLayout errorPanel;
    private boolean pageFailed = false;
    private String lastTrusted = MarasRoutes.HOME;
    private ValueCallback<Uri[]> chooser;
    private OnBackInvokedCallback systemBack;

    @Override public void onCreate(Bundle saved) {
        super.onCreate(saved);
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.WHITE);
        if (Build.VERSION.SDK_INT >= 30) {
            getWindow().setDecorFitsSystemWindows(false);
            WindowInsetsController controller = getWindow().getInsetsController();
            if (controller != null) {
                int light = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
                controller.setSystemBarsAppearance(light,light);
            }
            root.setOnApplyWindowInsetsListener((view,insets) -> {
                Insets bars = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout() | WindowInsets.Type.ime());
                view.setPadding(bars.left,bars.top,bars.right,bars.bottom);
                return insets;
            });
        }
        web = new WebView(this);
        web.setBackgroundColor(Color.WHITE);
        root.addView(web,new FrameLayout.LayoutParams(-1,-1));
        progress = new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);
        progress.setMax(100);
        root.addView(progress,new FrameLayout.LayoutParams(-1,dp(3),Gravity.TOP));
        root.addView(makeErrorPanel(),new FrameLayout.LayoutParams(-1,-1));
        setContentView(root);
        root.requestApplyInsets();
        configureWeb();
        configureShortcuts();
        if (Build.VERSION.SDK_INT >= 33) {
            systemBack = this::back;
            getOnBackInvokedDispatcher().registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_DEFAULT,systemBack);
        }
        if (saved != null && web.restoreState(saved) != null) {
            String current = web.getUrl();
            if (MarasRoutes.isTrusted(current)) lastTrusted=current;
            else load(MarasRoutes.HOME);
        } else {
            load(MarasRoutes.forShortcut(getIntent().getStringExtra(EXTRA_ROUTE)));
        }
    }

    private int dp(float value) { return Math.round(value*getResources().getDisplayMetrics().density); }

    private View makeErrorPanel() {
        errorPanel = new LinearLayout(this);
        errorPanel.setBackgroundColor(Color.parseColor("#F6F8F3"));
        errorPanel.setOrientation(LinearLayout.VERTICAL);
        errorPanel.setGravity(Gravity.CENTER);
        errorPanel.setPadding(dp(28),dp(24),dp(28),dp(24));
        TextView brand=new TextView(this);
        brand.setText("MARAS.ID"); brand.setTextSize(32); brand.setTextColor(Color.parseColor("#0B7045")); brand.setGravity(Gravity.CENTER);
        TextView message=new TextView(this);
        message.setText("Website belum dapat dimuat.\nPeriksa koneksi internet, lalu coba lagi.");
        message.setTextSize(15); message.setGravity(Gravity.CENTER); message.setPadding(0,dp(12),0,dp(18));
        Button retry=new Button(this); retry.setText("Coba lagi"); retry.setOnClickListener(v->load(lastTrusted));
        Button home=new Button(this); home.setText("Ke beranda"); home.setOnClickListener(v->load(MarasRoutes.HOME));
        Button browser=new Button(this); browser.setText("Buka di browser"); browser.setOnClickListener(v->openExternal(Uri.parse(lastTrusted)));
        errorPanel.addView(brand); errorPanel.addView(message); errorPanel.addView(retry); errorPanel.addView(home); errorPanel.addView(browser);
        errorPanel.setVisibility(View.GONE);
        return errorPanel;
    }

    private void configureWeb() {
        WebSettings s=web.getSettings();
        s.setJavaScriptEnabled(true); // WooCommerce and current website scripts.
        s.setDomStorageEnabled(true);
        s.setUseWideViewPort(true);
        s.setLoadWithOverviewMode(true);
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(false);
        s.setAllowFileAccessFromFileURLs(false);
        s.setAllowUniversalAccessFromFileURLs(false);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        s.setJavaScriptCanOpenWindowsAutomatically(false);
        s.setSupportMultipleWindows(false); // User-clicked target=_blank stays in the same WebView.
        s.setGeolocationEnabled(false);
        if(Build.VERSION.SDK_INT>=26) s.setSafeBrowsingEnabled(true);
        CookieManager.getInstance().setAcceptCookie(true);
        CookieManager.getInstance().setAcceptThirdPartyCookies(web,false);
        WebView.setWebContentsDebuggingEnabled(false);
        web.setWebChromeClient(new WebChromeClient() {
            @Override public void onProgressChanged(WebView v,int p) {
                progress.setProgress(p);
                progress.setVisibility(!pageFailed&&p<100?View.VISIBLE:View.GONE);
            }
            @Override public boolean onShowFileChooser(WebView v,ValueCallback<Uri[]> callback,FileChooserParams params) {
                if(!MarasRoutes.isTrusted(v.getUrl())) return false;
                if(chooser!=null) chooser.onReceiveValue(null);
                chooser=callback;
                try {
                    Intent picker=params.createIntent();
                    // Android chooser: no broad storage, camera, or microphone permission.
                    startActivityForResult(picker,PICK_FILE);
                    return true;
                } catch(ActivityNotFoundException e) {
                    chooser.onReceiveValue(null); chooser=null;
                    Toast.makeText(MainActivity.this,"Pemilih file tidak tersedia.",Toast.LENGTH_SHORT).show();
                    return true;
                }
            }
        });
        web.setWebViewClient(new WebViewClient(){
            @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest req) {
                if(!req.isForMainFrame()) return !MarasRoutes.isPermittedSubframe(req.getUrl().toString());
                return navigate(req.getUrl());
            }
            @SuppressWarnings("deprecation")
            @Override public boolean shouldOverrideUrlLoading(WebView v,String url) {
                return navigate(Uri.parse(url));
            }
            @Override public void onPageStarted(WebView v,String url,android.graphics.Bitmap favicon) {
                // Check main-frame navigations that bypass shouldOverrideUrlLoading, e.g. POST.
                if(!MarasRoutes.isTrusted(url)) {
                    v.stopLoading();
                    if(!"about:blank".equals(url)) {
                        openExternal(Uri.parse(url));
                        fail();
                    }
                    return;
                }
                lastTrusted=url;
                pageFailed=false;
                errorPanel.setVisibility(View.GONE);
            }
            @Override public void onPageFinished(WebView v,String url) {
                if(!pageFailed && MarasRoutes.isTrusted(url)) {
                    lastTrusted=url;
                    errorPanel.setVisibility(View.GONE);
                    CookieManager.getInstance().flush();
                }
            }
            @Override public void onReceivedError(WebView v,WebResourceRequest req,WebResourceError err) {
                if(req.isForMainFrame()) fail();
            }
            @Override public void onReceivedHttpError(WebView v,WebResourceRequest req,WebResourceResponse err) {
                if(req.isForMainFrame() && err.getStatusCode()>=400) fail();
            }
            // Default SSL error handling cancels invalid certificates; never proceed.
        });
        // Downloads handed to external browser rather than copying session cookies.
        web.setDownloadListener((url,ua,disposition,mime,length)->openExternal(Uri.parse(url)));
    }

    private boolean navigate(Uri url) {
        if(MarasRoutes.isTrusted(url.toString())) return false;
        openExternal(url);
        return true;
    }

    private void openExternal(Uri uri) {
        if(uri==null) return;
        String scheme=uri.getScheme();
        if(scheme==null) return;
        Intent intent=null;
        if(MarasRoutes.isHttps(uri.toString())) {
            intent=new Intent(Intent.ACTION_VIEW,uri).addCategory(Intent.CATEGORY_BROWSABLE);
        } else if("tel".equalsIgnoreCase(scheme)) {
            intent=new Intent(Intent.ACTION_DIAL,uri);
        } else if("mailto".equalsIgnoreCase(scheme)) {
            intent=new Intent(Intent.ACTION_SENDTO,uri);
        } else if("whatsapp".equalsIgnoreCase(scheme) && "send".equals(uri.getHost())) {
            intent=new Intent(Intent.ACTION_VIEW,uri).addCategory(Intent.CATEGORY_BROWSABLE);
        }
        if(intent==null) {
            Toast.makeText(this,"Tautan ini memerlukan browser atau aplikasi yang sesuai.",Toast.LENGTH_SHORT).show();
            return;
        }
        try { startActivity(intent); }
        catch(ActivityNotFoundException e) { Toast.makeText(this,"Aplikasi untuk tautan ini tidak tersedia.",Toast.LENGTH_SHORT).show(); }
    }

    private void load(String url) {
        String safe=MarasRoutes.isTrusted(url)?url:MarasRoutes.HOME;
        lastTrusted=safe; pageFailed=false; errorPanel.setVisibility(View.GONE);
        progress.setVisibility(View.VISIBLE); web.loadUrl(safe);
    }
    private void fail() { pageFailed=true; progress.setVisibility(View.GONE); errorPanel.setVisibility(View.VISIBLE); }

    private void configureShortcuts() {
        if(Build.VERSION.SDK_INT<25) return;
        ShortcutManager manager=getSystemService(ShortcutManager.class);
        if(manager==null) return;
        try {
            ArrayList<ShortcutInfo> items=new ArrayList<>();
            items.add(shortcut("shop","Toko", "Semua produk"));
            items.add(shortcut("cart","Keranjang", "Keranjang belanja"));
            items.add(shortcut("favorite","Wishlist", "Produk favorit"));
            items.add(shortcut("account","Akun", "Akun pelanggan"));
            items.add(shortcut("service","Service", "Maras Service"));
            int count=Math.min(items.size(),manager.getMaxShortcutCountPerActivity());
            manager.setDynamicShortcuts(items.subList(0,count));
        } catch(RuntimeException ignored) {
            // Launchers can limit shortcuts; the website remains usable.
        }
    }
    private ShortcutInfo shortcut(String key,String label,String longer) {
        Intent intent=new Intent(Intent.ACTION_MAIN).setClass(this,MainActivity.class).putExtra(EXTRA_ROUTE,key);
        return new ShortcutInfo.Builder(this,key).setShortLabel(label).setLongLabel(longer)
            .setIcon(Icon.createWithResource(this,R.mipmap.ic_launcher)).setIntent(intent).build();
    }
    @Override protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent); setIntent(intent);
        String key=intent.getStringExtra(EXTRA_ROUTE);
        if(key!=null) load(MarasRoutes.forShortcut(key));
    }
    @Override protected void onActivityResult(int request,int result,Intent data) {
        super.onActivityResult(request,result,data);
        if(request==PICK_FILE && chooser!=null) {
            Uri[] selection=WebChromeClient.FileChooserParams.parseResult(result,data);
            if(selection!=null) {
                List<Uri> safe=new ArrayList<>();
                for(Uri u:selection) if(u!=null && "content".equals(u.getScheme())) safe.add(u);
                selection=safe.isEmpty()?null:safe.toArray(new Uri[0]);
            }
            chooser.onReceiveValue(selection);
            chooser=null;
        }
    }
    private void back() {
        if(errorPanel.getVisibility()==View.VISIBLE) {
            if(web.canGoBack()){errorPanel.setVisibility(View.GONE);pageFailed=false;web.goBack();}
            else finish();
        } else if(web.canGoBack()) web.goBack();
        else finish();
    }
    @SuppressWarnings("deprecation")
    @Override public void onBackPressed() { back(); }
    @Override protected void onSaveInstanceState(Bundle state) {web.saveState(state);super.onSaveInstanceState(state);}
    @Override protected void onPause(){super.onPause();CookieManager.getInstance().flush();web.onPause();}
    @Override protected void onResume(){super.onResume();web.onResume();}
    @Override protected void onDestroy(){
        if(chooser!=null){chooser.onReceiveValue(null);chooser=null;}
        if(Build.VERSION.SDK_INT>=33 && systemBack!=null)getOnBackInvokedDispatcher().unregisterOnBackInvokedCallback(systemBack);
        if(web!=null){web.stopLoading();web.destroy();}
        super.onDestroy();
    }
}
