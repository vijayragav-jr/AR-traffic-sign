package com.arpro.artrafficsigns;

import android.Manifest;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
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
import com.arpro.artrafficsigns.view.ArRoadTrackView;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.common.util.concurrent.ListenableFuture;

import java.util.Arrays;
import java.util.List;

/**
 * AR Feature 2: Interactive AR Road-Scenario Driving Simulator.
 * Projects a 3D-perspective asphalt road + animated car + Indian RTO signs over live CameraX
 * and coaches the driver in real time with glowing trajectories, XP, and TextToSpeech.
 */
public class ArScenarioActivity extends AppCompatActivity {

    private static class DrivingScenario {
        final String title;
        final String signLabel;
        final String signShape;
        final int borderColor;
        final int fillColor;
        final String expectedAction; // BRAKE, SLOW, HORN, LEFT, RIGHT, MAINTAIN
        final String successCoaching;
        final String failCoaching;

        DrivingScenario(String title, String signLabel, String signShape,
                        int borderColor, int fillColor, String expectedAction,
                        String successCoaching, String failCoaching) {
            this.title = title;
            this.signLabel = signLabel;
            this.signShape = signShape;
            this.borderColor = borderColor;
            this.fillColor = fillColor;
            this.expectedAction = expectedAction;
            this.successCoaching = successCoaching;
            this.failCoaching = failCoaching;
        }
    }

    private final List<DrivingScenario> scenarios = Arrays.asList(
            new DrivingScenario(
                    "Uncontrolled Intersection: STOP Sign",
                    "STOP", "OCTAGON", 0xFFDC2626, 0xFFDC2626, "BRAKE",
                    "Excellent! Full Brake brings your vehicle to a complete halt before the stop line.",
                    "Danger! A red octagonal STOP sign requires Full Brake before entering the junction."
            ),
            new DrivingScenario(
                    "School Zone Ahead — Children Crossing",
                    "SCHOOL", "TRIANGLE", 0xFFDC2626, Color.WHITE, "SLOW",
                    "Safe driving! Slowing down below 25 km/h protects children near school gates.",
                    "Unsafe! In a School Ahead zone, you must Slow Down and avoid honking."
            ),
            new DrivingScenario(
                    "Sharp Right Hairpin Bend Ahead",
                    "CURVE R", "TRIANGLE", 0xFFDC2626, Color.WHITE, "RIGHT",
                    "Great control! Steering carefully into the right curve keeps your vehicle safely in lane.",
                    "Watch out! Prepare to steer Right smoothly and never overtake on a blind bend."
            ),
            new DrivingScenario(
                    "Zebra Pedestrian Crossing Ahead",
                    "ZEBRA", "TRIANGLE", 0xFFDC2626, Color.WHITE, "BRAKE",
                    "Well done! Pedestrians have first right-of-way; applying Full Brake keeps them safe.",
                    "Hazard! Always apply Full Brake to yield when pedestrians are at a zebra crossing."
            ),
            new DrivingScenario(
                    "Urban Zone: Speed Limit 40 km/h",
                    "40", "CIRCLE", 0xFFDC2626, Color.WHITE, "SLOW",
                    "Spot on! Slowing down to 40 km/h keeps you compliant with Section 112 MV Act.",
                    "Overspeeding risk! You must Slow Down to stay within the 40 km/h speed limit."
            ),
            new DrivingScenario(
                    "No Overtaking — Narrow Two-Lane Stretch",
                    "NO PASS", "CIRCLE", 0xFFDC2626, Color.WHITE, "MAINTAIN",
                    "Smart choice! Maintaining steady speed in your lane avoids dangerous head-on collisions.",
                    "Keep lane discipline! Under No Overtaking, Maintain Speed steadily behind traffic."
            )
    );

    private PreviewView previewView;
    private ArRoadTrackView arRoadTrackView;
    private TextView tvScenarioNumber;
    private TextView tvSimXp;
    private TextView tvScenarioTitle;
    private LinearLayout coachingBanner;
    private TextView tvCoachingStatus;
    private TextView tvCoachingAdvice;

    private TtsHelper ttsHelper;
    private ScorePrefs scorePrefs;
    private int currentIndex = 0;
    private boolean scenarioAnswered = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ar_scenario);

        ttsHelper = new TtsHelper(this);
        scorePrefs = new ScorePrefs(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        previewView = findViewById(R.id.previewView);
        arRoadTrackView = findViewById(R.id.arRoadTrackView);
        tvScenarioNumber = findViewById(R.id.tvScenarioNumber);
        tvSimXp = findViewById(R.id.tvSimXp);
        tvScenarioTitle = findViewById(R.id.tvScenarioTitle);
        coachingBanner = findViewById(R.id.coachingBanner);
        tvCoachingStatus = findViewById(R.id.tvCoachingStatus);
        tvCoachingAdvice = findViewById(R.id.tvCoachingAdvice);

        findViewById(R.id.btnFullBrake).setOnClickListener(v -> handleAction("BRAKE"));
        findViewById(R.id.btnSlowDown).setOnClickListener(v -> handleAction("SLOW"));
        findViewById(R.id.btnSoundHorn).setOnClickListener(v -> handleAction("HORN"));
        findViewById(R.id.btnTurnLeft).setOnClickListener(v -> handleAction("LEFT"));
        findViewById(R.id.btnTurnRight).setOnClickListener(v -> handleAction("RIGHT"));
        findViewById(R.id.btnMaintainSpeed).setOnClickListener(v -> handleAction("MAINTAIN"));

        findViewById(R.id.btnNextScenario).setOnClickListener(v -> {
            currentIndex = (currentIndex + 1) % scenarios.size();
            loadScenario();
        });

        startCameraSafely();
        loadScenario();
    }

    private void loadScenario() {
        scenarioAnswered = false;
        coachingBanner.setVisibility(View.GONE);
        DrivingScenario s = scenarios.get(currentIndex);

        tvScenarioNumber.setText("SCENARIO " + (currentIndex + 1) + " / " + scenarios.size());
        tvSimXp.setText("XP: " + scorePrefs.getSimulatorXp() + " ⚡");
        tvScenarioTitle.setText(s.title);
        arRoadTrackView.configureScenarioSign(s.signLabel, s.signShape, s.borderColor, s.fillColor);
    }

    private void handleAction(String actionTag) {
        if (scenarioAnswered) return;
        scenarioAnswered = true;

        DrivingScenario s = scenarios.get(currentIndex);
        boolean correct = s.expectedAction.equals(actionTag);

        if (correct) {
            scorePrefs.addSimulatorXp(100);
            tvSimXp.setText("XP: " + scorePrefs.getSimulatorXp() + " ⚡");
            arRoadTrackView.showActionFeedback(ArRoadTrackView.FeedbackState.SAFE_GREEN, actionTag);
            tvCoachingStatus.setText("✓ SAFE MANEUVER (+100 XP)");
            tvCoachingStatus.setTextColor(0xFF34D399);
            tvCoachingAdvice.setText(s.successCoaching);
            ttsHelper.speak(s.successCoaching);
        } else {
            arRoadTrackView.showActionFeedback(ArRoadTrackView.FeedbackState.HAZARD_RED, actionTag);
            tvCoachingStatus.setText("⚠ HAZARD DETECTED — TRY PROPER RTO ACTION");
            tvCoachingStatus.setTextColor(0xFFF87171);
            tvCoachingAdvice.setText(s.failCoaching);
            ttsHelper.speak(s.failCoaching);
        }
        coachingBanner.setVisibility(View.VISIBLE);
    }

    private void startCameraSafely() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            previewView.setVisibility(View.GONE);
            arRoadTrackView.setCameraFallbackBackdrop(true);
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
                    arRoadTrackView.setCameraFallbackBackdrop(false);
                } catch (Throwable t) {
                    previewView.setVisibility(View.GONE);
                    arRoadTrackView.setCameraFallbackBackdrop(true);
                }
            }, ContextCompat.getMainExecutor(this));
        } catch (Throwable t) {
            previewView.setVisibility(View.GONE);
            arRoadTrackView.setCameraFallbackBackdrop(true);
        }
    }

    @Override
    protected void onDestroy() {
        ttsHelper.shutdown();
        super.onDestroy();
    }
}
