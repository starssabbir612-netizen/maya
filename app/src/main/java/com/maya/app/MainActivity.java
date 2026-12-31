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
        island.setGravity(Gravity.CENTER_VERTICAL);
        island.setPadding((int)(18*dens), (int)(8*dens), (int)(18*dens), (int)(8*dens));
        GradientDrawable pill = new GradientDrawable();
        pill.setColor(Color.parseColor("#F2120A14"));
        pill.setCornerRadius(40*dens);
        pill.setStroke((int)(3*dens), Color.parseColor("#FF4DA6"));
        island.setBackground(pill);
        island.setElevation(12*dens);

        LinearLayout waves = new LinearLayout(this);
        waves.setGravity(Gravity.CENTER_VERTICAL);
        int[] hs = {10, 22, 14, 28, 16, 24, 12};
        for (int i = 0; i < hs.length; i++) {
            View bar = new View(this);
            bar.setBackgroundColor(Color.parseColor("#FF4DA6"));
            LinearLayout.LayoutParams bl = new LinearLayout.LayoutParams((int)(4*dens), (int)(hs[i]*dens));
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
        eyes.setText("\u25D5  \u25D5");
        eyes.setTextSize(20);
        eyes.setTextColor(Color.WHITE);
        eyes.setPadding((int)(16*dens), 0, (int)(16*dens), 0);
        island.addView(eyes);

        TextView ribbon = new TextView(this);
        ribbon.setText("\uD83C\uDF80");
        ribbon.setTextSize(24);
        island.addView(ribbon);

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
        ip.topMargin = (int)(24*dens);
        root.addView(island, ip);

        setContentView(root);
    }
}
