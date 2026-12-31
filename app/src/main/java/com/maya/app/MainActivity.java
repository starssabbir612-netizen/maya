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

        // Thin sound lines: they move only while talking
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

        TextView ribbon = new TextView(this);
        ribbon.setText("\uD83C\uDF80");
        ribbon.setTextSize(20);
        island.addView(ribbon);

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

        // Round blue mic with thin lines inside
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

        // Tap mic: lines start moving (talking). Tap again: they stop.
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
        setLayerType(LAYER_TYPE_SOFTWARE, null);
        edge.setStyle(Paint.Style.STROKE);
        edge.setColor(Color.WHITE);
        edge.setStrokeWidth(1.2f);
        body.setColor(Color.WHITE);
    }

    @Override
    protected void onDraw(Canvas c) {
        float w = getWidth();
        float h = getHeight();
        float cx = w / 2f;
        wing.setShader(new LinearGradient(0, 0, w, h, c1, c2, Shader.TileMode.CLAMP));
        wing.setShadowLayer(w * 0.25f, 0, 0, c2);

        RectF ul = new RectF(cx - w * 0.48f, h * 0.04f, cx - w * 0.02f, h * 0.58f);
        RectF ur = new RectF(cx + w * 0.02f, h * 0.04f, cx + w * 0.48f, h * 0.58f);
        RectF ll = new RectF(cx - w * 0.38f, h * 0.48f, cx - w * 0.03f, h * 0.96f);
        RectF lr = new RectF(cx + w * 0.03f, h * 0.48f, cx + w * 0.38f, h * 0.96f);

        c.drawOval(ul, wing);
        c.drawOval(ur, wing);
        c.drawOval(ll, wing);
        c.drawOval(lr, wing);
        c.drawOval(ul, edge);
        c.drawOval(ur, edge);
        c.drawOval(ll, edge);
        c.drawOval(lr, edge);

        c.drawRoundRect(new RectF(cx - w * 0.04f, h * 0.2f, cx + w * 0.04f, h * 0.9f),
                w * 0.04f, w * 0.04f, body);
        c.drawLine(cx, h * 0.22f, cx - w * 0.14f, h * 0.02f, edge);
        c.drawLine(cx, h * 0.22f, cx + w * 0.14f, h * 0.02f, edge);
    }
}
