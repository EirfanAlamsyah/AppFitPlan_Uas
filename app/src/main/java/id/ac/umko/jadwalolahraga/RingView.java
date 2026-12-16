package id.ac.umko.jadwalolahraga;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;

/** Indikator progres melingkar untuk target latihan mingguan. */
public class RingView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private float progress;
    private String value = "0/3", caption = "sesi";

    public RingView(Context context) { super(context); }

    public void set(float progress, String value, String caption) {
        this.progress = Math.max(0f, Math.min(1f, progress));
        this.value = value;
        this.caption = caption;
        invalidate();
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float cx = getWidth() / 2f, cy = getHeight() / 2f;
        float radius = Math.min(getWidth(), getHeight()) * .37f;
        float stroke = Math.max(7f, getResources().getDisplayMetrics().density * 9f);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(stroke);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setColor(Ui.RING_TRACK);
        canvas.drawCircle(cx, cy, radius, paint);
        paint.setColor(0xFF0284C7);
        canvas.drawArc(new RectF(cx-radius, cy-radius, cx+radius, cy+radius), -90,
                progress * 360f, false, paint);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Ui.TEXT);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTypeface(android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD));
        paint.setTextSize(getResources().getDisplayMetrics().scaledDensity * 19f);
        canvas.drawText(value, cx, cy + paint.getTextSize() * .15f, paint);
        paint.setTypeface(android.graphics.Typeface.DEFAULT);
        paint.setTextSize(getResources().getDisplayMetrics().scaledDensity * 10f);
        paint.setColor(Ui.MUTED);
        canvas.drawText(caption, cx, cy + paint.getTextSize() * 1.8f, paint);
    }
}
