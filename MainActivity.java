package com.picotranslatorvr;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.BatteryManager;
import android.content.Context;
import android.os.Environment;
import android.os.StatFs;
import android.speech.RecognizerIntent;
import android.widget.*;
import android.view.Gravity;
import android.graphics.Color;
import android.text.InputType;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.ArrayList;
import java.net.URL;
import java.net.HttpURLConnection;
import java.net.URLEncoder;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.json.JSONObject;

public class MainActivity extends Activity {
    private static final int REQ_SPEECH = 101;
    private static final int REQ_MIC = 102;
    private LinearLayout layout;
    private TextView status, originalText, translatedText, info;
    private EditText manualInput;
    private Spinner sourceSpinner, targetSpinner;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private final String[] languageNames = {
        "영어", "한국어", "일본어", "중국어(간체)", "중국어(번체)",
        "프랑스어", "독일어", "스페인어", "이탈리아어", "포르투갈어",
        "러시아어", "베트남어"
    };
    private final String[] languageCodes = {
        "en", "ko", "ja", "zh-CN", "zh-TW", "fr", "de", "es",
        "it", "pt", "ru", "vi"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ScrollView scroll = new ScrollView(this);
        layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(22, 22, 22, 22);
        layout.setBackgroundColor(Color.rgb(18, 22, 35));
        scroll.addView(layout);
        setContentView(scroll);

        title("PICO TRANSLATOR VR");
        subtitle("음성·문장 번역 테스트");

        status = textView(15);
        layout.addView(status);
        info = textView(13);
        layout.addView(info);

        addText("말하는 언어");
        sourceSpinner = makeSpinner(languageNames, 0);
        layout.addView(sourceSpinner);

        addText("번역할 언어");
        targetSpinner = makeSpinner(languageNames, 1);
        layout.addView(targetSpinner);

        addButton("🎤 음성 인식 후 번역", this::startSpeech);
        addText("문장을 직접 입력해 번역할 수도 있어요.");
        manualInput = new EditText(this);
        manualInput.setTextColor(Color.WHITE);
        manualInput.setHintTextColor(Color.LTGRAY);
        manualInput.setHint("번역할 문장 입력");
        manualInput.setInputType(InputType.TYPE_CLASS_TEXT |
                                 InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        layout.addView(manualInput);
        addButton("입력한 문장 번역", () -> {
            String q = manualInput.getText().toString().trim();
            if (!q.isEmpty()) translate(q);
            else toast("먼저 문장을 입력해 주세요.");
        });

        addText("인식한 원문");
        originalText = textView(17);
        layout.addView(originalText);
        addText("번역 결과");
        translatedText = textView(19);
        layout.addView(translatedText);

        addButton("기기 정보 새로고침", this::updateInfo);
        addText("참고: 번역은 인터넷 연결이 필요하며 MyMemory 무료 이용량 제한이 있습니다.");
        addText("게임 내부 음성·화면을 자동으로 가져오거나 게임 위에 띄우는 기능은 아직 포함되지 않았습니다.");
        updateInfo();
    }

    private TextView textView(int size) {
        TextView v = new TextView(this);
        v.setTextColor(Color.WHITE);
        v.setTextSize(size);
        v.setPadding(0, 8, 0, 8);
        return v;
    }

    private void title(String s) {
        TextView v = textView(25);
        v.setText(s);
        v.setTextColor(Color.CYAN);
        v.setGravity(Gravity.CENTER);
        layout.addView(v);
    }

    private void subtitle(String s) {
        TextView v = textView(16);
        v.setText(s);
        v.setGravity(Gravity.CENTER);
        layout.addView(v);
    }

    private void addText(String s) {
        TextView v = textView(15);
        v.setText(s);
        layout.addView(v);
    }

    private void addButton(String s, Runnable action) {
        Button b = new Button(this);
        b.setText(s);
        b.setOnClickListener(v -> action.run());
        layout.addView(b);
    }

    private Spinner makeSpinner(String[] values, int selected) {
        Spinner sp = new Spinner(this);
        ArrayAdapter<String> a = new ArrayAdapter<>(
            this, android.R.layout.simple_spinner_item, values);
        a.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        sp.setAdapter(a);
        sp.setSelection(selected);
        return sp;
    }

    private void startSpeech() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, REQ_MIC);
            return;
        }
        launchSpeech();
    }

    private void launchSpeech() {
        try {
            int idx = sourceSpinner.getSelectedItemPosition();
            Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                       RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, localeFor(languageCodes[idx]));
            i.putExtra(RecognizerIntent.EXTRA_PROMPT, "번역할 문장을 말해 주세요");
            i.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1);
            startActivityForResult(i, REQ_SPEECH);
        } catch (Exception e) {
            toast("이 기기에서 음성 인식 서비스를 사용할 수 없습니다.");
        }
    }

    private String localeFor(String code) {
        if (code.equals("zh-CN")) return "zh-CN";
        if (code.equals("zh-TW")) return "zh-TW";
        return code;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions,
                                           int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_MIC && grantResults.length > 0 &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            launchSpeech();
        } else if (requestCode == REQ_MIC) {
            toast("음성 인식을 하려면 마이크 권한이 필요합니다.");
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_SPEECH && resultCode == RESULT_OK && data != null) {
            ArrayList<String> results =
                data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            if (results != null && !results.isEmpty()) {
                String spoken = results.get(0);
                originalText.setText(spoken);
                translate(spoken);
            } else {
                toast("음성을 문장으로 인식하지 못했습니다.");
            }
        }
    }

    private void translate(String phrase) {
        int sourceIndex = sourceSpinner.getSelectedItemPosition();
        int targetIndex = targetSpinner.getSelectedItemPosition();
        if (sourceIndex == targetIndex) {
            translatedText.setText(phrase);
            return;
        }
        String source = languageCodes[sourceIndex];
        String target = languageCodes[targetIndex];
        translatedText.setText("번역 중...");
        executor.execute(() -> {
            HttpURLConnection connection = null;
            try {
                String query = URLEncoder.encode(phrase, "UTF-8");
                String pair = URLEncoder.encode(source + "|" + target, "UTF-8");
                URL url = new URL("https://api.mymemory.translated.net/get?q="
                                  + query + "&langpair=" + pair);
                connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(15000);
                connection.setReadTimeout(15000);
                connection.setRequestProperty("Accept", "application/json");
                int code = connection.getResponseCode();
                if (code < 200 || code >= 300) {
                    throw new Exception("서버 응답 오류: " + code);
                }
                BufferedReader reader = new BufferedReader(
                    new InputStreamReader(connection.getInputStream(),
                                          StandardCharsets.UTF_8));
                StringBuilder body = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) body.append(line);
                reader.close();

                JSONObject json = new JSONObject(body.toString());
                if (json.optBoolean("quotaFinished", false)) {
                    throw new Exception("오늘 무료 번역 이용량을 모두 사용했습니다.");
                }
                String result = json.getJSONObject("responseData")
                                    .optString("translatedText", "");
                if (result.trim().isEmpty()) {
                    throw new Exception("번역 결과가 비어 있습니다. 다른 문장으로 시도해 주세요.");
                }
                runOnUiThread(() -> translatedText.setText(result));
            } catch (Exception e) {
                String message = e.getMessage() == null ? "번역에 실패했습니다." : e.getMessage();
                runOnUiThread(() -> translatedText.setText("번역 실패: " + message));
            } finally {
                if (connection != null) connection.disconnect();
            }
        });
    }

    private void updateInfo() {
        BatteryManager battery =
            (BatteryManager) getSystemService(Context.BATTERY_SERVICE);
        int level = battery.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);
        StatFs stat = new StatFs(Environment.getDataDirectory().getPath());
        long total = stat.getTotalBytes() / (1024 * 1024);
        long free = stat.getAvailableBytes() / (1024 * 1024);
        String time = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss",
                                           Locale.getDefault()).format(new Date());
        status.setText("배터리: " + level + "%\n저장공간 전체: " + total +
                       " MB\n사용 가능: " + free + " MB\n현재 시간: " + time);
        info.setText("인터넷 번역: MyMemory API 사용");
    }

    private void toast(String s) {
        Toast.makeText(this, s, Toast.LENGTH_LONG).show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
