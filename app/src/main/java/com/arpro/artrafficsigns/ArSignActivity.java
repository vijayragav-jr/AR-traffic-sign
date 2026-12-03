package com.arpro.artrafficsigns;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.pm.PackageManager;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;
import android.view.animation.OvershootInterpolator;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.arpro.artrafficsigns.model.TrafficSign;
import com.arpro.artrafficsigns.model.TrafficSignsDataset;
import com.arpro.artrafficsigns.util.ScorePrefs;
import com.arpro.artrafficsigns.util.TtsHelper;
import com.arpro.artrafficsigns.view.ArGridOverlayView;
import com.arpro.artrafficsigns.view.TrafficSignCanvasView;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.common.util.concurrent.ListenableFuture;

/**
 * Module 1: 100% crash-proof Live Camera AR Sign Placer using CameraX PreviewView +
 * pure Java Canvas overlays (drag, pinch / +/- resize, 3D tilt, and TTS).
 */
public class ArSignActivity extends AppCompatActivity {

    private PreviewView previewView;
    private ArGridOverlayView arGridOverlay;
    private FrameLayout arCanvasLayer;
    private TextView tvArHint;

    private LinearLayout transformControls;
    private SeekBar seekTilt3D;

    private LinearLayout floatingInfoCard;
    private TrafficSignCanvasView infoSignIcon;
    private TextView tvInfoBadge;
    private TextView tvInfoTitle;
    private TextView tvInfoRule;
    private TextView tvInfoFine;

    private TtsHelper ttsHelper;
    private ScorePrefs scorePrefs;

    private TrafficSign selectedCarouselSign;
    private TrafficSignCanvasView activePlacedSign;

    @SuppressLint("ClickableViewAccessibility")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ar_sign);

        ttsHelper = new TtsHelper(this);
        scorePrefs = new ScorePrefs(this);
        selectedCarouselSign = TrafficSignsDataset.getAllSigns().get(0);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        previewView = findViewById(R.id.previewView);
        arGridOverlay = findViewById(R.id.arGridOverlay);
        arCanvasLayer = findViewById(R.id.arCanvasLayer);
        tvArHint = findViewById(R.id.tvArHint);

        transformControls = findViewById(R.id.transformControls);
        seekTilt3D = findViewById(R.id.seekTilt3D);

        floatingInfoCard = findViewById(R.id.floatingInfoCard);
        infoSignIcon = findViewById(R.id.infoSignIcon);
        tvInfoBadge = findViewById(R.id.tvInfoBadge);
        tvInfoTitle = findViewById(R.id.tvInfoTitle);
        tvInfoRule = findViewById(R.id.tvInfoRule);
        tvInfoFine = findViewById(R.id.tvInfoFine);

        setupCarousel();
        setupControls();
        setupCanvasTapToPlace();
        startCameraOrFallback();
    }

    private void setupCarousel() {
        RecyclerView rv = findViewById(R.id.rvSignCarousel);
        rv.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        rv.setAdapter(new ArSignCarouselAdapter(
                TrafficSignsDataset.getAllSigns(),
                selectedCarouselSign.getId(),
                sign -> selectedCarouselSign = sign
        ));
    }

    private void setupControls() {
        findViewById(R.id.btnClearSigns).setOnClickListener(v -> {
            arCanvasLayer.removeAllViews();
            activePlacedSign = null;
            transformControls.setVisibility(View.GONE);
            floatingInfoCard.setVisibility(View.GONE);
            tvArHint.setText("Tap anywhere on camera to place sign");
        });

        findViewById(R.id.btnZoomIn).setOnClickListener(v -> resizeActiveSign(1.18f));
        findViewById(R.id.btnZoomOut).setOnClickListener(v -> resizeActiveSign(0.84f));

        seekTilt3D.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (activePlacedSign != null) {
                    activePlacedSign.setRotationY(progress - 55f);
                }
            }

            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        findViewById(R.id.btnListenRule).setOnClickListener(v -> {
            if (activePlacedSign != null && activePlacedSign.getSign() != null) {
                ttsHelper.speak(activePlacedSign.getSign().getSpeechText());
            }
        });

        findViewById(R.id.btnCloseCard).setOnClickListener(v ->
                floatingInfoCard.setVisibility(View.GONE));
    }

    private void resizeActiveSign(float factor) {
        if (activePlacedSign == null) return;
        float next = Math.max(0.45f, Math.min(2.6f, activePlacedSign.getScaleX() * factor));
        activePlacedSign.animate().scaleX(next).scaleY(next).setDuration(120).start();
    }

    @SuppressLint("ClickableViewAccessibility")
    private void setupCanvasTapToPlace() {
        arCanvasLayer.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_UP) {
                spawnSignAt(selectedCarouselSign, event.getX(), event.getY());
                return true;
            }
            return true;
        });
    }

    @SuppressLint("ClickableViewAccessibility")
    private void spawnSignAt(TrafficSign sign, float tapX, float tapY) {
        float density = getResources().getDisplayMetrics().density;
        int wPx = (int) (145 * density);
        int hPx = (int) (225 * density);

        TrafficSignCanvasView signView = new TrafficSignCanvasView(this);
        signView.setShowPoleAndShadow(true);
        signView.setSign(sign);
        signView.setCameraDistance(8000f * density);

        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(wPx, hPx);
        signView.setLayoutParams(params);
        signView.setX(tapX - wPx / 2f);
        signView.setY(tapY - hPx * 0.85f);

        // Smooth pop-in animation
        signView.setScaleX(0.15f);
        signView.setScaleY(0.15f);
        signView.setAlpha(0f);
        arCanvasLayer.addView(signView);
        signView.animate()
                .scaleX(1f)
                .scaleY(1f)
                .alpha(1f)
                .setDuration(280)
                .setInterpolator(new OvershootInterpolator(1.2f))
                .start();

        // Drag + Pinch-to-Scale + Select on each placed sign
        ScaleGestureDetector scaleDetector = new ScaleGestureDetector(this,
                new ScaleGestureDetector.SimpleOnScaleGestureListener() {
                    @Override
                    public boolean onScale(ScaleGestureDetector detector) {
                        float next = Math.max(0.45f, Math.min(2.6f,
                                signView.getScaleX() * detector.getScaleFactor()));
                        signView.setScaleX(next);
                        signView.setScaleY(next);
                        return true;
                    }
                });

        final float[] dX = {0f};
        final float[] dY = {0f};

        signView.setOnTouchListener((view, event) -> {
            scaleDetector.onTouchEvent(event);
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    selectPlacedSign(signView);
                    dX[0] = view.getX() - event.getRawX();
                    dY[0] = view.getY() - event.getRawY();
                    return true;
                case MotionEvent.ACTION_MOVE:
                    if (event.getPointerCount() == 1 && !scaleDetector.isInProgress()) {
                        view.setX(event.getRawX() + dX[0]);
                        view.setY(event.getRawY() + dY[0]);
                    }
                    return true;
                default:
                    return true;
            }
        });

        scorePrefs.incrementPlacedCount();
        selectPlacedSign(signView);
    }

    private void selectPlacedSign(TrafficSignCanvasView signView) {
        activePlacedSign = signView;
        TrafficSign sign = signView.getSign();
        if (sign == null) return;

        transformControls.setVisibility(View.VISIBLE);
        seekTilt3D.setProgress(Math.round(signView.getRotationY() + 55f));
        tvArHint.setText("Drag sign • Pinch or +/- to resize • Tilt in 3D");

        infoSignIcon.setShowPoleAndShadow(false);
        infoSignIcon.setSign(sign);

        tvInfoBadge.setText(sign.getCategory().getFormattedBadge(sign.getCode()));
        GradientDrawable badgeBg = new GradientDrawable();
        badgeBg.setColor(sign.getCategory().getBadgeColor());
        badgeBg.setCornerRadius(24f);
        tvInfoBadge.setBackground(badgeBg);
        tvInfoBadge.setPadding(16, 4, 16, 4);

        tvInfoTitle.setText(sign.getName());
        tvInfoRule.setText("Rule: " + sign.getRule());
        tvInfoFine.setText("Fine: " + sign.getFine());
        floatingInfoCard.setVisibility(View.VISIBLE);
    }

    private void startCameraOrFallback() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            enableSimulatedRoad("Simulated Road Mode (Camera permission not granted)");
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
                    arGridOverlay.setSimulatedRoadMode(false);
                } catch (Throwable t) {
                    enableSimulatedRoad("Simulated Road Mode (Camera unavailable)");
                }
            }, ContextCompat.getMainExecutor(this));
        } catch (Throwable t) {
            enableSimulatedRoad("Simulated Road Mode (Camera unavailable)");
        }
    }

    private void enableSimulatedRoad(String message) {
        runOnUiThread(() -> {
            previewView.setVisibility(View.GONE);
            arGridOverlay.setSimulatedRoadMode(true);
            tvArHint.setText(message + " • Tap road to place sign");
        });
    }

    @Override
    protected void onDestroy() {
        ttsHelper.shutdown();
        super.onDestroy();
    }
}
