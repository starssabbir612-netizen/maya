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
        name.setText("মায়া");
        name.setTextSize(36);
        name.setTextColor(Color.WHITE);
        name.setTypeface(Typeface.DEFAULT_BOLD);
        name.setShadowLayer(8, 0, 0, Color.parseColor("#7B2FF7"));
        FrameLayout.LayoutParams nameParams = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT);
        nameParams.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        nameParams.topMargin = 120;
        root.addView(name, nameParams);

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
