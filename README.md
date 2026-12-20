# Miner's Vacuum (NeoForge, Minecraft Java 26.1)

![Miner's Vacuum](curseforge/banner.png)

A chest with an allay inside. Put it down and it pulls loose items within 16 blocks into itself.

## Getting one
Sneak and right-click an **allay** while holding a **chest**. The allay moves into the chest and you
get a Miner's Vacuum. If the allay was holding an item, that item drops so nothing is lost.
(Without sneaking, handing an allay a chest works like vanilla.) It's also in the Functional Blocks
creative tab.

## Using it
- **27 storage slots**, the same as a chest. Hoppers can pull from and push into storage.
- **Filter row (9 slots, tinted blue).** Click a filter slot while holding an item to set it.
  Only a display copy goes there, and your item is not used up. Click with an empty hand, or
  shift-click, to clear it.
  - Filter empty: the box collects everything.
  - Filter set: the box collects only those items (matched by item type, so all enchanted books
    count as "enchanted book").
- **Needs a clear path.** It only pulls items it can "see": anything behind a wall or under a
  floor is left alone, so items don't get dragged into stone. Water doesn't block it.
- **Stops when full.** It only pulls an item if there's room for it, either an empty slot or a
  matching stack that isn't full yet.
- **Redstone pauses it**, the same as a hopper.
- Freshly thrown items have the normal 2-second pickup delay before the box grabs them.
- **Picks up like a shulker box.** Break it and it drops as one item with everything inside:
  storage, filter settings, and any name you gave it in an anvil. Place it again and it carries on
  where it left off. This works in creative too. Hovering over the item lists what's inside.
- Like shulker boxes, Miner's Vacuums don't stack, can't go inside a shulker box, bundle or another
  Miner's Vacuum, and won't pick up shulker boxes or other Miner's Vacuums.

## Versions
Each Minecraft version has its own branch:

| Branch | Minecraft | Fabric API | Jar |
|---|---|---|---|
| `main` | 26.4, 26.4.1 | 0.169.3+26.4 or newer | `miners-vacuum-1.0.0+26.4.jar` |
| `26.3` | 26.3 | 0.170.0+26.3 or newer | `miners-vacuum-1.0.0+26.3.jar` |
| `26.2` | 26.2 | 0.161.2+26.2 or newer | `miners-vacuum-1.0.0+26.2.jar` |
| `26.1` | 26.1, 26.1.1, 26.1.2 | 0.155.5+26.1.2 or newer | `miners-vacuum-1.0.0+26.1.jar` |

Every branch builds on GitHub Actions; pick the branch from the Actions page's branch filter to
find its jar.

**Making a fix for every version:** make the change on `main`, then merge `main` into each version
branch (`git checkout 26.3 && git merge main`, and so on). The version branches differ from `main`
in only a few places (the screen code, the screen registration, inventory slots, the loot table
format and, for 26.1 and 26.2, the block codec), so merges are normally clean. If a merge conflicts,
it's almost always in one of those spots: keep the branch's version of that code and apply the fix
on top. Build and test each branch before uploading.

**When a new Minecraft version comes out:** create a branch for the outgoing version from `main`
(for example `26.4`), then update `main` to the new version.

## Building
This is a **NeoForge** branch. The branches in the table above are the Fabric versions; each has a
NeoForge twin with `neoforge-` in front of its name. `curseforge/NEOFORGE.md` lists the NeoForge jars.

Requires JDK 25.

    ./gradlew build

The mod jar ends up in `build/libs/` and starts with `miners-vacuum-neoforge-`. Put it in your `mods`
folder. Nothing else is needed besides NeoForge.

- `./gradlew runClient` launches a test game with the mod loaded.
- `./gradlew runGameTestServer` plays through the mod's features automatically (`src/gametest`).
- `./gradlew runScreenCheck` opens the box's screen in a real game window.

GitHub runs all of these on every push. To bring a fix over from Fabric, merge the matching Fabric
branch (`main` into `neoforge-26.4`, `26.3` into `neoforge-26.3`, and so on). If `fabric.mod.json`
conflicts, keep it deleted.

## Design options
`design-options/` has the texture sets that were considered and their preview sheets. The
dark oak winged box (option D2) is in use. To switch, copy `option_X_top.png`, `option_X_side.png` and `option_X_bottom.png` over
`miners_vacuum_top.png`, `miners_vacuum_side.png` and `miners_vacuum_bottom.png` in
`src/main/resources/assets/minersvacuum/textures/block/`.

## Things that are easy to change
In `MinersVacuumBlockEntity.java`:
- `RADIUS`: how far it reaches (default 16 blocks in every direction)
- `PULL_SPEED`: how fast items fly in
- `SCAN_INTERVAL`: how often it looks for items, in ticks

How you get a box is set in `AllayCapture.java`.

## Publishing
`curseforge/` has the logo, banner and page description for CurseForge, and `curseforge/UPLOAD.md`
lists every field to fill in. Release notes go in `CHANGELOG.md`.
