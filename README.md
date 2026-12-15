# Allay Box (Fabric, Minecraft Java 26.4)

A chest with an allay inside. Put it down and it pulls loose items within 8 blocks into itself.

## Getting one
Sneak and right-click an **allay** while holding a **chest**. The allay moves into the chest and you
get an Allay Box. If the allay was holding an item, that item drops so nothing is lost.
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
- **Redstone pauses it**, the same as a hopper.
- Freshly thrown items have the normal 2-second pickup delay before the box grabs them.
- Breaking the box drops the storage contents but not the filter copies.

## Building
Requires JDK 25.

    ./gradlew build

The mod jar ends up in `build/libs/allay-box-1.0.0.jar`. Put it in your `mods` folder along with
Fabric API 0.169.3+26.4 (or newer) and Fabric Loader 0.20.1+.

`./gradlew runClient` launches a test game with the mod loaded.

## Things that are easy to change
In `AllayBoxBlockEntity.java`:
- `RADIUS`: how far it reaches (default 8 blocks in every direction)
- `PULL_SPEED`: how fast items fly in
- `SCAN_INTERVAL`: how often it looks for items, in ticks

How you get a box is set in `AllayCapture.java`.
