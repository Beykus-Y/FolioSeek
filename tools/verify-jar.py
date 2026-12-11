"""Reject malformed packaging and accidental test or dependency bundling."""
import json
import sys
import zipfile

with zipfile.ZipFile(sys.argv[1]) as jar:
    names = set(jar.namelist())
    required = {"LICENSE", "fabric.mod.json", "folioseek.client.mixins.json",
                "assets/folioseek/icon.png", "assets/folioseek/lang/en_us.json",
                "assets/folioseek/lang/ru_ru.json",
                "io/github/beykusy/folioseek/FolioSeekClient.class",
                "io/github/beykusy/folioseek/BookSearch.class",
                "io/github/beykusy/folioseek/mixin/BookViewAccessor.class"}
    if missing := required - names:
        raise SystemExit(f"JAR missing {sorted(missing)}")
    if any(n.endswith(".jar") or "ReaderClientTest" in n for n in names):
        raise SystemExit("test or dependent JAR leaked into release")
    metadata = json.loads(jar.read("fabric.mod.json"))
    if metadata["environment"] != "client" or metadata["depends"]["minecraft"] != "26.4":
        raise SystemExit("incorrect supported environment or Minecraft version")
    if jar.read("assets/folioseek/icon.png")[:8] != b"\x89PNG\r\n\x1a\n":
        raise SystemExit("icon is not a PNG")
print("JAR metadata, classes, translations, license and original icon verified.")
