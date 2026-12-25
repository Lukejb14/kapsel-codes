package io.github.mirkopp40.poddeckel;

import android.app.Activity;
import java.net.URL;
import java.net.HttpURLConnection;
import java.io.InputStream;
import android.os.Build;
import android.content.pm.PackageInstaller;
import android.content.IntentFilter;
import android.content.Context;
import android.content.BroadcastReceiver;
import android.app.PendingIntent;
import android.content.ActivityNotFoundException;
import android.content.ContentValues;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.os.Environment;
import android.os.ParcelFileDescriptor;
import android.print.PageRange;
import android.print.PrintAttributes;
import android.print.PrintDocumentAdapter;
import android.print.PrintDocumentInfo;
import android.print.PrintManager;
import android.provider.MediaStore;
import android.util.Base64;
import android.webkit.JavascriptInterface;
import android.webkit.PermissionRequest;
import android.webkit.WebChromeClient;
import android.webkit.ValueCallback;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;

public class MainActivity extends Activity {

    private static final String ACT = "io.github.mirkopp40.poddeckel.INSTALL_STATUS";
    private WebView web;
    // Kamera-Anfrage der Seite, die auf die Android-Erlaubnis wartet
    private PermissionRequest pendingCam;
    private static final int REQ_CAM = 8;
    private volatile boolean updating = false;

    private final BroadcastReceiver installReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context c, Intent i) {
            int st = i.getIntExtra(PackageInstaller.EXTRA_STATUS, -1);
            if (st == PackageInstaller.STATUS_PENDING_USER_ACTION) {
                Intent confirm = i.getParcelableExtra(Intent.EXTRA_INTENT);
                if (confirm != null) {
                    js("onUpd(100,'confirm')");
                    confirm.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    try {
                        startActivity(confirm);
                    } catch (Exception e) {
                        updating = false;
                        js("onUpd(0,'error')");
                    }
                }
            } else if (st == PackageInstaller.STATUS_SUCCESS) {
                js("onUpd(100,'done')");
            } else {
                updating = false;
                js("onUpd(0,'error')");
            }
        }
    };

    private void js(final String code) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                web.evaluateJavascript("window.onUpd&&" + code, null);
            }
        });
    }

    private void doUpdate(String url, long size) {
        PackageInstaller pi = getPackageManager().getPackageInstaller();
        PackageInstaller.Session session = null;
        try {
            HttpURLConnection con = (HttpURLConnection) new URL(url).openConnection();
            con.setConnectTimeout(15000);
            con.setReadTimeout(30000);
            con.setInstanceFollowRedirects(true);
            long total = con.getContentLengthLong();
            if (total <= 0) total = size;
            PackageInstaller.SessionParams p = new PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL);
            if (Build.VERSION.SDK_INT >= 31) {
                p.setRequireUserAction(PackageInstaller.SessionParams.USER_ACTION_NOT_REQUIRED);
            }
            if (total > 0) p.setSize(total);
            int id = pi.createSession(p);
            session = pi.openSession(id);
            InputStream in = con.getInputStream();
            OutputStream out = session.openWrite("update", 0, total > 0 ? total : -1);
            byte[] buf = new byte[65536];
            long done = 0;
            int n, last = -1;
            while ((n = in.read(buf)) > 0) {
                out.write(buf, 0, n);
                done += n;
                if (total > 0) {
                    int pct = (int) (done * 100 / total);
                    if (pct != last) {
                        last = pct;
                        js("onUpd(" + pct + ",'load')");
                    }
                }
            }
            session.fsync(out);
            out.close();
            in.close();
            js("onUpd(100,'install')");
            Intent si = new Intent(ACT).setPackage(getPackageName());
            int fl = PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= 31 ? PendingIntent.FLAG_MUTABLE : 0);
            PendingIntent pend = PendingIntent.getBroadcast(this, id, si, fl);
            session.commit(pend.getIntentSender());
            session.close();
        } catch (Exception e) {
            if (session != null) {
                try {
                    session.abandon();
                } catch (Exception x) {
                    // ignorieren
                }
            }
            updating = false;
            js("onUpd(0,'error')");
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        cleanUp();
        IntentFilter f = new IntentFilter(ACT);
        if (Build.VERSION.SDK_INT >= 33) {
            registerReceiver(installReceiver, f, Context.RECEIVER_NOT_EXPORTED);
        } else {
            registerReceiver(installReceiver, f);
        }
        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(false);
        s.setMediaPlaybackRequiresUserGesture(false);
        web.addJavascriptInterface(new Bridge(), "Android");
        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                // Nur die eigene Seite neu laden lassen (z. B. nach dem Sprachwechsel), alles andere blocken
                return !request.getUrl().toString().startsWith("file:///android_asset/");
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                pageReady = true;
                deliverShare();
            }
        });
        // Kamera für „Deckel scannen“: nur Video, nur nach Android-Erlaubnis
        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onPermissionRequest(PermissionRequest request) {
                boolean video = false;
                for (String r : request.getResources()) {
                    if (PermissionRequest.RESOURCE_VIDEO_CAPTURE.equals(r)) video = true;
                }
                if (!video) {
                    request.deny();
                    return;
                }
                if (checkSelfPermission(android.Manifest.permission.CAMERA)
                        == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                    request.grant(new String[]{PermissionRequest.RESOURCE_VIDEO_CAPTURE});
                } else {
                    if (pendingCam != null) pendingCam.deny();
                    pendingCam = request;
                    requestPermissions(new String[]{android.Manifest.permission.CAMERA}, REQ_CAM);
                }
            }
        });
        handleShareIntent(getIntent());
        // Ab Android 15 zeichnet die App bis unter Status- und Navigationsleiste.
        // Abstand halten, damit nichts verdeckt wird; die Tastatur schiebt den Inhalt hoch.
        web.setBackgroundColor(android.graphics.Color.TRANSPARENT);
        if (Build.VERSION.SDK_INT >= 30) {
            web.setOnApplyWindowInsetsListener((v, insets) -> {
                android.graphics.Insets b = insets.getInsets(android.view.WindowInsets.Type.systemBars()
                        | android.view.WindowInsets.Type.displayCutout()
                        | android.view.WindowInsets.Type.ime());
                v.setPadding(b.left, b.top, b.right, b.bottom);
                return android.view.WindowInsets.CONSUMED;
            });
        }
        setContentView(web);
        hideNavBar();
        web.loadUrl("file:///android_asset/index.html");

        // Zurück-Geste (ab Android 13; ab Android 16 der einzige Weg)
        if (Build.VERSION.SDK_INT >= 33) {
            getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                    android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT, this::handleBack);
        }
    }

    // Text, der aus einer anderen App (z. B. WhatsApp) an "Cocktail Pods" geteilt wurde
    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode != REQ_CAM || pendingCam == null) return;
        boolean ok = grantResults.length > 0
                && grantResults[0] == android.content.pm.PackageManager.PERMISSION_GRANTED;
        if (ok) pendingCam.grant(new String[]{PermissionRequest.RESOURCE_VIDEO_CAPTURE});
        else pendingCam.deny();
        pendingCam = null;
    }

    private String pendingShare;
    private boolean pageReady = false;

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleShareIntent(intent);
    }

    private void handleShareIntent(Intent i) {
        if (i == null || !Intent.ACTION_SEND.equals(i.getAction())) return;
        String t = i.getStringExtra(Intent.EXTRA_TEXT);
        if (t == null || t.isEmpty()) return;
        pendingShare = t;
        deliverShare();
    }

    private void deliverShare() {
        if (!pageReady || pendingShare == null || web == null) return;
        String code = "window.appImport&&window.appImport(" + org.json.JSONObject.quote(pendingShare) + ")";
        pendingShare = null;
        web.evaluateJavascript(code, null);
    }

    private void handleBack() {
        web.evaluateJavascript("(window.appBack?window.appBack():false)", new ValueCallback<String>() {
            @Override
            public void onReceiveValue(String v) {
                if (!"true".equals(v)) finish();
            }
        });
    }

    // Reste abgebrochener Update-Downloads löschen und den Hinweis "Aktualisiert" schließen
    private void cleanUp() {
        try {
            PackageInstaller pi = getPackageManager().getPackageInstaller();
            for (PackageInstaller.SessionInfo si : pi.getMySessions()) {
                try {
                    pi.abandonSession(si.getSessionId());
                } catch (Exception e) {
                    // ignorieren
                }
            }
        } catch (Exception e) {
            // ignorieren
        }
        try {
            ((android.app.NotificationManager) getSystemService(NOTIFICATION_SERVICE)).cancel(ReplacedReceiver.NOTE_ID);
        } catch (Exception e) {
            // ignorieren
        }
    }

    @Override
    protected void onDestroy() {
        try {
            unregisterReceiver(installReceiver);
        } catch (Exception e) {
            // ignorieren
        }
        super.onDestroy();
    }

    @Override
    public void onBackPressed() {
        handleBack();
    }

    // Untere Leiste (Zurück/Home bzw. Gestenbalken) ausblenden.
    // Wischen vom unteren Rand holt sie kurz zurück, danach verschwindet sie wieder.
    @SuppressWarnings("deprecation")
    private void hideNavBar() {
        if (Build.VERSION.SDK_INT >= 30) {
            android.view.WindowInsetsController c = getWindow().getInsetsController();
            if (c != null) {
                c.setSystemBarsBehavior(android.view.WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
                c.hide(android.view.WindowInsets.Type.navigationBars());
            }
        } else {
            getWindow().getDecorView().setSystemUiVisibility(
                    android.view.View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                            | android.view.View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                            | android.view.View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
        }
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) hideNavBar();
    }

    private void toast(final String text) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                Toast.makeText(MainActivity.this, text, Toast.LENGTH_LONG).show();
            }
        });
    }

    private class Bridge {

        @JavascriptInterface
        public String version() {
            try {
                return getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
            } catch (Exception e) {
                return "";
            }
        }

        @JavascriptInterface
        public void downloadUpdate(final String url, final double size) {
            if (url == null || !url.startsWith("https://github.com/") || updating) return;
            updating = true;
            if (Build.VERSION.SDK_INT >= 33
                    && checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 7);
                    }
                });
            }
            new Thread(new Runnable() {
                @Override
                public void run() {
                    doUpdate(url, (long) size);
                }
            }).start();
        }

        @JavascriptInterface
        public void shareText(final String text) {
            if (text == null) return;
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    Intent send = new Intent(Intent.ACTION_SEND);
                    send.setType("text/plain");
                    send.putExtra(Intent.EXTRA_TEXT, text);
                    try {
                        startActivity(Intent.createChooser(send, getString(R.string.share_title)));
                    } catch (Exception e) {
                        toast(getString(R.string.share_failed));
                    }
                }
            });
        }

        @JavascriptInterface
        public String repo() {
            return BuildConfig.REPO;
        }

        @JavascriptInterface
        public void openUrl(String url) {
            // Nur GitHub (Updates) und die Amazon-Links zu den Mix-Sets dürfen geöffnet werden
            if (url == null || !(url.startsWith("https://github.com/")
                    || url.matches("https://www\\.amazon\\.(de|com|ca)/dp/(B07Z474WGS|B07QZTD3V6)"))) return;
            try {
                Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(i);
            } catch (Exception e) {
                toast(getString(R.string.link_failed));
            }
        }

        @JavascriptInterface
        public void savePdf(String name, String base64) {
            try {
                byte[] data = Base64.decode(base64, Base64.DEFAULT);
                ContentValues values = new ContentValues();
                values.put(MediaStore.MediaColumns.DISPLAY_NAME, name);
                values.put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf");
                values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
                final Uri uri = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
                if (uri == null) {
                    toast(getString(R.string.pdf_failed));
                    return;
                }
                OutputStream os = getContentResolver().openOutputStream(uri);
                try {
                    os.write(data);
                } finally {
                    os.close();
                }
                toast(getString(R.string.pdf_saved));
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        Intent view = new Intent(Intent.ACTION_VIEW);
                        view.setDataAndType(uri, "application/pdf");
                        view.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        try {
                            startActivity(view);
                        } catch (ActivityNotFoundException e) {
                            Toast.makeText(MainActivity.this,
                                    getString(R.string.pdf_no_viewer),
                                    Toast.LENGTH_LONG).show();
                        }
                    }
                });
            } catch (Exception e) {
                toast(getString(R.string.pdf_failed_reason, e.getMessage()));
            }
        }

        @JavascriptInterface
        public void printPdf(final String name, String base64, final boolean letter) {
            final byte[] data;
            try {
                data = Base64.decode(base64, Base64.DEFAULT);
            } catch (Exception e) {
                toast(getString(R.string.print_failed, e.getMessage()));
                return;
            }
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    PrintManager pm = (PrintManager) getSystemService(PRINT_SERVICE);
                    PrintAttributes attrs = new PrintAttributes.Builder()
                            .setMediaSize(letter ? PrintAttributes.MediaSize.NA_LETTER : PrintAttributes.MediaSize.ISO_A4)
                            .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
                            .build();
                    pm.print(name, new PdfAdapter(name, data), attrs);
                }
            });
        }
    }

    private static class PdfAdapter extends PrintDocumentAdapter {

        private final String name;
        private final byte[] data;

        PdfAdapter(String name, byte[] data) {
            this.name = name;
            this.data = data;
        }

        @Override
        public void onLayout(PrintAttributes oldAttributes, PrintAttributes newAttributes,
                             CancellationSignal cancellationSignal, LayoutResultCallback callback,
                             Bundle extras) {
            if (cancellationSignal.isCanceled()) {
                callback.onLayoutCancelled();
                return;
            }
            PrintDocumentInfo info = new PrintDocumentInfo.Builder(name)
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .setPageCount(PrintDocumentInfo.PAGE_COUNT_UNKNOWN)
                    .build();
            callback.onLayoutFinished(info, true);
        }

        @Override
        public void onWrite(PageRange[] pages, ParcelFileDescriptor destination,
                            CancellationSignal cancellationSignal, WriteResultCallback callback) {
            try {
                OutputStream os = new FileOutputStream(destination.getFileDescriptor());
                try {
                    os.write(data);
                    os.flush();
                } finally {
                    os.close();
                }
                callback.onWriteFinished(new PageRange[]{PageRange.ALL_PAGES});
            } catch (IOException e) {
                callback.onWriteFailed(e.toString());
            }
        }
    }
}
