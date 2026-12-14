#!/usr/bin/env python3
from pathlib import Path
bad=("gpl-","lgpl-","agpl-")
files=list(Path(".").glob("**/*.gradle.kts"))+list(Path(".").glob("**/libs.versions.toml"))
hits=[(str(f),term) for f in files for term in bad if term in f.read_text(errors="ignore").lower()]
if hits: print(hits);raise SystemExit(1)
print("Direct dependency declaration scan passed; transitive licence audit remains a release task.")
