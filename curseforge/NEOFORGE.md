# NeoForge files for CurseForge

Upload these to the same CurseForge project as the Fabric files. For each branch, open its latest
green **build** run on the Actions tab, download **Artifacts › miners-vacuum-neoforge**, unzip it and
use the jar without `-sources`.

| Branch | Jar | Display name | Game versions to tick | Needs NeoForge |
|---|---|---|---|---|
| `neoforge-26.4` | `miners-vacuum-neoforge-1.0.0+26.4.jar` | Miner's Vacuum 1.0.0 (NeoForge 26.4) | 26.4, 26.4.1 | 26.4.0.34-beta or newer |
| `neoforge-26.3` | `miners-vacuum-neoforge-1.0.0+26.3.jar` | Miner's Vacuum 1.0.0 (NeoForge 26.3) | 26.3 | 26.3.0.76 or newer |
| `neoforge-26.2` | `miners-vacuum-neoforge-1.0.0+26.2.jar` | Miner's Vacuum 1.0.0 (NeoForge 26.2) | 26.2 | 26.2.0.57 or newer |
| `neoforge-26.1` | `miners-vacuum-neoforge-1.0.0+26.1.jar` | Miner's Vacuum 1.0.0 (NeoForge 26.1) | 26.1, 26.1.1, 26.1.2 | 26.1.0.19-beta or newer |

Same for all of them:

| Field | Value |
|---|---|
| Release type | Release |
| Mod loader | NeoForge |
| Java version | Java 25 |
| Environment | Client and Server |
| Related projects | None (Fabric API is only for the Fabric files) |

## Requirements section for the description

Replace the Requirements section of the CurseForge description with:

```markdown
## Requirements

- Minecraft Java Edition **26.1 – 26.4.1** (download the file for your version and mod loader)
- Java 25
- **Fabric:** Fabric Loader and Fabric API
- **NeoForge:** nothing else

Install it on both the server and every player's game.
```
