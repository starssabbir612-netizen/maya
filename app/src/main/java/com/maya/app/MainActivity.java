package com.maya.app;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setBackgroundColor(Color.parseColor("#1A0B2E"));

        TextView name = new TextView(this);
        name.setText("মায়া");
        name.setTextSize(64);
        name.setTextColor(Color.parseColor("#FF8AD8"));
        name.setTypeface(Typeface.DEFAULT_BOLD);
        name.setGravity(Gravity.CENTER);

        TextView sub = new TextView(this);
        sub.setText("তোমার নিজের সহকারী");
        sub.setTextSize(20);
        sub.setTextColor(Color.parseColor("#C9B6FF"));
        sub.setGravity(Gravity.CENTER);

        layout.addView(name);
        layout.addView(sub);
        setContentView(layout);
    }
}
