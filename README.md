# Pasal Khata / पसल खाता

**Created and maintained by Khemraj Bhattarai**

Offline-first Nepali shop ledger. Amounts are integer paisa; party records stay on-device. No accounts, cloud sync, ads or INTERNET permission.

## Windows desktop edition

A native Windows 10/11 Compose Desktop app is being built as an MSI installer. The desktop module now includes customer/supplier ledgers, inventory, single-item sales, cashbook, summary/CSV reports, encrypted AES-GCM backup/restore, PBKDF2 App Lock, audit log with sale/cashbook Undo, and offline BS↔AD date conversion. Basic PDF invoice export is included but still needs layout and Devanagari rendering QA.

The SQLite database is stored at `%APPDATA%\PasalKhata\pasal-khata.db`. No account or internet connection is required for local operations. See [Windows build, install, backup and release guide](docs/WINDOWS_DESKTOP.md).

The Windows workflow runs JVM and desktop tests, compiles the app, builds an MSI, and performs an install/launch smoke test on a Windows runner. An unsigned MSI is not a trusted public release. A signed GitHub release requires a publisher-owned Authenticode certificate configured as the repository Actions secrets described in the guide.

## Current status

The project has two clients: a Windows desktop edition (MSI) and an Android app. Desktop source includes the party ledger, inventory, sales, cashbook, reports, encrypted backup/restore, App Lock, audit/undo and BS↔AD dates; the `Windows Desktop Installer` workflow runs core and desktop tests, builds the MSI and performs an install/launch smoke test on a Windows runner.

The Android app is an early preview with party/entry storage, a starter Compose UI, encrypted backup export/restore and delete-all-data. Its JVM core tests, lint and debug APK build run in CI, and the APK is available as the `pasal-khata-debug-apk` artifact of the latest [CI run](https://github.com/khemraj73-coder/pasal-khata/actions). No signed public release is claimed; this is not a stable release.

## Important notice

This app is a personal record-keeping aid, not certified accounting or tax software. Generated records are not government-approved tax invoices. Users are responsible for record accuracy. VAT settings and all tax treatment must be checked with IRD or a qualified accountant. Provided as-is without warranty.

## Privacy

No INTERNET permission, analytics, ads, telemetry, remote APIs or crash reporting. Customer data stays in app-private storage. Automatic Android backup is disabled. Android and the Windows desktop edition both provide encrypted manual backup/restore; the Android app also has delete-all-data, while a desktop delete-all-data control is still missing. Android and Windows backup files use different formats, so restore a backup on the same platform that created it.

## Build

Install JDK 17+, Gradle 9.6.0 and Android SDK Platform 36. Target SDK is Android 17 / API 37. Run:

```sh
gradle :core:test :app:lint :app:assembleDebug
```

The debug APK is at `app/build/outputs/apk/debug/app-debug.apk`. The Windows desktop MSI is built on Windows with `gradle :desktop:packageMsi` (see the [desktop guide](docs/WINDOWS_DESKTOP.md)).

## Contact

Khemraj Bhattarai · [Khemraj73@gmail.com](mailto:Khemraj73@gmail.com)

MIT licensed. Provided as-is without warranty.

---

Created and maintained by Khemraj Bhattarai.


## Commercial pilot

A cautious pilot and commercialization plan is maintained in [docs/COMMERCIALIZATION.md](docs/COMMERCIALIZATION.md). The app is still a record-keeping aid, not certified accounting or tax software. It is not being advertised as production-ready until the documented release blockers are closed and clean-device installation and recovery tests pass.
