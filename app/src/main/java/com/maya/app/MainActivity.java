package com.maya.app;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.view.Gravity;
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

        final ImageView island = new ImageView(this);
        island.setImageResource(R.drawable.island_open);
        island.setAdjustViewBounds(true);
        island.setScaleType(ImageView.ScaleType.FIT_CENTER);
        FrameLayout.LayoutParams ip = new FrameLayout.LayoutParams(
                (int)(380*dens),
                FrameLayout.LayoutParams.WRAP_CONTENT);
        ip.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        ip.topMargin = (int)(10*dens);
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
