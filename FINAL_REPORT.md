# Final report — 2026-12-14

> Historical snapshot from 2026-12-14. See [docs/PROGRESS.md](docs/PROGRESS.md) for current status; the Windows desktop edition has since added cashbook, inventory, sales, reports, encrypted backup/restore, App Lock and audit/undo.

## Delivered
- Multi-module Kotlin project with pure JVM core and Android Compose app.
- Integer-paisa Money, exact BigDecimal parsing, lakh/crore grouping, Nepali digit conversion and initial Nepali number words.
- Customer/supplier ledger balance rules and soft-delete fields.
- AES-GCM/PBKDF2 encrypted backup primitive.
- Room party/entry persistence and initial Nepali party/entry screen.
- No-INTERNET manifest gate, allowBackup=false, direct-dependency licence declaration scan and CI.
- Nepal VAT/e-billing disclaimer and source notes.

## Verification
- JVM: PASS. Money tests, deterministic ledger property tests and backup crypto tests all pass.
- Ledger property test: 500 generated datasets, each with 100 customer entries and 100 supplier entries; calculated balances equal the sum of active signed entries.
- Backup crypto: AES-GCM roundtrip and tamper rejection pass.
- Android: PASS. `:app:lint` and `:app:assembleDebug` pass.
- Privacy: PASS. No INTERNET permission in source or merged manifest; Android automatic backup disabled.
- Debug APK artifact: `pasal-khata-debug-apk`, workflow run 49215033005.
- Local environment: JDK 21 and Kotlin compiler available, but no local Gradle executable or Android SDK. CI used JDK 17, Gradle 9.6.0 and Android SDK Platform 36.
- Target SDK 37 (Android 17 stable); compile SDK 36 because sdkmanager did not expose API 37 in its package index.
- No physical-device test was performed.

## Partial / not done
Verified BS↔AD calendar table and conversion, Noto Sans Devanagari font asset/PDF rendering, full audit/undo UI, cashbook, inventory, sales, bills/PDF, statements, due reminders, ageing/reports, app lock, backup/restore UI, delete-all-data, migrations, Roman search, full localization, demo data, TalkBack, 10k-entry performance and process-death/rotation testing remain incomplete. No signed release was created. The current app is an early ledger preview, not a complete bookkeeping product.

## Human review
- Verify Nepali UI strings and number words with a native speaker.
- Supply a verified BS calendar range cross-checked against two independent sources.
- Confirm current Nepal VAT, e-billing/CBMS and invoice obligations with IRD/accountant.
- Confirm app name/trademark and application ID.
- Review Play data-safety requirements, encrypted backup design and signing-key custody.

## Build and install
Install JDK 17+, Gradle 9.6.0 and Android SDK Platform 36. Run:
```sh
gradle :core:test :app:lint :app:assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```
Open Pasal Khata, add a customer/supplier, select the party, choose the transaction type and save a positive rupee amount.

## Backup and restore
The core AES-GCM/PBKDF2 primitive is implemented and tested, but user-facing export/restore is not yet implemented. Do not rely on the current preview as the only copy of important business records.
