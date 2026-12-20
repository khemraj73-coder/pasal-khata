# Decisions

- Application ID: io.github.khemraj73coder.pasalkhata.
- Android 17 is the latest stable target API 37; targetSdk is 37. CI compiles against API 36 because sdkmanager did not publish API 37 in its available package index.
- AGP 9.4.0, Gradle 9.6.0, built-in Kotlin/KGP 2.2.10, Compose compiler plugin 2.2.10 and JDK 17.
- Room uses KSP 2.2.10-2.0.2; android.disallowKotlinSourceSets=false is set for the current KSP-generated source-set registration.
- Money is integer paisa Long; rupee parsing uses exact BigDecimal scale.
- Customer CREDIT_GIVEN and supplier CREDIT_RECEIVED increase their respective balances.
- BS conversion in `core` accepts only verified date pairs and throws otherwise; the Windows desktop app uses a sourced 1970–2100 month-length table that still needs independent cross-checking.
- VAT is configurable; 13% is only a suggested default, not tax advice.
- No network, cloud, accounts, ads or Android backup.
