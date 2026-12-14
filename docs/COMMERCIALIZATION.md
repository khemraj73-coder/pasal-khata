# Pasal Khata — Commercialization & Pilot Plan

This document defines a cautious route from the current offline-first preview to a paid product. It does not change the app's privacy model or claim that the product is tax-certified.

## Target users
Small retailers, neighborhood shops and independent traders in Nepal who need a simple customer/supplier ledger and prefer local offline storage.

## Product promise
A simple Nepali/English, offline-first shop ledger that helps record balances and transactions on the device. It is a record-keeping aid, not certified accounting, VAT or tax software.

## Proposed offer (validate before launch)

| Edition | Proposed price | Scope |
|---|---:|---|
| Free | NPR 0 | Core ledger and local data |
| Plus | NPR 1,499 one-time introductory price | Additional convenience features, export/restore and standard updates |
| Business | NPR 2,999 one-time introductory price | Plus features, guided setup and priority support for 12 months |

Prices are hypotheses for customer interviews, not final public prices. Confirm customer willingness to pay and support costs before publishing.

## Launch blockers
- Finish and test encrypted export/restore and recovery workflows.
- Verify Windows MSI on clean Windows 10 and 11 machines.
- Verify Android release build and installation on supported devices.
- Confirm all core workflows: create party, debit/credit, payment, balance, history and CSV export.
- Add robust validation, error handling and database migration tests.
- Define license activation, device transfer, offline grace period and support process before implementing paid activation.
- Publish privacy policy, terms, refund policy and support instructions.
- Confirm a payment provider supports the seller's real country, legal status, bank settlement and currency.
- Keep all payment secrets server-side; never collect or store card numbers in the app.

## Privacy principles
- Preserve offline-first behavior and no mandatory account.
- No analytics, ads, telemetry or cloud sync by default.
- Any optional online feature requires clear opt-in, purpose limitation and a privacy review.
- Customer ledger data must never be sent to the developer.
- Do not add remote activation that disables access to a customer's own records.

## Tax and legal positioning
The app is a personal/business record-keeping aid only. Do not market it as government-approved invoicing, certified accounting or tax-compliant software. Users must verify tax treatment and statutory requirements with IRD or a qualified accountant.

## Pilot plan
1. Recruit 3–5 shop owners for a clearly labelled preview.
2. Obtain consent before installing or observing usage.
3. Test installation, first-use setup, daily entries, balance accuracy, export and restore.
4. Record feedback without collecting actual customer names, phone numbers or financial records.
5. Fix critical defects and repeat the tests.
6. Ask pilot users whether they would pay and which tier/price they prefer.
7. Publish a stable release only after the release checklist passes.

## Success measures
- Clean install succeeds on supported Windows versions.
- All core ledger tests pass.
- Backup can be restored and balances remain accurate.
- No critical privacy/security findings.
- Pilot users can complete common tasks without developer assistance.
- Support workload and price make the product sustainable.

## Release decision
Do not accept payment or label the app production-ready until the launch blockers are closed and a stable release is verified.
