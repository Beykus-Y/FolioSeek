"""Reject malformed packaging and accidental test or dependency bundling."""
import json
from pathlib import Path
import sys
import zipfile

versions = [line.split("=", 1)[1].strip()
            for line in (Path(__file__).resolve().parents[1] / "gradle.properties").read_text(encoding="utf-8").splitlines()
            if line.startswith("mod_version=")]
if len(versions) != 1 or not versions[0]:
    raise SystemExit("expected one mod_version in gradle.properties")
artifact = Path(sys.argv[1])
if artifact.name != f"folioseek-{versions[0]}.jar":
    raise SystemExit(f"incorrect product JAR name: {artifact.name}")

with zipfile.ZipFile(artifact) as jar:
    names = set(jar.namelist())
    required = {"LICENSE", "fabric.mod.json", "folioseek.client.mixins.json",
                "assets/folioseek/icon.png", "assets/folioseek/lang/en_us.json",
                "assets/folioseek/lang/ru_ru.json",
                "io/github/beykusy/folioseek/FolioSeekClient.class",
                "io/github/beykusy/folioseek/BookSearch.class",
                "io/github/beykusy/folioseek/FindLayout.class",
                "io/github/beykusy/folioseek/FindNarration.class",
                "io/github/beykusy/folioseek/mixin/BookViewAccessor.class"}
    if missing := required - names:
        raise SystemExit(f"JAR missing {sorted(missing)}")
    if any(n.endswith(".jar") or "ReaderClientTest" in n for n in names):
        raise SystemExit("test or dependent JAR leaked into release")
    metadata = json.loads(jar.read("fabric.mod.json"))
    if metadata["id"] != "folioseek" or metadata["version"] != versions[0]:
        raise SystemExit("incorrect mod id or release version in JAR metadata")
    if metadata["environment"] != "client" or metadata["depends"]["minecraft"] != "26.4":
        raise SystemExit("incorrect supported environment or Minecraft version")
    if jar.read("assets/folioseek/icon.png")[:8] != b"\x89PNG\r\n\x1a\n":
        raise SystemExit("icon is not a PNG")
print("JAR metadata, classes, translations, license and original icon verified.")
