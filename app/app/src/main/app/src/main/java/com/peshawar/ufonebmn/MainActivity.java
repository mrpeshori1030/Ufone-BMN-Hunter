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

        LinearLayout actionRow = new LinearLayout(this);
        actionRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams acLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        acLp.setMargins(0, dp(8), 0,
