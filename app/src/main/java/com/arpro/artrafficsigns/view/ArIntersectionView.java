package com.arpro.artrafficsigns.view;

import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PointF;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.LinearInterpolator;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Spatial Multi-Object AR Sandbox overlaying a translucent 4-way road junction
 * over CameraX, supporting tap-to-place & drag-to-reposition RTO signs/markings,
 * animated miniature vehicles, and glowing RTO safety hotspots.
 */
public class ArIntersectionView extends View {

    public enum ItemType {
        STOP("Stop", true, 0xFFDC2626),
        NO_ENTRY("No Entry", true, 0xFFDC2626),
        ONE_WAY("One Way", true, 0xFF2563EB),
        SPEED_30("Limit 30", true, 0xFFDC2626),
        PEDESTRIAN("Pedestrian", true, 0xFFEF4444),
        NO_UTURN("No U-Turn", true, 0xFFDC2626),
        ZEBRA_CROSSING("Zebra", false, 0xFFFFFFFF),
        SPEED_BREAKER("Hump", false, 0xFFF59E0B);

        public final String shortLabel;
        public final boolean isSign;
        public final int accentColor;

        ItemType(String shortLabel, boolean isSign, int accentColor) {
            this.shortLabel = shortLabel;
            this.isSign = isSign;
            this.accentColor = accentColor;
        }
    }

    public static class PlacedItem {
        public final ItemType type;
        public float x; // normalized 0..1
        public float y; // normalized 0..1

        public PlacedItem(ItemType type, float x, float y) {
            this.type = type;
            this.x = x;
            this.y = y;
        }
    }

    public static class InspectionReport {
        public final boolean compliant;
        public final String headline;
        public final String explanation;
        public final List<PointF> dangerHotspots;

        public InspectionReport(boolean compliant, String headline, String explanation, List<PointF> dangerHotspots) {
            this.compliant = compliant;
            this.headline = headline;
            this.explanation = explanation;
            this.dangerHotspots = dangerHotspots;
        }
    }

    private boolean cameraFallback = false;
    private ItemType activeBrush = ItemType.STOP;
    private final List<PlacedItem> placedItems = new ArrayList<>();
    private final List<PointF> dangerHotspots = new ArrayList<>();
    private PlacedItem draggingItem = null;

    private boolean simulationRunning = false;
    private boolean showCompliantGlow = false;
    private float simProgress = 0f;
    private float pulsePhase = 0f;
    private ValueAnimator simAnimator;

    private final Paint roadPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint gridBorderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint lanePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    public ArIntersectionView(Context context) {
        super(context);
        init();
    }

    public ArIntersectionView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public ArIntersectionView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        roadPaint.setColor(0xB81E293B);
        roadPaint.setStyle(Paint.Style.FILL);

        gridBorderPaint.setColor(0xCC38BDF8);
        gridBorderPaint.setStyle(Paint.Style.STROKE);
        gridBorderPaint.setStrokeWidth(4f);

        lanePaint.setColor(0xFFFBBF24);
        lanePaint.setStyle(Paint.Style.STROKE);
        lanePaint.setStrokeWidth(5f);
        lanePaint.setPathEffect(new DashPathEffect(new float[]{26f, 20f}, 0f));

        fillPaint.setStyle(Paint.Style.FILL);
        strokePaint.setStyle(Paint.Style.STROKE);
        strokePaint.setStrokeJoin(Paint.Join.ROUND);

        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setFakeBoldText(true);
    }

    public void setCameraFallback(boolean fallback) {
        this.cameraFallback = fallback;
        invalidate();
    }

    public void setActiveBrush(ItemType type) {
        this.activeBrush = type;
    }

    public void clearAllItems() {
        placedItems.clear();
        dangerHotspots.clear();
        showCompliantGlow = false;
        stopSimulation();
        invalidate();
    }

    public int getPlacedCount() {
        return placedItems.size();
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float w = getWidth();
        float h = getHeight();
        if (w <= 0 || h <= 0) return false;

        float nx = Math.max(0.06f, Math.min(0.94f, event.getX() / w));
        float ny = Math.max(0.12f, Math.min(0.90f, event.getY() / h));

        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                draggingItem = findNearestItem(nx, ny, 0.09f);
                if (draggingItem == null) {
                    placedItems.add(new PlacedItem(activeBrush, nx, ny));
                    dangerHotspots.clear();
                    showCompliantGlow = false;
                    invalidate();
                }
                return true;
            case MotionEvent.ACTION_MOVE:
                if (draggingItem != null) {
                    draggingItem.x = nx;
                    draggingItem.y = ny;
                    invalidate();
                }
                return true;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                draggingItem = null;
                return true;
            default:
                return false;
        }
    }

    @Nullable
    private PlacedItem findNearestItem(float nx, float ny, float maxDist) {
        PlacedItem best = null;
        float bestD = maxDist;
        for (PlacedItem item : placedItems) {
            float dx = item.x - nx;
            float dy = item.y - ny;
            float d = (float) Math.hypot(dx, dy);
            if (d < bestD) {
                bestD = d;
                best = item;
            }
        }
        return best;
    }

    public InspectionReport runSafetyInspection() {
        dangerHotspots.clear();
        showCompliantGlow = false;

        boolean hasStopOrSpeed = false;
        boolean hasZebra = false;
        boolean hasPedestrianOrHump = false;
        int oneWayCount = 0;
        PlacedItem firstOneWay = null;

        for (PlacedItem item : placedItems) {
            if (item.type == ItemType.STOP || item.type == ItemType.SPEED_30) {
                hasStopOrSpeed = true;
            } else if (item.type == ItemType.ZEBRA_CROSSING) {
                hasZebra = true;
            } else if (item.type == ItemType.PEDESTRIAN || item.type == ItemType.SPEED_BREAKER) {
                hasPedestrianOrHump = true;
            } else if (item.type == ItemType.ONE_WAY) {
                oneWayCount++;
                if (firstOneWay == null) firstOneWay = item;
            }
        }

        startVehicleSimulation();

        if (oneWayCount >= 2 && firstOneWay != null) {
            dangerHotspots.add(new PointF(firstOneWay.x, firstOneWay.y));
            invalidate();
            return new InspectionReport(
                    false,
                    "⚠ Contradictory One-Way Signs Detected",
                    "You placed multiple One-Way signs that conflict at the junction. Clear or replace one with a Stop sign on the minor road.",
                    new ArrayList<>(dangerHotspots)
            );
        }

        if (!hasStopOrSpeed) {
            dangerHotspots.add(new PointF(0.28f, 0.56f));
            invalidate();
            return new InspectionReport(
                    false,
                    "⚠ Uncontrolled Minor Road Approach",
                    "Missing right-of-way control! Place a Stop or Speed Limit 30 sign on the minor road approach highlighted in red.",
                    new ArrayList<>(dangerHotspots)
            );
        }

        if (!hasZebra) {
            dangerHotspots.add(new PointF(0.50f, 0.67f));
            invalidate();
            return new InspectionReport(
                    false,
                    "⚠ Missing Pedestrian Zebra Crossing",
                    "Pedestrians have no marked crossing zone. Place a Zebra Crossing across the main road approach.",
                    new ArrayList<>(dangerHotspots)
            );
        }

        if (!hasPedestrianOrHump) {
            dangerHotspots.add(new PointF(0.66f, 0.68f));
            invalidate();
            return new InspectionReport(
                    false,
                    "⚠ Speed Calming Recommended Before Crossing",
                    "Add a Speed Breaker or Pedestrian Crossing warning sign ahead of the zebra crossing to achieve 100% RTO compliance.",
                    new ArrayList<>(dangerHotspots)
            );
        }

        showCompliantGlow = true;
        invalidate();
        return new InspectionReport(
                true,
                "✓ 100% Safe RTO Compliant Junction (+150 XP)",
                "Outstanding work! Your intersection has proper Stop control, Zebra Crossing markings, and advance speed calming.",
                new ArrayList<>()
        );
    }

    private void startVehicleSimulation() {
        stopSimulation();
        simulationRunning = true;
        simAnimator = ValueAnimator.ofFloat(0f, 1f);
        simAnimator.setDuration(3200);
        simAnimator.setRepeatCount(ValueAnimator.INFINITE);
        simAnimator.setInterpolator(new LinearInterpolator());
        simAnimator.addUpdateListener(anim -> {
            simProgress = (float) anim.getAnimatedValue();
            pulsePhase = (float) Math.sin(simProgress * Math.PI * 6.0);
            invalidate();
        });
        simAnimator.start();
    }

    public void stopSimulation() {
        simulationRunning = false;
        if (simAnimator != null) {
            simAnimator.cancel();
            simAnimator = null;
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        stopSimulation();
        super.onDetachedFromWindow();
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        float h = getHeight();
        if (w <= 0 || h <= 0) return;

        if (cameraFallback) {
            canvas.drawColor(0xFF0F172A);
        }

        float cx = w * 0.50f;
        float cy = h * 0.52f;
        float roadHalf = Math.min(w, h) * 0.145f;

        // 4-way junction translucent asphalt roads
        canvas.drawRect(cx - roadHalf, 0, cx + roadHalf, h, roadPaint);
        canvas.drawRect(0, cy - roadHalf, w, cy + roadHalf, roadPaint);

        // Glowing junction border
        gridBorderPaint.setColor(showCompliantGlow ? 0xFF34D399 : 0xAA38BDF8);
        canvas.drawRect(cx - roadHalf, cy - roadHalf, cx + roadHalf, cy + roadHalf, gridBorderPaint);

        // Center dashed lane dividers
        canvas.drawLine(cx, 0, cx, cy - roadHalf, lanePaint);
        canvas.drawLine(cx, cy + roadHalf, cx, h, lanePaint);
        canvas.drawLine(0, cy, cx - roadHalf, cy, lanePaint);
        canvas.drawLine(cx + roadHalf, cy, w, cy, lanePaint);

        // Road labels
        textPaint.setColor(0xAAFFFFFF);
        textPaint.setTextSize(26f);
        canvas.drawText("MAIN ROAD (N-S)", cx, h * 0.16f, textPaint);
        canvas.drawText("MINOR ROAD", w * 0.17f, cy - roadHalf - 16f, textPaint);

        // Draw placed items (road markings first, then signs on poles)
        for (PlacedItem item : placedItems) {
            if (!item.type.isSign) drawPlacedItem(canvas, item, w, h);
        }
        for (PlacedItem item : placedItems) {
            if (item.type.isSign) drawPlacedItem(canvas, item, w, h);
        }

        // Draw animated vehicles during Safety Inspection
        if (simulationRunning) {
            drawAnimatedVehicles(canvas, w, h, cx, cy, roadHalf);
        }

        // Draw pulsing amber/red danger hotspots
        for (PointF pt : dangerHotspots) {
            float hx = pt.x * w;
            float hy = pt.y * h;
            float r = 46f + pulsePhase * 12f;
            fillPaint.setColor(0x55EF4444);
            canvas.drawCircle(hx, hy, r, fillPaint);
            strokePaint.setColor(0xFFF59E0B);
            strokePaint.setStrokeWidth(7f);
            canvas.drawCircle(hx, hy, r, strokePaint);
            textPaint.setColor(Color.WHITE);
            textPaint.setTextSize(32f);
            canvas.drawText("!", hx, hy + 11f, textPaint);
        }
    }

    private void drawPlacedItem(Canvas canvas, PlacedItem item, float w, float h) {
        float x = item.x * w;
        float y = item.y * h;

        if (item.type == ItemType.ZEBRA_CROSSING) {
            fillPaint.setColor(0xEEFFFFFF);
            for (int i = -2; i <= 2; i++) {
                canvas.drawRoundRect(new RectF(x + i * 24f - 8f, y - 24f, x + i * 24f + 8f, y + 24f),
                        4f, 4f, fillPaint);
            }
            return;
        }

        if (item.type == ItemType.SPEED_BREAKER) {
            fillPaint.setColor(0xFFF59E0B);
            canvas.drawRoundRect(new RectF(x - 54f, y - 12f, x + 54f, y + 12f), 8f, 8f, fillPaint);
            fillPaint.setColor(0xFF0F172A);
            for (int i = -2; i <= 2; i += 2) {
                canvas.drawRect(x + i * 18f - 8f, y - 12f, x + i * 18f + 8f, y + 12f, fillPaint);
            }
            return;
        }

        // 3D pole + circular/octagonal sign marker
        fillPaint.setColor(0x66000000);
        canvas.drawOval(new RectF(x - 18f, y - 4f, x + 18f, y + 10f), fillPaint);
        fillPaint.setColor(0xFFCBD5E1);
        canvas.drawRect(x - 4f, y - 46f, x + 4f, y + 2f, fillPaint);

        float signY = y - 56f;
        fillPaint.setColor(item.type.accentColor);
        canvas.drawCircle(x, signY, 30f, fillPaint);
        strokePaint.setColor(Color.WHITE);
        strokePaint.setStrokeWidth(4f);
        canvas.drawCircle(x, signY, 27f, strokePaint);

        textPaint.setColor(Color.WHITE);
        textPaint.setTextSize(15f);
        canvas.drawText(item.type.shortLabel, x, signY + 5f, textPaint);
    }

    private void drawAnimatedVehicles(Canvas canvas, float w, float h, float cx, float cy, float roadHalf) {
        boolean hasControl = false;
        for (PlacedItem item : placedItems) {
            if (item.type == ItemType.STOP || item.type == ItemType.SPEED_30 || item.type == ItemType.SPEED_BREAKER) {
                hasControl = true;
                break;
            }
        }

        // Car 1: Northbound on Main Road
        float car1Y = h * (0.95f - simProgress * 0.85f);
        float car1X = cx + roadHalf * 0.45f;
        drawMiniCar(canvas, car1X, car1Y, 34f, 54f, 0xFF38BDF8);

        // Car 2: Eastbound on Minor Road (stops politely before junction if Stop/Speed sign placed!)
        float eastProgress = hasControl ? Math.min(simProgress * 1.2f, 0.34f) : simProgress;
        float car2X = w * (0.05f + eastProgress * 0.90f);
        float car2Y = cy + roadHalf * 0.45f;
        drawMiniCar(canvas, car2X, car2Y, 54f, 34f, hasControl ? 0xFF34D399 : 0xFFF87171);
    }

    private void drawMiniCar(Canvas canvas, float cx, float cy, float w, float h, int color) {
        fillPaint.setColor(color);
        canvas.drawRoundRect(new RectF(cx - w / 2f, cy - h / 2f, cx + w / 2f, cy + h / 2f),
                10f, 10f, fillPaint);
        fillPaint.setColor(0xFF0F172A);
        canvas.drawRoundRect(new RectF(cx - w * 0.32f, cy - h * 0.28f, cx + w * 0.32f, cy + h * 0.28f),
                6f, 6f, fillPaint);
    }
}
