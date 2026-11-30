package com.peshawar.ufonebmn;

import android.annotation.SuppressLint;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private WebView webView;
    private EditText etDigits, etMinPrice, etMaxPrice;
    private Button btnStart, btnAnywhere, btnEnd, btnHunt, btnToggleWeb;
    private TextView tvScannedCount, tvSavedCount, tvStatusBadge;
    private LinearLayout listContainer;

    private String placementMode = "Starting";
    private boolean isHunting = false;
    private boolean isWebVisible = false;
    private int totalScanned = 0;

    private final LinkedHashMap<String, Integer> collectedNumbers = new LinkedHashMap<>();
    private final Handler handler = new Handler(Looper.getMainLooper());

    private final Runnable huntLoopRunnable = new Runnable() {
        @Override
        public void run() {
            if (!isHunting) return;
            injectSearchAndScrapeJS();
            handler.postDelayed(this, 6500);
        }
    };

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getSupportActionBar() != null) getSupportActionBar().hide();

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackground(makeGradient("#060D1A", "#0D1B30", "#050A14", 0));
        root.setPadding(dp(12), dp(12), dp(12), dp(12));

        // HD Header Card
        LinearLayout headerCard = new LinearLayout(this);
        headerCard.setOrientation(LinearLayout.VERTICAL);
        headerCard.setBackground(makeCard("#11213A", "#0A1426", "#FF6B00", 14, 1));
        headerCard.setPadding(dp(14), dp(12), dp(14), dp(12));

        LinearLayout titleRow = new LinearLayout(this);
        titleRow.setOrientation(LinearLayout.HORIZONTAL);
        titleRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView tvTitle = new TextView(this);
        tvTitle.setText("UFONE BMN HD HUNTER");
        tvTitle.setTextColor(Color.parseColor("#FF7A1A"));
        tvTitle.setTextSize(19);
        tvTitle.setTypeface(null, Typeface.BOLD);
        tvTitle.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        tvStatusBadge = new TextView(this);
        tvStatusBadge.setText("● READY");
        tvStatusBadge.setTextColor(Color.parseColor("#4ADE80"));
        tvStatusBadge.setTextSize(10);
        tvStatusBadge.setTypeface(null, Typeface.BOLD);
        tvStatusBadge.setPadding(dp(10), dp(4), dp(10), dp(4));
        tvStatusBadge.setBackground(makeCard("#063726", "#042419", "#10B981", 20, 1));

        titleRow.addView(tvTitle);
        titleRow.addView(tvStatusBadge);
        headerCard.addView(titleRow);

        TextView tvSub = new TextView(this);
        tvSub.setText("LOCKED: NEW SIM OFFER (RS. 200)  •  AUTO-COLLECT DASHBOARD");
        tvSub.setTextColor(Color.parseColor("#F5D06F"));
        tvSub.setTextSize(10);
        tvSub.setTypeface(null, Typeface.BOLD);
        tvSub.setPadding(0, dp(4), 0, dp(10));
        headerCard.addView(tvSub);

        // Live Stats Counters Row
        LinearLayout statsRow = new LinearLayout(this);
        statsRow.setOrientation(LinearLayout.HORIZONTAL);

        LinearLayout boxScan = new LinearLayout(this);
        boxScan.setOrientation(LinearLayout.VERTICAL);
        boxScan.setGravity(Gravity.CENTER);
        boxScan.setBackground(makeCard("#0A1526", "#0E1D33", "#334155", 10, 1));
        boxScan.setPadding(dp(8), dp(6), dp(8), dp(6));
        LinearLayout.LayoutParams bsLp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        bsLp.setMargins(0, 0, dp(4), 0);
        boxScan.setLayoutParams(bsLp);

        tvScannedCount = new TextView(this);
        tvScannedCount.setText("0");
        tvScannedCount.setTextColor(Color.parseColor("#38BDF8"));
        tvScannedCount.setTextSize(17);
        tvScannedCount.setTypeface(null, Typeface.BOLD);
        TextView lblScan = new TextView(this);
        lblScan.setText("TOTAL SCANNED");
        lblScan.setTextColor(Color.parseColor("#94A3B8"));
        lblScan.setTextSize(9);
        boxScan.addView(tvScannedCount);
        boxScan.addView(lblScan);

        LinearLayout boxSaved = new LinearLayout(this);
        boxSaved.setOrientation(LinearLayout.VERTICAL);
        boxSaved.setGravity(Gravity.CENTER);
        boxSaved.setBackground(makeCard("#0A1526", "#0E1D33", "#10B981", 10, 1));
        boxSaved.setPadding(dp(8), dp(6), dp(8), dp(6));
        LinearLayout.LayoutParams bsvLp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        bsvLp.setMargins(dp(4), 0, 0, 0);
        boxSaved.setLayoutParams(bsvLp);

        tvSavedCount = new TextView(this);
        tvSavedCount.setText("0");
        tvSavedCount.setTextColor(Color.parseColor("#4ADE80"));
        tvSavedCount.setTextSize(17);
        tvSavedCount.setTypeface(null, Typeface.BOLD);
        TextView lblSaved = new TextView(this);
        lblSaved.setText("MATCHED & SAVED");
        lblSaved.setTextColor(Color.parseColor("#94A3B8"));
        lblSaved.setTextSize(9);
        boxSaved.addView(tvSavedCount);
        boxSaved.addView(lblSaved);

        statsRow.addView(boxScan);
        statsRow.addView(boxSaved);
        headerCard.addView(statsRow);
        root.addView(headerCard);

        // Quick 1-Tap Presets Row
        LinearLayout presetRow = new LinearLayout(this);
        presetRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams prstLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        prstLp.setMargins(0, dp(8), 0, dp(6));
        presetRow.setLayoutParams(prstLp);

        Button btnPreset9 = makePresetBtn("⚡ 9 START + RS. 0");
        btnPreset9.setOnClickListener(v -> {
            etDigits.setText("9");
            etMinPrice.setText("0");
            etMaxPrice.setText("0");
            setPlacement("Starting");
            Toast.makeText(this, "Preset Applied: 9 Start + Rs. 0", Toast.LENGTH_SHORT).show();
        });

        Button btnPreset333 = makePresetBtn("⚡ 0333 + RS. 0");
        btnPreset333.setOnClickListener(v -> {
            etDigits.setText("0333");
            etMinPrice.setText("0");
            etMaxPrice.setText("0");
            setPlacement("Starting");
            Toast.makeText(this, "Preset Applied: 0333 + Rs. 0", Toast.LENGTH_SHORT).show();
        });

        presetRow.addView(btnPreset9);
        presetRow.addView(btnPreset333);
        root.addView(presetRow);

        // Controls Card
        LinearLayout ctrlCard = new LinearLayout(this);
        ctrlCard.setOrientation(LinearLayout.VERTICAL);
        ctrlCard.setBackground(makeCard("#0F1E36", "#091324", "#334155", 12, 1));
        ctrlCard.setPadding(dp(10), dp(10), dp(10), dp(10));

        etDigits = new EditText(this);
        etDigits.setHint("Digits likhein (e.g. 9, 0333, 786 ya khaali chhodein)");
        etDigits.setHintTextColor(Color.parseColor("#94A3B8"));
        etDigits.setTextColor(Color.WHITE);
        etDigits.setTextSize(13);
        etDigits.setBackground(makeCard("#162844", "#112038", "#475569", 8, 1));
        etDigits.setPadding(dp(10), dp(8), dp(10), dp(8));
        ctrlCard.addView(etDigits);

        // Placement Buttons
        LinearLayout placeRow = new LinearLayout(this);
        placeRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams plLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        plLp.setMargins(0, dp(8), 0, dp(8));
        placeRow.setLayoutParams(plLp);

        btnStart = makeTabBtn("Starting");
        btnAnywhere = makeTabBtn("Anywhere");
        btnEnd = makeTabBtn("Ending");

        btnStart.setOnClickListener(v -> setPlacement("Starting"));
        btnAnywhere.setOnClickListener(v -> setPlacement("Anywhere"));
        btnEnd.setOnClickListener(v -> setPlacement("Ending"));

        placeRow.addView(btnStart);
        placeRow.addView(btnAnywhere);
        placeRow.addView(btnEnd);
        ctrlCard.addView(placeRow);
        updatePlacementUI();

        // Charges Range: Min (0) to Max (1000)
        LinearLayout priceRow = new LinearLayout(this);
        priceRow.setOrientation(LinearLayout.HORIZONTAL);

        etMinPrice = new EditText(this);
        etMinPrice.setHint("Min Charges (0)");
        etMinPrice.setText("0");
        etMinPrice.setInputType(InputType.TYPE_CLASS_NUMBER);
        etMinPrice.setHintTextColor(Color.parseColor("#94A3B8"));
        etMinPrice.setTextColor(Color.parseColor("#4ADE80"));
        etMinPrice.setTextSize(13);
        etMinPrice.setTypeface(null, Typeface.BOLD);
        etMinPrice.setBackground(makeCard("#162844", "#112038", "#475569", 8, 1));
        etMinPrice.setPadding(dp(10), dp(8), dp(10), dp(8));
        LinearLayout.LayoutParams minLp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        minLp.setMargins(0, 0, dp(4), 0);
        etMinPrice.setLayoutParams(minLp);

        etMaxPrice = new EditText(this);
        etMaxPrice.setHint("Max Charges (1000)");
        etMaxPrice.setText("1000");
        etMaxPrice.setInputType(InputType.TYPE_CLASS_NUMBER);
        etMaxPrice.setHintTextColor(Color.parseColor("#94A3B8"));
        etMaxPrice.setTextColor(Color.parseColor("#F5D06F"));
        etMaxPrice.setTextSize(13);
        etMaxPrice.setTypeface(null, Typeface.BOLD);
        etMaxPrice.setBackground(makeCard("#162844", "#112038", "#475569", 8, 1));
        etMaxPrice.setPadding(dp(10), dp(8), dp(10), dp(8));
        LinearLayout.LayoutParams maxLp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        maxLp.setMargins(dp(4), 0, 0, 0);
        etMaxPrice.setLayoutParams(maxLp);

        priceRow.addView(etMinPrice);
        priceRow.addView(etMaxPrice);
        ctrlCard.addView(priceRow);

        // Start Hunt + Show Live Site
        LinearLayout actionRow = new LinearLayout(this);
        actionRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams acLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        acLp.setMargins(0, dp(8), 0, 0);
        actionRow.setLayoutParams(acLp);

        btnHunt = new Button(this);
        btnHunt.setText("▶ START AUTO HUNT");
        btnHunt.setTextColor(Color.WHITE);
        btnHunt.setTypeface(null, Typeface.BOLD);
        btnHunt.setBackground(makeCard("#16A34A", "#0D7A34", "#4ADE80", 10, 1));
        LinearLayout.LayoutParams hLp = new LinearLayout.LayoutParams(0, dp(44), 1.5f);
        hLp.setMargins(0, 0, dp(4), 0);
        btnHunt.setLayoutParams(hLp);
        btnHunt.setOnClickListener(v -> toggleHunt());

        btnToggleWeb = new Button(this);
        btnToggleWeb.setText("LIVE SITE");
        btnToggleWeb.setTextColor(Color.WHITE);
        btnToggleWeb.setTextSize(11);
        btnToggleWeb.setTypeface(null, Typeface.BOLD);
        btnToggleWeb.setBackground(makeCard("#1E3A5F", "#122640", "#38BDF8", 10, 1));
        LinearLayout.LayoutParams wLp = new LinearLayout.LayoutParams(0, dp(44), 0.8f);
        wLp.setMargins(dp(4), 0, 0, 0);
        btnToggleWeb.setLayoutParams(wLp);
        btnToggleWeb.setOnClickListener(v -> {
            isWebVisible = !isWebVisible;
            webView.setVisibility(isWebVisible ? View.VISIBLE : View.GONE);
            btnToggleWeb.setText(isWebVisible ? "HIDE SITE" : "LIVE SITE");
        });

        actionRow.addView(btnHunt);
        actionRow.addView(btnToggleWeb);
        ctrlCard.addView(actionRow);
        root.addView(ctrlCard);

        // Live WebView
        webView = new WebView(this);
        WebSettings ws = webView.getSettings();
        ws.setJavaScriptEnabled(true);
        ws.setDomStorageEnabled(true);
        ws.setUserAgentString("Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36");
        webView.addJavascriptInterface(new UfoneBridge(), "AndroidHunter");
        webView.setWebChromeClient(new WebChromeClient());
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                tvStatusBadge.setText("● CONNECTED");
                selectNewSimOfferJS();
            }
        });
        LinearLayout.LayoutParams webLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(230));
        webLp.setMargins(0, dp(8), 0, 0);
        webView.setLayoutParams(webLp);
        webView.setVisibility(View.GONE);
        root.addView(webView);

        // List Header
        TextView tvListHeader = new TextView(this);
        tvListHeader.setText("COLLECTED NUMBERS (TAP ANY NUMBER TO COPY)");
        tvListHeader.setTextColor(Color.parseColor("#94A3B8"));
        tvListHeader.setTextSize(10);
        tvListHeader.setTypeface(null, Typeface.BOLD);
        tvListHeader.setPadding(dp(4), dp(8), dp(4), dp(4));
        root.addView(tvListHeader);

        // Scrollable Results List
        ScrollView scroll = new ScrollView(this);
        LinearLayout.LayoutParams scLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f);
        scroll.setLayoutParams(scLp);

        listContainer = new LinearLayout(this);
        listContainer.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(listContainer);
        root.addView(scroll);

        // Bottom Bar
        LinearLayout bottomRow = new LinearLayout(this);
        bottomRow.setOrientation(LinearLayout.HORIZONTAL);
        bottomRow.setPadding(0, dp(6), 0, 0);

        Button btnCopyAll = new Button(this);
        btnCopyAll.setText("COPY ALL NUMBERS");
        btnCopyAll.setTextColor(Color.parseColor("#060D1A"));
        btnCopyAll.setTypeface(null, Typeface.BOLD);
        btnCopyAll.setBackground(makeCard("#FF7A1A", "#E65100", "#FDBA74", 10, 1));
        LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(0, dp(44), 1.5f);
        cLp.setMargins(0, 0, dp(4), 0);
        btnCopyAll.setLayoutParams(cLp);
        btnCopyAll.setOnClickListener(v -> copyAllNumbers());

        Button btnClear = new Button(this);
        btnClear.setText("CLEAR");
        btnClear.setTextColor(Color.WHITE);
        btnClear.setTypeface(null, Typeface.BOLD);
        btnClear.setBackground(makeCard("#7F1D1D", "#450A0A", "#EF4444", 10, 1));
        LinearLayout.LayoutParams clLp = new LinearLayout.LayoutParams(0, dp(44), 0.6f);
        clLp.setMargins(dp(4), 0, 0, 0);
        btnClear.setLayoutParams(clLp);
        btnClear.setOnClickListener(v -> {
            collectedNumbers.clear();
            totalScanned = 0;
            refreshListUI();
        });

        bottomRow.addView(btnCopyAll);
        bottomRow.addView(btnClear);
        root.addView(bottomRow);

        setContentView(root);
        webView.loadUrl("https://www.ufone.com/BMN/");
    }

    private void setPlacement(String mode) {
        placementMode = mode;
        updatePlacementUI();
    }

    private void updatePlacementUI() {
        btnStart.setBackground(placementMode.equals("Starting")
                ? makeCard("#FF6B00", "#CC5200", "#FDBA74", 8, 1)
                : makeCard("#162844", "#112038", "#334155", 8, 1));
        btnAnywhere.setBackground(placementMode.equals("Anywhere")
                ? makeCard("#FF6B00", "#CC5200", "#FDBA74", 8, 1)
                : makeCard("#162844", "#112038", "#334155", 8, 1));
        btnEnd.setBackground(placementMode.equals("Ending")
                ? makeCard("#FF6B00", "#CC5200", "#FDBA74", 8, 1)
                : makeCard("#162844", "#112038", "#334155", 8, 1));
    }

    private void toggleHunt() {
        isHunting = !isHunting;
        if (isHunting) {
            btnHunt.setText("⏹ STOP HUNTING");
            btnHunt.setBackground(makeCard("#DC2626", "#991B1B", "#FCA5A5", 10, 1));
            tvStatusBadge.setText("● HUNTING LIVE");
            tvStatusBadge.setTextColor(Color.parseColor("#FACC15"));
            handler.removeCallbacks(huntLoopRunnable);
            handler.post(huntLoopRunnable);
        } else {
            btnHunt.setText("▶ START AUTO HUNT");
            btnHunt.setBackground(makeCard("#16A34A", "#0D7A34", "#4ADE80", 10, 1));
            tvStatusBadge.setText("● PAUSED");
            tvStatusBadge.setTextColor(Color.parseColor("#4ADE80"));
            handler.removeCallbacks(huntLoopRunnable);
        }
    }

    private void selectNewSimOfferJS() {
        String js = "(function(){"
                + "var els = document.querySelectorAll('div,button,span,a,label');"
                + "for(var i=0;i<els.length;i++){"
                + "  if(els[i].innerText && els[i].innerText.trim().indexOf('New SIM Offer')===0){"
                + "    els[i].click(); break;"
                + "  }"
                + "}"
                + "})();";
        webView.evaluateJavascript(js, null);
    }

    private void injectSearchAndScrapeJS() {
        String digits = etDigits.getText().toString().trim().replace("'", "");
        String mode = placementMode;

        String js = "(function(){"
                + "var els = document.querySelectorAll('div,button,span,a,label');"
                + "for(var i=0;i<els.length;i++){"
                + "  var t = els[i].innerText ? els[i].innerText.trim() : '';"
                + "  if(t.indexOf('New SIM Offer')===0){ els[i].click(); }"
                + "  if(t === '" + mode + "'){ els[i].click(); }"
                + "}"
                + "var inputs = document.querySelectorAll('input[type=\"text\"],input[type=\"search\"],input[type=\"number\"],input:not([type])');"
                + "for(var j=0;j<inputs.length;j++){"
                + "  var ph = (inputs[j].placeholder || '').toLowerCase();"
                + "  if(ph.indexOf('digit') !== -1 || ph.indexOf('enter') !== -1){"
                + "    inputs[j].value = '" + digits + "';"
                + "    inputs[j].dispatchEvent(new Event('input', {bubbles:true}));"
                + "    inputs[j].dispatchEvent(new Event('change', {bubbles:true}));"
                + "  }"
                + "}"
                + "var btns = document.querySelectorAll('button,input[type=\"button\"],input[type=\"submit\"],a,span,div');"
                + "var clickedSearch = false;"
                + "for(var k=0;k<btns.length;k++){"
                + "  var bt = btns[k].innerText ? btns[k].innerText.trim() : '';"
                + "  if(bt === 'Search'){ btns[k].click(); clickedSearch = true; break; }"
                + "}"
                + "if(!clickedSearch){"
                + "  for(var r=0;r<btns.length;r++){"
                + "    var rt = btns[r].innerText ? btns[r].innerText.trim() : '';"
                + "    if(rt.indexOf('Refresh') !== -1){ btns[r].click(); break; }"
                + "  }"
                + "}"
                + "setTimeout(function(){"
                + "  var results = [];"
                + "  var bodyText = document.body.innerText || '';"
                + "  var lines = bodyText.split('\\n');"
                + "  for(var m=0;m<lines.length;m++){"
                + "    var match = lines[m].match(/033\\d{8}/);"
                + "    if(match){"
                + "      var num = match[0];"
                + "      var chunk = lines[m] + ' ' + (lines[m+1]||'') + ' ' + (lines[m+2]||'');"
                + "      var payMatch = chunk.match(/You Pay\\s*:\\s*([0-9,]+)/i);"
                + "      var price = payMatch ? parseInt(payMatch[1].replace(/,/g,''), 10) : 0;"
                + "      results.push({number: num, price: price});"
                + "    }"
                + "  }"
                + "  AndroidHunter.onNumbersScraped(JSON.stringify(results));"
                + "}, 2800);"
                + "})();";

        webView.evaluateJavascript(js, null);
    }

    private class UfoneBridge {
        @JavascriptInterface
        public void onNumbersScraped(String jsonStr) {
            handler.post(() -> {
                try {
                    int minP = parseIntSafe(etMinPrice.getText().toString(), 0);
                    int maxP = parseIntSafe(etMaxPrice.getText().toString(), 1000);
                    String filterDigits = etDigits.getText().toString().trim();

                    JSONArray arr = new JSONArray(jsonStr);
                    for (int i = 0; i < arr.length(); i++) {
                        JSONObject obj = arr.getJSONObject(i);
                        String num = obj.getString("number");
                        int price = obj.getInt("price");
                        totalScanned++;

                        if (price < minP || price > maxP) continue;
                        if (!matchesPlacement(num, filterDigits, placementMode)) continue;

                        if (!collectedNumbers.containsKey(num)) {
                            collectedNumbers.put(num, price);
                        }
                    }
                    refreshListUI();
                } catch (Exception ignored) {}
            });
        }
    }

    private boolean matchesPlacement(String num, String digits, String mode) {
        if (digits.isEmpty()) return true;
        if ("Starting".equals(mode)) {
            String afterCode = num.length() > 4 ? num.substring(4) : num;
            return num.startsWith(digits) || afterCode.startsWith(digits);
        } else if ("Ending".equals(mode)) {
            return num.endsWith(digits);
        } else {
            return num.contains(digits);
        }
    }

    private void refreshListUI() {
        tvScannedCount.setText(String.valueOf(totalScanned));
        tvSavedCount.setText(String.valueOf(collectedNumbers.size()));
        listContainer.removeAllViews();

        List> entries = new ArrayList<>(collectedNumbers.entrySet());
        for (int i = entries.size() - 1; i >= 0; i--) {
            Map.Entry<String, Integer> item = entries.get(i);
            String num = item.getKey();
            int price = item.getValue();

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setBackground(makeCard("#13233D", "#0B1628", "#334155", 10, 1));
            row.setPadding(dp(12), dp(10), dp(12), dp(10));
            LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            rLp.setMargins(0, 0, 0, dp(6));
            row.setLayoutParams(rLp);

            TextView tvNum = new TextView(this);
            tvNum.setText((i + 1) + ".  " + num);
            tvNum.setTextColor(Color.WHITE);
            tvNum.setTextSize(15);
            tvNum.setTypeface(null, Typeface.BOLD);
            tvNum.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

            TextView tvBadge = new TextView(this);
            tvBadge.setText("You Pay: Rs. " + price);
            tvBadge.setTextColor(Color.parseColor("#4ADE80"));
            tvBadge.setTextSize(11);
            tvBadge.setTypeface(null, Typeface.BOLD);
            tvBadge.setPadding(dp(10), dp(4), dp(10), dp(4));
            tvBadge.setBackground(makeCard("#064E3B", "#043327", "#10B981", 16, 1));

            row.addView(tvNum);
            row.addView(tvBadge);
            row.setOnClickListener(v -> {
                ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                if (cm != null) {
                    cm.setPrimaryClip(ClipData.newPlainText("Ufone Number", num));
                    Toast.makeText(this, "Copied: " + num, Toast.LENGTH_SHORT).show();
                }
            });
            listContainer.addView(row);
        }
    }

    private void copyAllNumbers() {
        if (collectedNumbers.isEmpty()) {
            Toast.makeText(this, "Abhi koi number jama nahi hua!", Toast.LENGTH_SHORT).show();
            return;
        }
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Integer> e : collectedNumbers.entrySet()) {
            sb.append(e.getKey()).append(" (You Pay: ").append(e.getValue()).append(")\n");
        }
        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null) {
            cm.setPrimaryClip(ClipData.newPlainText("Ufone BMN Numbers", sb.toString()));
            Toast.makeText(this, collectedNumbers.size() + " Numbers Copied!", Toast.LENGTH_SHORT).show();
        }
    }

    private Button makePresetBtn(String text) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(Color.parseColor("#F5D06F"));
        b.setTextSize(11);
        b.setTypeface(null, Typeface.BOLD);
        b.setBackground(makeCard("#1A2740", "#10192B", "#D4AF37", 8, 1));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(36), 1f);
        lp.setMargins(dp(3), 0, dp(3), 0);
        b.setLayoutParams(lp);
        return b;
    }

    private Button makeTabBtn(String text) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(Color.WHITE);
        b.setTextSize(12);
        b.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(38), 1f);
        lp.setMargins(dp(2), 0, dp(2), 0);
        b.setLayoutParams(lp);
        return b;
    }

    private GradientDrawable makeCard(String topHex, String botHex, String strokeHex, int radiusDp, int strokeDp) {
        GradientDrawable gd = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{Color.parseColor(topHex), Color.parseColor(botHex)});
        gd.setStroke(dp(strokeDp), Color.parseColor(strokeHex));
        gd.setCornerRadius(dp(radiusDp));
        return gd;
    }

    private GradientDrawable makeGradient(String c1, String c2, String c3, int radiusDp) {
        GradientDrawable gd = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{Color.parseColor(c1), Color.parseColor(c2), Color.parseColor(c3)});
        gd.setCornerRadius(dp(radiusDp));
        return gd;
    }

    private int parseIntSafe(String s, int def) {
        try { return Integer.parseInt(s.trim()); } catch (Exception e) { return def; }
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(huntLoopRunnable);
        super.onDestroy();
    }
}
