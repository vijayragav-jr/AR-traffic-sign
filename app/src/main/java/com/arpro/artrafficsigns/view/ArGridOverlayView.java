package com.arpro.artrafficsigns.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Draws an AR perspective floor grid + center targeting crosshair.
 * If camera is unavailable, renders a clean simulated road background so the AR
 * Sign Placer still works smoothly without ever crashing.
 */
public class ArGridOverlayView extends View {

    private boolean simulatedRoadMode = false;

    private final Paint skyPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint roadPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint lanePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint crosshairPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    public ArGridOverlayView(Context context) {
        super(context);
        init();
    }

    public ArGridOverlayView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public ArGridOverlayView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        roadPaint.setColor(0xFF334155);
        roadPaint.setStyle(Paint.Style.FILL);

        lanePaint.setColor(0xFFFBBF24);
        lanePaint.setStyle(Paint.Style.STROKE);
        lanePaint.setStrokeWidth(8f);
        lanePaint.setPathEffect(new DashPathEffect(new float[]{36f, 28f}, 0f));

        gridPaint.setColor(0x4438BDF8);
        gridPaint.setStyle(Paint.Style.STROKE);
        gridPaint.setStrokeWidth(2f);

        crosshairPaint.setColor(0xCC38BDF8);
        crosshairPaint.setStyle(Paint.Style.STROKE);
        crosshairPaint.setStrokeWidth(4f);
        crosshairPaint.setStrokeCap(Paint.Cap.ROUND);
    }

    public void setSimulatedRoadMode(boolean simulatedRoadMode) {
        this.simulatedRoadMode = simulatedRoadMode;
        invalidate();
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        float h = getHeight();
        if (w <= 0 || h <= 0) return;

        float horizonY = h * 0.48f;

        if (simulatedRoadMode) {
            skyPaint.setShader(new LinearGradient(
                    0, 0, 0, horizonY,
                    0xFF1E3A8A, 0xFF38BDF8, Shader.TileMode.CLAMP
            ));
            canvas.drawRect(0, 0, w, horizonY, skyPaint);

            // Grass shoulders
            Paint grass = new Paint();
            grass.setColor(0xFF065F46);
            canvas.drawRect(0, horizonY, w, h, grass);

            // Perspective asphalt road
            Path road = new Path();
            road.moveTo(w * 0.36f, horizonY);
            road.lineTo(w * 0.64f, horizonY);
            road.lineTo(w * 0.96f, h);
            road.lineTo(w * 0.04f, h);
            road.close();
            canvas.drawPath(road, roadPaint);

            // Center dashed road stripe
            canvas.drawLine(w / 2f, horizonY + 12f, w / 2f, h, lanePaint);
        }

        // Subtle AR perspective floor grid
        for (int i = 1; i <= 5; i++) {
            float t = i / 5f;
            float y = horizonY + (h - horizonY) * (t * t);
            canvas.drawLine(0, y, w, y, gridPaint);
        }
        for (int i = -3; i <= 3; i++) {
            float topX = w / 2f + i * (w * 0.08f);
            float botX = w / 2f + i * (w * 0.24f);
            canvas.drawLine(topX, horizonY, botX, h, gridPaint);
        }

        // Center AR crosshair target
        float cx = w / 2f;
        float cy = h * 0.45f;
        float r = 34f;
        canvas.drawCircle(cx, cy, r, crosshairPaint);
        canvas.drawLine(cx - r - 14f, cy, cx - r + 8f, cy, crosshairPaint);
        canvas.drawLine(cx + r - 8f, cy, cx + r + 14f, cy, crosshairPaint);
        canvas.drawLine(cx, cy - r - 14f, cx, cy - r + 8f, crosshairPaint);
        canvas.drawLine(cx, cy + r - 8f, cx, cy + r + 14f, crosshairPaint);
    }
}
