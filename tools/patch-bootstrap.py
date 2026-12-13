#!/usr/bin/env python3
"""Rewrite the app data path inside the bundled bootstrap archives.

The PRoot and Termux:X11 files in app/src/main/assets/bootstrap/*.tar were built
for Vectras VM, whose app ID is com.vectras.vm, so they contain the path
/data/data/com.vectras.vm/ (for example proot's library RUNPATH and loader path).
MobiVM's app ID is com.mobivm.app, which has exactly the same length, so the
path can be replaced byte for byte without breaking the binaries.

Usage: python3 tools/patch-bootstrap.py [new.app.id]
Run it again after copying new bootstrap archives from upstream.
"""
import io
import pathlib
import sys
import tarfile

OLD_ID = "com.vectras.vm"
NEW_ID = sys.argv[1] if len(sys.argv) > 1 else "com.mobivm.app"
OLD = f"/data/data/{OLD_ID}/".encode()
NEW = f"/data/data/{NEW_ID}/".encode()

if len(OLD) != len(NEW):
    sys.exit(f"{NEW_ID!r} is not the same length as {OLD_ID!r}; binary files can't be patched in place.")

root = pathlib.Path(__file__).resolve().parent.parent
archives = sorted((root / "app/src/main/assets/bootstrap").glob("*.tar"))
if not archives:
    sys.exit("No bootstrap archives found.")

for archive in archives:
    out = io.BytesIO()
    total = 0
    with tarfile.open(archive, "r") as src, tarfile.open(fileobj=out, mode="w", format=tarfile.GNU_FORMAT) as dst:
        for member in src.getmembers():
            if member.isfile():
                data = src.extractfile(member).read()
                count = data.count(OLD)
                if count:
                    data = data.replace(OLD, NEW)
                    total += count
                    print(f"  {archive.name}: {member.name} ({count})")
                dst.addfile(member, io.BytesIO(data))
            else:
                dst.addfile(member)
    archive.write_bytes(out.getvalue())
    print(f"{archive.name}: {total} replacements")
