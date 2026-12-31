package com.maya.app;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.graphics.Color;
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

        setContentView(root);
    }
}
