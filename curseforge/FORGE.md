# Forge files for CurseForge

Upload these to the same CurseForge project as the other files. For each branch, open its latest green
**build** run on the Actions tab, download **Artifacts › miners-vacuum-forge** and unzip it.

| Branch | Jar | Display name | Game versions to tick | Needs Forge |
|---|---|---|---|---|
| `forge-26.4` | `miners-vacuum-forge-1.0.0+26.4.jar` | Miner's Vacuum 1.0.0 (Forge 26.4) | 26.4, 26.4.1 | 67.0.4 or newer |
| `forge-26.3` | `miners-vacuum-forge-1.0.0+26.3.jar` | Miner's Vacuum 1.0.0 (Forge 26.3) | 26.3 | 66.1.0 or newer |
| `forge-26.2` | `miners-vacuum-forge-1.0.0+26.2.jar` | Miner's Vacuum 1.0.0 (Forge 26.2) | 26.2 | 65.1.1 or newer |
| `forge-26.1` | `miners-vacuum-forge-1.0.0+26.1.jar` | Miner's Vacuum 1.0.0 (Forge 26.1) | 26.1, 26.1.1, 26.1.2 | 62.0.9 or newer |
| `forge-1.21.11` | `miners-vacuum-forge-1.0.0+1.21.11.jar` | Miner's Vacuum 1.0.0 (Forge 1.21.11) | 1.21.11 | 61.2.6 or newer |
| `forge-1.21.9` | `miners-vacuum-forge-1.0.0+1.21.9.jar` | Miner's Vacuum 1.0.0 (Forge 1.21.9–1.21.10) | 1.21.9, 1.21.10 | 59.0.5 or newer |
| `forge-1.21.6` | `miners-vacuum-forge-1.0.0+1.21.6.jar` | Miner's Vacuum 1.0.0 (Forge 1.21.6–1.21.8) | 1.21.6, 1.21.7, 1.21.8 | 56.0.9 or newer |
| `forge-1.21.5` | `miners-vacuum-forge-1.0.0+1.21.5.jar` | Miner's Vacuum 1.0.0 (Forge 1.21.5) | 1.21.5 | 55.1.18 or newer |
| `forge-1.21.4` | `miners-vacuum-forge-1.0.0+1.21.4.jar` | Miner's Vacuum 1.0.0 (Forge 1.21.4) | 1.21.4 | 54.1.22 or newer |
| `forge-1.21.3` | `miners-vacuum-forge-1.0.0+1.21.3.jar` | Miner's Vacuum 1.0.0 (Forge 1.21.3) | 1.21.3 | 53.1.16 or newer |
| `forge-1.21` | `miners-vacuum-forge-1.0.0+1.21.jar` | Miner's Vacuum 1.0.0 (Forge 1.21–1.21.1) | 1.21, 1.21.1 | 51.0.33 or newer |
| `forge-1.20.6` | `miners-vacuum-forge-1.0.0+1.20.6.jar` | Miner's Vacuum 1.0.0 (Forge 1.20.6) | 1.20.6 | 50.2.17 or newer |

The automatic in-game tests can't run on Forge 1.21 (51.0.33), and only the screen check runs on
Forge 1.21.6 (56.0.9): their development test setups don't start. Those builds are checked by putting
the finished jar on a real Forge server, and the jar is identical to the one fully tested on the newer
builds for the same branch.

Same for all of them:

| Field | Value |
|---|---|
| Release type | Release |
| Mod loader | Forge |
| Java version | Java 25 for the 26.x jars, Java 21 for the 1.x jars |
| Environment | Client and Server |
| Related projects | None (Fabric API is only for the Fabric files) |
