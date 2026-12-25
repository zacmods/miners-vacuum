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
| `neoforge-1.21.11` | `miners-vacuum-neoforge-1.0.0+1.21.11.jar` | Miner's Vacuum 1.0.0 (NeoForge 1.21.11) | 1.21.11 | 21.11.48 or newer |
| `neoforge-1.21.9` | `miners-vacuum-neoforge-1.0.0+1.21.9.jar` | Miner's Vacuum 1.0.0 (NeoForge 1.21.9–1.21.10) | 1.21.9, 1.21.10 | 21.9.16-beta or newer |
| `neoforge-1.21.6` | `miners-vacuum-neoforge-1.0.0+1.21.6.jar` | Miner's Vacuum 1.0.0 (NeoForge 1.21.6–1.21.8) | 1.21.6, 1.21.7, 1.21.8 | 21.6.20-beta or newer |
| `neoforge-1.21.5` | `miners-vacuum-neoforge-1.0.0+1.21.5.jar` | Miner's Vacuum 1.0.0 (NeoForge 1.21.5) | 1.21.5 | 21.5.101 or newer |
| `neoforge-1.21.4` | `miners-vacuum-neoforge-1.0.0+1.21.4.jar` | Miner's Vacuum 1.0.0 (NeoForge 1.21.4) | 1.21.4 | 21.4.161 or newer |
| `neoforge-1.21.2` | `miners-vacuum-neoforge-1.0.0+1.21.2.jar` | Miner's Vacuum 1.0.0 (NeoForge 1.21.2–1.21.3) | 1.21.2, 1.21.3 | 21.2.1-beta or newer |
| `neoforge-1.21` | `miners-vacuum-neoforge-1.0.0+1.21.jar` | Miner's Vacuum 1.0.0 (NeoForge 1.21–1.21.1) | 1.21, 1.21.1 | 21.0.167 or newer |
| `neoforge-1.20.6` | `miners-vacuum-neoforge-1.0.0+1.20.6.jar` | Miner's Vacuum 1.0.0 (NeoForge 1.20.6) | 1.20.6 | 20.6.144 or newer |

Same for all of them:

| Field | Value |
|---|---|
| Release type | Release |
| Mod loader | NeoForge |
| Java version | Java 25 for the 26.x jars, Java 21 for the 1.x jars |
| Environment | Client and Server |
| Related projects | None (Fabric API is only for the Fabric files) |

## Requirements section for the description

Replace the Requirements section of the CurseForge description with:

```markdown
## Requirements

- Minecraft Java Edition **1.20.5 – 26.4.1** (Fabric from 1.20.5, Forge and NeoForge from 1.20.6;
  download the file for your version and mod loader)
- Java 21 for Minecraft 1.20.5 – 1.21.11, Java 25 for 26.1 and newer
- **Fabric:** Fabric Loader and Fabric API
- **NeoForge:** nothing else

Install it on both the server and every player's game.
```
