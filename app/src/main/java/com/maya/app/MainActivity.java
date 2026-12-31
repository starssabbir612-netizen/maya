package com.maya.app;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        FrameLayout root = new FrameLayout(this);

        ImageView bg = new ImageView(this);
        bg.setImageResource(R.drawable.maya_bg);
        bg.setScaleType(ImageView.ScaleType.CENTER_CROP);
        root.addView(bg, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));

        TextView name = new TextView(this);
        name.setText("Maya");
        name.setTextSize(36);
        name.setTextColor(Color.WHITE);
        name.setTypeface(Typeface.DEFAULT_BOLD);
        name.setShadowLayer(8, 0, 0, Color.parseColor("#7B2FF7"));
        FrameLayout.LayoutParams nameParams = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT);
        nameParams.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        nameParams.topMargin = 260;
        root.addView(name, nameParams);
        float dens = getResources().getDisplayMetrics().density;

LinearLayout island = new LinearLayout(this);
island.setOrientation(LinearLayout.HORIZONTAL);
island.setGravity(Gravity.CENTER_VERTICAL);
island.setPadding((int)(16*dens), (int)(6*dens), (int)(12*dens), (int)(6*dens));
GradientDrawable pill = new GradientDrawable();
pill.setColor(Color.parseColor("#E6000000"));
pill.setCornerRadius(40*dens);
pill.setStroke((int)(2*dens), Color.parseColor("#FF4FA3"));
island.setBackground(pill);

LinearLayout waves = new LinearLayout(this);
waves.setGravity(Gravity.CENTER_VERTICAL);
int[] hs = {10, 22, 14, 28, 16, 24, 12};
for (int i = 0; i < hs.length; i++) {
    View bar = new View(this);
    bar.setBackgroundColor(Color.parseColor("#FF4FA3"));
    LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams((int)(3*dens), (int)(hs[i]*dens));
    bp.setMargins((int)(2*dens), 0, (int)(2*dens), 0);
    waves.addView(bar, bp);
    ObjectAnimator a = ObjectAnimator.ofFloat(bar, "scaleY", 1f, 0.3f);
    a.setDuration(300 + i * 70);
    a.setRepeatMode(ValueAnimator.REVERSE);
    a.setRepeatCount(ValueAnimator.INFINITE);
    a.start();
}
island.addView(waves);

final TextView eyes = new TextView(this);
eyes.setText("◕  ◕");
eyes.setTextSize(18);
eyes.setTextColor(Color.WHITE);
eyes.setPadding((int)(14*dens), 0, (int)(14*dens), 0);
island.addView(eyes);

TextView doll = new TextView(this);
doll.setText("🎀");
doll.setTextSize(22);
island.addView(doll);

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
ip.topMargin = (int)(36*dens);
root.addView(island, ip);
        TextView mic = new TextView(this);
        mic.setText("🎤");
        mic.setTextSize(40);
        mic.setGravity(Gravity.CENTER);
        mic.setBackgroundColor(Color.parseColor("#CC7B2FF7"));
        FrameLayout.LayoutParams micParams = new FrameLayout.LayoutParams(220, 220);
        micParams.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
        micParams.bottomMargin = 120;
        root.addView(mic, micParams);

        setContentView(root);
    }
}
