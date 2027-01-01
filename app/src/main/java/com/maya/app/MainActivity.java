
package com.maya.app;

import android.animation.*;
import android.app.Activity;
import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.os.*;
import android.text.InputType;
import android.view.*;
import android.widget.*;
import java.util.ArrayList;

public class MainActivity extends Activity {
    float d;

    int dp(float v) { return (int) (v * d); }

    GradientDrawable shape(boolean oval, int color, int stroke, float radius) {
        GradientDrawable g = new GradientDrawable();
        if (oval) g.setShape(GradientDrawable.OVAL);
        g.setColor(color);
        g.setCornerRadius(radius * d);
        g.setStroke(dp(2), stroke);
        return g;
    }

    LinearLayout.LayoutParams lp(float w, float h) {
        return new LinearLayout.LayoutParams(dp(w), dp(h));
    }

    ObjectAnimator loop(View v, String prop, float a, float b, long ms) {
        ObjectAnimator o = ObjectAnimator.ofFloat(v, prop, a, b);
        o.setDuration(ms);
        o.setRepeatCount(ValueAnimator.INFINITE);
        o.setRepeatMode(ValueAnimator.REVERSE);
        return o;
    }

    void corner(FrameLayout root, String t, float size, int grav) {
        TextView b = new TextView(this);
        b.setText(t);
        b.setTextSize(size);
        b.setTextColor(Color.WHITE);
        b.setGravity(Gravity.CENTER);
        b.setBackground(shape(true, Color.parseColor("#CC120A14"), Color.parseColor("#FF6FC0"), 0));
        b.setElevation(dp(10));
        FrameLayout.LayoutParams p = new FrameLayout.LayoutParams(dp(44), dp(44));
        p.gravity = Gravity.TOP | grav;
        p.setMargins(dp(12), dp(8), dp(12), 0);
        root.addView(b, p);
    }

    @Override
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        d = getResources().getDisplayMetrics().density;
        int pink = Color.parseColor("#FF6FC0");

        FrameLayout root = new FrameLayout(this);
        ImageView bg = new ImageView(this);
        bg.setImageResource(R.drawable.maya_bg);
        bg.setScaleType(ImageView.ScaleType.CENTER_CROP);
        root.addView(bg, new FrameLayout.LayoutParams(-1, -1));

        // ===== Top island =====
        LinearLayout island = new LinearLayout(this);
        island.setGravity(Gravity.CENTER);
        island.setPadding(dp(14), dp(5), dp(14), dp(5));
        island.setBackground(shape(false, Color.parseColor("#F2120A14"), pink, 40));
        island.setElevation(dp(14));

        View fly1 = new ButterflyView(this, "#FFC1E3", "#C77DFF");
        LinearLayout.LayoutParams f1 = lp(34, 28);
        f1.rightMargin = dp(8);
        island.addView(fly1, f1);

        final ArrayList<ObjectAnimator> anims = new ArrayList<ObjectAnimator>();
        LinearLayout waves = new LinearLayout(this);
        waves.setGravity(Gravity.CENTER_VERTICAL);
        int[] hs = {6, 10, 16, 22, 14, 24, 12, 20, 9, 16, 11, 7};
        for (int i = 0; i < hs.length; i++) {
            View bar = new View(this);
            bar.setBackgroundColor(Color.parseColor("#FF3D9A"));
            LinearLayout.LayoutParams bl = new LinearLayout.LayoutParams(Math.max(2, dp(1.5f)), dp(hs[i]));
            bl.setMargins(dp(1.5f), 0, dp(1.5f), 0);
            waves.addView(bar, bl);
            bar.setScaleY(0.2f);
            anims.add(loop(bar, "scaleY", 0.2f, 1.2f, 220 + i * 40));
        }
        island.addView(waves);

        final TextView eyes = new TextView(this);
        eyes.setText("\u25D5 \u203F \u25D5");
        eyes.setTextSize(18);
        eyes.setTextColor(Color.WHITE);
        eyes.setPadding(dp(14), 0, dp(14), 0);
        island.addView(eyes);

        island.addView(new DollView(this), lp(40, 48));

        View fly2 = new ButterflyView(this, "#FFB3DC", "#7AD7FF");
        LinearLayout.LayoutParams f2 = lp(34, 28);
        f2.leftMargin = dp(8);
        island.addView(fly2, f2);
        loop(fly1, "scaleX", 1f, 0.7f, 320).start();
        loop(fly2, "scaleX", 1f, 0.7f, 320).start();

        final Handler h = new Handler();
        final Runnable[] blink = new Runnable[1];
        blink[0] = new Runnable() {
            public void run() {
                eyes.setScaleY(0.1f);
                h.postDelayed(new Runnable() {
                    public void run() { eyes.setScaleY(1f); }
                }, 150);
                h.postDelayed(blink[0], 3000);
            }
        };
        h.postDelayed(blink[0], 3000);

        FrameLayout.LayoutParams ip = new FrameLayout.LayoutParams(-2, -2);
        ip.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        ip.topMargin = dp(2);
        root.addView(island, ip);

        // ===== Name =====
        LinearLayout nameBox = new LinearLayout(this);
        nameBox.setOrientation(LinearLayout.VERTICAL);
        nameBox.setGravity(Gravity.CENTER_HORIZONTAL);
        TextView crown = new TextView(this);
        crown.setText("\uD83D\uDC51");
        crown.setTextSize(16);
        crown.setGravity(Gravity.CENTER);
        nameBox.addView(crown);
        TextView name = new TextView(this);
        name.setText("\u2726 MAYA \u2726");
        name.setTextSize(32);
        name.setTypeface(Typeface.create("serif", Typeface.BOLD_ITALIC));
        name.setLetterSpacing(0.18f);
        name.setTextColor(Color.parseColor("#FFD9EE"));
        name.setShadowLayer(14 * d, 0, 0, Color.parseColor("#FF2E93"));
        name.getPaint().setShader(new LinearGradient(0, 0, 200 * d, 0,
                new int[]{Color.WHITE, Color.parseColor("#FFB3DC"), pink},
                null, Shader.TileMode.CLAMP));
        nameBox.addView(name);
        loop(nameBox, "alpha", 0.75f, 1f, 1400).start();
        FrameLayout.LayoutParams np = new FrameLayout.LayoutParams(-2, -2);
        np.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        np.topMargin = dp(50);
        root.addView(nameBox, np);

        // ===== Chat bar =====
        final LinearLayout chatBar = new LinearLayout(this);
        chatBar.setGravity(Gravity.CENTER_VERTICAL);
        chatBar.setPadding(dp(16), dp(4), dp(8), dp(4));
        chatBar.setBackground(shape(false, Color.parseColor("#F2100A24"), Color.parseColor("#6FB5FF"), 40));
        chatBar.setElevation(dp(14));
        chatBar.setVisibility(View.GONE);
        EditText input = new EditText(this);
        input.setHint("Maya, say something...");
        input.setHintTextColor(Color.parseColor("#B0BFDFFF"));
        input.setTextColor(Color.parseColor("#E6F1FF"));
        input.setTextSize(16);
        input.setBackground(null);
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        chatBar.addView(input, new LinearLayout.LayoutParams(0, -2, 1f));
        TextView send = new TextView(this);
        send.setText("\u27A4");
        send.setTextSize(22);
        send.setTextColor(Color.parseColor("#7AD7FF"));
        send.setGravity(Gravity.CENTER);
        chatBar.addView(send, lp(44, 44));
        FrameLayout.LayoutParams cp = new FrameLayout.LayoutParams(-1, -2);
        cp.gravity = Gravity.BOTTOM;
        cp.setMargins(dp(14), 0, dp(14), dp(110));
        root.addView(chatBar, cp);

        // ===== Bottom row =====
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER);
        int sideBg = Color.parseColor("#E6EAF4FF");
        int sideLine = Color.parseColor("#5B8CFF");

        IconView cam = new IconView(this, 0);
        cam.setBackground(shape(true, sideBg, sideLine, 0));
        cam.setElevation(dp(8));
        LinearLayout.LayoutParams clp = lp(48, 48);
        clp.rightMargin = dp(26);
        row.addView(cam, clp);

        LinearLayout mic = new LinearLayout(this);
        mic.setGravity(Gravity.CENTER);
        mic.setBackground(shape(true, Color.parseColor("#3D6BFF"), Color.WHITE, 0));
        mic.setElevation(dp(12));
        int[] mh = {8, 14, 22, 30, 22, 14, 8};
        for (int i = 0; i < mh.length; i++) {
            View mb = new View(this);
            mb.setBackgroundColor(Color.WHITE);
            LinearLayout.LayoutParams ml = new LinearLayout.LayoutParams(Math.max(2, dp(2)), dp(mh[i]));
            ml.setMargins(dp(1.5f), 0, dp(1.5f), 0);
            mic.addView(mb, ml);
            mb.setScaleY(0.25f);
            anims.add(loop(mb, "scaleY", 0.25f, 1.1f, 240 + i * 50));
        }
        row.addView(mic, lp(64, 64));

        final boolean[] talking = new boolean[]{false};
        mic.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                talking[0] = !talking[0];
                for (ObjectAnimator an : anims) {
                    if (talking[0]) {
                        an.start();
                    } else {
                        an.cancel();
                        ((View) an.getTarget()).setScaleY(0.25f);
                    }
                }
            }
        });

        IconView chat = new IconView(this, 1);
        chat.setBackground(shape(true, sideBg, sideLine, 0));
        chat.setElevation(dp(8));
        LinearLayout.LayoutParams chp = lp(48, 48);
        chp.leftMargin = dp(26);
        row.addView(chat, chp);
        chat.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                chatBar.setVisibility(chatBar.getVisibility() == View.VISIBLE ? View.GONE : View.VISIBLE);
            }
        });

        FrameLayout.LayoutParams rp = new FrameLayout.LayoutParams(-1, -2);
        rp.gravity = Gravity.BOTTOM;
        rp.bottomMargin = dp(22);
        root.addView(row, rp);

        // ===== Corner buttons =====
        corner(root, "\u22EE", 26, Gravity.LEFT);
        corner(root, "\u2699", 24, Gravity.RIGHT);

        setContentView(root);
    }
}

class DollView extends View {
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private boolean closed = false;

    private final Runnable blinkTask = new Runnable() {
        public void run() {
            closed = !closed;
            invalidate();
            postDelayed(this, closed ? 160 : 2800);
        }
    };

    DollView(Context c) { super(c); }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        postDelayed(blinkTask, 2000);
    }

    @Override
    protected void onDetachedFromWindow() {
        removeCallbacks(blinkTask);
        super.onDetachedFromWindow();
    }

    private void dot(Canvas c, String color, float x, float y, float r) {
        p.setStyle(Paint.Style.FILL);
        p.setColor(Color.parseColor(color));
        c.drawCircle(x, y, r, p);
    }

    @Override
    protected void onDraw(Canvas c) {
        float w = getWidth(), h = getHeight(), x = w / 2f;
        String hair = "#5A2E22", skin = "#FFE0CC";
        dot(c, hair, x - w * 0.37f, h * 0.48f, w * 0.13f);
        dot(c, hair, x + w * 0.37f, h * 0.48f, w * 0.13f);
        dot(c, hair, x, h * 0.34f, w * 0.40f);
        dot(c, skin, x - w * 0.10f, h * 0.92f, w * 0.07f);
        dot(c, skin, x + w * 0.10f, h * 0.92f, w * 0.07f);
        Path dress = new Path();
        dress.moveTo(x - w * 0.12f, h * 0.62f);
        dress.lineTo(x + w * 0.12f, h * 0.62f);
        dress.lineTo(x + w * 0.28f, h * 0.90f);
        dress.lineTo(x - w * 0.28f, h * 0.90f);
        dress.close();
        p.setStyle(Paint.Style.FILL);
        p.setColor(Color.parseColor("#FF5CAD"));
        c.drawPath(dress, p);
        dot(c, skin, x - w * 0.24f, h * 0.74f, w * 0.06f);
        dot(c, skin, x + w * 0.24f, h * 0.74f, w * 0.06f);
        dot(c, skin, x, h * 0.40f, w * 0.32f);
        p.setColor(Color.parseColor(hair));
        c.drawArc(new RectF(x - w * 0.33f, h * 0.08f, x + w * 0.33f, h * 0.48f), 185, 170, true, p);
        float ey = h * 0.43f;
        if (closed) {
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(w * 0.035f);
            p.setColor(Color.parseColor("#3A1830"));
            c.drawLine(x - w * 0.19f, ey, x - w * 0.07f, ey, p);
            c.drawLine(x + w * 0.07f, ey, x + w * 0.19f, ey, p);
        } else {
            dot(c, "#3A1830", x - w * 0.13f, ey, w * 0.065f);
            dot(c, "#3A1830", x + w * 0.13f, ey, w * 0.065f);
            dot(c, "#FFFFFF", x - w * 0.15f, ey - w * 0.02f, w * 0.024f);
            dot(c, "#FFFFFF", x + w * 0.11f, ey - w * 0.02f, w * 0.024f);
        }
        dot(c, "#FF9EBB", x - w * 0.22f, h * 0.51f, w * 0.045f);
        dot(c, "#FF9EBB", x + w * 0.22f, h * 0.51f, w * 0.045f);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(w * 0.03f);
        p.setColor(Color.parseColor("#C2386F"));
        c.drawArc(new RectF(x - w * 0.07f, h * 0.46f, x + w * 0.07f, h * 0.55f), 20, 140, false, p);
        dot(c, "#FF2E93", x - w * 0.13f, h * 0.10f, w * 0.10f);
        dot(c, "#FF2E93", x + w * 0.13f, h * 0.10f, w * 0.10f);
        dot(c, "#FFC1E3", x, h * 0.10f, w * 0.06f);
    }
}

class IconView extends View {
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint white = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint lens = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int type;

    IconView(Context ctx, int type) {
        super(ctx);
        this.type = type;
        fill.setColor(Color.parseColor("#3D6BFF"));
        white.setColor(Color.WHITE);
        lens.setColor(Color.parseColor("#7AD7FF"));
    }

    @Override
    protected void onDraw(Canvas c) {
        float w = getWidth(), h = getHeight();
        if (type == 0) {
            c.drawRoundRect(new RectF(w * 0.38f, h * 0.26f, w * 0.6f, h * 0.38f), w * 0.04f, w * 0.04f, fill);
            c.drawRoundRect(new RectF(w * 0.2f, h * 0.33f, w * 0.8f, h * 0.7f), w * 0.08f, w * 0.08f, fill);
            c.drawCircle(w * 0.5f, h * 0.515f, w * 0.12f, white);
            c.drawCircle(w * 0.5f, h * 0.515f, w * 0.07f, lens);
            c.drawCircle(w * 0.7f, h * 0.41f, w * 0.022f, white);
        } else {
            c.drawRoundRect(new RectF(w * 0.2f, h * 0.24f, w * 0.8f, h * 0.64f), w * 0.14f, w * 0.14f, fill);
            Path tail = new Path();
            tail.moveTo(w * 0.34f, h * 0.6f);
            tail.lineTo(w * 0.3f, h * 0.78f);
            tail.lineTo(w * 0.5f, h * 0.62f);
            tail.close();
            c.drawPath(tail, fill);
            c.drawCircle(w * 0.36f, h * 0.44f, w * 0.045f, white);
            c.drawCircle(w * 0.5f, h * 0.44f, w * 0.045f, white);
            c.drawCircle(w * 0.64f, h * 0.44f, w * 0.045f, white);
        }
    }
}

class ButterflyView extends View {
    private final Paint wing = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint edge = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint body = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int c1, c2;

    ButterflyView(Context ctx, String a, String b) {
        super(ctx);
        c1 = Color.parseColor(a);
        c2 = Color.parseColor(b);
        setLayerType(LAYER_TYPE_SOFTWARE, null);
        edge.setStyle(Paint.Style.STROKE);
        edge.setColor(Color.WHITE);
        edge.setStrokeWidth(1.2f);
        body.setColor(Color.WHITE);
    }

    @Override
    protected void onDraw(Canvas c) {
        float w = getWidth(), h = getHeight(), cx = w / 2f;
        wing.setShader(new LinearGradient(0, 0, w, h, c1, c2, Shader.TileMode.CLAMP));
        wing.setShadowLayer(w * 0.25f, 0, 0, c2);
        RectF[] r = {
            new RectF(cx - w * 0.48f, h * 0.04f, cx - w * 0.02f, h * 0.58f),
            new RectF(cx + w * 0.02f, h * 0.04f, cx + w * 0.48f, h * 0.58f),
            new RectF(cx - w * 0.38f, h * 0.48f, cx - w * 0.03f, h * 0.96f),
            new RectF(cx + w * 0.03f, h * 0.48f, cx + w * 0.38f, h * 0.96f)};
        for (RectF q : r) {
            c.drawOval(q, wing);
            c.drawOval(q, edge);
        }
        c.drawRoundRect(new RectF(cx - w * 0.04f, h * 0.2f, cx + w * 0.04f, h * 0.9f), w * 0.04f, w * 0.04f, body);
        c.drawLine(cx, h * 0.22f, cx - w * 0.14f, h * 0.02f, edge);
        c.drawLine(cx, h * 0.22f, cx + w * 0.14f, h * 0.02f, edge);
    }
}
