package id.ac.umko.jadwalolahraga;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.View;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/** Grafik garis sederhana tanpa library eksternal. */
public class LineChartView extends View {
    private final Paint pLine = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pDot = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pGrid = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pText = new Paint(Paint.ANTI_ALIAS_FLAG);
    private List<String> labels = new ArrayList<>();
    private List<Float> values = new ArrayList<>();

    public LineChartView(Context c) { super(c); init(); }
    public LineChartView(Context c, AttributeSet a) { super(c, a); init(); }

    private void init() {
        float d = getResources().getDisplayMetrics().density;
        pLine.setColor(Ui.PRIMARY);
        pLine.setStyle(Paint.Style.STROKE);
        pLine.setStrokeWidth(3 * d);
        pDot.setColor(Ui.PRIMARY);
        pGrid.setColor(Ui.GRID);
        pGrid.setStrokeWidth(d);
        pText.setColor(Ui.MUTED);
        pText.setTextSize(11 * d);
    }

    public void setData(List<String> labels, List<Float> values) {
        this.labels = labels;
        this.values = values;
        invalidate();
    }

    @Override
    protected void onMeasure(int w, int h) {
        setMeasuredDimension(resolveSize(100, w), resolveSize(Ui.dp(getContext(), 240), h));
    }

    private String fmt(float v) {
        return Math.abs(v) >= 100 ? String.format(Locale.US, "%.0f", v) : String.format(Locale.US, "%.1f", v);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        Context c = getContext();
        float w = getWidth(), h = getHeight();
        float l = Ui.dp(c, 44), r = Ui.dp(c, 14), t = Ui.dp(c, 14), b = Ui.dp(c, 28);

        if (values.isEmpty()) {
            pText.setTextAlign(Paint.Align.CENTER);
            canvas.drawText("Belum ada data", w / 2, h / 2, pText);
            return;
        }
        float min = Collections.min(values), max = Collections.max(values);
        if (max - min < 0.0001f) { max += 1; min -= 1; }
        else { float pad = (max - min) * 0.1f; max += pad; min -= pad; }

        pText.setTextAlign(Paint.Align.RIGHT);
        for (int g = 0; g <= 3; g++) {
            float y = t + (h - t - b) * g / 3f;
            canvas.drawLine(l, y, w - r, y, pGrid);
            canvas.drawText(fmt(max - (max - min) * g / 3f), l - Ui.dp(c, 6), y + Ui.dp(c, 4), pText);
        }

        int n = values.size();
        float[] xs = new float[n], ys = new float[n];
        Path path = new Path();
        for (int i = 0; i < n; i++) {
            xs[i] = n == 1 ? (l + w - r) / 2 : l + (w - l - r) * i / (n - 1);
            ys[i] = t + (h - t - b) * (max - values.get(i)) / (max - min);
            if (i == 0) path.moveTo(xs[i], ys[i]); else path.lineTo(xs[i], ys[i]);
        }
        canvas.drawPath(path, pLine);
        for (int i = 0; i < n; i++) canvas.drawCircle(xs[i], ys[i], Ui.dp(c, 4), pDot);

        for (int i = 0; i < n; i++) {
            boolean show = i == 0 || i == n - 1 || (n > 4 && i == n / 2);
            if (!show || i >= labels.size()) continue;
            pText.setTextAlign(i == 0 && n > 1 ? Paint.Align.LEFT : (i == n - 1 && n > 1 ? Paint.Align.RIGHT : Paint.Align.CENTER));
            canvas.drawText(labels.get(i), xs[i], h - Ui.dp(c, 8), pText);
        }
    }
}
