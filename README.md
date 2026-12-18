# Simple Modpack Update Checker (UNOFFICIAL)

Fabric 1.20.1 backport of Simple Modpack Update Checker 2.0.0 by LifeIsAParadox / Wohlhabend. It checks a configured modpack version against a Modrinth project or a remote pack.toml version and shows a notification when they differ.

## Installation

Use Minecraft Java 1.20.1, Fabric Loader 0.16.10 or later, and Java 17. This mod runs on the client.

## Configuration

Edit `config/simple-modpack-update-checker.json` after the first launch.

```json
{
  "configVersion": 2,
  "localVersion": "3.3.3",
  "identifier": "KmiWHzQ4",
  "minecraftVersions": ["1.20.1"],
  "releaseChannel": "release"
}
```

The identifier may be a Modrinth project ID or a URL to a text file containing a `version = "..." ` line. Minecraft version and release-channel filters apply to Modrinth IDs. Release channels are `release`, `beta`, and `alpha`, with each including the more stable channels. Existing version 2 configuration is supported.

## Attribution

Original project https://modrinth.com/mod/smuc  
Original source https://github.com/LifeIsAParadox/simple-modpack-update-checker  
Port source https://github.com/JustHari01/Simple-Modpack-Update-Checker-1.20.1-Fabric-Port

MIT license. This unofficial port is not affiliated with the original author. Client runtime verification remains outstanding.

AI tools assisted with the version adaptation and release documentation.
