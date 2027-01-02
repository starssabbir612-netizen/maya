package com.maya.app;

import android.Manifest;
import android.animation.*;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.os.*;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.text.InputType;
import android.view.*;
import android.widget.*;
import java.util.ArrayList;
import java.io.File;
import java.io.*;
import java.net.*;
import org.json.*;

public class MainActivity extends Activity {
    float d;
    android.media.MediaPlayer edgePlayer;
    SpeechRecognizer sr;
    boolean talking = false;
    final Handler hh = new Handler();
    android.speech.tts.TextToSpeech tts;
    final ArrayList<ObjectAnimator> anims = new ArrayList<ObjectAnimator>();
    android.media.AudioTrack player;
    int turn = 0;

    void stopVoice() {
        muteMusic(false);
        turn++;
        hh.removeCallbacksAndMessages(null);
        if (player != null) { player.release(); player = null; }
        if (edgePlayer != null) { try { edgePlayer.release(); } catch (Exception ignored) {} edgePlayer = null; }
        if (tts != null) tts.stop();
    }

    void resume() {
        if (talking) restartSoon(300);
    }

    int dp(float v) { return (int) (v * d); }

    void muteBeep(boolean mute) {
        android.media.AudioManager am = (android.media.AudioManager) getSystemService(AUDIO_SERVICE);
        int[] streams = {android.media.AudioManager.STREAM_SYSTEM, android.media.AudioManager.STREAM_NOTIFICATION, android.media.AudioManager.STREAM_ALARM, android.media.AudioManager.STREAM_RING};
        for (int s : streams) {
            try {
                am.adjustStreamVolume(s, mute ? android.media.AudioManager.ADJUST_MUTE : android.media.AudioManager.ADJUST_UNMUTE, 0);
            } catch (SecurityException ignored) {}
        }
    }

    void myBeep() {
        if (true) return;
        try {
            final android.media.ToneGenerator tg = new android.media.ToneGenerator(android.media.AudioManager.STREAM_ALARM, 80);
            tg.startTone(android.media.ToneGenerator.TONE_PROP_BEEP, 150);
            hh.postDelayed(new Runnable() {
                public void run() { tg.release(); }
            }, 400);
        } catch (Exception ignored) {}
    }

    GradientDrawable shape(boolean oval, int color, int stroke, float radius) {
        GradientDrawable g = new GradientDrawable();
        if (oval) g.setShape(GradientDrawable.OVAL);
        g.setColor(color);
        g.setCornerRadius(radius * d);
        g.setStroke(dp(2), stroke);
        return g;
    }

    LinearLayout.LayoutParams lp(float w, float h) {
        return new LinearLayout.LayoutParams(dp(w), dp(h));
    }

    ObjectAnimator loop(View v, String prop, float a, float b, long ms) {
        ObjectAnimator o = ObjectAnimator.ofFloat(v, prop, a, b);
        o.setDuration(ms);
        o.setRepeatCount(ValueAnimator.INFINITE);
        o.setRepeatMode(ValueAnimator.REVERSE);
        return o;
    }

    void corner(FrameLayout root, String t, float size, int grav) {
        TextView b = new TextView(this);
        b.setText(t);
        b.setTextSize(size);
        b.setTextColor(Color.WHITE);
        b.setGravity(Gravity.CENTER);
        b.setBackground(shape(true, Color.parseColor("#CC120A14"), Color.parseColor("#FF6FC0"), 0));
        b.setElevation(dp(10));
        FrameLayout.LayoutParams p = new FrameLayout.LayoutParams(dp(38), dp(38));
        p.gravity = Gravity.TOP | grav;
        p.setMargins(dp(10), dp(10), dp(10), 0);
        root.addView(b, p);
    }

    void setWaves(boolean on) {
        talking = on;
        muteBeep(on);
        for (ObjectAnimator an : anims) {
            if (on) {
                an.start();
            } else {
                an.cancel();
                ((View) an.getTarget()).setScaleY(0.25f);
            }
        }
    }

    void restartSoon(long ms) {
        hh.postDelayed(new Runnable() {
            public void run() {
                if (talking) startListening();
            }
        }, ms);
    }
    void speakEleven(final String text) {
        final int my = turn;
        new Thread(new Runnable() {
            public void run() {
                try {
                    URL u = new URL("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash-preview-tts:generateContent?key=" + Keys.GEMINI);
                    HttpURLConnection c = (HttpURLConnection) u.openConnection();
                    c.setRequestMethod("POST");
                    c.setRequestProperty("Content-Type", "application/json");
                    c.setDoOutput(true);
                    JSONObject voice = new JSONObject().put("prebuiltVoiceConfig", new JSONObject().put("voiceName", "Kore"));
                    JSONObject speech = new JSONObject().put("voiceConfig", voice).put("languageCode", "bn-IN");
                    JSONObject gen = new JSONObject().put("responseModalities", new JSONArray().put("AUDIO")).put("speechConfig", speech);
                    JSONObject part = new JSONObject().put("text", text);
                    JSONObject body = new JSONObject()
                            .put("contents", new JSONArray().put(new JSONObject().put("parts", new JSONArray().put(part))))
                            .put("generationConfig", gen);
                    OutputStream os = c.getOutputStream();
                    os.write(body.toString().getBytes("UTF-8"));
                    os.close();
                    int code = c.getResponseCode();
                    if (code >= 400) throw new Exception("gemini tts " + code);
                    BufferedReader br = new BufferedReader(new InputStreamReader(c.getInputStream(), "UTF-8"));
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = br.readLine()) != null) sb.append(line);
                    String b64 = new JSONObject(sb.toString()).getJSONArray("candidates").getJSONObject(0)
                            .getJSONObject("content").getJSONArray("parts").getJSONObject(0)
                            .getJSONObject("inlineData").getString("data");
                    final byte[] pcm = android.util.Base64.decode(b64, android.util.Base64.DEFAULT);
                    hh.post(new Runnable() {
                        public void run() {
                            if (my != turn) return;
                            try {
                                int rate = 24000;
                                final android.media.AudioTrack at = new android.media.AudioTrack.Builder()
                                        .setAudioAttributes(new android.media.AudioAttributes.Builder()
                                                .setUsage(android.media.AudioAttributes.USAGE_MEDIA)
                                                .setContentType(android.media.AudioAttributes.CONTENT_TYPE_SPEECH).build())
                                        .setAudioFormat(new android.media.AudioFormat.Builder()
                                                .setEncoding(android.media.AudioFormat.ENCODING_PCM_16BIT)
                                                .setSampleRate(rate)
                                                .setChannelMask(android.media.AudioFormat.CHANNEL_OUT_MONO).build())
                                        .setBufferSizeInBytes(pcm.length)
                                        .setTransferMode(android.media.AudioTrack.MODE_STATIC)
                                        .build();
                                at.write(pcm, 0, pcm.length);
                                at.play();
                                player = at;
                                hh.postDelayed(new Runnable() {
                                    public void run() {
                                        if (my != turn) return;
                                        at.release();
                                        player = null;
                                        resume();
                                    }
                                }, pcm.length * 1000L / (24000 * 2) + 200);
                            } catch (Exception e) {
                                Toast.makeText(MainActivity.this, "Play error", Toast.LENGTH_SHORT).show();
                                resume();
                            }
                        }
                    });
                } catch (final Exception e) {
                    hh.post(new Runnable() {
                        public void run() {
                            if (my != turn) return;
                            speakNabanita(text, my);
                        }
                    });
                }
            }
        }).start();
    }

    void speakNabanita(final String text, final int my) {
        new Thread(new Runnable() {
            public void run() {
                try {
                    byte[] tmp = null;
                    Exception last = null;
                    for (int k = 0; k < 3 && tmp == null; k++) {
                        try {
                            tmp = EdgeTts.synth(text);
                        } catch (Exception ex) {
                            last = ex;
                            try { Thread.sleep(400); } catch (Exception ig) {}
                        }
                    }
                    if (tmp == null) throw last;
                    final byte[] mp3 = tmp;
                    hh.post(new Runnable() {
                        public void run() {
                            if (my != turn) return;
                            try {
                                final File f = File.createTempFile("maya", ".mp3", getCacheDir());
                                FileOutputStream fo = new FileOutputStream(f);
                                fo.write(mp3);
                                fo.close();
                                if (edgePlayer != null) edgePlayer.release();
                                final android.media.MediaPlayer mp = new android.media.MediaPlayer();
                                edgePlayer = mp;
                                mp.setDataSource(f.getPath());
                                mp.setOnCompletionListener(new android.media.MediaPlayer.OnCompletionListener() {
                                    public void onCompletion(android.media.MediaPlayer m) {
                                        m.release();
                                        if (edgePlayer == m) edgePlayer = null;
                                        f.delete();
                                        if (my == turn) resume();
                                    }
                                });
                                mp.prepare();
                                mp.start();
                            } catch (Exception e) {
                                phoneVoice(text, my);
                            }
                        }
                    });
                } catch (Exception e) {
                    hh.post(new Runnable() {
                        public void run() {
                            Toast.makeText(MainActivity.this, "Nabanita: " + e, Toast.LENGTH_LONG).show(); if (my == turn) phoneVoice(text, my);
                        }
                    });
                }
            }
        }).start();
    }

    void phoneVoice(String text, int my) {
        Bundle tb = new Bundle();
        tb.putInt("streamType", android.media.AudioManager.STREAM_MUSIC);
        int ok = tts.speak(text, android.speech.tts.TextToSpeech.QUEUE_FLUSH, tb, "maya");
        if (ok != android.speech.tts.TextToSpeech.SUCCESS) resume();
    }
boolean isHeavy(String t) {
        String[] k = {"কেন", "কীভাবে", "কিভাবে", "ব্যাখ্যা", "বুঝিয়ে", "বুঝাও", "পার্থক্য", "মানে কী", "ইতিহাস", "বিজ্ঞান", "কারণ"};
        for (String w : k) if (t.contains(w)) return true;
        return t.split("\\s+").length >= 14;
}
    void askGemini(final String text) {
        final int my = turn;
        new Thread(new Runnable() {
            public void run() {
                String out;
                try {
                    URL u = new URL("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent?key=" + Keys.GEMINI);
                    HttpURLConnection c = (HttpURLConnection) u.openConnection();
                    c.setRequestMethod("POST");
                    c.setRequestProperty("Content-Type", "application/json");
                    c.setDoOutput(true);
                    JSONObject part = new JSONObject().put("text", "তুমি মায়া। বাংলায় ছোট করে মিষ্টি করে উত্তর দাও। হাসি, ইমোজি বা মুখভঙ্গির কোনো বর্ণনা লিখবে না, শুধু কথা বলবে। " + text);
                    JSONObject body = new JSONObject().put("contents", new JSONArray().put(new JSONObject().put("parts", new JSONArray().put(part))));
                    OutputStream os = c.getOutputStream();
                    os.write(body.toString().getBytes("UTF-8"));
                    os.close();
                    int code = c.getResponseCode();
                    InputStream is = code < 400 ? c.getInputStream() : c.getErrorStream();
                    BufferedReader br = new BufferedReader(new InputStreamReader(is, "UTF-8"));
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = br.readLine()) != null) sb.append(line);
                    if (code >= 400) {
                        out = "Gemini error " + code;
                    } else {
                        out = new JSONObject(sb.toString()).getJSONArray("candidates").getJSONObject(0).getJSONObject("content").getJSONArray("parts").getJSONObject(0).getString("text");
                    }
                } catch (Exception e) {
                    out = "Error: " + e.getMessage();
                }
                final String reply = out;
                hh.post(new Runnable() {
                    public void run() {
                        if (my != turn) return;
                        Toast.makeText(MainActivity.this, reply, Toast.LENGTH_LONG).show();
                        if (isHeavy(text)) speakEleven(reply); else speakNabanita(reply, my);
                    }
                });
            }
        }).start();
    }
void muteMusic(boolean m) {
        try {
            ((android.media.AudioManager) getSystemService(AUDIO_SERVICE)).adjustStreamVolume(
                android.media.AudioManager.STREAM_MUSIC,
                m ? android.media.AudioManager.ADJUST_MUTE : android.media.AudioManager.ADJUST_UNMUTE, 0);
        } catch (Exception ignored) {}
}
    void startListening() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, 1);
            setWaves(false);
            return;
        }
        if (sr == null) {
            sr = SpeechRecognizer.createSpeechRecognizer(this);
            sr.setRecognitionListener(new RecognitionListener() {
                public void onReadyForSpeech(Bundle b) {}
                public void onBeginningOfSpeech() {}
                public void onRmsChanged(float v) {}
                public void onBufferReceived(byte[] b) {}
                public void onReadyForSpeech(Bundle b) { hh.postDelayed(new Runnable() { public void run() { muteMusic(false); } }, 250); }
                public void onPartialResults(Bundle b) {}
                public void onEvent(int t, Bundle b) {}
                public void onError(int e) {
                    if (!talking || e == 5) return;
                    if (e == 6 || e == 7) {
                        restartSoon(300);
                    } else if (e == 8) {
                        sr.cancel();
                        restartSoon(800);
                    } else {
                        setWaves(false);
                        Toast.makeText(MainActivity.this, "Mic error " + e, Toast.LENGTH_SHORT).show();
                    }
                }
                public void onResults(Bundle b) {
                    ArrayList<String> r = b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                    if (r != null && !r.isEmpty()) {
                        askGemini(r.get(0));
                    } else {
                        resume();
                    }
                }
            });
        }
        Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "bn-BD");
        muteMusic(true);
        sr.startListening(i);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        talking = false;
        muteBeep(false);
        stopVoice();
        if (tts != null) tts.shutdown();
        if (sr != null) sr.destroy();
    }

    @Override
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        d = getResources().getDisplayMetrics().density;
        tts = new android.speech.tts.TextToSpeech(this, new android.speech.tts.TextToSpeech.OnInitListener() { public void onInit(int s) { if (s == 0) tts.setLanguage(new java.util.Locale("bn", "IN")); } });
        tts.setOnUtteranceProgressListener(new android.speech.tts.UtteranceProgressListener() {
            public void onStart(String id) {}
            public void onDone(String id) {
                hh.post(new Runnable() { public void run() { resume(); } });
            }
            public void onError(String id) { onDone(id); }
        });
        int pink = Color.parseColor("#FF6FC0");

        FrameLayout root = new FrameLayout(this);
        ImageView bg = new ImageView(this);
        bg.setImageResource(R.drawable.maya_bg);
        bg.setScaleType(ImageView.ScaleType.CENTER_CROP);
        root.addView(bg, new FrameLayout.LayoutParams(-1, -1));

        LinearLayout island = new LinearLayout(this);
        island.setGravity(Gravity.CENTER);
        island.setPadding(dp(12), dp(3), dp(12), dp(3));
        island.setBackground(shape(false, Color.parseColor("#F2120A14"), pink, 40));
        island.setElevation(dp(14));

        View fly1 = new ButterflyView(this, "#FFC1E3", "#C77DFF");
        LinearLayout.LayoutParams f1 = lp(28, 22);
        f1.rightMargin = dp(4);
        island.addView(fly1, f1);

        LinearLayout waves = new LinearLayout(this);
        waves.setGravity(Gravity.CENTER_VERTICAL);
        int[] hs = {6, 12, 20, 14, 22, 12, 18, 9, 14, 7};
        for (int i = 0; i < hs.length; i++) {
            View bar = new View(this);
            bar.setBackgroundColor(Color.parseColor("#FF3D9A"));
            LinearLayout.LayoutParams bl = new LinearLayout.LayoutParams(Math.max(2, dp(1.5f)), dp(hs[i]));
            bl.setMargins(dp(1.5f), 0, dp(1.5f), 0);
            waves.addView(bar, bl);
            bar.setScaleY(0.2f);
            anims.add(loop(bar, "scaleY", 0.2f, 1.2f, 220 + i * 40));
        }
        island.addView(waves);

        final TextView eyes = new TextView(this);
        eyes.setText("\u25D5 \u203F \u25D5");
        eyes.setTextSize(16);
        eyes.setTextColor(Color.WHITE);
        eyes.setPadding(dp(10), 0, dp(10), 0);
        island.addView(eyes);

        island.addView(new BowView(this), lp(28, 20));

        View fly2 = new ButterflyView(this, "#FFB3DC", "#7AD7FF");
        LinearLayout.LayoutParams f2 = lp(28, 22);
        f2.leftMargin = dp(4);
        island.addView(fly2, f2);
        loop(fly1, "scaleX", 1f, 0.7f, 320).start();
        loop(fly2, "scaleX", 1f, 0.7f, 320).start();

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

        FrameLayout.LayoutParams ip = new FrameLayout.LayoutParams(-2, -2);
        ip.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        ip.topMargin = dp(12);
        root.addView(island, ip);

        LinearLayout nameBox = new LinearLayout(this);
        nameBox.setOrientation(LinearLayout.VERTICAL);
        nameBox.setGravity(Gravity.CENTER_HORIZONTAL);
        TextView crown = new TextView(this);
        crown.setText("\uD83D\uDC51");
        crown.setTextSize(16);
        crown.setGravity(Gravity.CENTER);
        nameBox.addView(crown);
        TextView name = new TextView(this);
        name.setText("\u2726 MAYA \u2726");
        name.setTextSize(32);
        name.setTypeface(Typeface.create("serif", Typeface.BOLD_ITALIC));
        name.setLetterSpacing(0.18f);
        name.setTextColor(Color.parseColor("#FFD9EE"));
        name.setShadowLayer(14 * d, 0, 0, Color.parseColor("#FF2E93"));
        name.getPaint().setShader(new LinearGradient(0, 0, 200 * d, 0,
                new int[]{Color.WHITE, Color.parseColor("#FFB3DC"), pink},
                null, Shader.TileMode.CLAMP));
        nameBox.addView(name);
        loop(nameBox, "alpha", 0.75f, 1f, 1400).start();
        FrameLayout.LayoutParams np = new FrameLayout.LayoutParams(-2, -2);
        np.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        np.topMargin = dp(52);
        root.addView(nameBox, np);

        final LinearLayout chatBar = new LinearLayout(this);
        chatBar.setGravity(Gravity.CENTER_VERTICAL);
        chatBar.setPadding(dp(16), dp(4), dp(8), dp(4));
        chatBar.setBackground(shape(false, Color.parseColor("#F2100A24"), Color.parseColor("#6FB5FF"), 40));
        chatBar.setElevation(dp(14));
        chatBar.setVisibility(View.GONE);
        EditText input = new EditText(this);
        input.setHint("Maya, say something...");
        input.setHintTextColor(Color.parseColor("#B0BFDFFF"));
        input.setTextColor(Color.parseColor("#E6F1FF"));
        input.setTextSize(16);
        input.setBackground(null);
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        chatBar.addView(input, new LinearLayout.LayoutParams(0, -2, 1f));
        final EditText field = input;
        TextView send = new TextView(this);
        send.setText("\u27A4");
        send.setTextSize(22);
        send.setTextColor(Color.parseColor("#7AD7FF"));
        send.setGravity(Gravity.CENTER);
        chatBar.addView(send, lp(44, 44));
        send.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                String t = field.getText().toString().trim();
                if (t.isEmpty()) return;
                field.setText("");
                stopVoice();
                if (sr != null) sr.cancel();
                askGemini(t);
            }
        });
        FrameLayout.LayoutParams cp = new FrameLayout.LayoutParams(-1, -2);
        cp.gravity = Gravity.BOTTOM;
        cp.setMargins(dp(14), 0, dp(14), dp(110));
        root.addView(chatBar, cp);

        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER);
        int sideBg = Color.parseColor("#E6EAF4FF");
        int sideLine = Color.parseColor("#5B8CFF");

        IconView cam = new IconView(this, 0);
        cam.setBackground(shape(true, sideBg, sideLine, 0));
        cam.setElevation(dp(8));
        LinearLayout.LayoutParams clp = lp(48, 48);
        clp.rightMargin = dp(26);
        row.addView(cam, clp);

        LinearLayout mic = new LinearLayout(this);
        mic.setGravity(Gravity.CENTER);
        mic.setBackground(shape(true, Color.parseColor("#3D6BFF"), Color.WHITE, 0));
        mic.setElevation(dp(12));
        int[] mh = {8, 14, 22, 30, 22, 14, 8};
        for (int i = 0; i < mh.length; i++) {
            View mb = new View(this);
            mb.setBackgroundColor(Color.WHITE);
            LinearLayout.LayoutParams ml = new LinearLayout.LayoutParams(Math.max(2, dp(2)), dp(mh[i]));
            ml.setMargins(dp(1.5f), 0, dp(1.5f), 0);
            mic.addView(mb, ml);
            mb.setScaleY(0.25f);
            anims.add(loop(mb, "scaleY", 0.25f, 1.1f, 240 + i * 50));
        }
        row.addView(mic, lp(64, 64));

        mic.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (!talking) {
                    setWaves(true);
                    myBeep();
                    startListening();
                } else {
                    setWaves(false);
                    stopVoice();
                    if (sr != null) sr.cancel();
                    myBeep();
                }
            }
        });

        IconView chat = new IconView(this, 1);
        chat.setBackground(shape(true, sideBg, sideLine, 0));
        chat.setElevation(dp(8));
        LinearLayout.LayoutParams chp = lp(48, 48);
        chp.leftMargin = dp(26);
        row.addView(chat, chp);
        chat.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                chatBar.setVisibility(chatBar.getVisibility() == View.VISIBLE ? View.GONE : View.VISIBLE);
            }
        });

        FrameLayout.LayoutParams rp = new FrameLayout.LayoutParams(-1, -2);
        rp.gravity = Gravity.BOTTOM;
        rp.bottomMargin = dp(22);
        root.addView(row, rp);

        corner(root, "\u22EE", 24, Gravity.LEFT);
        corner(root, "\u2699", 22, Gravity.RIGHT);

        setContentView(root);
    }
}

class BowView extends View {
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

    BowView(Context c) { super(c); }

    @Override
    protected void onDraw(Canvas c) {
        float w = getWidth(), h = getHeight(), cx = w / 2f, cy = h / 2f;
        p.setStyle(Paint.Style.FILL);
        p.setColor(Color.parseColor("#E0212E"));
        Path l = new Path();
        l.moveTo(cx, cy);
        l.lineTo(w * 0.02f, h * 0.05f);
        l.lineTo(w * 0.02f, h * 0.95f);
        l.close();
        c.drawPath(l, p);
        Path r = new Path();
        r.moveTo(cx, cy);
        r.lineTo(w * 0.98f, h * 0.05f);
        r.lineTo(w * 0.98f, h * 0.95f);
        r.close();
        c.drawPath(r, p);
        p.setColor(Color.parseColor("#FF5C66"));
        c.drawCircle(cx, cy, h * 0.17f, p);
    }
}

class IconView extends View {
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint white = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint lens = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int type;

    IconView(Context ctx, int type) {
        super(ctx);
        this.type = type;
        fill.setColor(Color.parseColor("#3D6BFF"));
        white.setColor(Color.WHITE);
        lens.setColor(Color.parseColor("#7AD7FF"));
    }

    @Override
    protected void onDraw(Canvas c) {
        float w = getWidth(), h = getHeight();
        if (type == 0) {
            c.drawRoundRect(new RectF(w * 0.38f, h * 0.26f, w * 0.6f, h * 0.38f), w * 0.04f, w * 0.04f, fill);
            c.drawRoundRect(new RectF(w * 0.2f, h * 0.33f, w * 0.8f, h * 0.7f), w * 0.08f, w * 0.08f, fill);
            c.drawCircle(w * 0.5f, h * 0.515f, w * 0.12f, white);
            c.drawCircle(w * 0.5f, h * 0.515f, w * 0.07f, lens);
            c.drawCircle(w * 0.7f, h * 0.41f, w * 0.022f, white);
        } else {
            c.drawRoundRect(new RectF(w * 0.2f, h * 0.24f, w * 0.8f, h * 0.64f), w * 0.14f, w * 0.14f, fill);
            Path tail = new Path();
            tail.moveTo(w * 0.34f, h * 0.6f);
            tail.lineTo(w * 0.3f, h * 0.78f);
            tail.lineTo(w * 0.5f, h * 0.62f);
            tail.close();
            c.drawPath(tail, fill);
            c.drawCircle(w * 0.36f, h * 0.44f, w * 0.045f, white);
            c.drawCircle(w * 0.5f, h * 0.44f, w * 0.045f, white);
            c.drawCircle(w * 0.64f, h * 0.44f, w * 0.045f, white);
        }
    }
}

class ButterflyView extends View {
    private final Paint wing = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint edge = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint body = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int c1, c2;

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
        float w = getWidth(), h = getHeight(), cx = w / 2f;
        wing.setShader(new LinearGradient(0, 0, w, h, c1, c2, Shader.TileMode.CLAMP));
        wing.setShadowLayer(w * 0.25f, 0, 0, c2);
        RectF[] r = {
            new RectF(cx - w * 0.48f, h * 0.04f, cx - w * 0.02f, h * 0.58f),
            new RectF(cx + w * 0.02f, h * 0.04f, cx + w * 0.48f, h * 0.58f),
            new RectF(cx - w * 0.38f, h * 0.48f, cx - w * 0.03f, h * 0.96f),
            new RectF(cx + w * 0.03f, h * 0.48f, cx + w * 0.38f, h * 0.96f)};
        for (RectF q : r) {
            c.drawOval(q, wing);
            c.drawOval(q, edge);
        }
        c.drawRoundRect(new RectF(cx - w * 0.04f, h * 0.2f, cx + w * 0.04f, h * 0.9f), w * 0.04f, w * 0.04f, body);
        c.drawLine(cx, h * 0.22f, cx - w * 0.14f, h * 0.02f, edge);
        c.drawLine(cx, h * 0.22f, cx + w * 0.14f, h * 0.02f, edge);
    }
}
