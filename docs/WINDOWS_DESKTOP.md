# Windows Desktop Edition

## Goal
Provide a native Windows 10/11 installer for Pasal Khata. The desktop UI is Kotlin/Compose Desktop; local persistence uses SQLite JDBC. The existing Android app remains separate and unchanged.

## Build
On Windows with JDK 17 and Gradle 9.6.0:

```powershell
gradle :core:test :desktop:compileKotlin
gradle :desktop:packageReleaseMsi
```

The MSI is emitted under `desktop/build/compose/binaries/main-release/msi/`. GitHub Actions builds and uploads the MSI as the `pasal-khata-windows-msi` artifact.

## Install / data
Run the MSI, follow the installer, and launch **Pasal Khata** from the Start Menu. The database is stored at:

`%APPDATA%\PasalKhata\pasal-khata.db`

The desktop build does not request network access. Keep regular backups of the database file until the in-app backup/restore workflow is delivered.

## Current desktop scope
- Create customer and supplier accounts.
- Record customer given/received and supplier purchase/payment entries.
- Calculate party balances from the transaction ledger.
- View recent transactions.
- Export transaction rows as CSV to the Desktop folder.

## Not yet complete
This is an initial desktop preview, not a full accounting suite. Inventory, cashbook, invoice/PDF, BS calendar, reports, audit/undo, encrypted backup/restore, app lock, data migration, full accessibility, and device-level Windows QA remain outstanding. No code signing certificate is configured, so Windows may show an unknown-publisher warning. Do not use it as certified tax-invoice software.
