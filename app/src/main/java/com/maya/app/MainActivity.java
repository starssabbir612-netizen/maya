package com.maya.app;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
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

        TextView name = new TextView(this);
        name.setText("Maya");
        name.setTextSize(36);
        name.setTextColor(Color.WHITE);
        name.setTypeface(Typeface.DEFAULT_BOLD);
        name.setShadowLayer(8, 0, 0, Color.parseColor("#FF4DA6"));
        FrameLayout.LayoutParams nameParams = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT);
        nameParams.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        nameParams.topMargin = (int)(130*dens);
        root.addView(name, nameParams);

        final ImageView island = new ImageView(this);
        island.setImageResource(R.drawable.island_open);
        island.setAdjustViewBounds(true);
        FrameLayout.LayoutParams ip = new FrameLayout.LayoutParams(
                (int)(330*dens),
                FrameLayout.LayoutParams.WRAP_CONTENT);
        ip.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        ip.topMargin = (int)(30*dens);
        root.addView(island, ip);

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
