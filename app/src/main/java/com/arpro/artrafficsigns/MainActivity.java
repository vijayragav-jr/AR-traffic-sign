package com.arpro.artrafficsigns;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.arpro.artrafficsigns.model.TrafficSignsDataset;
import com.arpro.artrafficsigns.util.ScorePrefs;

/**
 * Home Dashboard with vibrant Material 3 cards, score/XP badge, daily traffic tip,
 * and clean CAMERA permission request before launching any live CameraX AR module.
 */
public class MainActivity extends AppCompatActivity {

    private ScorePrefs scorePrefs;
    private TextView tvScoreBadge;
    private TextView tvHomeStreak;
    private Class<?> pendingCameraActivity = ArSignActivity.class;

    private final ActivityResultLauncher<String> cameraPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                // Always opens cleanly — live CameraX if granted, simulated fallback if denied
                startActivity(new Intent(this, pendingCameraActivity));
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        scorePrefs = new ScorePrefs(this);
        tvScoreBadge = findViewById(R.id.tvScoreBadge);
        tvHomeStreak = findViewById(R.id.tvHomeStreak);

        TextView tvDailyTip = findViewById(R.id.tvDailyTip);
        tvDailyTip.setText(TrafficSignsDataset.getDailyTip());

        bindCardClick(findViewById(R.id.cardArPlacer), () ->
                launchCameraModule(ArSignActivity.class));
        bindCardClick(findViewById(R.id.cardArScenario), () ->
                launchCameraModule(ArScenarioActivity.class));
        bindCardClick(findViewById(R.id.cardArIntersection), () ->
                launchCameraModule(ArIntersectionActivity.class));
        bindCardClick(findViewById(R.id.cardEncyclopedia), () ->
                startActivity(new Intent(this, CatalogActivity.class)));
        bindCardClick(findViewById(R.id.cardQuiz), () ->
                startActivity(new Intent(this, QuizActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        int bestScore = scorePrefs.getBestScore();
        int bestStreak = scorePrefs.getBestStreak();
        int simXp = scorePrefs.getSimulatorXp();
        tvScoreBadge.setText("Quiz: " + bestScore + "/10 • " + simXp + " XP ⚡");
        tvHomeStreak.setText("10 VISUAL QUESTIONS • BEST STREAK: " + bestStreak + " 🔥");
    }

    private void launchCameraModule(Class<?> activityClass) {
        pendingCameraActivity = activityClass;
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            startActivity(new Intent(this, activityClass));
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    private void bindCardClick(View card, Runnable action) {
        card.setOnClickListener(v -> {
            v.animate().scaleX(0.96f).scaleY(0.96f).setDuration(80).withEndAction(() -> {
                v.animate().scaleX(1f).scaleY(1f).setDuration(80).start();
                action.run();
            }).start();
        });
    }
}
