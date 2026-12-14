# Decisions

- Application ID: io.github.khemraj73coder.pasalkhata.
- Android 17 is the latest stable target API 37; targetSdk is 37. CI compiles against API 36 because sdkmanager did not publish the API 37 platform package in its available repository index.
- AGP 9.4.0, Gradle 9.6.0, Kotlin 2.2.10 and JDK 17.
- AGP built-in Kotlin is disabled for explicit Kotlin Android/KSP plugin compatibility.
- Money is integer paisa Long; rupee parsing uses exact BigDecimal scale.
- Customer CREDIT_GIVEN and supplier CREDIT_RECEIVED increase their respective balances.
- BS conversion throws without a verified daily table; no guessed dates.
- VAT is configurable; 13% is only a suggested default, not tax advice.
- No network, cloud, accounts, ads or Android backup.
