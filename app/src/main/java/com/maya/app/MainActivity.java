package com.maya.app;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.os.Bundle;
import android.os.Handler;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;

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

        FrameLayout box = new FrameLayout(this);
        Paint screenPaint = new Paint();
        screenPaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SCREEN));
        box.setLayerType(View.LAYER_TYPE_HARDWARE, screenPaint);
        FrameLayout.LayoutParams bp = new FrameLayout.LayoutParams(
                (int)(380*dens),
                FrameLayout.LayoutParams.WRAP_CONTENT);
        bp.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        bp.topMargin = 0;
        root.addView(box, bp);

        final ImageView island = new ImageView(this);
        island.setImageResource(R.drawable.island_open);
        island.setAdjustViewBounds(true);
        island.setScaleType(ImageView.ScaleType.FIT_CENTER);
        box.addView(island, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT));

        View leftWave = new View(this);
        leftWave.setBackgroundColor(Color.parseColor("#FF4DA6"));
        FrameLayout.LayoutParams lw = new FrameLayout.LayoutParams((int)(50*dens), (int)(22*dens));
        lw.gravity = Gravity.TOP | Gravity.LEFT;
        lw.leftMargin = (int)(70*dens);
        lw.topMargin = (int)(60*dens);
        box.addView(leftWave, lw);
        ObjectAnimator la = ObjectAnimator.ofFloat(leftWave, "scaleY", 0.3f, 1.4f);
        la.setDuration(400);
        la.setRepeatCount(ValueAnimator.INFINITE);
        la.setRepeatMode(ValueAnimator.REVERSE);
        la.start();

        View rightWave = new View(this);
        rightWave.setBackgroundColor(Color.parseColor("#FF4DA6"));
        FrameLayout.LayoutParams rw = new FrameLayout.LayoutParams((int)(50*dens), (int)(22*dens));
        rw.gravity = Gravity.TOP | Gravity.RIGHT;
        rw.rightMargin = (int)(70*dens);
        rw.topMargin = (int)(60*dens);
        box.addView(rightWave, rw);
        ObjectAnimator ra = ObjectAnimator.ofFloat(rightWave, "scaleY", 1.4f, 0.3f);
        ra.setDuration(400);
        ra.setRepeatCount(ValueAnimator.INFINITE);
        ra.setRepeatMode(ValueAnimator.REVERSE);
        ra.start();

        final Handler h = new Handler();
        final Runnable[] blink = new Runnable[1];
        blink[0] = new Runnable() {
            public void run() {
                island.setImageResource(R.drawable.island_closed);
                h.postDelayed(new Runnable() {
                    public void run() {
                        island.setImageResource(R.drawable.island_open);
                    }
                }, 150);
                h.postDelayed(blink[0], 3000);
            }
        };
        h.postDelayed(blink[0], 3000);

        setContentView(root);
    }
}
