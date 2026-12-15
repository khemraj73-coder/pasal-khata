# Pasal Khata — Native UI, Database & Memory Plan

**Status:** Static source audit completed; profiling and implementation pending.  
**Branch:** `perf/native-ui-memory-audit`  
**Architecture:** Kotlin + Jetpack Compose (Android), Kotlin + Compose Desktop (Windows), SQLite, offline-first.

## 1. Preserve the native architecture

Keep native Compose interfaces and local SQLite storage. Do not wrap the application in a browser or add network services. Android and Windows are separate runtime targets and need separate profiling, packaging and acceptance tests.

## 2. Source-audit findings

- The Windows desktop `Store` performs JDBC/SQLite reads and writes synchronously. Initial party loading and UI-triggered refreshes currently call store methods directly from Compose state/event paths. This is a strong candidate for UI-thread stalls and should be measured first.
- Desktop `BusinessPanel` loads products, cash rows and summary when the composable is created and refreshes all three collections together. This can over-fetch when only one tab changes.
- Desktop lists use Compose `LazyColumn` with stable product IDs in the business inventory view; preserve lazy rendering and add stable keys to other repeated lists where data identity is available.
- Android observes party data using Room Flow and `collectAsState`, which is preferable to repeated manual full-list queries; preserve the reactive model and avoid collecting large unbounded transaction histories.
- The desktop app includes PDFBox and SQLite JDBC. Keep PDF generation off the UI thread and avoid holding large rendered PDF/image buffers longer than necessary.
- Monetary values are integer paisa. Any performance change must preserve exact integer arithmetic, transaction boundaries, audit trails and encrypted backup/restore.

## 3. Responsiveness and memory rules

1. Move blocking JDBC operations and report/PDF generation to a bounded IO dispatcher or dedicated repository layer; never block Compose recomposition or input handling.
2. Expose loading, success and error state explicitly; do not silently drop failed writes.
3. Load only the active tab's data and refresh only the collections affected by a successful transaction.
4. Keep lists lazy, keyed by stable IDs, and paginate or limit long transaction histories.
5. Use immutable UI state snapshots and narrow state ownership to avoid rebuilding the whole screen for a small field update.
6. Keep Compose animations restrained and avoid expensive shadows/blur on large scrolling surfaces.
7. Close database cursors/connections deterministically and avoid retaining duplicate full result lists.
8. Generate CSV/PDF exports through streaming writers where practical; keep backup encryption and validation unchanged.
9. Preserve offline operation, app lock, local data privacy and all existing records.
10. Profile Android and Windows process memory separately; do not apply one shared RAM budget.

## 4. Measurement plan

On Windows and Android separately, record:

- Cold startup and time to first interactive screen.
- UI frame time/jank while opening party lists, stock, sales, cashbook and reports.
- Main-thread blocked time during load, save, export and backup.
- SQLite query duration and number of queries per tab visit.
- Memory after opening all tabs, scrolling long lists, exporting and switching screens repeatedly.
- PDF generation duration and peak process memory.
- Long-session behavior with realistic but synthetic records (e.g. 100, 1,000 and 10,000 entries).

Use Android Studio Profiler/Compose tooling on Android and JVM/Compose Desktop profiling on Windows. Record device, OS, JDK, build type and dataset size. Never use real customer data for benchmarks.

## 5. Proposed acceptance gates

These are goals to measure, not current performance claims:

- No disk/database or PDF work blocks the UI thread.
- No visible freeze during party, inventory, cashbook or report navigation.
- Lists remain smooth as record counts grow; queries are bounded.
- Repeated screen navigation does not cause unbounded memory growth.
- No regression in money calculations, balances, stock quantities, audit/undo, app lock, backup/restore or CSV/PDF exports.
- Android and Windows builds and tests pass independently.
- Offline operation and the no-internet privacy model remain intact.

## 6. Safe implementation sequence

1. Capture Android and Windows startup, frame-time, memory and database baselines.
2. Move desktop database operations behind a coroutine/repository boundary and test transaction behavior.
3. Make BusinessPanel load/refresh data per active tab and affected operation.
4. Add bounded history queries and stable list keys where needed.
5. Move PDF/CSV/backup operations off the UI thread and measure peak memory.
6. Run JVM/core tests, Android lint/build, Windows desktop tests and MSI packaging smoke test.
7. Test on real devices before claiming lower RAM or improved responsiveness.

## 7. Non-goals

- No cloud sync, remote analytics or INTERNET permission.
- No migration away from integer paisa, SQLite or encrypted backup.
- No removal of offline workflows, audit history, app lock or privacy controls.
- No blanket rewrite; optimize Android and Windows independently based on measurements.
