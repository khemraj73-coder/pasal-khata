# Project guide

Pasal Khata is an offline Nepali shop ledger. Modules: core (pure Kotlin/JVM business rules) and app (Compose + Room).

Branding is defined in meta.json. Never change it without being asked.

Money is integer paisa Long; never use Float/Double. No INTERNET permission, analytics, ads, cloud, accounts or crash reporting. Disable Android backup. Receipts are not official tax invoices. Read docs/PROGRESS.md and OPEN_QUESTIONS.md before resuming. Run `gradle :core:test :app:lint :app:assembleDebug`. Never claim device QA without evidence.
