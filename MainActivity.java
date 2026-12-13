package com.picotranslatorvr;

import android.app.Activity;
import android.os.Bundle;
import android.os.BatteryManager;
import android.os.Build;
import android.os.Environment;
import android.os.StatFs;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {
    private TextView battery, storage, temperature, clock;
    private EditText input;
    private Spinner source, target;

    @Override public void onCreate(Bundle saved) {
        super.onCreate(saved);
        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        buildScreen();
        refreshDeviceInfo();
    }

    private TextView text(String value, int size) {
        TextView t = new TextView(this);
        t.setText(value); t.setTextColor(Color.WHITE); t.setTextSize(size);
        t.setPadding(0, 10, 0, 10);
        return t;
    }

    private void buildScreen() {
        ScrollView scroll = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(28, 24, 28, 28);
        root.setBackgroundColor(Color.rgb(12, 18, 35));
        scroll.addView(root);

        TextView title = text("PICO TRANSLATOR VR", 25);
        title.setGravity(Gravity.CENTER);
        root.addView(title);
        TextView sub = text("PICO 4 보조 대시보드 · 초기 프로토타입", 13);
        sub.setGravity(Gravity.CENTER);
        root.addView(sub);

        clock = text("시간 확인 중...", 20);
        root.addView(clock);
        battery = text("배터리: 확인 중", 17); root.addView(battery);
        storage = text("저장공간: 확인 중", 17); root.addView(storage);
        temperature = text("기기 온도: 이 기기에서 제공되는 경우 표시", 15); root.addView(temperature);

        root.addView(text("번역 설정", 21));
        String[] languages = {"자동 감지", "한국어", "English", "日本語", "中文", "Français", "Deutsch", "Español"};
        source = new Spinner(this);
        target = new Spinner(this);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, languages);
        source.setAdapter(adapter); target.setAdapter(adapter);
        source.setSelection(0); target.setSelection(1);
        root.addView(text("원본 언어", 14)); root.addView(source);
        root.addView(text("번역 언어", 14)); root.addView(target);

        input = new EditText(this);
        input.setHint("번역할 문장을 입력하세요");
        input.setTextColor(Color.WHITE); input.setHintTextColor(Color.LTGRAY);
        root.addView(input);

        Button translate = new Button(this);
        translate.setText("번역 기능 안내");
        root.addView(translate);
        translate.setOnClickListener(v -> new AlertDialog.Builder(this)
            .setTitle("번역 기능")
            .setMessage("현재 버전은 화면 구성 프로토타입입니다. 실제 번역 API, 게임 화면 OCR, 게임 음성 캡처는 아직 연결되지 않았습니다.")
            .setPositiveButton("확인", null).show());

        Button refresh = new Button(this);
        refresh.setText("기기 정보 새로고침");
        root.addView(refresh);
        refresh.setOnClickListener(v -> refreshDeviceInfo());

        root.addView(text("VRChat 보조 기능", 21));
        root.addView(text("VRChat 오버레이와 게임 내부 화면/음성 캡처는 아직 구현되지 않았습니다.", 14));
        root.addView(text("날씨", 21));
        root.addView(text("지역 선택 및 실시간 날씨 연결은 후속 개발 항목입니다.", 14));

        setContentView(scroll);
        updateClock();
    }

    private void refreshDeviceInfo() {
        try {
            Intent batteryIntent = registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
            if (batteryIntent != null) {
                int level = batteryIntent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
                int scale = batteryIntent.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
                battery.setText("배터리: " + (level * 100 / Math.max(scale, 1)) + "%");
                int temp = batteryIntent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1);
                if (temp >= 0) temperature.setText("배터리 온도: " + (temp / 10.0) + "°C");
            }
        } catch (Exception ignored) {}
        try {
            StatFs stat = new StatFs(Environment.getDataDirectory().getPath());
            long total = stat.getTotalBytes() / (1024 * 1024 * 1024);
            long free = stat.getAvailableBytes() / (1024 * 1024 * 1024);
            storage.setText("내부 저장공간: 약 " + (total - free) + "GB 사용 / " + total + "GB");
        } catch (Exception ignored) {}
        updateClock();
    }

    private void updateClock() {
        if (clock != null) clock.setText(new SimpleDateFormat("yyyy-MM-dd  HH:mm:ss", Locale.getDefault()).format(new Date()));
    }
}
