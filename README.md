# Miner's Vacuum (Forge, Minecraft Java 1.21.9–1.21.10)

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
| `1.21.11` | 1.21.11 | 0.141.7+1.21.11 or newer | `miners-vacuum-1.0.0+1.21.11.jar` |
| `1.21.9` | 1.21.9, 1.21.10 | 0.134.1+1.21.9 or newer | `miners-vacuum-1.0.0+1.21.9.jar` |
| `1.21.6` | 1.21.6, 1.21.7, 1.21.8 | 0.128.2+1.21.6 or newer | `miners-vacuum-1.0.0+1.21.6.jar` |
| `1.21.5` | 1.21.5 | 0.128.2+1.21.5 or newer | `miners-vacuum-1.0.0+1.21.5.jar` |
| `1.21.4` | 1.21.4 | 0.119.4+1.21.4 or newer | `miners-vacuum-1.0.0+1.21.4.jar` |
| `1.21.2` | 1.21.2, 1.21.3 | 0.106.1+1.21.2 or newer | `miners-vacuum-1.0.0+1.21.2.jar` |
| `1.21` | 1.21, 1.21.1 | 0.102.0+1.21 or newer | `miners-vacuum-1.0.0+1.21.jar` |
| `1.20.5` | 1.20.5, 1.20.6 | 0.97.8+1.20.5 or newer | `miners-vacuum-1.0.0+1.20.5.jar` |

The 1.x jars need Java 21 to play; the 26.x jars need Java 25. There are no branches for Minecraft
before 1.20.5: that version introduced item components, which the box uses to carry its contents,
so going further back means rewriting that part with NBT.

Every branch builds on GitHub Actions; pick the branch from the Actions page's branch filter to
find its jar.

**Making a fix for every version:** make the change on `main`, then merge `main` into each version
branch (`git checkout 26.3 && git merge main`, and so on). The version branches differ from `main`
in only a few places (the screen code, the screen registration, inventory slots, the loot table
format and, for 26.1 and 26.2, the block codec), so merges are normally clean. If a merge conflicts,
it's almost always in one of those spots: keep the branch's version of that code and apply the fix
on top. Build and test each branch before uploading.

**The 1.x branches** (Minecraft 1.20.5 to 1.21.11) differ from `main` in more places, because
Minecraft was still obfuscated then: they build with the remapping version of Loom and Mojang's
mappings, and the game's code differs version by version (each branch's commit message lists what
changed). They also carry automatic in-game tests in `src/gametest`, which GitHub Actions runs on
the oldest and newest Minecraft version each branch supports, along with a check that one jar
works on both and a screenshot of the box's screen (printed in the log of the `screen` job).
The Forge 1.x branches carry the same kind of tests; see Building below.

**When a new Minecraft version comes out:** create a branch for the outgoing version from `main`
(for example `26.4`), then update `main` to the new version.

## Building
This is a **Forge** branch. The branches in the table above are the Fabric versions; the Forge versions
are the `forge-` branches listed in `curseforge/FORGE.md`. This one covers Minecraft 1.21.9–1.21.10 and
shares its game code with the Fabric `1.21.9` branch.

Requires JDK 21 (the 26.x branches need JDK 25).

    ./gradlew build

The mod jar ends up in `build/libs/` and starts with `miners-vacuum-forge-`. Put it in your `mods`
folder. Nothing else is needed besides Minecraft Forge.

- `./gradlew runClient` launches a test game with the mod loaded.
- `./gradlew runGameTestServer -Ptests` plays through the mod's features automatically (`src/gametest`).
- `./gradlew runClient -Ptests=client` opens the box's screen in a real game window.

GitHub runs all of these on every push, on every Minecraft version this branch covers. The game code
(block, block entity, menu, screen) is the Fabric `1.21.9` branch's with `.get()` added where it uses
`ModContent`, so bring fixes over from there by cherry-picking the commit or by hand.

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
