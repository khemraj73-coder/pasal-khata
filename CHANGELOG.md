# Changelog

## v0.5.0 — 2026-12-29
- दैनिक स्वचालित अपडेट (नयाँ संस्करण जारी)

## 0.3.0 — 2026-12-20
- Added encrypted backup export/restore to the Android app: a validated logical ledger snapshot is encrypted with the shared AES-GCM/PBKDF2 `BackupCrypto` primitive and written/read through the Storage Access Framework, so no storage permission is needed.
- Added the Android delete-all-data control with confirmation, and clear a selected party when it no longer exists after a delete or restore.
- Added the `BackupFormat` core codec (escaped text records, header/duplicate/orphan/type/amount validation) with roundtrip and rejection tests; restore decodes and validates the whole snapshot before replacing data in one Room transaction.
- Android backups are not interchangeable with the Windows desktop `.pkb` backups: each platform restores its own format.
- Raised the Android `minSdk` to 26 because the shared backup crypto needs `PBKDF2WithHmacSHA256` (Android 8.0+).
- Unified the app, desktop, citation and metadata versions at 0.3.0.

## 0.2.0 — 2026-12-20
- Added a Windows desktop edition (Compose Desktop, MSI): party ledger, inventory, single-item sales with stock checks, cashbook, summary/CSV reports and a basic PDF invoice export.
- Added AES-GCM encrypted backup/restore with PBKDF2-HMAC-SHA256 keys, App Lock password verification, an audit log and Undo for the latest sale or cashbook entry.
- Added offline Bikram Sambat ↔ Gregorian conversion (1970–2100 BS month-length table, Devanagari input) and used it to validate sale and cashbook dates.
- Fixed Windows money display to use Nepali lakh/crore grouping, made rupee parsing exact (rejects more than two decimals and keeps the sign of negative input) and fixed CSV quote escaping and missing export directories.
- Added the Windows MSI build, install/launch/uninstall smoke test, optional Authenticode signing and desktop feature tests to CI.
- `BsAdCalendar` now rejects duplicate verified BS or AD mappings, and the BS table has a full-range roundtrip test.
- Unified the app, desktop, citation and metadata versions at 0.2.0 and refreshed status/data-source documentation.

## 0.1.0 — 2026-12-14
- Initial offline-first Kotlin/Compose and pure-core project.
- Integer-paisa money utilities, ledger rules and property tests.
- Room party/entry persistence and starter Nepali UI.
- BS calendar, full accounting, encrypted backup UI and device QA remain open.
