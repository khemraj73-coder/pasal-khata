# Progress — 2026-12-20

## Core (`core/`)
- [x] Integer-paisa Money arithmetic, exact BigDecimal rupee parsing, lakh/crore grouping, Nepali digits and number words.
- [x] Ledger balance rules with a deterministic property-test suite.
- [x] AES-GCM/PBKDF2 backup encryption primitive with roundtrip and tamper tests.
- [x] Verified-date-pair BS↔AD contract (rejects duplicate BS or AD mappings) and Asia/Kathmandu zone.
- [ ] Native-speaker review of Nepali number words and UI strings.

## Android (`app/`)
- [x] Room party/entry storage and starter Compose party/entry screen.
- [x] No-INTERNET manifest gate, `allowBackup=false` and direct-dependency licence scan in CI.
- [x] Encrypted export/restore of a validated logical snapshot (AES-GCM/PBKDF2, Storage Access Framework) and delete-all-data UI.
- [ ] Cashbook, inventory, sales, invoices, reports, audit/undo UI, app lock, migrations and device QA (including an export → delete → restore drill).

## Windows desktop (`desktop/`)
- [x] Party ledger, inventory, single-item sales with stock checks, cashbook, summary/CSV reports and basic PDF invoice export.
- [x] AES-GCM encrypted backup/restore, App Lock (PBKDF2), audit log and Undo for the latest sale or cashbook entry.
- [x] Offline BS↔AD conversion for 1970–2100 BS with Devanagari input; the month-length table is adapted from an MPL-2.0 source.
- [x] MSI packaging, install/launch/uninstall smoke test and optional Authenticode signing workflow.
- [ ] Multi-line invoices, discounts/returns, purchase invoices, VAT controls, stock adjustments, full Undo coverage and manual clean-machine testing.
- [ ] Independent cross-check of the BS table against two official calendar sources.
- [ ] Signed public release (requires a publisher certificate) and payment/activation design.

## Release
- [ ] Signed release, store/F-Droid review and completed release checklist.
