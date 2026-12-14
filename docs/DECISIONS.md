# Decisions
- Application ID: io.github.khemraj73coder.pasalkhata.
- compile/target SDK 37; AGP 9.4.0; Gradle 9.6.0; Kotlin 2.2.10; JDK 17.
- Amounts use integer paisa Long; BigDecimal exact parsing.
- Customer CREDIT_GIVEN and supplier CREDIT_RECEIVED increase their respective balances.
- BS conversion throws without a verified daily table; no guessed dates.
- VAT is configurable; 13% is a suggested default only, not tax advice.
- No network, cloud, accounts, ads or Android backup.
