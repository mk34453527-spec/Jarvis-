package com.musa.jarvis;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.hardware.camera2.CameraManager;
import android.media.AudioManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.AlarmClock;
import android.provider.Settings;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity implements TextToSpeech.OnInitListener {

    static final int REQ_SPEECH = 1, REQ_VIDEO = 2;
    static final int BG = Color.parseColor("#050A14");
    static final int CYAN = Color.parseColor("#00E5FF");
    static final int CARD = Color.parseColor("#0C1626");

    TextView status, heard;
    TextToSpeech tts;
    boolean ttsReady = false;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        tts = new TextToSpeech(this, this);
        buildUi();
    }

    @Override
    public void onInit(int s) {
        if (s == TextToSpeech.SUCCESS) {
            tts.setLanguage(Locale.getDefault());
            ttsReady = true;
        }
    }

    // ---------------- UI ----------------
    void buildUi() {
        ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(BG);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(36), dp(16), dp(24));
        sv.addView(root);

        TextView title = text("JARVIS", 34, CYAN, true);
        title.setGravity(Gravity.CENTER);
        root.addView(title);
        TextView sub = text("Your AI Assistant", 14, Color.parseColor("#9FD8FF"), false);
        sub.setGravity(Gravity.CENTER);
        root.addView(sub);

        TextView hello = text("Hello Musa Khan! \uD83D\uDC4B\nHow can I help you today?", 18, Color.WHITE, true);
        hello.setBackground(box(CARD, 24, CYAN));
        hello.setPadding(dp(18), dp(16), dp(18), dp(16));
        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(-1, -2);
        hp.topMargin = dp(18);
        root.addView(hello, hp);

        // Mic button
        Button mic = new Button(this);
        mic.setText("\uD83C\uDFA4\nTap to Speak");
        mic.setTextColor(Color.WHITE);
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.OVAL);
        g.setColor(Color.parseColor("#0A2A4A"));
        g.setStroke(dp(4), CYAN);
        mic.setBackground(g);
        mic.setOnClickListener(v -> listen());
        LinearLayout.LayoutParams mp = new LinearLayout.LayoutParams(dp(150), dp(150));
        mp.gravity = Gravity.CENTER_HORIZONTAL;
        mp.topMargin = dp(22);
        root.addView(mic, mp);

        heard = text("", 15, Color.parseColor("#9FD8FF"), false);
        heard.setGravity(Gravity.CENTER);
        root.addView(heard);

        // Tiles
        row(root,
            tile("AI Chat", "Ask anything", () -> openUrl("https://claude.ai")),
            tile("Search", "Find on web", () -> speakAndDo("Search", () -> openUrl("https://www.google.com"))));
        row(root,
            tile("Media", "Play & Control", () -> openUrl("https://music.youtube.com")),
            tile("Call", "Make a call", () -> startActivity(new Intent(Intent.ACTION_DIAL))));
        row(root,
            tile("Settings", "Customize", () -> startActivity(new Intent(Settings.ACTION_SETTINGS))),
            tile("Apps", "Open apps", () -> startActivity(new Intent(Settings.ACTION_APPLICATION_SETTINGS))));
        row(root,
            tile("Translator", "Any language", () -> openUrl("https://translate.google.com")),
            tile("Security", "Keep safe", () -> startActivity(new Intent(Settings.ACTION_SECURITY_SETTINGS))));
        row(root,
            tile("Upload Video", "Share to any app", this::pickVideo),
            tile("Flashlight", "On / Off", () -> torch(!torchOn)));

        status = text("Jarvis is ready... Always here to help you!", 14, CYAN, false);
        status.setBackground(box(CARD, 20, CYAN));
        status.setPadding(dp(16), dp(14), dp(16), dp(14));
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, -2);
        sp.topMargin = dp(14);
        root.addView(status, sp);

        setContentView(sv);
    }

    TextView text(String t, int sp, int color, boolean bold) {
        TextView tv = new TextView(this);
        tv.setText(t);
        tv.setTextSize(sp);
        tv.setTextColor(color);
        if (bold) tv.setTypeface(Typeface.DEFAULT_BOLD);
        return tv;
    }

    GradientDrawable box(int fill, int radiusDp, int stroke) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(fill);
        g.setCornerRadius(dp(radiusDp));
        g.setStroke(dp(1), stroke);
        return g;
    }

    View tile(String title, String sub, Runnable r) {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setGravity(Gravity.CENTER);
        l.setPadding(dp(8), dp(18), dp(8), dp(18));
        l.setBackground(box(CARD, 16, Color.parseColor("#1E4A7A")));
        l.addView(text(title, 16, Color.WHITE, true));
        l.addView(text(sub, 12, Color.parseColor("#8AA4C0"), false));
        l.setOnClickListener(v -> r.run());
        return l;
    }

    void row(LinearLayout root, View a, View b) {
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 1);
        p.setMargins(dp(5), dp(5), dp(5), dp(5));
        r.addView(a, p);
        r.addView(b, p);
        root.addView(r, new LinearLayout.LayoutParams(-1, -2));
    }

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }

    // ---------------- Voice ----------------
    void listen() {
        Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        i.putExtra(RecognizerIntent.EXTRA_PROMPT, "Boliye...");
        try {
            startActivityForResult(i, REQ_SPEECH);
        } catch (Exception e) {
            toast("Speech recognition available nahi hai. Google app install karo.");
        }
    }

    void say(String s) {
        status.setText(s);
        if (ttsReady) tts.speak(s, TextToSpeech.QUEUE_FLUSH, null, "jarvis");
    }

    void speakAndDo(String s, Runnable r) { say(s); r.run(); }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (res != RESULT_OK || data == null) return;
        if (req == REQ_SPEECH) {
            ArrayList<String> r = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            if (r != null && !r.isEmpty()) {
                heard.setText("\"" + r.get(0) + "\"");
                handle(r.get(0).toLowerCase(Locale.ROOT).trim());
            }
        } else if (req == REQ_VIDEO) {
            Uri v = data.getData();
            if (v == null) return;
            Intent s = new Intent(Intent.ACTION_SEND);
            s.setType("video/*");
            s.putExtra(Intent.EXTRA_STREAM, v);
            s.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(s, "Video upload karo (YouTube, WhatsApp, Drive...)"));
            say("Video ready hai, app select karo.");
        }
    }

    // ---------------- Commands ----------------
    void handle(String c) {
        try {
            if (has(c, "flash", "torch")) {
                boolean on = !has(c, "off", "band", "bandh");
                torch(on);
            } else if (has(c, "volume up", "awaz badha", "volume badha")) {
                vol(AudioManager.ADJUST_RAISE); say("Volume up");
            } else if (has(c, "volume down", "awaz kam", "volume kam")) {
                vol(AudioManager.ADJUST_LOWER); say("Volume down");
            } else if (has(c, "wifi", "wi-fi", "internet")) {
                startActivity(new Intent(Settings.ACTION_WIFI_SETTINGS)); say("Wi-Fi settings");
            } else if (has(c, "bluetooth")) {
                startActivity(new Intent(Settings.ACTION_BLUETOOTH_SETTINGS)); say("Bluetooth settings");
            } else if (has(c, "upload", "video")) {
                pickVideo();
            } else if (has(c, "alarm")) {
                startActivity(new Intent(AlarmClock.ACTION_SHOW_ALARMS)); say("Alarm");
            } else if (has(c, "timer")) {
                startActivity(new Intent(AlarmClock.ACTION_SET_TIMER)); say("Timer");
            } else if (has(c, "call", "phone", "dial")) {
                String num = c.replaceAll("[^0-9+]", "");
                Intent i = new Intent(Intent.ACTION_DIAL, num.isEmpty() ? null : Uri.parse("tel:" + num));
                startActivity(i); say("Dialer khol raha hoon");
            } else if (has(c, "youtube", "gana", "song", "play")) {
                String q = strip(c, "youtube", "play", "gana", "song", "chalao", "laga", "lagao", "karo");
                openUrl("https://www.youtube.com/results?search_query=" + enc(q)); say("YouTube: " + q);
            } else if (has(c, "translate", "tarjuma")) {
                String q = strip(c, "translate", "tarjuma", "karo");
                openUrl("https://translate.google.com/?text=" + enc(q)); say("Translator");
            } else if (has(c, "open", "kholo", "khol", "launch", "start")) {
                String name = strip(c, "open", "kholo", "khol", "launch", "start", "karo", "app");
                if (!openApp(name)) say("'" + name + "' app nahi mila");
            } else if (has(c, "search", "google", "dhundo", "talash")) {
                String q = strip(c, "search", "google", "dhundo", "talash", "karo");
                openUrl("https://www.google.com/search?q=" + enc(q)); say("Searching " + q);
            } else {
                openUrl("https://www.google.com/search?q=" + enc(c));
                say("Web par dhoond raha hoon");
            }
        } catch (Exception e) {
            say("Error: " + e.getMessage());
        }
    }

    boolean has(String c, String... words) {
        for (String w : words) if (c.contains(w)) return true;
        return false;
    }

    String strip(String c, String... words) {
        for (String w : words) c = c.replace(w, " ");
        return c.trim().replaceAll("\\s+", " ");
    }

    String enc(String s) {
        try { return URLEncoder.encode(s, "UTF-8"); } catch (Exception e) { return s; }
    }

    boolean openApp(String name) {
        PackageManager pm = getPackageManager();
        Intent main = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> list = pm.queryIntentActivities(main, 0);
        for (ResolveInfo ri : list) {
            String label = ri.loadLabel(pm).toString().toLowerCase(Locale.ROOT);
            if (!name.isEmpty() && (label.contains(name) || name.contains(label))) {
                Intent i = pm.getLaunchIntentForPackage(ri.activityInfo.packageName);
                if (i != null) {
                    startActivity(i);
                    say(label + " khol raha hoon");
                    return true;
                }
            }
        }
        return false;
    }

    boolean torchOn = false;

    void torch(boolean on) {
        try {
            CameraManager cm = (CameraManager) getSystemService(Context.CAMERA_SERVICE);
            cm.setTorchMode(cm.getCameraIdList()[0], on);
            torchOn = on;
            say(on ? "Flashlight on" : "Flashlight off");
        } catch (Exception e) {
            say("Flashlight error");
        }
    }

    void vol(int dir) {
        AudioManager am = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
        am.adjustStreamVolume(AudioManager.STREAM_MUSIC, dir, AudioManager.FLAG_SHOW_UI);
    }

    void pickVideo() {
        Intent i = new Intent(Intent.ACTION_GET_CONTENT);
        i.setType("video/*");
        startActivityForResult(i, REQ_VIDEO);
    }

    void openUrl(String u) {
        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(u)));
    }

    void toast(String s) { Toast.makeText(this, s, Toast.LENGTH_LONG).show(); }

    @Override
    protected void onDestroy() {
        if (tts != null) { tts.stop(); tts.shutdown(); }
        super.onDestroy();
    }
}
