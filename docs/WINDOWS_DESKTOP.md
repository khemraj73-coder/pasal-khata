# Windows Desktop Edition

## Build and install

The Windows desktop app targets Windows 10/11 and is packaged as an MSI by GitHub Actions. The pipeline runs the shared core tests, desktop feature tests, compiles the app, packages the MSI, installs it on a Windows runner, launches the installed executable, and then uninstalls it.

Workflow: `.github/workflows/windows-desktop.yml`.
Build artifact: `pasal-khata-windows-msi` (available after a successful workflow run).

## Local data

SQLite database: `%APPDATA%\PasalKhata\pasal-khata.db`.

The desktop app does not require a network connection for ledger operations. Backups are encrypted with AES-GCM using a PBKDF2-HMAC-SHA256-derived key. Restore validates SQLite integrity before replacing the active database. Store the backup password separately; it cannot be recovered if lost.

## Current desktop modules

- Customer/supplier ledger with given/received and purchase/payment entries.
- Product inventory with quantity and unit price.
- Sales entry that checks stock, decrements inventory and creates a unique invoice number.
- Cashbook income and expense records.
- Summary report and CSV export.
- Basic PDF invoice export for the latest sale.
- Audit log and Undo for the most recent sale or cashbook entry.
- App Lock with PBKDF2 password verification.
- Bikram Sambat date parsing and BS↔AD conversion using an offline year/month table. Input accepts Devanagari digits; transactions default to today's Kathmandu BS date.

## App Lock and local database

App Lock uses PBKDF2-HMAC-SHA256 to verify the password and blocks the application UI at startup. It does **not** encrypt the live SQLite database file; a Windows user with direct file access can still inspect it. Encrypted backups are AES-GCM protected. Full at-rest database encryption is a separate security milestone.

## Backup and recovery

Use **Business Management → Backup / Lock**. Choose a backup path and a password of at least eight characters. The output is a `.pkb` encrypted backup. Restore overwrites the current local database after authentication and an integrity check. Always create a fresh backup before restoring.

## Windows signing and public release

The workflow can create a signed GitHub release only when manually dispatched with `publish_release=true` and both repository Actions secrets are configured:

- `WINDOWS_CERT_PFX_BASE64`: Base64-encoded PFX code-signing certificate.
- `WINDOWS_CERT_PASSWORD`: PFX password.

A trusted Authenticode certificate must be purchased/issued to the publisher and kept private. Do not commit the PFX or password. Without these secrets, the pipeline only uploads an unsigned MSI artifact; Windows may show an unknown-publisher warning. No public signed release is claimed until signature verification succeeds.

## Known limitations before v1.0

- The app has not yet been manually tested on a separate physical Windows 10/11 PC with different display scaling, account permissions, and printer configurations. The CI smoke test is automated Windows-runner validation, not a substitute for end-user acceptance.
- PDF invoice layout is a basic preview; tax invoice compliance, line-item formatting, print margins, and full Devanagari font/shaping validation need QA before production use.
- Sales are currently single-product-per-entry. Discounts, returns, customer credit posting, purchase invoices, VAT controls, stock adjustments, and multi-line invoices remain to be completed.
- Undo currently supports the latest sale or cashbook entry; product creation and other ledger changes are not reversible through the UI yet.
- The BS date table supports 1970–2100 BS. Validate dates against the source calendar and Nepal's official calendar before accounting-year close.
- A full transitive dependency/license audit, signed installer, installer upgrade/uninstall testing, and release acceptance checklist remain required.
- The app is not certified billing software and must not be used to issue official tax invoices unless the applicable IRD approval and requirements are satisfied.
