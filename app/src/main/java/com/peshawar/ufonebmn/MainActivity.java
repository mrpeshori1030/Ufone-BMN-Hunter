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
import java.util.HashSet;

public class MainActivity extends AppCompatActivity {

    private WebView webView;
    private EditText etDigits, etMinPrice, etMaxPrice;
    private Button btnStart, btnAnywhere, btnEnd, btnHunt, btnToggleWeb;
    private TextView tvStats, tvStatusBadge;
    private LinearLayout listContainer;

    private String placementMode = "Starting";
    private boolean isHunting = false, isWebVisible = false;
    private int totalScanned = 0;

    private final ArrayList savedNumbers = new ArrayList();
    private final ArrayList savedPrices = new ArrayList();
    private final HashSet seenSet = new HashSet();
    private final Handler handler = new Handler(Looper.getMainLooper());

    private final Runnable huntLoop = new Runnable() {
        @Override
        public void run() {
            if (!isHunting) return;
            runScraperJS();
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
        root.setBackgroundColor(Color.parseColor("#07101F"));
        root.setPadding(dp(12), dp(12), dp(12), dp(12));

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.VERTICAL);
        header.setBackground(box("#12233E", "#FF6B00", 12));
        header.setPadding(dp(12), dp(10), dp(12), dp(10));

        LinearLayout topRow = new LinearLayout(this);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        TextView tvTitle = new TextView(this);
        tvTitle.setText("UFONE BMN HD HUNTER");
        tvTitle.setTextColor(Color.parseColor("#FF7A1A"));
        tvTitle.setTextSize(18);
        tvTitle.setTypeface(null, Typeface.BOLD);
        tvTitle.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1f));

        tvStatusBadge = new TextView(this);
        tvStatusBadge.setText("● READY");
        tvStatusBadge.setTextColor(Color.parseColor("#4ADE80"));
        tvStatusBadge.setTextSize(10);
        tvStatusBadge.setTypeface(null, Typeface.BOLD);
        topRow.addView(tvTitle);
        topRow.addView(tvStatusBadge);
        header.addView(topRow);

        tvStats = new TextView(this);
        tvStats.setText("New SIM Offer Locked  •  Scanned: 0  |  Saved: 0");
        tvStats.setTextColor(Color.parseColor("#F5D06F"));
        tvStats.setTextSize(11);
        tvStats.setTypeface(null, Typeface.BOLD);
        tvStats.setPadding(0, dp(4), 0, 0);
        header.addView(tvStats);
        root.addView(header);

        LinearLayout presetRow = rowLayout(dp(8), dp(6));
        Button b9 = makeBtn("⚡ 9 START + RS. 0", "#1A2942", "#D4AF37", 11);
        b9.setOnClickListener(v -> { etDigits.setText("9"); etMinPrice.setText("0"); etMaxPrice.setText("0"); setPlace("Starting"); });
        Button b333 = makeBtn("⚡ 0333 + RS. 0", "#1A2942", "#D4AF37", 11);
        b333.setOnClickListener(v -> { etDigits.setText("0333"); etMinPrice.setText("0"); etMaxPrice.setText("0"); setPlace("Starting"); });
        presetRow.addView(b9);
        presetRow.addView(b333);
        root.addView(presetRow);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(box("#0F1D33", "#334155", 12));
        card.setPadding(dp(10), dp(10), dp(10), dp(10));

        etDigits = makeInput("Digits (e.g. 9, 0333, 786 ya khaali)", "", InputType.TYPE_CLASS_TEXT, Color.WHITE);
        card.addView(etDigits);

        LinearLayout placeRow = rowLayout(dp(8), dp(8));
        btnStart = makeBtn("Starting", "#FF6B00", "#FF6B00", 12);
        btnAnywhere = makeBtn("Anywhere", "#162844", "#334155", 12);
        btnEnd = makeBtn("Ending", "#162844", "#334155", 12);
        btnStart.setOnClickListener(v -> setPlace("Starting"));
        btnAnywhere.setOnClickListener(v -> setPlace("Anywhere"));
        btnEnd.setOnClickListener(v -> setPlace("Ending"));
        placeRow.addView(btnStart);
        placeRow.addView(btnAnywhere);
        placeRow.addView(btnEnd);
        card.addView(placeRow);

        LinearLayout priceRow = rowLayout(0, dp(8));
        etMinPrice = makeInput("Min (0)", "0", InputType.TYPE_CLASS_NUMBER, Color.parseColor("#4ADE80"));
        etMaxPrice = makeInput("Max (1000)", "1000", InputType.TYPE_CLASS_NUMBER, Color.parseColor("#F5D06F"));
        LinearLayout.LayoutParams pLp1 = new LinearLayout.LayoutParams(0, -2, 1f); pLp1.setMargins(0, 0, dp(4), 0);
        LinearLayout.LayoutParams pLp2 = new LinearLayout.LayoutParams(0, -2, 1f); pLp2.setMargins(dp(4), 0, 0, 0);
        etMinPrice.setLayoutParams(pLp1);
        etMaxPrice.setLayoutParams(pLp2);
        priceRow.addView(etMinPrice);
        priceRow.addView(etMaxPrice);
        card.addView(priceRow);

        LinearLayout actRow = rowLayout(0, 0);
        btnHunt = makeBtn("▶ START AUTO HUNT", "#16A34A", "#4ADE80", 13);
        btnHunt.setLayoutParams(new LinearLayout.LayoutParams(0, dp(42), 1.5f));
        btnHunt.setOnClickListener(v -> toggleHunt());

        btnToggleWeb = makeBtn("LIVE SITE", "#1E3A5F", "#38BDF8", 11);
        LinearLayout.LayoutParams wLp = new LinearLayout.LayoutParams(0, dp(42), 0.8f); wLp.setMargins(dp(6), 0, 0, 0);
        btnToggleWeb.setLayoutParams(wLp);
        btnToggleWeb.setOnClickListener(v -> {
            isWebVisible = !isWebVisible;
            webView.setVisibility(isWebVisible ? View.VISIBLE : View.GONE);
            btnToggleWeb.setText(isWebVisible ? "HIDE SITE" : "LIVE SITE");
        });
        actRow.addView(btnHunt);
        actRow.addView(btnToggleWeb);
        card.addView(actRow);
        root.addView(card);

        webView = new WebView(this);
        WebSettings ws = webView.getSettings();
        ws.setJavaScriptEnabled(true);
        ws.setDomStorageEnabled(true);
        ws.setUserAgentString("Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 Chrome/120.0.0.0 Mobile Safari/537.36");
        webView.addJavascriptInterface(new Bridge(), "AndroidHunter");
        webView.setWebChromeClient(new WebChromeClient());
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView v, String u) {
                tvStatusBadge.setText("● CONNECTED");
                webView.evaluateJavascript("document.querySelectorAll('div,button,span,a').forEach(e=>{if(e.innerText&&e.innerText.trim().indexOf('New SIM Offer')===0)e.click();});", null);
            }
        });
        LinearLayout.LayoutParams webLp = new LinearLayout.LayoutParams(-1, dp(220)); webLp.setMargins(0, dp(8), 0, 0);
        webView.setLayoutParams(webLp);
        webView.setVisibility(View.GONE);
        root.addView(webView);

        ScrollView scroll = new ScrollView(this);
        LinearLayout.LayoutParams scLp = new LinearLayout.LayoutParams(-1, 0, 1f); scLp.setMargins(0, dp(8), 0, dp(6));
        scroll.setLayoutParams(scLp);
        listContainer = new LinearLayout(this);
        listContainer.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(listContainer);
        root.addView(scroll);

        LinearLayout botRow = rowLayout(0, 0);
        Button btnCopy = makeBtn("COPY ALL NUMBERS", "#FF7A1A", "#FDBA74", 13);
        btnCopy.setTextColor(Color.BLACK);
        btnCopy.setLayoutParams(new LinearLayout.LayoutParams(0, dp(42), 1.5f));
        btnCopy.setOnClickListener(v -> copyAll());

        Button btnClear = makeBtn("CLEAR", "#7F1D1D", "#EF4444", 12);
        LinearLayout.LayoutParams clLp = new LinearLayout.LayoutParams(0, dp(42), 0.6f); clLp.setMargins(dp(6), 0, 0, 0);
        btnClear.setLayoutParams(clLp);
        btnClear.setOnClickListener(v -> { savedNumbers.clear(); savedPrices.clear(); seenSet.clear(); totalScanned = 0; refreshUI(); });
        botRow.addView(btnCopy);
        botRow.addView(btnClear);
        root.addView(botRow);

        setContentView(root);
        webView.loadUrl("https://www.ufone.com/BMN/");
    }

    private void setPlace(String m) {
        placementMode = m;
        btnStart.setBackground(box(m.equals("Starting") ? "#FF6B00" : "#162844", "#FF6B00", 8));
        btnAnywhere.setBackground(box(m.equals("Anywhere") ? "#FF6B00" : "#162844", "#FF6B00", 8));
        btnEnd.setBackground(box(m.equals("Ending") ? "#FF6B00" : "#162844", "#FF6B00", 8));
    }

    private void toggleHunt() {
        isHunting = !isHunting;
        if (isHunting) {
            btnHunt.setText("⏹ STOP HUNTING");
            btnHunt.setBackground(box("#DC2626", "#FCA5A5", 10));
            tvStatusBadge.setText("● HUNTING");
            handler.post(huntLoop);
        } else {
            btnHunt.setText("▶ START AUTO HUNT");
            btnHunt.setBackground(box("#16A34A", "#4ADE80", 10));
            tvStatusBadge.setText("● PAUSED");
            handler.removeCallbacks(huntLoop);
        }
    }

    private void runScraperJS() {
        String d = etDigits.getText().toString().trim().replace("'", "");
        String js = "(function(){document.querySelectorAll('div,button,span,a,label').forEach(e=>{var t=(e.innerText||'').trim();if(t.indexOf('New SIM Offer')===0||t==='" + placementMode + "')e.click();});"
                + "document.querySelectorAll('input').forEach(i=>{var p=(i.placeholder||'').toLowerCase();if(p.indexOf('digit')!==-1||p.indexOf('enter')!==-1){i.value='" + d + "';i.dispatchEvent(new Event('input',{bubbles:true}));}});"
                + "var ok=false;document.querySelectorAll('button,a,span,div').forEach(b=>{if((b.innerText||'').trim()==='Search'){b.click();ok=true;}});"
                + "if(!ok)document.querySelectorAll('button,a,span,div').forEach(b=>{if((b.innerText||'').indexOf('Refresh')!==-1)b.click();});"
                + "setTimeout(function(){var res=[],lines=(document.body.innerText||'').split('\\n');for(var m=0;m!=lines.length;m++){var x=lines[m].match(/033\\d{8}/);if(x){var c=lines[m]+' '+(lines[m+1]||'')+' '+(lines[m+2]||'');var pm=c.match(/You Pay\\s*:\\s*([0-9,]+)/i);res.push({number:x[0],price:pm?parseInt(pm[1].replace(/,/g,''),10):0});}}AndroidHunter.onData(JSON.stringify(res));},2800);})();";
        webView.evaluateJavascript(js, null);
    }

    private class Bridge {
        @JavascriptInterface
        public void onData(String json) {
            handler.post(() -> {
                try {
                    int minP = parseInt(etMinPrice.getText().toString(), 0);
                    int maxP = parseInt(etMaxPrice.getText().toString(), 1000);
                    String d = etDigits.getText().toString().trim();
                    JSONArray arr = new JSONArray(json);
                    for (int i = 0; i != arr.length(); i++) {
                        JSONObject o = arr.getJSONObject(i);
                        String num = o.getString("number");
                        int pr = o.getInt("price");
                        totalScanned++;
                        if (pr >= minP && pr <= maxP && matchPlace(num, d, placementMode) && !seenSet.contains(num)) {
                            seenSet.add(num);
                            savedNumbers.add(num);
                            savedPrices.add(pr);
                        }
                    }
                    refreshUI();
                } catch (Exception ignored) {}
            });
        }
    }

    private boolean matchPlace(String num, String d, String m) {
        if (d.isEmpty()) return true;
        if ("Starting".equals(m)) return num.startsWith(d) || (num.length() > 4 && num.substring(4).startsWith(d));
        if ("Ending".equals(m)) return num.endsWith(d);
        return num.contains(d);
    }

    private void refreshUI() {
        tvStats.setText("New SIM Offer Locked  •  Scanned: " + totalScanned + "  |  Saved: " + savedNumbers.size());
        listContainer.removeAllViews();
        for (int i = savedNumbers.size() - 1; i >= 0; i--) {
            final String num = String.valueOf(savedNumbers.get(i));
            LinearLayout r = new LinearLayout(this);
            r.setOrientation(LinearLayout.HORIZONTAL);
            r.setGravity(Gravity.CENTER_VERTICAL);
            r.setBackground(box("#13233D", "#334155", 8));
            r.setPadding(dp(10), dp(8), dp(10), dp(8));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2); lp.setMargins(0, 0, 0, dp(5));
            r.setLayoutParams(lp);

            TextView t1 = new TextView(this);
            t1.setText((i + 1) + ".  " + num);
            t1.setTextColor(Color.WHITE);
            t1.setTextSize(15);
            t1.setTypeface(null, Typeface.BOLD);
            t1.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1f));

            TextView t2 = new TextView(this);
            t2.setText("You Pay: Rs. " + savedPrices.get(i));
            t2.setTextColor(Color.parseColor("#4ADE80"));
            t2.setTextSize(11);
            t2.setTypeface(null, Typeface.BOLD);
            t2.setBackground(box("#064E3B", "#10B981", 12));
            t2.setPadding(dp(8), dp(3), dp(8), dp(3));

            r.addView(t1); r.addView(t2);
            r.setOnClickListener(v -> copyText(num, "Copied: " + num));
            listContainer.addView(r);
        }
    }

    private void copyAll() {
        if (savedNumbers.isEmpty()) { Toast.makeText(this, "Abhi koi number nahi hai", Toast.LENGTH_SHORT).show(); return; }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i != savedNumbers.size(); i++) sb.append(savedNumbers.get(i)).append(" (Rs. ").append(savedPrices.get(i)).append(")\n");
        copyText(sb.toString(), savedNumbers.size() + " Numbers Copied!");
    }

    private void copyText(String txt, String msg) {
        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null) { cm.setPrimaryClip(ClipData.newPlainText("Ufone", txt)); Toast.makeText(this, msg, Toast.LENGTH_SHORT).show(); }
    }

    private LinearLayout rowLayout(int top, int bot) {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2); lp.setMargins(0, top, 0, bot);
        l.setLayoutParams(lp);
        return l;
    }

    private EditText makeInput(String hint, String val, int type, int col) {
        EditText e = new EditText(this);
        e.setHint(hint); e.setText(val); e.setInputType(type);
        e.setHintTextColor(Color.parseColor("#94A3B8")); e.setTextColor(col); e.setTextSize(13);
        e.setBackground(box("#162844", "#475569", 8)); e.setPadding(dp(10), dp(8), dp(10), dp(8));
        return e;
    }

    private Button makeBtn(String txt, String fill, String stroke, int sz) {
        Button b = new Button(this);
        b.setText(txt); b.setTextColor(Color.WHITE); b.setTextSize(sz); b.setTypeface(null, Typeface.BOLD);
        b.setBackground(box(fill, stroke, 8));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(38), 1f); lp.setMargins(dp(2), 0, dp(2), 0);
        b.setLayoutParams(lp);
        return b;
    }

    private GradientDrawable box(String fill, String stroke, int r) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(Color.parseColor(fill)); g.setStroke(dp(1), Color.parseColor(stroke)); g.setCornerRadius(dp(r));
        return g;
    }

    private int parseInt(String s, int def) { try { return Integer.parseInt(s.trim()); } catch (Exception e) { return def; } }
    private int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density); }

    @Override
    protected void onDestroy() { handler.removeCallbacks(huntLoop); super.onDestroy(); }
}
