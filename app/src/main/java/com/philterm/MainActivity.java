package com.philterm;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.DocumentsContract;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.core.content.FileProvider;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

public class MainActivity extends Activity {

    private WebView webView;
    private TextView statusText;
    private Button btnSwitch;
    private Button btnMenu;
    private boolean isOnline = false;
    private boolean useRender = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        webView = findViewById(R.id.webView);
        statusText = findViewById(R.id.statusText);
        btnSwitch = findViewById(R.id.btnSwitch);
        btnMenu = findViewById(R.id.btnMenu);

        setupWebView();
        checkNetwork();
        setupButtons();
        loadTerminal();
    }

    private void setupWebView() {
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(true);
        webView.setWebChromeClient(new WebChromeClient());
        webView.setWebViewClient(new WebViewClient());
        webView.addJavascriptInterface(new FileBridge(), "AndroidFile");
    }

    private void checkNetwork() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE);
        NetworkInfo ni = cm.getActiveNetworkInfo();
        isOnline = ni != null && ni.isConnected();
        updateStatus();
    }

    private void updateStatus() {
        if (useRender && isOnline) {
            statusText.setText("Online (Render)");
            statusText.setTextColor(0xFF34c759);
        } else {
            statusText.setText("Offline (Local)");
            statusText.setTextColor(0xFF8b949e);
        }
    }

    private void setupButtons() {
        btnSwitch.setOnClickListener(v -> {
            useRender = !useRender;
            updateStatus();
            loadTerminal();
        });

        btnMenu.setOnClickListener(v -> showMenu());
    }

    private void loadTerminal() {
        if (useRender && isOnline) {
            webView.loadUrl("https://philterm.onrender.com");
        } else {
            webView.loadUrl("file:///android_asset/wasm/jslinux/index.html");
        }
    }

    private void showMenu() {
        String[] options = {
            "Ouvrir un fichier",
            "Sauvegarder un fichier", 
            "Ouvrir un dossier",
            "Synchroniser avec le cloud",
            "Paramètres"
        };

        new AlertDialog.Builder(this)
            .setTitle("PhilTerm")
            .setItems(options, (dialog, which) -> {
                switch (which) {
                    case 0: openFile(); break;
                    case 1: saveFile(); break;
                    case 2: openDirectory(); break;
                    case 3: syncCloud(); break;
                    case 4: showSettings(); break;
                }
            })
            .show();
    }

    private void openFile() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.setType("*/*");
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        startActivityForResult(intent, 1);
    }

    private void saveFile() {
        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.setType("application/zip");
        intent.putExtra(Intent.EXTRA_TITLE, "philterm-project.zip");
        startActivityForResult(intent, 2);
    }

    private void openDirectory() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
        startActivityForResult(intent, 3);
    }

    private void syncCloud() {
        webView.evaluateJavascript("syncWithCloud()", null);
        Toast.makeText(this, "Synchronisation...", Toast.LENGTH_SHORT).show();
    }

    private void showSettings() {
        Toast.makeText(this, "Paramètres à venir", Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK && data != null) {
            Uri uri = data.getData();
            switch (requestCode) {
                case 1: // Open file
                    Toast.makeText(this, "Fichier ouvert: " + uri, Toast.LENGTH_SHORT).show();
                    break;
                case 2: // Save file
                    Toast.makeText(this, "Fichier sauvegardé: " + uri, Toast.LENGTH_SHORT).show();
                    break;
                case 3: // Open directory
                    Toast.makeText(this, "Dossier ouvert: " + uri, Toast.LENGTH_SHORT).show();
                    break;
            }
        }
    }

    public class FileBridge {
        @JavascriptInterface
        public void readFile(String path) {
            // Lire un fichier et l'envoyer au WebView
        }

        @JavascriptInterface
        public void writeFile(String path, String content) {
            // Écrire un fichier depuis le WebView
        }

        @JavascriptInterface
        public boolean isOnline() {
            return isOnline;
        }
    }
}
