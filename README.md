# Pasal Khata / पसल खाता

**Created and maintained by Khemraj Bhattarai**

Offline-first Nepali shop ledger. Amounts are integer paisa; party records stay on-device. No accounts, cloud sync, ads or INTERNET permission.

## Windows desktop edition

A Windows desktop module is now included. It is designed for Windows 10/11 and builds a native `.msi` installer with a Start Menu entry and desktop shortcut. The desktop edition stores its SQLite database locally at `%APPDATA%\\PasalKhata\\pasal-khata.db`; it does not need an account or internet connection. It currently supports customer/supplier accounts, basic debit/credit and purchase/payment entries, balances, recent transaction history and CSV export. The Windows installer is built by the `Windows Desktop Installer` GitHub Actions workflow and is not considered verified until that workflow succeeds and the MSI is tested on a Windows machine.

## Current status

The JVM core tests, Android lint and debug APK build pass in GitHub Actions. The APK is available as the `pasal-khata-debug-apk` artifact on the latest [CI run](https://github.com/khemraj73-coder/pasal-khata/actions/runs/49215033005). This is an early preview, not a stable public release.

## Important notice

This app is a personal record-keeping aid, not certified accounting or tax software. Generated records are not government-approved tax invoices. Users are responsible for record accuracy. VAT settings and all tax treatment must be checked with IRD or a qualified accountant. Provided as-is without warranty.

## Privacy

No INTERNET permission, analytics, ads, telemetry, remote APIs or crash reporting. Customer data stays in app-private storage. Automatic Android backup is disabled. Encrypted export/restore and delete-all-data UI are not complete yet.

## Build

Install JDK 17+, Gradle 9.6.0 and Android SDK Platform 36. Target SDK is Android 17 / API 37. Run:

```sh
gradle :core:test :app:lint :app:assembleDebug
```

The debug APK is at `app/build/outputs/apk/debug/app-debug.apk`.

## Contact

Khemraj Bhattarai · [Khemraj73@gmail.com](mailto:Khemraj73@gmail.com)

MIT licensed. Provided as-is without warranty.

---

Created and maintained by Khemraj Bhattarai.


## Commercial pilot

A cautious pilot and commercialization plan is maintained in [docs/COMMERCIALIZATION.md](docs/COMMERCIALIZATION.md). The app is still a record-keeping aid, not certified accounting or tax software. It is not being advertised as production-ready until the documented release blockers are closed and clean-device installation and recovery tests pass.
