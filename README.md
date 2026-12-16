# Allay Box (Fabric, Minecraft Java 26.4)

A chest with an allay inside. Put it down and it pulls loose items within 16 blocks into itself.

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
- **Needs a clear path.** It only pulls items it can "see": anything behind a wall or under a
  floor is left alone, so items don't get dragged into stone. Water doesn't block it.
- **Stops when full.** It only pulls an item if there's room for it, either an empty slot or a
  matching stack that isn't full yet.
- **Redstone pauses it**, the same as a hopper.
- Freshly thrown items have the normal 2-second pickup delay before the box grabs them.
- **Picks up like a shulker box.** Break it and it drops as one item with everything inside:
  storage, filter settings, and any name you gave it in an anvil. Place it again and it carries on
  where it left off. This works in creative too. Hovering over the item lists what's inside.
- Like shulker boxes, Allay Boxes don't stack, can't go inside a shulker box, bundle or another
  Allay Box, and won't pick up shulker boxes or other Allay Boxes.

## Building
Requires JDK 25.

    ./gradlew build

The mod jar ends up in `build/libs/allay-box-1.0.0.jar`. Put it in your `mods` folder along with
Fabric API 0.169.3+26.4 (or newer) and Fabric Loader 0.20.1+.

`./gradlew runClient` launches a test game with the mod loaded.

## Design options
`design-options/` has the texture sets that were considered and their preview sheets. The
dark oak winged box (option D2) is in use. To switch, copy `option_X_top.png`, `option_X_side.png` and `option_X_bottom.png` over
`allay_box_top.png`, `allay_box_side.png` and `allay_box_bottom.png` in
`src/main/resources/assets/allaybox/textures/block/`.

## Things that are easy to change
In `AllayBoxBlockEntity.java`:
- `RADIUS`: how far it reaches (default 16 blocks in every direction)
- `PULL_SPEED`: how fast items fly in
- `SCAN_INTERVAL`: how often it looks for items, in ticks

How you get a box is set in `AllayCapture.java`.
