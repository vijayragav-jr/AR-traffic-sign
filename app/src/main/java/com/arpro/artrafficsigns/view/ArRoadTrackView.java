package com.arpro.artrafficsigns.view;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.DashPathEffect;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.LinearInterpolator;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Pure-Java hardware-accelerated 3D-perspective AR Mini-Road Track overlay.
 * Projects a virtual asphalt lane, animated miniature car, roadside RTO sign,
 * glowing green safe-trajectory arrows, or flashing red hazard zones over CameraX.
 */
public class ArRoadTrackView extends View {

    public enum FeedbackState {
        NEUTRAL,
        SAFE_GREEN,
        HAZARD_RED
    }

    private boolean cameraFallbackBackdrop = false;
    private String signLabel = "STOP";
    private String signShape = "OCTAGON"; // OCTAGON, TRIANGLE, CIRCLE
    private int signBorderColor = 0xFFDC2626;
    private int signFillColor = 0xFFDC2626;

    private FeedbackState feedbackState = FeedbackState.NEUTRAL;
    private float carProgress = 0.08f; // 0 = bottom near user, 1 = past sign near horizon
    private float carSteerOffset = 0f; // -1 left, +1 right
    private boolean brakeLightsOn = false;
    private boolean hornWaveActive = false;
    private float dashPhase = 0f;

    private ValueAnimator roadLoopAnimator;

    private final Paint roadPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint edgeGlowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint centerLinePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint zonePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint arrowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    public ArRoadTrackView(Context context) {
        super(context);
        init();
    }

    public ArRoadTrackView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public ArRoadTrackView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        roadPaint.setColor(0xCC1E293B);
        roadPaint.setStyle(Paint.Style.FILL);

        edgeGlowPaint.setColor(0xFF38BDF8);
        edgeGlowPaint.setStyle(Paint.Style.STROKE);
        edgeGlowPaint.setStrokeWidth(7f);

        centerLinePaint.setColor(0xFFFBBF24);
        centerLinePaint.setStyle(Paint.Style.STROKE);
        centerLinePaint.setStrokeWidth(7f);

        zonePaint.setStyle(Paint.Style.FILL);

        arrowPaint.setStyle(Paint.Style.STROKE);
        arrowPaint.setStrokeWidth(9f);
        arrowPaint.setStrokeCap(Paint.Cap.ROUND);
        arrowPaint.setStrokeJoin(Paint.Join.ROUND);

        fillPaint.setStyle(Paint.Style.FILL);
        strokePaint.setStyle(Paint.Style.STROKE);
        strokePaint.setStrokeJoin(Paint.Join.ROUND);

        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setFakeBoldText(true);
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        startRoadAnimation();
    }

    @Override
    protected void onDetachedFromWindow() {
        stopRoadAnimation();
        super.onDetachedFromWindow();
    }

    private void startRoadAnimation() {
        if (roadLoopAnimator != null) roadLoopAnimator.cancel();
        roadLoopAnimator = ValueAnimator.ofFloat(0f, 1f);
        roadLoopAnimator.setDuration(1400);
        roadLoopAnimator.setRepeatCount(ValueAnimator.INFINITE);
        roadLoopAnimator.setInterpolator(new LinearInterpolator());
        roadLoopAnimator.addUpdateListener(anim -> {
            float v = (float) anim.getAnimatedValue();
            dashPhase = v * 90f;
            if (feedbackState == FeedbackState.NEUTRAL) {
                carProgress += 0.0045f;
                if (carProgress > 0.72f) carProgress = 0.08f;
            }
            invalidate();
        });
        roadLoopAnimator.start();
    }

    private void stopRoadAnimation() {
        if (roadLoopAnimator != null) {
            roadLoopAnimator.cancel();
            roadLoopAnimator = null;
        }
    }

    public void setCameraFallbackBackdrop(boolean enabled) {
        this.cameraFallbackBackdrop = enabled;
        invalidate();
    }

    public void configureScenarioSign(String label, String shape, int borderColor, int fillColor) {
        this.signLabel = label;
        this.signShape = shape;
        this.signBorderColor = borderColor;
        this.signFillColor = fillColor;
        resetCarState();
    }

    public void resetCarState() {
        this.feedbackState = FeedbackState.NEUTRAL;
        this.carProgress = 0.10f;
        this.carSteerOffset = 0f;
        this.brakeLightsOn = false;
        this.hornWaveActive = false;
        invalidate();
    }

    public void showActionFeedback(FeedbackState state, String actionTag) {
        this.feedbackState = state;
        this.brakeLightsOn = "BRAKE".equals(actionTag) || "SLOW".equals(actionTag);
        this.hornWaveActive = "HORN".equals(actionTag);
        if ("LEFT".equals(actionTag)) {
            this.carSteerOffset = -0.22f;
        } else if ("RIGHT".equals(actionTag)) {
            this.carSteerOffset = 0.22f;
        } else {
            this.carSteerOffset = 0f;
        }
        if (state == FeedbackState.SAFE_GREEN) {
            this.carProgress = brakeLightsOn ? 0.44f : 0.62f;
        } else if (state == FeedbackState.HAZARD_RED) {
            this.carProgress = 0.68f;
        }
        invalidate();
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        float h = getHeight();
        if (w <= 0 || h <= 0) return;

        float horizonY = h * 0.24f;
        float bottomY = h * 0.96f;

        if (cameraFallbackBackdrop) {
            Paint sky = new Paint();
            sky.setShader(new LinearGradient(0, 0, 0, horizonY, 0xFF0F172A, 0xFF1E3A8A, Shader.TileMode.CLAMP));
            canvas.drawRect(0, 0, w, horizonY, sky);
            Paint ground = new Paint();
            ground.setColor(0xFF064E3B);
            canvas.drawRect(0, horizonY, w, h, ground);
        }

        // 3D-perspective asphalt road polygon
        float topLeftX = w * 0.36f;
        float topRightX = w * 0.64f;
        float botLeftX = w * 0.06f;
        float botRightX = w * 0.94f;

        Path roadPath = new Path();
        roadPath.moveTo(topLeftX, horizonY);
        roadPath.lineTo(topRightX, horizonY);
        roadPath.lineTo(botRightX, bottomY);
        roadPath.lineTo(botLeftX, bottomY);
        roadPath.close();
        canvas.drawPath(roadPath, roadPaint);

        // Feedback zone glow over AR road
        if (feedbackState == FeedbackState.SAFE_GREEN) {
            zonePaint.setColor(0x4410B981);
            canvas.drawPath(roadPath, zonePaint);
            edgeGlowPaint.setColor(0xFF34D399);
        } else if (feedbackState == FeedbackState.HAZARD_RED) {
            zonePaint.setColor(0x55EF4444);
            canvas.drawPath(roadPath, zonePaint);
            edgeGlowPaint.setColor(0xFFF87171);
        } else {
            edgeGlowPaint.setColor(0xFF38BDF8);
        }

        // Glowing AR lane rails
        canvas.drawLine(topLeftX, horizonY, botLeftX, bottomY, edgeGlowPaint);
        canvas.drawLine(topRightX, horizonY, botRightX, bottomY, edgeGlowPaint);

        // Moving dashed center road divider
        centerLinePaint.setPathEffect(new DashPathEffect(new float[]{40f, 34f}, -dashPhase));
        canvas.drawLine(w / 2f, horizonY + 12f, w / 2f, bottomY, centerLinePaint);

        // Glowing trajectory arrows on AR road
        drawTrajectoryArrows(canvas, w, horizonY, bottomY);

        // 3D-shaded roadside RTO traffic sign on right shoulder
        drawRoadsideSign(canvas, w * 0.77f, horizonY + (bottomY - horizonY) * 0.34f, w * 0.16f);

        // Miniature 3D-angled car driving up the AR track
        drawMiniatureCar(canvas, w, horizonY, bottomY);
    }

    private void drawTrajectoryArrows(Canvas canvas, float w, float horizonY, float bottomY) {
        if (feedbackState == FeedbackState.SAFE_GREEN) {
            arrowPaint.setColor(0xFF34D399);
            for (int i = 0; i < 3; i++) {
                float t = 0.25f + i * 0.18f;
                float y = bottomY - (bottomY - horizonY) * t;
                float halfW = (1f - t * 0.55f) * 52f;
                float cx = w / 2f + carSteerOffset * w * t;
                Path chevron = new Path();
                chevron.moveTo(cx - halfW, y + 22f);
                chevron.lineTo(cx, y - 14f);
                chevron.lineTo(cx + halfW, y + 22f);
                canvas.drawPath(chevron, arrowPaint);
            }
        } else if (feedbackState == FeedbackState.HAZARD_RED) {
            arrowPaint.setColor(0xFFF87171);
            float cy = horizonY + (bottomY - horizonY) * 0.45f;
            float cx = w / 2f;
            canvas.drawLine(cx - 56f, cy - 36f, cx + 56f, cy + 36f, arrowPaint);
            canvas.drawLine(cx + 56f, cy - 36f, cx - 56f, cy + 36f, arrowPaint);
        }
    }

    private void drawRoadsideSign(Canvas canvas, float cx, float baseY, float signSize) {
        float poleH = signSize * 1.45f;
        float poleW = Math.max(8f, signSize * 0.11f);
        float signCy = baseY - poleH;

        // Ground shadow
        fillPaint.setColor(0x66000000);
        canvas.drawOval(new RectF(cx - signSize * 0.42f, baseY - 8f, cx + signSize * 0.42f, baseY + 12f), fillPaint);

        // Metallic pole
        Paint pole = new Paint(Paint.ANTI_ALIAS_FLAG);
        pole.setShader(new LinearGradient(cx - poleW / 2f, 0, cx + poleW / 2f, 0,
                0xFF475569, 0xFFE2E8F0, Shader.TileMode.CLAMP));
        canvas.drawRect(cx - poleW / 2f, signCy, cx + poleW / 2f, baseY, pole);

        float r = signSize * 0.52f;
        if ("OCTAGON".equals(signShape)) {
            Path oct = new Path();
            for (int i = 0; i < 8; i++) {
                double a = (Math.PI / 8.0) + i * (Math.PI / 4.0);
                float x = cx + (float) (r * Math.cos(a));
                float y = signCy + (float) (r * Math.sin(a));
                if (i == 0) oct.moveTo(x, y);
                else oct.lineTo(x, y);
            }
            oct.close();
            fillPaint.setColor(signFillColor);
            canvas.drawPath(oct, fillPaint);
            strokePaint.setColor(Color.WHITE);
            strokePaint.setStrokeWidth(5f);
            canvas.drawPath(oct, strokePaint);
        } else if ("TRIANGLE".equals(signShape)) {
            Path tri = new Path();
            tri.moveTo(cx, signCy - r);
            tri.lineTo(cx + r, signCy + r * 0.85f);
            tri.lineTo(cx - r, signCy + r * 0.85f);
            tri.close();
            fillPaint.setColor(Color.WHITE);
            canvas.drawPath(tri, fillPaint);
            strokePaint.setColor(signBorderColor);
            strokePaint.setStrokeWidth(9f);
            canvas.drawPath(tri, strokePaint);
        } else {
            fillPaint.setColor(signFillColor);
            canvas.drawCircle(cx, signCy, r, fillPaint);
            strokePaint.setColor(signBorderColor);
            strokePaint.setStrokeWidth(9f);
            canvas.drawCircle(cx, signCy, r - 3f, strokePaint);
        }

        textPaint.setColor(signFillColor == Color.WHITE ? 0xFF0F172A : Color.WHITE);
        textPaint.setTextSize(signSize * 0.24f);
        Paint.FontMetrics fm = textPaint.getFontMetrics();
        float textY = signCy - (fm.ascent + fm.descent) / 2f + ("TRIANGLE".equals(signShape) ? r * 0.25f : 0f);
        canvas.drawText(signLabel, cx, textY, textPaint);
    }

    private void drawMiniatureCar(Canvas canvas, float w, float horizonY, float bottomY) {
        float y = bottomY - (bottomY - horizonY) * (0.14f + carProgress * 0.65f);
        float scale = 1.0f - carProgress * 0.42f;
        float carW = 104f * scale;
        float carH = 148f * scale;
        float cx = w / 2f + carSteerOffset * w * 0.45f;

        // Car shadow
        fillPaint.setColor(0x66000000);
        canvas.drawRoundRect(new RectF(cx - carW * 0.58f, y - carH * 0.46f,
                cx + carW * 0.58f, y + carH * 0.56f), 22f * scale, 22f * scale, fillPaint);

        // Headlight beams
        Paint beam = new Paint(Paint.ANTI_ALIAS_FLAG);
        beam.setColor(0x44FEF08A);
        Path leftBeam = new Path();
        leftBeam.moveTo(cx - carW * 0.32f, y - carH * 0.48f);
        leftBeam.lineTo(cx - carW * 0.65f, y - carH * 1.15f);
        leftBeam.lineTo(cx - carW * 0.08f, y - carH * 1.15f);
        leftBeam.close();
        canvas.drawPath(leftBeam, beam);

        Path rightBeam = new Path();
        rightBeam.moveTo(cx + carW * 0.32f, y - carH * 0.48f);
        rightBeam.lineTo(cx + carW * 0.08f, y - carH * 1.15f);
        rightBeam.lineTo(cx + carW * 0.65f, y - carH * 1.15f);
        rightBeam.close();
        canvas.drawPath(rightBeam, beam);

        // Car chassis
        fillPaint.setColor(0xFF0EA5E9);
        canvas.drawRoundRect(new RectF(cx - carW / 2f, y - carH / 2f, cx + carW / 2f, y + carH / 2f),
                24f * scale, 24f * scale, fillPaint);

        // Windshield & cabin roof
        fillPaint.setColor(0xFF0F172A);
        canvas.drawRoundRect(new RectF(cx - carW * 0.38f, y - carH * 0.24f,
                cx + carW * 0.38f, y + carH * 0.28f), 14f * scale, 14f * scale, fillPaint);
        fillPaint.setColor(0xFF38BDF8);
        canvas.drawRoundRect(new RectF(cx - carW * 0.30f, y - carH * 0.08f,
                cx + carW * 0.30f, y + carH * 0.20f), 10f * scale, 10f * scale, fillPaint);

        // Rear brake lights
        fillPaint.setColor(brakeLightsOn ? 0xFFFF1744 : 0xFF991B1B);
        float lightH = 12f * scale;
        canvas.drawRoundRect(new RectF(cx - carW * 0.44f, y + carH * 0.40f,
                cx - carW * 0.14f, y + carH * 0.40f + lightH), 4f, 4f, fillPaint);
        canvas.drawRoundRect(new RectF(cx + carW * 0.14f, y + carH * 0.40f,
                cx + carW * 0.44f, y + carH * 0.40f + lightH), 4f, 4f, fillPaint);

        // Horn soundwaves if Sound Horn pressed
        if (hornWaveActive) {
            strokePaint.setColor(0xFFFBBF24);
            strokePaint.setStrokeWidth(5f);
            canvas.drawArc(new RectF(cx - 56f, y - carH * 0.9f, cx + 56f, y - carH * 0.35f),
                    200, 140, false, strokePaint);
            canvas.drawArc(new RectF(cx - 86f, y - carH * 1.1f, cx + 86f, y - carH * 0.35f),
                    200, 140, false, strokePaint);
        }
    }
}
