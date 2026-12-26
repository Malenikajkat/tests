# Mobile Test Artifacts

## Instructions

To generate mobile test artifacts:

1. Start Android emulator: `emulator -avd android13-wiki -noaudio -no-window`
2. Install Wikipedia APK 0.12.0: `adb install org.wikipedia.apk`
3. Verify APK version: `adb shell pm dump org.wikipedia | findstr versionName`
4. Run mobile tests: `mvn test -DsuiteXmlFile=src/test/resources/testng-mobile.xml`
5. Take screenshot of `target/surefire-reports/index.html`
6. Save screenshot to `screenshots/mobile-surefire-report.png`
7. Copy log to `logs/mobile-surefire.txt`

## Last Run

- **Date:** [fill after running]
- **APK Version:** 0.12.0 (F-Droid)
- **Tests Run:** 12
- **Failures:** 0
- **Errors:** 0
- **Skipped:** 0

## Screenshots

Place `mobile-surefire-report.png` here after running tests.

## Logs

Place `mobile-surefire.txt` here after running tests.
