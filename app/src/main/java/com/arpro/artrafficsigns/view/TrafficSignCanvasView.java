package com.arpro.artrafficsigns.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.arpro.artrafficsigns.model.SignCategory;
import com.arpro.artrafficsigns.model.TrafficSign;

/**
 * Self-contained pure-Java Canvas renderer for all 12 Indian RTO traffic signs,
 * with optional 3D metallic pole, concrete pedestal, and realistic drop shadow.
 */
public class TrafficSignCanvasView extends View {

    private TrafficSign sign;
    private boolean showPoleAndShadow = false;

    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint polePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    public TrafficSignCanvasView(Context context) {
        super(context);
        init();
    }

    public TrafficSignCanvasView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public TrafficSignCanvasView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        fillPaint.setStyle(Paint.Style.FILL);
        strokePaint.setStyle(Paint.Style.STROKE);
        strokePaint.setStrokeJoin(Paint.Join.ROUND);
        strokePaint.setStrokeCap(Paint.Cap.ROUND);
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setFakeBoldText(true);
        shadowPaint.setStyle(Paint.Style.FILL);
        shadowPaint.setColor(0x55000000);
    }

    public void setSign(@Nullable TrafficSign sign) {
        this.sign = sign;
        invalidate();
    }

    public void setShowPoleAndShadow(boolean showPoleAndShadow) {
        this.showPoleAndShadow = showPoleAndShadow;
        invalidate();
    }

    @Nullable
    public TrafficSign getSign() {
        return sign;
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        if (sign == null) return;

        float w = getWidth();
        float h = getHeight();
        if (w <= 0 || h <= 0) return;

        if (showPoleAndShadow) {
            float signSize = Math.min(w * 0.88f, h * 0.56f);
            float cx = w / 2f;
            float signTop = h * 0.04f;
            float poleTop = signTop + signSize * 0.86f;
            float poleBottom = h * 0.90f;
            float poleW = Math.max(10f, signSize * 0.09f);

            // Ground drop shadow
            canvas.drawOval(
                    new RectF(cx - signSize * 0.36f, poleBottom - poleW * 0.6f,
                            cx + signSize * 0.36f, poleBottom + poleW * 1.1f),
                    shadowPaint
            );

            // Metallic 3D cylindrical pole gradient
            polePaint.setShader(new LinearGradient(
                    cx - poleW / 2f, 0, cx + poleW / 2f, 0,
                    new int[]{0xFF64748B, 0xFFE2E8F0, 0xFF94A3B8, 0xFF334155},
                    null, Shader.TileMode.CLAMP
            ));
            canvas.drawRoundRect(
                    new RectF(cx - poleW / 2f, poleTop, cx + poleW / 2f, poleBottom),
                    poleW * 0.3f, poleW * 0.3f, polePaint
            );

            // Base collar
            fillPaint.setColor(0xFF334155);
            canvas.drawRoundRect(
                    new RectF(cx - poleW * 1.4f, poleBottom - poleW * 0.7f,
                            cx + poleW * 1.4f, poleBottom + poleW * 0.2f),
                    6f, 6f, fillPaint
            );

            drawSignFace(canvas, cx - signSize / 2f, signTop, signSize);
        } else {
            float s = Math.min(w, h);
            drawSignFace(canvas, (w - s) / 2f, (h - s) / 2f, s);
        }
    }

    private void drawSignFace(Canvas canvas, float left, float top, float s) {
        float cx = left + s / 2f;
        float cy = top + s / 2f;
        float strokeW = Math.max(4f, s * 0.085f);
        String id = sign.getId();

        if ("stop".equals(id)) {
            // Red Octagon STOP
            float r = s * 0.45f;
            Path oct = new Path();
            for (int i = 0; i < 8; i++) {
                double a = (Math.PI / 8.0) + i * (Math.PI / 4.0);
                float x = cx + (float) (r * Math.cos(a));
                float y = cy + (float) (r * Math.sin(a));
                if (i == 0) oct.moveTo(x, y);
                else oct.lineTo(x, y);
            }
            oct.close();
            fillPaint.setColor(0xFFDC2626);
            canvas.drawPath(oct, fillPaint);
            strokePaint.setColor(Color.WHITE);
            strokePaint.setStrokeWidth(strokeW * 0.45f);
            canvas.drawPath(oct, strokePaint);
        } else if (sign.getCategory() == SignCategory.CAUTIONARY) {
            // Red-bordered Warning Triangle
            float pad = s * 0.07f;
            Path tri = new Path();
            tri.moveTo(cx, top + pad);
            tri.lineTo(left + s - pad, top + s - pad * 1.2f);
            tri.lineTo(left + pad, top + s - pad * 1.2f);
            tri.close();
            fillPaint.setColor(Color.WHITE);
            canvas.drawPath(tri, fillPaint);
            strokePaint.setColor(0xFFEF4444);
            strokePaint.setStrokeWidth(strokeW);
            canvas.drawPath(tri, strokePaint);
        } else if (sign.getCategory() == SignCategory.INFORMATORY) {
            // Informatory Green/Emerald Square with white inner badge
            float pad = s * 0.07f;
            fillPaint.setColor(0xFF10B981);
            canvas.drawRoundRect(
                    new RectF(left + pad, top + pad, left + s - pad, top + s - pad),
                    s * 0.14f, s * 0.14f, fillPaint
            );
            float inner = s * 0.17f;
            fillPaint.setColor(Color.WHITE);
            canvas.drawRoundRect(
                    new RectF(left + inner, top + inner, left + s - inner, top + s - inner),
                    s * 0.06f, s * 0.06f, fillPaint
            );
        } else {
            // Mandatory Circle (Blue solid or Red-bordered white/blue)
            float r = s * 0.44f;
            if ("one_way".equals(id)) {
                fillPaint.setColor(0xFF2563EB);
                canvas.drawCircle(cx, cy, r, fillPaint);
                strokePaint.setColor(Color.WHITE);
                strokePaint.setStrokeWidth(strokeW * 0.35f);
                canvas.drawCircle(cx, cy, r - strokeW * 0.25f, strokePaint);
            } else if ("no_entry".equals(id)) {
                fillPaint.setColor(0xFFDC2626);
                canvas.drawCircle(cx, cy, r, fillPaint);
                strokePaint.setColor(Color.WHITE);
                strokePaint.setStrokeWidth(strokeW * 0.3f);
                canvas.drawCircle(cx, cy, r - strokeW * 0.2f, strokePaint);
            } else if ("no_parking".equals(id)) {
                fillPaint.setColor(0xFF2563EB);
                canvas.drawCircle(cx, cy, r, fillPaint);
                strokePaint.setColor(0xFFEF4444);
                strokePaint.setStrokeWidth(strokeW);
                canvas.drawCircle(cx, cy, r - strokeW * 0.35f, strokePaint);
            } else {
                fillPaint.setColor(Color.WHITE);
                canvas.drawCircle(cx, cy, r, fillPaint);
                strokePaint.setColor(0xFFEF4444);
                strokePaint.setStrokeWidth(strokeW);
                canvas.drawCircle(cx, cy, r - strokeW * 0.35f, strokePaint);
            }
        }

        drawSymbol(canvas, id, cx, cy, s);
    }

    private void drawSymbol(Canvas canvas, String id, float cx, float cy, float s) {
        int dark = 0xFF0F172A;
        int red = 0xFFEF4444;

        switch (id) {
            case "stop":
                drawCenteredText(canvas, "STOP", cx, cy, s * 0.23f, Color.WHITE);
                break;
            case "no_entry":
                fillPaint.setColor(Color.WHITE);
                canvas.drawRoundRect(
                        new RectF(cx - s * 0.27f, cy - s * 0.07f, cx + s * 0.27f, cy + s * 0.07f),
                        s * 0.02f, s * 0.02f, fillPaint);
                break;
            case "speed_limit_50":
                drawCenteredText(canvas, "50", cx, cy, s * 0.34f, dark);
                break;
            case "no_parking":
                drawCenteredText(canvas, "P", cx, cy, s * 0.34f, Color.WHITE);
                strokePaint.setColor(red);
                strokePaint.setStrokeWidth(s * 0.085f);
                canvas.drawLine(cx - s * 0.24f, cy - s * 0.24f, cx + s * 0.24f, cy + s * 0.24f, strokePaint);
                break;
            case "one_way":
                strokePaint.setColor(Color.WHITE);
                strokePaint.setStrokeWidth(s * 0.08f);
                canvas.drawLine(cx, cy + s * 0.22f, cx, cy - s * 0.18f, strokePaint);
                Path head = new Path();
                head.moveTo(cx - s * 0.13f, cy - s * 0.06f);
                head.lineTo(cx, cy - s * 0.21f);
                head.lineTo(cx + s * 0.13f, cy - s * 0.06f);
                canvas.drawPath(head, strokePaint);
                break;
            case "u_turn_prohibited":
                strokePaint.setColor(dark);
                strokePaint.setStrokeWidth(s * 0.065f);
                Path u = new Path();
                u.moveTo(cx + s * 0.10f, cy + s * 0.18f);
                u.lineTo(cx + s * 0.10f, cy - s * 0.05f);
                u.arcTo(new RectF(cx - s * 0.12f, cy - s * 0.17f, cx + s * 0.10f, cy + s * 0.05f), 0, -180, false);
                u.lineTo(cx - s * 0.12f, cy + s * 0.12f);
                canvas.drawPath(u, strokePaint);
                strokePaint.setColor(red);
                strokePaint.setStrokeWidth(s * 0.08f);
                canvas.drawLine(cx - s * 0.24f, cy - s * 0.24f, cx + s * 0.24f, cy + s * 0.24f, strokePaint);
                break;
            case "horn_prohibited":
                fillPaint.setColor(dark);
                Path horn = new Path();
                horn.moveTo(cx - s * 0.18f, cy + s * 0.02f);
                horn.lineTo(cx + s * 0.10f, cy - s * 0.08f);
                horn.lineTo(cx + s * 0.10f, cy + s * 0.10f);
                horn.close();
                canvas.drawPath(horn, fillPaint);
                canvas.drawCircle(cx - s * 0.18f, cy + s * 0.02f, s * 0.05f, fillPaint);
                strokePaint.setColor(red);
                strokePaint.setStrokeWidth(s * 0.08f);
                canvas.drawLine(cx - s * 0.24f, cy - s * 0.24f, cx + s * 0.24f, cy + s * 0.24f, strokePaint);
                break;
            case "school_ahead":
                fillPaint.setColor(dark);
                canvas.drawCircle(cx - s * 0.07f, cy + s * 0.01f, s * 0.045f, fillPaint);
                canvas.drawCircle(cx + s * 0.07f, cy + s * 0.03f, s * 0.04f, fillPaint);
                canvas.drawRect(cx - s * 0.11f, cy + s * 0.07f, cx - s * 0.03f, cy + s * 0.20f, fillPaint);
                canvas.drawRect(cx + s * 0.03f, cy + s * 0.09f, cx + s * 0.11f, cy + s * 0.20f, fillPaint);
                break;
            case "sharp_right_turn":
                strokePaint.setColor(dark);
                strokePaint.setStrokeWidth(s * 0.07f);
                Path curve = new Path();
                curve.moveTo(cx - s * 0.08f, cy + s * 0.21f);
                curve.lineTo(cx - s * 0.08f, cy + s * 0.05f);
                curve.quadTo(cx - s * 0.08f, cy - s * 0.06f, cx + s * 0.13f, cy - s * 0.06f);
                canvas.drawPath(curve, strokePaint);
                break;
            case "pedestrian_crossing":
                fillPaint.setColor(dark);
                for (int i = -2; i <= 2; i++) {
                    canvas.drawRect(cx + i * s * 0.075f - s * 0.02f, cy + s * 0.14f,
                            cx + i * s * 0.075f + s * 0.02f, cy + s * 0.22f, fillPaint);
                }
                canvas.drawCircle(cx, cy - s * 0.02f, s * 0.045f, fillPaint);
                strokePaint.setColor(dark);
                strokePaint.setStrokeWidth(s * 0.05f);
                canvas.drawLine(cx, cy + s * 0.03f, cx, cy + s * 0.14f, strokePaint);
                break;
            case "men_at_work":
                fillPaint.setColor(dark);
                canvas.drawCircle(cx - s * 0.05f, cy - s * 0.01f, s * 0.045f, fillPaint);
                canvas.drawRect(cx - s * 0.09f, cy + s * 0.05f, cx - s * 0.01f, cy + s * 0.19f, fillPaint);
                Path mound = new Path();
                mound.moveTo(cx + s * 0.02f, cy + s * 0.21f);
                mound.lineTo(cx + s * 0.11f, cy + s * 0.10f);
                mound.lineTo(cx + s * 0.20f, cy + s * 0.21f);
                mound.close();
                canvas.drawPath(mound, fillPaint);
                break;
            case "hospital":
                fillPaint.setColor(red);
                canvas.drawRect(cx - s * 0.15f, cy - s * 0.12f, cx + s * 0.15f, cy - s * 0.03f, fillPaint);
                canvas.drawRect(cx - s * 0.045f, cy - s * 0.22f, cx + s * 0.045f, cy + s * 0.07f, fillPaint);
                fillPaint.setColor(dark);
                canvas.drawRect(cx - s * 0.18f, cy + s * 0.12f, cx + s * 0.18f, cy + s * 0.19f, fillPaint);
                break;
            default:
                drawCenteredText(canvas, sign.getCode(), cx, cy, s * 0.2f, dark);
                break;
        }
    }

    private void drawCenteredText(Canvas canvas, String text, float cx, float cy, float size, int color) {
        textPaint.setColor(color);
        textPaint.setTextSize(size);
        Paint.FontMetrics fm = textPaint.getFontMetrics();
        float baseline = cy - (fm.ascent + fm.descent) / 2f;
        canvas.drawText(text, cx, baseline, textPaint);
    }
}
