# FolioSeek alpha.4 listing kit

Draft material, not submitted. [English-first and Russian copy](FOLIOSEEK.md) ·
[Separate 400×400 avatar](folioseek-avatar-400.png) ·
[Historical alpha.3 compact signed-reader capture](folioseek-alpha3-compact-reader.png)

**GitHub:** [v0.1.0-alpha.4](https://github.com/Beykus-Y/FolioSeek/releases/tag/v0.1.0-alpha.4) ·
[folioseek-0.1.0-alpha.4.jar](https://github.com/Beykus-Y/FolioSeek/releases/download/v0.1.0-alpha.4/folioseek-0.1.0-alpha.4.jar) ·
[SHA256SUMS.txt](https://github.com/Beykus-Y/FolioSeek/releases/download/v0.1.0-alpha.4/SHA256SUMS.txt)

For a future CurseForge listing subject to approval, use the exact verified
JAR as **Alpha**, tag Fabric / Minecraft Java 26.4, declare Fabric API required,
select MIT, and keep external download links out of the platform description.
No app or Rewards approval is claimed. See the [official moderation policy](https://support.curseforge.com/support/solutions/articles/9000197279-moderation-policies)
and [submission guide](https://support.curseforge.com/support/solutions/articles/9000197241-creating-and-submitting-a-project).

## Release evidence

Alpha.4 points to `fa6fef197fb4b4c91f115bd6365bc6273c5e27ed`.
The published JAR SHA-256 is
`9f1d7bdfb9138a6d69e9221446179759f2b138b4892c5c6631dfdcbff171be35`.
It fixes a crash when the book reader closed with Find open and no
focused widget. [Hosted build 48918538100](https://github.com/Beykus-Y/FolioSeek/actions/runs/48918538100)
ran unit tests, verified the JAR, and exercised signed-reader focus,
Cyrillic search, local lectern preview, compact Find geometry and Java
Narrator dispatch in a real integrated Minecraft client on Linux.
Tested window sizes include **854×480** and **480×360** physical and
**640×480 physical / 320×240 effective** at Auto GUI scale 2×.
These are sampled layouts, not a guarantee for smaller manual scales.
[Combined hosted client job 150527432293](https://github.com/Beykus-Y/FolioSeek/actions/runs/48941534331/job/150527432293)
also verified the published alpha.4 JAR's checksum and repeated client
acceptance alongside the published MapWallProof and Hopperwright alphas.
Neither test establishes audible native Narrator speech, a separate
dedicated server or two-client behavior, or replacement-reader support.

## Historical alpha.3 screenshot (not alpha.4 evidence)

Suggested caption: “Historical alpha.3 capture: Find in a signed vanilla book at the
smallest tested Auto GUI size (320×240 effective).” The included PNG is
byte-for-byte `0002_folioseek-small-reader.png` from the exact
[packaged-client diagnostics](https://github.com/Beykus-Y/FolioSeek/actions/runs/48906145765/artifacts/16585453190);
SHA-256 `db2abce1dabbcc1e44d24357a00aca217402811c2803d4f79f7d3133a4a124c5`.
Only the filename changed. The capture includes vanilla Minecraft artwork;
it is not represented as MIT-licensed artwork of this project.

## Avatar source

Derived only from the [128×128 project icon](../../src/main/resources/assets/folioseek/icon.png),
Git blob `d0a58755eea0e524d75257ae2fdfb2f2fd8b2c64`; see [NOTICE](../../NOTICE.md)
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
