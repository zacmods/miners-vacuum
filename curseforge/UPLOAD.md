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

## 3. Upload the file

1. Get the jar from the latest green **build** run on the GitHub Actions tab, under
   **Artifacts › miners-vacuum**. Unzip it and use `miners-vacuum-1.0.0+26.4.jar`,
   not the `-sources` jar.
2. Fill in the file form:

| Field | Value |
|---|---|
| Display name | Miner's Vacuum 1.0.0 |
| Release type | Release |
| Game version | 26.4 |
| Mod loader | Fabric |
| Java version | Java 25 |
| Environment | Client and Server |
| Changelog | The 1.0.0 section of `CHANGELOG.md` |
| Related projects | Fabric API: **Required dependency** |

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
3. Push, download the jar from the Actions run, and upload it as a new file.
