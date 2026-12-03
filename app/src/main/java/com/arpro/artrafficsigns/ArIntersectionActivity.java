package com.arpro.artrafficsigns;

import android.Manifest;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.content.ContextCompat;

import com.arpro.artrafficsigns.util.ScorePrefs;
import com.arpro.artrafficsigns.util.TtsHelper;
import com.arpro.artrafficsigns.view.ArIntersectionView;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.common.util.concurrent.ListenableFuture;

import java.util.ArrayList;
import java.util.List;

/**
 * AR Feature 3: Spatial Multi-Object AR Intersection Architect & Safety Lab.
 * Lets users design a 4-way junction with RTO signs & road markings over live CameraX
 * and run an animated vehicle safety compliance inspection with TTS feedback.
 */
public class ArIntersectionActivity extends AppCompatActivity {

    private PreviewView previewView;
    private ArIntersectionView intersectionView;
    private LinearLayout inspectionResultCard;
    private TextView tvInspectionHeadline;
    private TextView tvInspectionDetails;

    private TtsHelper ttsHelper;
    private ScorePrefs scorePrefs;
    private final List<Button> paletteButtons = new ArrayList<>();
    private ArIntersectionView.ItemType selectedBrush = ArIntersectionView.ItemType.STOP;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ar_intersection);

        ttsHelper = new TtsHelper(this);
        scorePrefs = new ScorePrefs(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        previewView = findViewById(R.id.previewView);
        intersectionView = findViewById(R.id.arIntersectionView);
        inspectionResultCard = findViewById(R.id.inspectionResultCard);
        tvInspectionHeadline = findViewById(R.id.tvInspectionHeadline);
        tvInspectionDetails = findViewById(R.id.tvInspectionDetails);

        buildPaletteChips();

        findViewById(R.id.btnClearSandbox).setOnClickListener(v -> {
            intersectionView.clearAllItems();
            inspectionResultCard.setVisibility(View.GONE);
        });

        findViewById(R.id.btnRunInspection).setOnClickListener(v -> {
            ArIntersectionView.InspectionReport report = intersectionView.runSafetyInspection();
            if (report.compliant) {
                scorePrefs.addSimulatorXp(150);
                tvInspectionHeadline.setTextColor(0xFF34D399);
            } else {
                tvInspectionHeadline.setTextColor(0xFFFBBF24);
            }
            tvInspectionHeadline.setText(report.headline);
            tvInspectionDetails.setText(report.explanation);
            inspectionResultCard.setVisibility(View.VISIBLE);
            ttsHelper.speak(report.explanation);
        });

        startCameraSafely();
    }

    private void buildPaletteChips() {
        LinearLayout container = findViewById(R.id.paletteContainer);
        container.removeAllViews();
        paletteButtons.clear();

        for (ArIntersectionView.ItemType type : ArIntersectionView.ItemType.values()) {
            Button btn = new Button(this);
            btn.setText(type.shortLabel);
            btn.setTextSize(11.5f);
            btn.setAllCaps(false);
            btn.setPadding(24, 8, 24, 8);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, 96);
            lp.setMarginEnd(14);
            btn.setLayoutParams(lp);
            btn.setOnClickListener(v -> {
                selectedBrush = type;
                intersectionView.setActiveBrush(type);
                refreshPaletteStyles();
            });
            paletteButtons.add(btn);
            container.addView(btn);
        }
        refreshPaletteStyles();
    }

    private void refreshPaletteStyles() {
        ArIntersectionView.ItemType[] values = ArIntersectionView.ItemType.values();
        for (int i = 0; i < values.length; i++) {
            Button btn = paletteButtons.get(i);
            boolean active = values[i] == selectedBrush;
            GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius(24f);
            bg.setColor(active ? 0xFF7C3AED : 0xFF1E293B);
            bg.setStroke(active ? 4 : 2, active ? 0xFFC084FC : 0x33FFFFFF);
            btn.setBackground(bg);
            btn.setTextColor(Color.WHITE);
        }
    }

    private void startCameraSafely() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            previewView.setVisibility(View.GONE);
            intersectionView.setCameraFallback(true);
            return;
        }
        try {
            ListenableFuture<ProcessCameraProvider> future = ProcessCameraProvider.getInstance(this);
            future.addListener(() -> {
                try {
                    ProcessCameraProvider provider = future.get();
                    Preview preview = new Preview.Builder().build();
                    preview.setSurfaceProvider(previewView.getSurfaceProvider());
                    provider.unbindAll();
                    provider.bindToLifecycle(this, CameraSelector.DEFAULT_BACK_CAMERA, preview);
                    intersectionView.setCameraFallback(false);
                } catch (Throwable t) {
                    previewView.setVisibility(View.GONE);
                    intersectionView.setCameraFallback(true);
                }
            }, ContextCompat.getMainExecutor(this));
        } catch (Throwable t) {
            previewView.setVisibility(View.GONE);
            intersectionView.setCameraFallback(true);
        }
    }

    @Override
    protected void onDestroy() {
        ttsHelper.shutdown();
        super.onDestroy();
    }
}
