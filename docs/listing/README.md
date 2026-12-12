# FolioSeek alpha.3 listing kit

Draft material, not submitted. [English-first and Russian copy](FOLIOSEEK.md) ·
[Separate 400×400 avatar](folioseek-avatar-400.png) ·
[Genuine compact signed-reader capture](folioseek-alpha3-compact-reader.png)

**GitHub:** [v0.1.0-alpha.3](https://github.com/Beykus-Y/FolioSeek/releases/tag/v0.1.0-alpha.3) ·
[folioseek-0.1.0-alpha.3.jar](https://github.com/Beykus-Y/FolioSeek/releases/download/v0.1.0-alpha.3/folioseek-0.1.0-alpha.3.jar) ·
[SHA256SUMS.txt](https://github.com/Beykus-Y/FolioSeek/releases/download/v0.1.0-alpha.3/SHA256SUMS.txt)

For a future CurseForge listing subject to approval, use the exact verified
JAR as **Alpha**, tag Fabric / Minecraft Java 26.4, declare Fabric API required,
select MIT, and keep external download links out of the platform description.
No app or Rewards approval is claimed. See the [official moderation policy](https://support.curseforge.com/support/solutions/articles/9000197279-moderation-policies)
and [submission guide](https://support.curseforge.com/support/solutions/articles/9000197241-creating-and-submitting-a-project).

## Release evidence and screenshot

Alpha.3 points to `e7e37fd8c2ee9e83f60388f7bf9cde0f1e76c14f`.
[Hosted build 48906145765](https://github.com/Beykus-Y/FolioSeek/actions/runs/48906145765)
ran unit tests, verified the JAR, and drove the packaged client on Linux.
The signed-reader test captured **854×480** and **480×360** physical windows
and **640×480 physical / 320×240 effective** at Auto GUI scale 2×.
These are sampled layouts, not a guarantee for smaller manual scales.
The test exercised keyboard focus, Cyrillic search, local lectern preview,
and compact Find geometry in a single-player fixture. It did not capture
native Narrator audio, validate a separate dedicated server, or validate a
replacement reader.

Suggested caption: “Find a matching page in a signed vanilla book at the
smallest tested Auto GUI size (320×240 effective).” The included PNG is
byte-for-byte `0002_folioseek-small-reader.png` from the exact
[packaged-client diagnostics](https://github.com/Beykus-Y/FolioSeek/actions/runs/48906145765/artifacts/16585453190);
SHA-256 `db2abce1dabbcc1e44d24357a00aca217402811c2803d4f79f7d3133a4a124c5`.
Only the filename changed. The capture includes vanilla Minecraft artwork;
it is not represented as MIT-licensed artwork of this project.

## Avatar source

Derived only from the [128×128 project icon](../../src/main/resources/assets/folioseek/icon.png),
Git blob `d0a58755eea0e524d75257ae2fdfb2f2fd8b2c64); see [NOTICE](../../NOTICE.md)
and [MIT LICENSE](../../LICENSE). Apply nearest-neighbor 3× scaling (384×384)
and center on a neutral opaque 400×400 square, with 8 pixels of placement margin.
No outside art. The avatar is not a gameplay image.

```python
from PIL import Image

source = Image.open("src/main/resources/assets/folioseek/icon.png").convert("RGBA")
assert source.size == (128, 128)
canvas = Image.new("RGBA", (400, 400), "#211b25")
canvas.alpha_composite(source.resize((384, 384), Image.Resampling.NEAREST), (8, 8))
canvas.convert("RGB").save("docs/listing/folioseek-avatar-400.png", optimize=True)
```
