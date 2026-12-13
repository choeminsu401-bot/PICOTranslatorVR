# PICO Translator VR - 초기 프로토타입

이 프로젝트는 PICO 4용 Android 앱의 **초기 화면/기기정보 프로토타입**입니다.

## 현재 들어 있는 기능
- 실행 가능한 Android 앱 화면
- 시간 표시
- Android가 제공하는 배터리 잔량
- 내부 저장공간 사용량
- 배터리 온도(기기가 값을 제공하는 경우)
- 번역 언어 선택 UI

## 아직 구현되지 않은 기능
- 실제 번역 엔진/API
- 게임 화면 OCR 및 실시간 번역
- 게임 내부 음성 캡처 및 실시간 음성 번역
- VRChat 게임 위 오버레이
- 지역 선택 및 실시간 날씨

Android/PICO OS 권한과 게임별 제한 때문에 화면·음성 캡처 및 오버레이는 별도 검증이 필요합니다.

## APK 빌드
이 저장소에는 Gradle Wrapper 바이너리가 포함되어 있지 않습니다. GitHub에 프로젝트를 올린 뒤
Actions 탭에서 **Build Android APK** 워크플로를 실행하면 GitHub Actions가 Gradle 8.9와 Android SDK를 설치하고 APK를 빌드합니다.
완료 후 실행 기록의 Artifacts에서 `PICOTranslatorVR-debug`를 내려받을 수 있습니다.

요구 환경: Android Gradle Plugin 8.7.3, Gradle 8.9, JDK 17, Android SDK 35.
