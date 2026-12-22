"""Build the private Pie DMS dependency without changing the platform ABI."""
from pathlib import Path
import subprocess

base = Path(__file__).resolve().parent / "blobs"
out = base / "compat"
out.mkdir(exist_ok=True)
old = "libstagefright_foundation.so"
new = "libaura_dax28_foundation.so"
service = "libdlbdsservice.so"
for src, dst, tag in [
    (base / "vendor/lib64" / service, service, "(NEEDED)"),
    (base / "system/system/lib64/vndk-28" / old, new, "(SONAME)"),
]:
    data = src.read_bytes()
    marker = old.encode() + b"\0"
    if data.count(marker) != 1:
        raise ValueError(f"Unexpected Pie input: {src}")
    target = out / dst
    target.write_bytes(data.replace(marker, new.encode().ljust(len(marker), b"\0")))
    entries = subprocess.check_output(["readelf", "-d", target], text=True)
    if not any(tag in line and f"[{new}]" in line for line in entries.splitlines()):
        raise ValueError(f"Invalid dynamic entry: {target}")
