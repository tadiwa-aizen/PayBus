# Paybus prototype verification

## Current demo build verification — 29 November 2026

The no-PIN demo build was installed and exercised on a Pixel 3a Android 14 / API 34 emulator. The app opened directly as Owner and showed **Saved on this device** before sync was configured.

| Check | Result |
|---|---|
| Debug APK build | Passed |
| `MerchantFlowTest` Compose UI flows | 2 passed, 0 failed |
| `DocumentationCaptureTest` Compose walkthrough | 1 passed, 0 failed; 38 full-screen PNG captures; all 34 guide chapters illustrated |
| APK artifact copies | Match the tested build; SHA-256 `2e593f162d1c95f10a3aa1467b427e391cbd1d645a50800bbb156ba8bebc3c6c` |

The UI flows covered a sale, process restart, cash-up, switching to Cashier and checking owner-only screens. The first run exposed that the role selector was too far down the More list; it was moved to the top and both flows passed on rerun. The opt-in documentation walkthrough exercised sales, all tender choices, customer credit, stock movements, refunds, expenses, cash-up, reports, CSV export, cashier restrictions, offline local saving, a rejected sync token followed by a successful retry, and ledger verification. It saved 38 actual emulator screenshots; all 34 guide chapters now include a screen.

The broader unit suite, remaining instrumented tests, Python receiver suite and lint were not rerun after the access-flow change. Earlier verification results are retained below as historical results for the previous build state.

## Historical verification before the no-PIN demo change

Verified on 28 November 2026 using JDK 17, Gradle 8.13, Android SDK 36, and a Pixel 3a Android 14 / API 34 emulator.

## Results

| Check | Result |
|---|---|
| Debug APK build | Passed |
| Kotlin unit tests | 10 passed, 0 failures |
| Android instrumented tests | 19 passed, 0 failures, 0 skipped |
| Python receiver tests | 8 passed, 0 failures |
| Android lint | 0 errors; 9 advisory dependency/KTX warnings |
| Checkout with Wi-Fi and mobile data disabled | Passed |
| Actual app force-stop and process restart | Passed |
| Screenshot review | Login, selling, payment, receipt, stock, daily overview, books and cash-up reviewed |

The combined Gradle verification command finished successfully:

```powershell
.\gradlew.bat assembleDebug testDebugUnitTest connectedDebugAndroidTest lintDebug
```

## Verified behaviours

- A $4.50 sale paid with $5 records $0.50 customer credit and reduces the correct stock quantities.
- Sales, stock, credit and balanced journals survive database reopen, activity restart and actual process termination.
- Offline checkout and cash-up work with both emulator network interfaces disabled.
- Repeated sale IDs do not duplicate records; conflicting requests with the same ID are rejected.
- Failed sales roll back inventory, money and event changes together.
- USD/ZiG split tenders retain native currency amounts and recorded exchange rates.
- Credit cannot be overspent, including by splitting it across multiple tender rows.
- Full refunds restore inventory and preserve balanced accounting, including after a cost-changing delivery.
- Blind cash-up posts shortages and closes the shift.
- Cashiers cannot access owner reports or execute owner-only store operations.
- The database rejects modifications and deletion of existing journal events.
- Phone numbers and server credentials use Keystore-backed encryption.
- Real emulator-to-host HTTP sync accepts a batch and its identical replay without duplicating events.
- The server rejects unauthorized HTTP requests, changed payloads, broken chains, unbalanced journals and invalid batches.

The UI runs exposed and resolved keyboard/layout interference with product selection and a notification covering the payment button. A response-stream problem on the emulator was resolved by serving complete HTTP/1.1 responses; the receiver and emulator round-trip tests passed afterward.

## Artifact

`artifacts/paybus-0.1.0-demo.apk`

- Application ID: `zw.co.paybus`
- Version: `0.1.0` / code 1
- Minimum Android: API 26
- Target Android: API 36
- Signing: local debug key
- Historical SHA-256: `1f3a9084b9925f0da6c920091f7f2e959b79a3126441a7b63943620a1781ec4c` (previous build; superseded by the current demo build above)

## Earlier packaging verification on 29 November 2026 (before the no-PIN update)

- Rebuilt the debug APK, reran Kotlin unit verification and Android lint successfully. The APK SHA-256 remains identical to the artifact recorded above.
- Reran all 19 Android regression tests successfully. The additional opt-in documentation test was skipped in the normal run and passed separately with `captureDocs=true`.
- Reran all 8 Python receiver tests successfully.
- The documentation walkthrough exercised product creation, receiving, waste, saved change, credit redemption, split USD/ZiG tender, card simulation, full refund, manual EcoCash recording, expenses, cash-up, reports, CSV picker, real receiver acknowledgement, ledger verification and cashier restrictions.
- Reviewed the final 36-page Word-exported PDF and included 34 raw emulator captures. The guide embeds 28 screenshots across 34 chapters; Word, PDF and HTML versions are included.
- Restored the emulator's original sample database after walkthrough and regression testing, and verified it matched the pre-documentation backup byte for byte.

## Verification scope

This verification covers the non-transacting sample merchant prototype on one emulator. It does not certify real payments, NFC/card hardware, fiscalisation, production security, multiple tills, disaster recovery or low-end physical-device performance. The optional Maestro flow is supplied but was not executed; the executed UI tests use Android Compose instrumentation.

