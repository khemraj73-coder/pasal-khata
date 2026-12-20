# Data sources

Core `BsAdCalendar` accepts only verified BS↔AD date pairs with source URLs, rejects duplicate verified BS or AD dates, and throws when a mapping is absent. The Windows desktop app includes a 1970–2100 BS month-length table adapted from Shiva Thapa's Nepali-Date-Picker (MPL-2.0; see `THIRD_PARTY_NOTICES.md`). Desktop tests cover day-by-day roundtrip consistency across the whole table range, but the table has not yet been cross-checked against two independent official calendar sources. Do not infer month lengths or dates.
