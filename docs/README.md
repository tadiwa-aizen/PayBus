# Paybus illustrated user documentation

- [HTML user guide](index.html)
- [Printable PDF](Paybus_User_Guide.pdf)
- [Editable Word document](Paybus_User_Guide.docx)
- [Actual Android screenshots](screenshots/)

The 34 chapters cover both roles, all five tender choices, split payments, customer credit, stock receiving and waste, expenses, refunds, cash-up, accounting, CSV export, offline operation, synchronization, integrity checks and troubleshooting. They also identify the prototype's limitations.

## Screenshot provenance

The 33 numbered feature screenshots and final diagnostic capture were taken from the installed app on an Android 14 / API 34 Pixel 3a emulator. They show synthetic training transactions, not design mockups. The dedicated Compose walkthrough passed on 29 November 2026. The guide uses 28 captures; the complete set is included. Screenshots are unaltered.

The capture test is opt-in and resets the sample app database. Back up development-device data first; do not run against a merchant device:

```powershell
.\gradlew.bat assembleDebug assembleDebugAndroidTest
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb install -r app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb shell am instrument -w -r -e captureDocs true -e class zw.co.paybus.DocumentationCaptureTest zw.co.paybus.test/androidx.test.runner.AndroidJUnitRunner
adb pull /sdcard/Android/data/zw.co.paybus/files/guide/. docs/screenshots
```

The local receiver must run with the development test token for the sync portion. The standard suite skips this capture test unless `captureDocs` is explicitly enabled.

## Editing and regenerating

Edit `source/guide_content.py`, then run `source/build_guide.py` with Python and `python-docx` installed to rebuild Word and HTML. `source/export_word.ps1` uses installed Microsoft Word to update the contents and export PDF. The PDF was rendered with Poppler for visual review. LibreOffice was unavailable on the Windows authoring machine, so the reviewed PDF is the native Word export.

Keep `screenshots/` beside `index.html` when distributing the HTML guide.
