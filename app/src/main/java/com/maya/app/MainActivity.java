// Paste this INSIDE the MainActivity class, as a nested class.
// Needed imports at the top of MainActivity.java:
// import android.content.Context;
// import android.graphics.*;
// import android.view.View;
// import android.view.ViewGroup;
// import android.widget.FrameLayout;

static class IslandView extends View {
    float d = getResources().getDisplayMetrics().density;
    Paint bg = new Paint(Paint.ANTI_ALIAS_FLAG);
    Paint glow = new Paint(Paint.ANTI_ALIAS_FLAG);
    Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
    Paint bar = new Paint(Paint.ANTI_ALIAS_FLAG);
    Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
    Paint eye = new Paint(Paint.ANTI_ALIAS_FLAG);
    Paint pupil = new Paint(Paint.ANTI_ALIAS_FLAG);
    float t = 0f;
    boolean active = true;

    IslandView(Context c) {
        super(c);
        setLayerType(LAYER_TYPE_SOFTWARE, null);
        bg.setColor(Color.parseColor("#14080F"));
        glow.setStyle(Paint.Style.STROKE);
        glow.setStrokeWidth(5 * d);
        glow.setColor(Color.parseColor("#FF4FA3"));
        glow.setMaskFilter(new BlurMaskFilter(10 * d, BlurMaskFilter.Blur.NORMAL));
        line.setStyle(Paint.Style.STROKE);
        line.setStrokeWidth(2.5f * d);
        line.setColor(Color.parseColor("#FF8AC8"));
        bar.setColor(Color.parseColor("#FF6FB5"));
        bar.setStrokeCap(Paint.Cap.ROUND);
        bar.setStrokeWidth(4 * d);
        text.setTextSize(16 * d);
        text.setTextAlign(Paint.Align.CENTER);
        eye.setColor(Color.WHITE);
        pupil.setColor(Color.BLACK);
    }

    @Override
    protected void onMeasure(int w, int h) {
        setMeasuredDimension(MeasureSpec.getSize(w), (int) (56 * d));
    }

    @Override
    protected void onDraw(Canvas c) {
        float pad = 10 * d;
        RectF r = new RectF(pad, pad, getWidth() - pad, getHeight() - pad);
        float rad = r.height() / 2;
        c.drawRoundRect(r, rad, rad, bg);
        c.drawRoundRect(r, rad, rad, glow);
        c.drawRoundRect(r, rad, rad, line);

        float cy = r.centerY();
        for (int i = 0; i < 9; i++) {
            float x = r.left + 22 * d + i * 9 * d;
            float hgt = active ? (6 + 14 * Math.abs((float) Math.sin(t + i * 0.7f))) * d : 5 * d;
            c.drawLine(x, cy - hgt / 2, x, cy + hgt / 2, bar);
        }

        float ex = r.centerX();
        float blink = (active && (t % 6f) > 5.8f) ? 0.2f : 1f;
        float[] dxs = {-12 * d, 12 * d};
        for (float dx : dxs) {
            c.drawOval(new RectF(ex + dx - 7 * d, cy - 8 * d * blink, ex + dx + 7 * d, cy + 8 * d * blink), eye);
            c.drawCircle(ex + dx + 2 * d, cy, 3 * d * blink, pupil);
        }

        c.drawText("\uD83C\uDF80", r.right - 34 * d, cy + 6 * d, text);
        c.drawText("\uD83E\uDD8B", r.right - 66 * d, cy + 6 * d, text);

        t += 0.15f;
        postInvalidateOnAnimation();
    }
}
