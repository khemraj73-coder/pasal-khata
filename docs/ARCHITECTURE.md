# Architecture
core is pure Kotlin/JVM and owns Money, ledger rules, formatting, date conversion contract, reports and backup encryption. app uses Compose, Room and WorkManager. No network permission; data is app-private.
