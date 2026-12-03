package com.arpro.artrafficsigns;

import android.animation.ObjectAnimator;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.arpro.artrafficsigns.model.TrafficSign;
import com.arpro.artrafficsigns.model.TrafficSignsDataset;
import com.arpro.artrafficsigns.util.ScorePrefs;
import com.arpro.artrafficsigns.view.TrafficSignCanvasView;
import com.google.android.material.appbar.MaterialToolbar;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Module 3: 10-question Gamified Traffic Sign Quiz with drawn signs,
 * animated progress bar, streak tracker, instant color feedback, and result screen.
 */
public class QuizActivity extends AppCompatActivity {

    private static final int TOTAL_QUESTIONS = 10;

    private View quizActiveContainer;
    private View quizResultContainer;

    private TextView tvQuestionCount;
    private TextView tvStreakCount;
    private ProgressBar progressQuiz;
    private TrafficSignCanvasView quizSignCanvas;
    private final Button[] optionButtons = new Button[4];
    private TextView tvQuizFeedback;
    private Button btnNextQuestion;

    private TextView tvFinalHeadline;
    private TextView tvFinalScore;
    private TextView tvFinalStreak;

    private ScorePrefs scorePrefs;
    private final Random random = new Random();

    private final List<TrafficSign> questionDeck = new ArrayList<>();
    private final List<TrafficSign> currentOptions = new ArrayList<>();
    private TrafficSign currentTarget;

    private int currentIndex = 0;
    private int score = 0;
    private int streak = 0;
    private int maxStreak = 0;
    private boolean answered = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz);

        scorePrefs = new ScorePrefs(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        quizActiveContainer = findViewById(R.id.quizActiveContainer);
        quizResultContainer = findViewById(R.id.quizResultContainer);

        tvQuestionCount = findViewById(R.id.tvQuestionCount);
        tvStreakCount = findViewById(R.id.tvStreakCount);
        progressQuiz = findViewById(R.id.progressQuiz);
        quizSignCanvas = findViewById(R.id.quizSignCanvas);
        tvQuizFeedback = findViewById(R.id.tvQuizFeedback);
        btnNextQuestion = findViewById(R.id.btnNextQuestion);

        tvFinalHeadline = findViewById(R.id.tvFinalHeadline);
        tvFinalScore = findViewById(R.id.tvFinalScore);
        tvFinalStreak = findViewById(R.id.tvFinalStreak);

        optionButtons[0] = findViewById(R.id.btnOpt0);
        optionButtons[1] = findViewById(R.id.btnOpt1);
        optionButtons[2] = findViewById(R.id.btnOpt2);
        optionButtons[3] = findViewById(R.id.btnOpt3);

        for (int i = 0; i < 4; i++) {
            final int idx = i;
            optionButtons[i].setOnClickListener(v -> onOptionSelected(idx));
        }

        btnNextQuestion.setOnClickListener(v -> {
            currentIndex++;
            if (currentIndex >= TOTAL_QUESTIONS) {
                showFinalResults();
            } else {
                loadQuestion();
            }
        });

        findViewById(R.id.btnPlayAgain).setOnClickListener(v -> startNewQuiz());
        findViewById(R.id.btnBackHome).setOnClickListener(v -> finish());

        startNewQuiz();
    }

    private void startNewQuiz() {
        currentIndex = 0;
        score = 0;
        streak = 0;
        maxStreak = 0;

        List<TrafficSign> all = new ArrayList<>(TrafficSignsDataset.getAllSigns());
        Collections.shuffle(all, random);
        questionDeck.clear();
        questionDeck.addAll(all.subList(0, Math.min(TOTAL_QUESTIONS, all.size())));

        quizResultContainer.setVisibility(View.GONE);
        quizActiveContainer.setVisibility(View.VISIBLE);
        loadQuestion();
    }

    private void loadQuestion() {
        answered = false;
        currentTarget = questionDeck.get(currentIndex);

        tvQuestionCount.setText("Question " + (currentIndex + 1) + " / " + TOTAL_QUESTIONS);
        tvStreakCount.setText("Streak: " + streak + " 🔥");

        int targetProgress = ((currentIndex + 1) * 100) / TOTAL_QUESTIONS;
        ObjectAnimator.ofInt(progressQuiz, "progress", progressQuiz.getProgress(), targetProgress)
                .setDuration(260)
                .start();

        quizSignCanvas.setShowPoleAndShadow(false);
        quizSignCanvas.setSign(currentTarget);

        List<TrafficSign> distractors = new ArrayList<>(TrafficSignsDataset.getAllSigns());
        distractors.remove(currentTarget);
        Collections.shuffle(distractors, random);

        currentOptions.clear();
        currentOptions.add(currentTarget);
        currentOptions.addAll(distractors.subList(0, 3));
        Collections.shuffle(currentOptions, random);

        for (int i = 0; i < 4; i++) {
            Button btn = optionButtons[i];
            btn.setText(currentOptions.get(i).getName());
            btn.setBackgroundTintList(ColorStateList.valueOf(Color.WHITE));
            btn.setTextColor(0xFF0F172A);
            btn.setEnabled(true);
        }

        tvQuizFeedback.setVisibility(View.GONE);
        btnNextQuestion.setVisibility(View.GONE);
    }

    private void onOptionSelected(int idx) {
        if (answered) return;
        answered = true;

        TrafficSign chosen = currentOptions.get(idx);
        boolean correct = chosen.getId().equals(currentTarget.getId());

        if (correct) {
            score++;
            streak++;
            maxStreak = Math.max(maxStreak, streak);
            tvQuizFeedback.setText("✓ Correct! " + currentTarget.getRule());
            tvQuizFeedback.setTextColor(0xFF059669);
        } else {
            streak = 0;
            tvQuizFeedback.setText("✗ Incorrect! That sign is " + currentTarget.getName() + ".");
            tvQuizFeedback.setTextColor(0xFFDC2626);
        }

        tvStreakCount.setText("Streak: " + streak + " 🔥");

        for (int i = 0; i < 4; i++) {
            Button btn = optionButtons[i];
            boolean isTarget = currentOptions.get(i).getId().equals(currentTarget.getId());
            if (isTarget) {
                btn.setBackgroundTintList(ColorStateList.valueOf(0xFF10B981));
                btn.setTextColor(Color.WHITE);
            } else if (i == idx) {
                btn.setBackgroundTintList(ColorStateList.valueOf(0xFFEF4444));
                btn.setTextColor(Color.WHITE);
            }
        }

        tvQuizFeedback.setVisibility(View.VISIBLE);
        btnNextQuestion.setText(currentIndex == TOTAL_QUESTIONS - 1 ? "See Final Score 🏆" : "Next Question →");
        btnNextQuestion.setVisibility(View.VISIBLE);
    }

    private void showFinalResults() {
        scorePrefs.saveQuizResult(score, maxStreak);

        int pct = (score * 100) / TOTAL_QUESTIONS;
        tvFinalHeadline.setText(pct >= 80 ? "Road Safety Champion!" : pct >= 50 ? "Great Effort!" : "Keep Practicing!");
        tvFinalScore.setText(score + " / " + TOTAL_QUESTIONS + " (" + pct + "%)");
        tvFinalStreak.setText("Best Streak This Round: " + maxStreak + " 🔥");

        quizActiveContainer.setVisibility(View.GONE);
        quizResultContainer.setVisibility(View.VISIBLE);
    }
}
