#!/usr/bin/env python3
"""Makes the download packs from packs/ and the list of them for the app.

Writes build/packs/<id>-<hash>.zip and app/src/main/assets/packs.json. Same
pictures give the same files, so nothing has to be loaded again without need.
"""
import hashlib
import json
import pathlib
import zipfile

root = pathlib.Path(__file__).resolve().parent.parent
out = root / "build" / "packs"
out.mkdir(parents=True, exist_ok=True)
for old in out.glob("*.zip"):
    old.unlink()
packs = []
for name in ("s8", "s9", "n8", "n9", "s10", "n10", "s20", "s21u"):
    files = sorted((root / "packs" / name).iterdir()) if (root / "packs" / name).exists() else []
    if not files:
        continue  # everything of this phone is in the app (app/src/main/assets/anim/)
    temp = out / f"{name}.tmp"
    with zipfile.ZipFile(temp, "w", zipfile.ZIP_STORED) as pack:
        for file in files:
            pack.writestr(zipfile.ZipInfo(file.name, (2017, 1, 1, 0, 0, 0)), file.read_bytes())
    data = temp.read_bytes()
    digest = hashlib.sha256(data).hexdigest()
    temp.rename(out / f"{name}-{digest[:12]}.zip")
    packs.append({"id": name, "size": len(data), "sha256": digest})
    print(name, f"{len(data) / 1e6:.1f} MB")
(root / "app/src/main/assets/packs.json").write_text(json.dumps(packs, indent=1) + "\n")
