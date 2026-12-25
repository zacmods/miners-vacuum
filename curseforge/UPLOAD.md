# CurseForge upload checklist

Everything needed to create the project at https://authors.curseforge.com and upload the first file.

## 1. Create the project

| Field | Value |
|---|---|
| Game | Minecraft |
| Project type | Mods |
| Name | Miner's Vacuum |
| Summary | A chest with an allay inside that vacuums up nearby dropped items, with an item filter. Picks up like a shulker box. |
| Logo | `curseforge/logo.png` (512×512) |
| Main category | Storage |
| Extra categories | Utility & QoL; Technology › Item Transport (pick only ones that fit, since moderators return projects with unrelated categories) |
| License | MIT (matches `LICENSE` and `fabric.mod.json`) |
| Source URL | https://github.com/zacmods/miners-vacuum |
| Issues URL | https://github.com/zacmods/miners-vacuum/issues |

## 2. Description

1. Upload `curseforge/banner.png` in the project's **Images** tab.
2. Paste `curseforge/description.md` into the description editor (switch it to Markdown first).
3. Insert the uploaded banner at the very top of the description.

The banner is hosted on CurseForge, not GitHub, so the page keeps working even if this repo
goes private.

Recommended: add 2–3 in-game screenshots to the Images tab, for example the box collecting drops
in a mine, and the box's screen with a filter set.

## 3. Upload the files

There is one jar per Minecraft version. Upload each one as a separate file on the same project.

1. For each branch, open the Actions tab, filter by the branch, open its latest green **build**
   run and download **Artifacts › miners-vacuum**. Unzip it and use the jar without `-sources`.
2. Upload each jar with these settings:

| Jar | Display name | Game versions to tick |
|---|---|---|
| `miners-vacuum-1.0.0+26.4.jar` (`main`) | Miner's Vacuum 1.0.0 (26.4) | 26.4, 26.4.1 |
| `miners-vacuum-1.0.0+26.3.jar` (`26.3`) | Miner's Vacuum 1.0.0 (26.3) | 26.3 |
| `miners-vacuum-1.0.0+26.2.jar` (`26.2`) | Miner's Vacuum 1.0.0 (26.2) | 26.2 |
| `miners-vacuum-1.0.0+26.1.jar` (`26.1`) | Miner's Vacuum 1.0.0 (26.1) | 26.1, 26.1.1, 26.1.2 |
| `miners-vacuum-1.0.0+1.21.11.jar` (`1.21.11`) | Miner's Vacuum 1.0.0 (1.21.11) | 1.21.11 |
| `miners-vacuum-1.0.0+1.21.9.jar` (`1.21.9`) | Miner's Vacuum 1.0.0 (1.21.9–1.21.10) | 1.21.9, 1.21.10 |
| `miners-vacuum-1.0.0+1.21.6.jar` (`1.21.6`) | Miner's Vacuum 1.0.0 (1.21.6–1.21.8) | 1.21.6, 1.21.7, 1.21.8 |
| `miners-vacuum-1.0.0+1.21.5.jar` (`1.21.5`) | Miner's Vacuum 1.0.0 (1.21.5) | 1.21.5 |
| `miners-vacuum-1.0.0+1.21.4.jar` (`1.21.4`) | Miner's Vacuum 1.0.0 (1.21.4) | 1.21.4 |
| `miners-vacuum-1.0.0+1.21.2.jar` (`1.21.2`) | Miner's Vacuum 1.0.0 (1.21.2–1.21.3) | 1.21.2, 1.21.3 |
| `miners-vacuum-1.0.0+1.21.jar` (`1.21`) | Miner's Vacuum 1.0.0 (1.21–1.21.1) | 1.21, 1.21.1 |
| `miners-vacuum-1.0.0+1.20.5.jar` (`1.20.5`) | Miner's Vacuum 1.0.0 (1.20.5–1.20.6) | 1.20.5, 1.20.6 |

Same for all of them:

| Field | Value |
|---|---|
| Release type | Release |
| Mod loader | Fabric |
| Java version | Java 25 for the 26.x jars, Java 21 for the 1.x jars |
| Environment | Client and Server |
| Changelog | The 1.0.0 section of `CHANGELOG.md` |
| Related projects | Fabric API: **Required dependency** |

CurseForge lists files newest upload first, so upload the 26.4 jar last if it isn't up yet.

## If this repo is private

Links to a private repo show visitors a 404 page, so before uploading:
- Leave **Source URL** and **Issues URL** empty on CurseForge.
- Delete the last line of the description (the GitHub link).
- Remove the `contact` block from `src/main/resources/fabric.mod.json`, then rebuild, so the
  mod list in game doesn't link to it either.

GitHub Actions builds still run on a private repo (free accounts get a monthly allowance of build
minutes), and you can still download the jar from the Actions page.

## 4. After submitting

New projects go through moderation, which usually takes a few days. If it comes back with
changes requested, the message says exactly what to fix.

## Releasing updates later

1. Bump `version` in `gradle.properties` (for example `1.0.1+26.4`).
2. Add a section to `CHANGELOG.md`.
3. Push, merge `main` into each version branch (see the README), then download and upload each
   jar as above.
