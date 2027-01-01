package com.maya.app;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);

        FrameLayout root = new FrameLayout(this);
        float dens = getResources().getDisplayMetrics().density;

        ImageView bg = new ImageView(this);
        bg.setImageResource(R.drawable.maya_bg);
        bg.setScaleType(ImageView.ScaleType.CENTER_CROP);
        root.addView(bg, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));

        // ===== Top island =====
        LinearLayout island = new LinearLayout(this);
        island.setOrientation(LinearLayout.HORIZONTAL);
        island.setGravity(Gravity.CENTER);
        island.setPadding((int)(14*dens), (int)(5*dens), (int)(14*dens), (int)(5*dens));
        GradientDrawable pill = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{Color.parseColor("#F23A0D2A"),
                          Color.parseColor("#F2120A14"),
                          Color.parseColor("#F23A0D2A")});
        pill.setCornerRadius(40*dens);
        pill.setStroke((int)(2*dens), Color.parseColor("#FF6FC0"));
        island.setBackground(pill);
        island.setElevation(14*dens);

        ButterflyView fly1 = new ButterflyView(this, "#FFC1E3", "#C77DFF");
        LinearLayout.LayoutParams f1 = new LinearLayout.LayoutParams(
                (int)(34*dens), (int)(28*dens));
        f1.rightMargin = (int)(8*dens);
        island.addView(fly1, f1);

        final ArrayList<ObjectAnimator> waveAnims = new ArrayList<ObjectAnimator>();

        LinearLayout waves = new LinearLayout(this);
        waves.setGravity(Gravity.CENTER_VERTICAL);
        int[] hs = {6, 10, 16, 22, 14, 24, 12, 20, 9, 16, 11, 7};
        for (int i = 0; i < hs.length; i++) {
            View bar = new View(this);
            GradientDrawable round = new GradientDrawable(
                    GradientDrawable.Orientation.TOP_BOTTOM,
                    new int[]{Color.parseColor("#FFC1E3"),
                              Color.parseColor("#FF3D9A")});
            round.setCornerRadius(2*dens);
            bar.setBackground(round);
            int bw = Math.max(2, (int)(1.5f*dens));
            LinearLayout.LayoutParams bl = new LinearLayout.LayoutParams(
                    bw, (int)(hs[i]*dens));
            bl.setMargins((int)(1.5f*dens), 0, (int)(1.5f*dens), 0);
            waves.addView(bar, bl);
            bar.setScaleY(0.2f);
            ObjectAnimator a = ObjectAnimator.ofFloat(bar, "scaleY", 0.2f, 1.2f);
            a.setDuration(220 + i * 40);
            a.setRepeatCount(ValueAnimator.INFINITE);
            a.setRepeatMode(ValueAnimator.REVERSE);
            waveAnims.add(a);
        }
        island.addView(waves);

        final TextView eyes = new TextView(this);
        eyes.setText("\u25D5 \u203F \u25D5");
        eyes.setTextSize(18);
        eyes.setTextColor(Color.WHITE);
        eyes.setShadowLayer(10*dens, 0, 0, Color.parseColor("#FF4DA6"));
        eyes.setPadding((int)(14*dens), 0, (int)(14*dens), 0);
        island.addView(eyes);

        DollView doll = new DollView(this);
        island.addView(doll, new LinearLayout.LayoutParams(
                (int)(40*dens), (int)(48*dens)));

        ButterflyView fly2 = new ButterflyView(this, "#FFB3DC", "#7AD7FF");
        LinearLayout.LayoutParams f2 = new LinearLayout.LayoutParams(
                (int)(34*dens), (int)(28*dens));
        f2.leftMargin = (int)(8*dens);
        island.addView(fly2, f2);

        View[] flies = {fly1, fly2};
        for (View f : flies) {
            ObjectAnimator flap = ObjectAnimator.ofFloat(f, "scaleX", 1f, 0.7f);
            flap.setDuration(320);
            flap.setRepeatCount(ValueAnimator.INFINITE);
            flap.setRepeatMode(ValueAnimator.REVERSE);
            flap.start();
        }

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

        FrameLayout.LayoutParams ip = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT);
        ip.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        ip.topMargin = (int)(2*dens);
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

        LinearLayout nameRow = new LinearLayout(this);
        nameRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView starL = new TextView(this);
        starL.setText("\u2726");
        starL.setTextSize(16);
        starL.setTextColor(Color.parseColor("#FFB3DC"));
        starL.setPadding(0, 0, (int)(8*dens), 0);
        nameRow.addView(starL);

        TextView name = new TextView(this);
        name.setText("MAYA");
        name.setTextSize(32);
        name.setTypeface(Typeface.create("serif", Typeface.BOLD_ITALIC));
        name.setLetterSpacing(0.18f);
        name.setTextColor(Color.parseColor("#FFD9EE"));
        name.setShadowLayer(14*dens, 0, 0, Color.parseColor("#FF2E93"));
        name.getPaint().setShader(new LinearGradient(
                0, 0, 150*dens, 0,
                new int[]{Color.parseColor("#FFFFFF"),
                          Color.parseColor("#FFB3DC"),
                          Color.parseColor("#FF6FC0")},
                null, Shader.TileMode.CLAMP));
        nameRow.addView(name);

        TextView starR = new TextView(this);
        starR.setText("\u2726");
        starR.setTextSize(16);
        starR.setTextColor(Color.parseColor("#FFB3DC"));
        starR.setPadding((int)(8*dens), 0, 0, 0);
        nameRow.addView(starR);

        nameBox.addView(nameRow);

        View swirl = new View(this);
        GradientDrawable lineBg = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{Color.TRANSPARENT,
                          Color.parseColor("#FF6FC0"),
                          Color.TRANSPARENT});
        lineBg.setCornerRadius(2*dens);
        swirl.setBackground(lineBg);
        LinearLayout.LayoutParams sl = new LinearLayout.LayoutParams(
                (int)(170*dens), (int)(2*dens));
        sl.topMargin = (int)(2*dens);
        nameBox.addView(swirl, sl);

        ObjectAnimator pulse = ObjectAnimator.ofFloat(nameBox, "alpha", 0.75f, 1f);
        pulse.setDuration(1400);
        pulse.setRepeatCount(ValueAnimator.INFINITE);
        pulse.setRepeatMode(ValueAnimator.REVERSE);
        pulse.start();

        ObjectAnimator twinkle = ObjectAnimator.ofFloat(starL, "scaleX", 0.6f, 1.3f);
        twinkle.setDuration(900);
        twinkle.setRepeatCount(ValueAnimator.INFINITE);
        twinkle.setRepeatMode(ValueAnimator.REVERSE);
        twinkle.start();
        ObjectAnimator twinkle2 = ObjectAnimator.ofFloat(starR, "scaleX", 1.3f, 0.6f);
        twinkle2.setDuration(900);
        twinkle2.setRepeatCount(ValueAnimator.INFINITE);
        twinkle2.setRepeatMode(ValueAnimator.REVERSE);
        twinkle2.start();

        FrameLayout.LayoutParams np = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT);
        np.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        np.topMargin = (int)(50*dens);
        root.addView(nameBox, np);

        // ===== Chat bar (hidden until chat button is tapped) =====
        final LinearLayout chatBar = new LinearLayout(this);
        chatBar.setOrientation(LinearLayout.HORIZONTAL);
        chatBar.setGravity(Gravity.CENTER_VERTICAL);
        chatBar.setPadding((int)(16*dens), (int)(4*dens), (int)(8*dens), (int)(4*dens));
        GradientDrawable barBg = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{Color.parseColor("#F20D1B3A"),
                          Color.parseColor("#F2100A24"),
                          Color.parseColor("#F20D1B3A")});
        barBg.setCornerRadius(40*dens);
        barBg.setStroke((int)(2*dens), Color.parseColor("#6FB5FF"));
        chatBar.setBackground(barBg);
        chatBar.setElevation(14*dens);
        chatBar.setVisibility(View.GONE);

        EditText input = new EditText(this);
        input.setHint("Maya, say something...");
        input.setHintTextColor(Color.parseColor("#B0BFDFFF"));
        input.setTextColor(Color.parseColor("#E6F1FF"));
        input.setTextSize(16);
        input.setBackground(null);
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        chatBar.addView(input, new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        TextView sendBtn = new TextView(this);
        sendBtn.setText("\u27A4");
        sendBtn.setTextSize(22);
        sendBtn.setTextColor(Color.parseColor("#7AD7FF"));
        sendBtn.setGravity(Gravity.CENTER);
        chatBar.addView(sendBtn, new LinearLayout.LayoutParams(
                (int)(44*dens), (int)(44*dens)));

        FrameLayout.LayoutParams cp = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT);
        cp.gravity = Gravity.BOTTOM;
        cp.setMargins((int)(14*dens), 0, (int)(14*dens), (int)(110*dens));
        root.addView(chatBar, cp);

        // ===== Bottom row: camera | round mic | chat =====
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER);

        CameraIconView camBtn = new CameraIconView(this);
        camBtn.setBackground(sideCircle(dens));
        camBtn.setElevation(8*dens);
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                (int)(48*dens), (int)(48*dens));
        clp.rightMargin = (int)(26*dens);
        row.addView(camBtn, clp);

        final LinearLayout micBtn = new LinearLayout(this);
        micBtn.setOrientation(LinearLayout.HORIZONTAL);
        micBtn.setGravity(Gravity.CENTER);
        GradientDrawable micBg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{Color.parseColor("#7AD7FF"),
                          Color.parseColor("#3D6BFF")});
        micBg.setShape(GradientDrawable.OVAL);
        micBg.setStroke((int)(2*dens), Color.WHITE);
        micBtn.setBackground(micBg);
        micBtn.setElevation(12*dens);
        int[] mh = {8, 14, 22, 30, 22, 14, 8};
        for (int i = 0; i < mh.length; i++) {
            View mb = new View(this);
            GradientDrawable r = new GradientDrawable();
            r.setColor(Color.WHITE);
            r.setCornerRadius(2*dens);
            mb.setBackground(r);
            int mw = Math.max(2, (int)(2*dens));
            LinearLayout.LayoutParams ml = new LinearLayout.LayoutParams(
                    mw, (int)(mh[i]*dens));
            ml.setMargins((int)(1.5f*dens), 0, (int)(1.5f*dens), 0);
            micBtn.addView(mb, ml);
            mb.setScaleY(0.25f);
            ObjectAnimator ma = ObjectAnimator.ofFloat(mb, "scaleY", 0.25f, 1.1f);
            ma.setDuration(240 + i * 50);
            ma.setRepeatCount(ValueAnimator.INFINITE);
            ma.setRepeatMode(ValueAnimator.REVERSE);
            waveAnims.add(ma);
        }
        row.addView(micBtn, new LinearLayout.LayoutParams(
                (int)(64*dens), (int)(64*dens)));

        final boolean[] talking = new boolean[]{false};
        micBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                talking[0] = !talking[0];
                for (ObjectAnimator an : waveAnims) {
                    if (talking[0]) {
                        an.start();
                    } else {
                        an.cancel();
                        ((View) an.getTarget()).setScaleY(0.25f);
                    }
                }
            }
        });

        ChatIconView chatBtn = new ChatIconView(this);
        chatBtn.setBackground(sideCircle(dens));
        chatBtn.setElevation(8*dens);
        LinearLayout.LayoutParams chlp = new LinearLayout.LayoutParams(
                (int)(48*dens), (int)(48*dens));
        chlp.leftMargin = (int)(26*dens);
        row.addView(chatBtn, chlp);

        chatBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (chatBar.getVisibility() == View.VISIBLE) {
                    chatBar.setVisibility(View.GONE);
                } else {
                    chatBar.setVisibility(View.VISIBLE);
                }
            }
        });

        FrameLayout.LayoutParams rp = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT);
        rp.gravity = Gravity.BOTTOM;
        rp.bottomMargin = (int)(22*dens);
        root.addView(row, rp);

        // ===== Corner buttons: three dots (left), gear (right) =====
        TextView menuBtn = new TextView(this);
        menuBtn.setText("\u22EE");
        menuBtn.setTextSize(26);
        menuBtn.setTextColor(Color.WHITE);
        menuBtn.setGravity(Gravity.CENTER);
        GradientDrawable menuBg = new GradientDrawable();
        menuBg.setShape(GradientDrawable.OVAL);
        menuBg.setColor(Color.parseColor("#CC120A14"));
        menuBg.setStroke((int)(2*dens), Color.parseColor("#FF6FC0"));
        menuBtn.setBackground(menuBg);
        menuBtn.setElevation(10*dens);
        FrameLayout.LayoutParams mp = new FrameLayout.LayoutParams(
                (int)(44*dens), (int)(44*dens));
        mp.gravity = Gravity.TOP | Gravity.LEFT;
        mp.leftMargin = (int)(12*dens);
        mp.topMargin = (int)(8*dens);
        root.addView(menuBtn, mp);

        TextView gearBtn = new TextView(this);
        gearBtn.setText("\u2699");
        gearBtn.setTextSize(24);
        gearBtn.setTextColor(Color.WHITE);
        gearBtn.setGravity(Gravity.CENTER);
        GradientDrawable gearBg = new GradientDrawable();
        gearBg.setShape(GradientDrawable.OVAL);
        gearBg.setColor(Color.parseColor("#CC120A14"));
        gearBg.setStroke((int)(2*dens), Color.parseColor("#FF6FC0"));
        gearBtn.setBackground(gearBg);
        gearBtn.setElevation(10*dens);
        FrameLayout.LayoutParams gp = new FrameLayout.LayoutParams(
                (int)(44*dens), (int)(44*dens));
        gp.gravity = Gravity.TOP | Gravity.RIGHT;
        gp.rightMargin = (int)(12*dens);
        gp.topMargin = (int)(8*dens);
        root.addView(gearBtn, gp);

        setContentView(root);
    }

    private GradientDrawable sideCircle(float dens) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.OVAL);
        g.setColor(Color.parseColor("#E6EAF4FF"));
        g.setStroke((int)(2*dens), Color.parseColor("#5B8CFF"));
        return g;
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

    DollView(Context c) {
        super(c);
    }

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

    private void circle(Canvas c, String color, float x, float y, float r) {
        p.setStyle(Paint.Style.FILL);
        p.setColor(Color.parseColor(color));
        c.drawCircle(x, y, r, p);
    }

    @Override
    protected void onDraw(Canvas c) {
        float w = getWidth();
        float h = getHeight();
        float x = w / 2f;
        String hair = "#5A2E22";
        String skin = "#FFE0CC";

        circle(c, hair, x - w * 0.37f, h * 0.48f, w * 0.13f);
        circle(c, hair, x + w * 0.37f, h * 0.48f, w * 0.13f);
        circle(c, hair, x, h * 0.34f, w * 0.40f);

        circle(c, skin, x - w * 0.10f, h * 0.92f, w * 0.07f);
        circle(c, skin, x + w * 0.10f, h * 0.92f, w * 0.07f);

        Path dress = new Path();
        dress.moveTo(x - w * 0.12f, h * 0.62f);
        dress.lineTo(x + w * 0.12f, h * 0.62f);
        dress.lineTo(x + w * 0.28f, h * 0.90f);
        dress.lineTo(x - w * 0.28f, h * 0.90f);
        dress.close();
        p.setStyle(Paint.Style.FILL);
        p.setColor(Color.parseColor("#FF5CAD"));
        c.drawPath(dress, p);

        circle(c, skin, x - w * 0.24f, h * 0.74f, w * 0.06f);
        circle(c, skin, x + w * 0.24f, h * 0.74f, w * 0.06f);

        circle(c, skin, x, h * 0.40f, w * 0.32f);
        p.setStyle(Paint.Style.FILL);
        p.setColor(Color.parseColor(hair));
        c.drawArc(new RectF(x - w * 0.33f, h * 0.08f, x + w * 0.33f, h * 0.48f),
                185, 170, true, p);

        float ey = h * 0.43f;
        if (closed) {
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(w * 0.035f);
            p.setColor(Color.parseColor("#3A1830"));
            c.drawLine(x - w * 0.19f, ey, x - w * 0.07f, ey, p);
            c.drawLine(x + w * 0.07f, ey, x + w * 0.19f, ey, p);
        } else {
            circle(c, "#3A1830", x - w * 0.13f, ey, w * 0.065f);
            circle(c, "#3A1830", x + w * 0.13f, ey, w * 0.065f);
            circle(c, "#FFFFFF", x - w * 0.15f, ey - w * 0.02f, w * 0.024f);
            circle(c, "#FFFFFF", x + w * 0.11f, ey - w * 0.02f, w * 0.024f);
        }

        circle(c, "#FF9EBB", x - w * 0.22f, h * 0.51f, w * 0.045f);
        circle(c, "#FF9EBB", x + w * 0.22f, h * 0.51f, w * 0.045f);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(w * 0.03f);
        p.setColor(Color.parseColor("#C2386F"));
        c.drawArc(new RectF(x - w * 0.07f, h * 0.46f, x + w * 0.07f, h * 0.55f),
                20, 140, false, p);

        circle(c, "#FF2E93", x - w * 0.13f, h * 0.10f, w * 0.10f);
        circle(c, "#FF2E93", x + w * 0.13f, h * 0.10f, w * 0.10f);
        circle(c, "#FFC1E3", x, h * 0.10f, w * 0.06f);
    }
}

class CameraIconView extends View {
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint white = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint lens = new Paint(Paint.ANTI_ALIAS_FLAG);

    CameraIconView(Context ctx) {
        super(ctx);
        fill.setColor(Color.parseColor("#3D6BFF"));
        white.setColor(Color.WHITE);
        lens.setColor(Color.parseColor("#7AD7FF"));
    }

    @Override
    protected void onDraw(Canvas c) {
        float w = getWidth();
        float h = getHeight();
        c.drawRoundRect(new RectF(w * 0.38f, h * 0.26f, w * 0.6f, h * 0.38f),
                w * 0.04f, w * 0.04f, fill);
        c.drawRoundRect(new RectF(w * 0.2f, h * 0.33f, w * 0.8f, h * 0.7f),
                w * 0.08f, w * 0.08f, fill);
        c.drawCircle(w * 0.5f, h * 0.515f, w * 0.12f, white);
        c.drawCircle(w * 0.5f, h * 0.515f, w * 0.07f, lens);
        c.drawCircle(w * 0.7f, h * 0.41f, w * 0.022f, white);
    }
}

class ChatIconView extends View {
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dot = new Paint(Paint.ANTI_ALIAS_FLAG);

    ChatIconView(Context ctx) {
        super(ctx);
        fill.setColor(Color.parseColor("#3D6BFF"));
        dot.setColor(Color.WHITE);
    }

    @Override
    protected void onDraw(Canvas c) {
        float w = getWidth();
        float h = getHeight();
        c.drawRoundRect(new RectF(w * 0.2f, h * 0.24f, w * 0.8f, h * 0.64f),
                w * 0.14f, w * 0.14f, fill);
        Path tail = new Path();
        tail.moveTo(w * 0.34f, h * 0.6f);
        tail.lineTo(w * 0.3f, h * 0.78f);
        tail.lineTo(w * 0.5f, h * 0.62f);
        tail.close();
        c.drawPath(tail, fill);
        c.drawCircle(w * 0.36f, h * 0.44f, w * 0.045f, dot);
        c.drawCircle(w * 0.5f, h * 0.44f, w * 0.045f, dot);
        c.drawCircle(w * 0.64f, h * 0.44f, w * 0.045f, dot);
    }
}

class ButterflyView extends View {
    private final Paint wing = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint edge = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint body = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int c1;
    private final int c2;

    ButterflyView(Context ctx, String a, String b) {
        super(ctx);
        c1 = Color.parseColor(a);
        c2 = Color.parseColor(b);
