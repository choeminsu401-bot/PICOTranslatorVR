
package com.picotranslatorvr;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.speech.RecognizerIntent;
import android.widget.*;
import android.content.Context;
import android.os.BatteryManager;
import android.os.StatFs;
import java.net.*;
import java.io.*;
import java.util.*;
import java.util.concurrent.*;

public class MainActivity extends Activity {
    EditText input;
    TextView output, info;
    Spinner source, target;
    ExecutorService executor = Executors.newSingleThreadExecutor();
    static final int SPEECH_REQUEST = 10;

    String[] languages = {
        "한국어|ko", "English|en", "日本語|ja",
        "中文|zh-CN", "Français|fr", "Deutsch|de",
        "Español|es", "Русский|ru", "Tiếng Việt|vi"
    };

    @Override
    public void onCreate(Bundle saved) {
        super.onCreate(saved);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(24, 24, 24, 24);

        TextView title = new TextView(this);
        title.setText("PICO Translator VR");
        title.setTextSize(25);
        layout.addView(title);

        info = new TextView(this);
        layout.addView(info);

        source = new Spinner(this);
        target = new Spinner(this);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
            this, android.R.layout.simple_spinner_dropdown_item, languages);

        source.setAdapter(adapter);
        target.setAdapter(adapter);
        source.setSelection(1);
        target.setSelection(0);

        layout.addView(source);
        layout.addView(target);

        input = new EditText(this);
        input.setHint("번역할 문장 입력");
        layout.addView(input);

        Button translate = new Button(this);
        translate.setText("텍스트 번역");
        translate.setOnClickListener(v ->
            translateText(input.getText().toString()));
        layout.addView(translate);

        Button voice = new Button(this);
        voice.setText("음성 인식 후 번역");
        voice.setOnClickListener(v -> startSpeech());
        layout.addView(voice);

        output = new TextView(this);
        output.setTextSize(18);
        layout.addView(output);

        setContentView(layout);
        updateInfo();
    }

    String languageCode(Spinner spinner) {
        String value = spinner.getSelectedItem().toString();
        return value.substring(value.lastIndexOf("|") + 1);
    }

    void startSpeech() {
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(
            RecognizerIntent.EXTRA_LANGUAGE_MODEL,
            RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, languageCode(source));

        try {
            startActivityForResult(intent, SPEECH_REQUEST);
        } catch (Exception e) {
            output.setText("음성 인식 서비스를 사용할 수 없습니다.");
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == SPEECH_REQUEST && resultCode == RESULT_OK) {
            ArrayList<String> results =
                data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);

            if (results != null && !results.isEmpty()) {
                input.setText(results.get(0));
                translateText(results.get(0));
            }
        }
    }

    void translateText(String text) {
        if (text.trim().isEmpty()) {
            output.setText("문장을 입력해 주세요.");
            return;
        }

        output.setText("번역 중...");

        String from = languageCode(source);
        String to = languageCode(target);

        executor.execute(() -> {
            HttpURLConnection connection = null;

            try {
                String address =
                    "https://api.mymemory.translated.net/get?q=" +
                    URLEncoder.encode(text, "UTF-8") +
                    "&langpair=" + from + "|" + to;

                connection = (HttpURLConnection)
                    new URL(address).openConnection();

                connection.setConnectTimeout(12000);
                connection.setReadTimeout(12000);

                BufferedReader reader = new BufferedReader(
                    new InputStreamReader(
                        connection.getInputStream(), "UTF-8"));

                StringBuilder response = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }

                reader.close();

                org.json.JSONObject json =
                    new org.json.JSONObject(response.toString());

                String translated = json
                    .getJSONObject("responseData")
                    .getString("translatedText");

                runOnUiThread(() -> output.setText(translated));

            } catch (Exception e) {
                runOnUiThread(() ->
                    output.setText("번역 실패: 인터넷 연결을 확인하세요."));
            } finally {
                if (connection != null) connection.disconnect();
            }
        });
    }

    void updateInfo() {
        try {
            BatteryManager batteryManager =
                (BatteryManager) getSystemService(Context.BATTERY_SERVICE);

            int battery = batteryManager.getIntProperty(
                BatteryManager.BATTERY_PROPERTY_CAPACITY);

            StatFs storage = new StatFs(getFilesDir().getAbsolutePath());
            long free = storage.getAvailableBytes() /
                (1024L * 1024L * 1024L);

            info.setText("배터리: " + battery +
                "% | 남은 저장공간: 약 " + free + "GB");

        } catch (Exception e) {
            info.setText("기기 정보 확인 불가");
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
