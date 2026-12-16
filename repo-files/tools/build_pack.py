"""Build LionCraft's downloadable pack from the editable repository root."""
import hashlib
import json
from pathlib import Path
from zipfile import ZipFile, ZipInfo, ZIP_DEFLATED

ROOT = Path(__file__).resolve().parents[1]


def build():
    metadata = ROOT / "pack.mcmeta"
    if not (ROOT / "assets").is_dir():
        raise ValueError("Expected an assets folder beside pack.mcmeta.")
    paths = [metadata]
    if (ROOT / "pack.png").is_file():
        paths.append(ROOT / "pack.png")
    paths.extend(sorted((ROOT / "assets").rglob("*")))
    files = {}
    for path in paths:
        if path.is_symlink():
            raise ValueError(f"Symlinks are not allowed in pack assets: {path}")
        if path.is_dir():
            continue
        name = path.relative_to(ROOT).as_posix()
        data = path.read_bytes()
        if path.suffix in {".json", ".mcmeta"}:
            json.loads(data)
        files[name] = data

    output = ROOT / "dist"
    output.mkdir(exist_ok=True)
    pack = output / "tiger-resource-pack.zip"
    with ZipFile(pack, "w", ZIP_DEFLATED, compresslevel=9) as archive:
        for name, data in sorted(files.items()):
            archive.writestr(ZipInfo(name), data, compress_type=ZIP_DEFLATED, compresslevel=9)
    checksum = hashlib.sha1(pack.read_bytes()).hexdigest()
    (output / "pack.sha1").write_text(checksum + "\n", encoding="ascii")
    print(f"{pack.name}: {len(files)} files, SHA-1 {checksum}")


if __name__ == "__main__":
    build()
