# Paybus Android merchant prototype

Paybus is a native Kotlin / Jetpack Compose merchant app for the workflows in the supplied Paybus and Ka1 documents. This first version uses a sample tuckshop, works locally without a network, and optionally synchronizes its immutable journal to a local development server. It does not process real payments.

## Run the app

Download the [demo APK](artifacts/paybus-0.1.0-demo.apk), then follow the [illustrated user guide](docs/README.md). The guide is available as [PDF](docs/Paybus_User_Guide.pdf), [Word](docs/Paybus_User_Guide.docx), and [HTML](docs/index.html), with actual app screenshots. See [TESTING.md](TESTING.md) for executed checks and known limits.

Open this folder in Android Studio with JDK 17 and Android SDK 36. Set `sdk.dir` in your own `local.properties`. The project includes the Gradle 8.13 wrapper.

```powershell
.\gradlew.bat assembleDebug
.\gradlew.bat installDebug
```

The APK is generated at `app/build/outputs/apk/debug/app-debug.apk`. Android 8.0 / API 26 or later is required. The app targets API 36.

The app opens directly in the Owner demo. In **More → Demo role**, switch to Cashier to explore its restricted screens or back to Owner. No PIN is required. Roles are for guided demonstration only; use synthetic data.

1. Open the demo shop and open a shift.
2. Add products to the basket, then select **Take payment**.
3. Add one or more payments. USD cash, ZiG cash, manually confirmed EcoCash, simulated cards and customer change credit are supported.
4. For overpaid USD cash, return cash or save the change against a customer phone number.
5. Complete the sale. The receipt is non-fiscal.
6. In **More**, close the shift and enter physical USD and ZiG counts. Expected figures appear only after submission.

The owner can receive stock on supplier credit, record waste and expenses, issue full USD-cash refunds, inspect daily activity and financial statements, export the journal as CSV, and verify the journal chain.

## Local synchronization

The server needs Python 3.10+ with its standard library; there are no pip dependencies. It listens only on loopback and must not be exposed as a production service.

```powershell
$env:PAYBUS_SYNC_TOKEN = 'choose-a-local-development-token'
python backend/server.py
```

In the Android app, open **More → Sync settings**. For an Android emulator, enter `http://10.0.2.2:8787` and the same token. A physical device can use `adb reverse tcp:8787 tcp:8787` and `http://127.0.0.1:8787` with the debug build.

Manual sync sends batches in sequence. WorkManager also schedules network-constrained background retries. Only server-acknowledged IDs are marked synced. The receiver validates sequence, SHA-256 fingerprints and balanced journal lines, and rejects a repeated ID with different content. Repeated identical batches are safe. Server data persists in `backend/events.db`.

This is an upload-only, single-device prototype. It is not multi-device inventory synchronization or a device-restoration service. Keep the app installed; uninstalling or clearing app storage removes its local database. Sync tokens and customer phone numbers are encrypted using an Android Keystore AES-GCM key. Phone lookups use a Keystore-backed HMAC rather than storing the number as an index. Cloud backup and device transfer are disabled. The database uses Android application-private storage, but is not SQLCipher-encrypted.

## Automated verification

```powershell
python -m unittest discover -s backend -v
.\gradlew.bat testDebugUnitTest lintDebug
```

For instrumented tests, boot an Android emulator, start the local server with `PAYBUS_SYNC_TOKEN=paybus-local-test`, then run:

```powershell
.\gradlew.bat connectedDebugAndroidTest
```

The connected test suite resets the sample `paybus.db` used by the UI tests. Run it only on a development emulator, never on a merchant's device. Database tests use separate disposable databases. Tests cover accounting, rounding, mixed tenders, credit redemption, failed-operation rollback, durable storage, refunds, role restrictions, immutable events, retry acknowledgement, real HTTP synchronization, and the Compose checkout/cash-up flow.

Reports are generated under `app/build/reports/tests`, `app/build/reports/androidTests`, and `app/build/reports/lint-results-debug.html`.

An additional host check, `scripts/verify_process_restart.py`, force-stops and relaunches the sample app and compares its persisted events, balances, stock and credit. Its docstring explains the required preparation. The `.maestro/sale.yaml` file is an optional Maestro smoke flow; the executed UI suite uses Android's native Compose test framework.

## Architecture

- `Domain.kt`: integer-minor-unit money, decimal FX conversion and balanced sale journals. No floating-point arithmetic is used for financial calculations.
- `Store.kt`: SQLite transactions commit event, projections and outbox together. Events are append-only; corrections use reversing entries. Stock rounding is posted explicitly to its own account.
- `Sync.kt`: ordered HTTP upload, acknowledgement validation, retry/backoff with WorkManager.
- `SecretVault.kt`: installation-bound encryption for the receiver credential.
- `MainActivity.kt`: merchant and owner Compose screens; local reads/writes run off the main thread.
- `backend/server.py`: persistent, transactional, idempotent development receiver.

## Boundaries of this version

This is a functional, non-transacting prototype, not a production payment product. Card approval is simulated; EcoCash is an independently confirmed manual record. There is no acquirer SDK, live KYC, bank settlement, ZIMRA FDMS connection, lending, supplier marketplace, push digest, or cloud AI. Refunds are full-sale USD-cash refunds and must be reconciled separately with any external provider. Customer change credit remains local to this shop. Monetary reporting uses recorded USD equivalents; automatic FX revaluation is not implemented.

Before a live pilot, replace the demo identities with provisioned merchant/device authentication and configurable staff credentials, complete database encryption and recovery, add server tenant authorization and device revocation, determine conflict rules for multiple tills, configure real acquiring and fiscal integrations, and test on the target low-end devices. These are separate from the demo's completed merchant flows.

The supplied proposals, guidance and HTML references remain unchanged. Their commercial numbers, licensing claims and fee assumptions were not independently revalidated as part of implementation.
