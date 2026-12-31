package com.maya.app;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        FrameLayout root = new FrameLayout(this);
        float dens = getResources().getDisplayMetrics().density;

        ImageView bg = new ImageView(this);
        bg.setImageResource(R.drawable.maya_bg);
        bg.setScaleType(ImageView.ScaleType.CENTER_CROP);
        root.addView(bg, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));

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

        TextView fly1 = new TextView(this);
        fly1.setText("\uD83E\uDD8B");
        fly1.setTextSize(18);
        fly1.setPadding(0, 0, (int)(8*dens), 0);
        island.addView(fly1);

        LinearLayout waves = new LinearLayout(this);
        waves.setGravity(Gravity.CENTER_VERTICAL);
        int[] hs = {8, 18, 12, 24, 14, 20, 10};
        for (int i = 0; i < hs.length; i++) {
            View bar = new View(this);
            GradientDrawable round = new GradientDrawable(
                    GradientDrawable.Orientation.TOP_BOTTOM,
                    new int[]{Color.parseColor("#FFC1E3"),
                              Color.parseColor("#FF3D9A")});
            round.setCornerRadius(4*dens);
            bar.setBackground(round);
            LinearLayout.LayoutParams bl = new LinearLayout.LayoutParams(
                    (int)(3*dens), (int)(hs[i]*dens));
            bl.setMargins((int)(2*dens), 0, (int)(2*dens), 0);
            waves.addView(bar, bl);
            ObjectAnimator a = ObjectAnimator.ofFloat(bar, "scaleY", 0.3f, 1.2f);
            a.setDuration(300 + i * 70);
            a.setRepeatCount(ValueAnimator.INFINITE);
            a.setRepeatMode(ValueAnimator.REVERSE);
            a.start();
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

        TextView fly2 = new TextView(this);
        fly2.setText("\uD83E\uDD8B");
        fly2.setTextSize(18);
        fly2.setPadding((int)(8*dens), 0, 0, 0);
        island.addView(fly2);

        TextView[] flies = {fly1, fly2};
        for (TextView f : flies) {
            ObjectAnimator flap = ObjectAnimator.ofFloat(f, "rotationY", 0f, 65f);
            flap.setDuration(350);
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

        // ---- Designed name under the island ----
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

        setContentView(root);
    }
}
