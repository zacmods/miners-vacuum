package com.zacmods.minersvacuum.test;

import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.items.IItemHandler;

import com.zacmods.minersvacuum.MinersVacuumBlockEntity;
import com.zacmods.minersvacuum.MinersVacuumMenu;
import com.zacmods.minersvacuum.ModContent;

/**
 * Plays through everything the mod promises in a real (screenless) game. Run with
 * {@code ./gradlew runGameTestServer -Ptests}. Each test is in its own batch so they run one at a time:
 * the box reaches 16 blocks and would otherwise grab items from its neighbours.
 *
 * <p>The test server runs as fast as it can, so many ticks can pass before the area around a test has
 * finished loading (see {@link #loadArea}). Tests therefore wait for something to happen instead of for a fixed time.
 */
@Mod("minersvacuum_test")
@GameTestHolder("minersvacuum_test")
public class MinersVacuumTests {
	/** High enough above the ground that nothing from the test setup is in the way. */
	private static final BlockPos BOX = new BlockPos(0, 10, 0);
	private static final int MAX_TICKS = 20000;

	private static final Logger LOGGER = LoggerFactory.getLogger("minersvacuum_test");

	public MinersVacuumTests() {
		if (FMLEnvironment.dist.isClient()) {
			new ScreenCheck();
		}
	}

	// ---------------------------------------------------------------- tests

	@GameTest(template = "minersvacuum_test:empty", batch = "capture_allay", timeoutTicks = MAX_TICKS)
	public static void captureAllay(GameTestHelper helper) {
		Player player = player(helper, GameType.SURVIVAL);
		player.setShiftKeyDown(true);
		player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.CHEST, 2));
		LivingEntity allay = allay(helper);
		allay.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.EMERALD));

		rightClick(player, allay);

		check(helper, allay.isRemoved(), "the allay should be gone");
		check(helper, player.getMainHandItem().is(Items.CHEST) && player.getMainHandItem().getCount() == 1, "exactly one chest should be used");
		check(helper, count(player, ModContent.MINERS_VACUUM_ITEM.get()) == 1, "the player should get one box");
		check(helper, loose(helper, Items.EMERALD) == 1, "the allay's item should drop");
		finish(helper);
	}

	@GameTest(template = "minersvacuum_test:empty", batch = "no_capture_without_sneaking", timeoutTicks = MAX_TICKS)
	public static void noCaptureWithoutSneaking(GameTestHelper helper) {
		Player player = player(helper, GameType.SURVIVAL);
		player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.CHEST, 2));
		LivingEntity allay = allay(helper);

		rightClick(player, allay);

		check(helper, !allay.isRemoved(), "the allay should stay");
		check(helper, allay.getMainHandItem().is(Items.CHEST), "the allay should take the chest like in vanilla");
		check(helper, count(player, ModContent.MINERS_VACUUM_ITEM.get()) == 0, "no box should be given");
		allay.discard();
		finish(helper);
	}

	@GameTest(template = "minersvacuum_test:empty", batch = "pulls_items", timeoutTicks = MAX_TICKS)
	public static void pullsItems(GameTestHelper helper) {
		MinersVacuumBlockEntity box = placeBox(helper, new ItemStack(ModContent.MINERS_VACUUM_ITEM.get()));
		ItemEntity first = drop(helper, new ItemStack(Items.DIAMOND, 40), 6, 0, 0);
		ItemEntity second = drop(helper, new ItemStack(Items.DIAMOND, 40), -6, 2, 3);
		ItemEntity shulker = drop(helper, new ItemStack(Items.SHULKER_BOX), 3, 0, 0);

		helper.startSequence()
				.thenWaitUntil(() -> check(helper, count(box, Items.DIAMOND) == 80 && shulker.tickCount > 60,
						"all 80 diamonds should be stored, found " + count(box, Items.DIAMOND)
								+ " (items have lived " + first.tickCount + ", " + second.tickCount + " and " + shulker.tickCount + " ticks)"))
				.thenExecute(() -> {
					check(helper, box.getItem(0).getCount() == 64, "stacks should be topped up first");
					check(helper, loose(helper, Items.DIAMOND) == 0, "no diamonds should be left (no duplicates)");
					check(helper, count(box, Items.SHULKER_BOX) == 0 && loose(helper, Items.SHULKER_BOX) == 1, "shulker boxes should be refused");
					LOGGER.info("pulls_items: items lived {} and {} ticks, test took {} ticks", first.tickCount, second.tickCount, helper.getTick());
					finish(helper);
				});
	}

	@GameTest(template = "minersvacuum_test:empty", batch = "blocked_by_walls", timeoutTicks = MAX_TICKS)
	public static void blockedByWalls(GameTestHelper helper) {
		MinersVacuumBlockEntity box = placeBox(helper, new ItemStack(ModContent.MINERS_VACUUM_ITEM.get()));
		BlockPos cell = BOX.offset(5, 0, 0);

		for (Direction side : Direction.values()) {
			helper.setBlock(cell.relative(side), Blocks.STONE);
		}

		ItemEntity walled = drop(helper, new ItemStack(Items.DIAMOND), 5, 0, 0);
		drop(helper, new ItemStack(Items.DIRT), -5, 0, 0);

		// The dirt in the open shows the box is working while the diamond stays put.
		helper.startSequence()
				.thenWaitUntil(() -> check(helper, count(box, Items.DIRT) == 1 && walled.tickCount > 60, "the item in the open should be collected"))
				.thenExecute(() -> {
					check(helper, count(box, Items.DIAMOND) == 0 && loose(helper, Items.DIAMOND) == 1, "an item behind a wall should be left alone");

					for (Direction side : Direction.values()) {
						helper.setBlock(cell.relative(side), Blocks.AIR);
					}

					finish(helper);
				});
	}

	@GameTest(template = "minersvacuum_test:empty", batch = "filter_only_takes_matches", timeoutTicks = MAX_TICKS)
	public static void filterOnlyTakesMatches(GameTestHelper helper) {
		MinersVacuumBlockEntity box = placeBox(helper, new ItemStack(ModContent.MINERS_VACUUM_ITEM.get()));
		box.getFilter().setItem(4, new ItemStack(Items.DIAMOND));
		drop(helper, new ItemStack(Items.DIAMOND, 3), 4, 0, 0);
		ItemEntity dirt = drop(helper, new ItemStack(Items.DIRT, 3), -4, 0, 0);

		helper.startSequence()
				.thenWaitUntil(() -> check(helper, count(box, Items.DIAMOND) == 3 && dirt.tickCount > 60, "the filtered item should be collected"))
				.thenExecute(() -> {
					check(helper, count(box, Items.DIRT) == 0 && loose(helper, Items.DIRT) == 3, "other items should be left alone");
					finish(helper);
				});
	}

	@GameTest(template = "minersvacuum_test:empty", batch = "redstone_pauses", timeoutTicks = MAX_TICKS)
	public static void redstonePauses(GameTestHelper helper) {
		MinersVacuumBlockEntity box = placeBox(helper, new ItemStack(ModContent.MINERS_VACUUM_ITEM.get()));
		helper.setBlock(BOX.below(), Blocks.REDSTONE_BLOCK);
		ItemEntity diamond = drop(helper, new ItemStack(Items.DIAMOND), 4, 0, 0);

		helper.startSequence()
				.thenWaitUntil(() -> check(helper, diamond.tickCount > 60, "the area should load"))
				.thenExecute(() -> {
					check(helper, box.isEmpty(), "a powered box should not collect");
					helper.setBlock(BOX.below(), Blocks.AIR);
				})
				.thenWaitUntil(() -> check(helper, count(box, Items.DIAMOND) == 1, "the box should start again without power"))
				.thenExecute(() -> finish(helper));
	}

	@GameTest(template = "minersvacuum_test:empty", batch = "keeps_contents_when_broken", timeoutTicks = MAX_TICKS)
	public static void keepsContentsWhenBroken(GameTestHelper helper) {
		ItemStack named = new ItemStack(ModContent.MINERS_VACUUM_ITEM.get());
		named.set(DataComponents.CUSTOM_NAME, Component.literal("Dusty"));
		fill(placeBox(helper, named));

		helper.getLevel().destroyBlock(helper.absolutePos(BOX), true);

		checkAndReplaceDrop(helper, true);
	}

	@GameTest(template = "minersvacuum_test:empty", batch = "tooltip_lists_contents", timeoutTicks = MAX_TICKS)
	public static void tooltipListsContents(GameTestHelper helper) {
		MinersVacuumBlockEntity box = placeBox(helper, new ItemStack(ModContent.MINERS_VACUUM_ITEM.get()));
		fill(box);
		ItemStack stack = new ItemStack(ModContent.MINERS_VACUUM_ITEM.get());
		stack.applyComponents(box.collectComponents());

		String tooltip = stack.getTooltipLines(Item.TooltipContext.of(helper.getLevel()), null, TooltipFlag.NORMAL)
				.stream().map(Component::getString).collect(Collectors.joining(" | "));

		check(helper, tooltip.contains("Diamond x12"), "hovering over a filled box should list what's inside, got: " + tooltip);
		finish(helper);
	}

	@GameTest(template = "minersvacuum_test:empty", batch = "creative_break_keeps_contents", timeoutTicks = MAX_TICKS)
	public static void creativeBreakKeepsContents(GameTestHelper helper) {
		fill(placeBox(helper, new ItemStack(ModContent.MINERS_VACUUM_ITEM.get())));
		ServerLevel level = helper.getLevel();
		BlockPos pos = helper.absolutePos(BOX);

		ModContent.MINERS_VACUUM.get().playerWillDestroy(level, pos, level.getBlockState(pos), player(helper, GameType.CREATIVE));
		level.destroyBlock(pos, false);

		checkAndReplaceDrop(helper, false);
	}

	@GameTest(template = "minersvacuum_test:empty", batch = "menu_clicks", timeoutTicks = MAX_TICKS)
	public static void menuClicks(GameTestHelper helper) {
		MinersVacuumBlockEntity box = placeBox(helper, new ItemStack(ModContent.MINERS_VACUUM_ITEM.get()));
		Player player = player(helper, GameType.SURVIVAL);
		player.getInventory().setItem(9, new ItemStack(Items.IRON_INGOT, 10));
		player.getInventory().setItem(10, new ItemStack(Items.SHULKER_BOX));
		AbstractContainerMenu menu = box.createMenu(1, player.getInventory(), player);

		check(helper, menu instanceof MinersVacuumMenu && menu.slots.size() == MinersVacuumMenu.INVENTORY_END, "the menu should open with 72 slots");

		// Setting a filter slot must not use up the carried item.
		menu.setCarried(new ItemStack(Items.DIAMOND, 5));
		menu.clicked(MinersVacuumMenu.FILTER_START, 0, ClickType.PICKUP, player);
		check(helper, menu.getCarried().getCount() == 5, "the carried item should not be used up");
		check(helper, box.getFilter().getItem(0).is(Items.DIAMOND) && box.getFilter().getItem(0).getCount() == 1, "the filter should hold one copy");

		// Number keys, throwing and double-clicking must never take the copy out.
		menu.clicked(MinersVacuumMenu.FILTER_START, 0, ClickType.SWAP, player);
		menu.clicked(MinersVacuumMenu.FILTER_START, 1, ClickType.THROW, player);
		menu.clicked(MinersVacuumMenu.INVENTORY_START + 5, 0, ClickType.PICKUP_ALL, player);
		check(helper, menu.getCarried().getCount() == 5 && count(player, Items.DIAMOND) == 0, "the copy must not become a real item");
		check(helper, box.getFilter().getItem(0).is(Items.DIAMOND), "the filter should be unchanged");

		// Shift-click clears a filter slot, and moves normal items into storage only.
		menu.setCarried(ItemStack.EMPTY);
		menu.clicked(MinersVacuumMenu.FILTER_START, 0, ClickType.QUICK_MOVE, player);
		check(helper, box.getFilter().isEmpty() && count(player, Items.DIAMOND) == 0, "shift-click should clear the filter slot");
		menu.clicked(MinersVacuumMenu.INVENTORY_START, 0, ClickType.QUICK_MOVE, player);
		check(helper, count(box, Items.IRON_INGOT) == 10 && count(player, Items.IRON_INGOT) == 0, "shift-click should move items into storage");
		menu.clicked(MinersVacuumMenu.INVENTORY_START + 1, 0, ClickType.QUICK_MOVE, player);
		check(helper, count(box, Items.SHULKER_BOX) == 0 && count(player, Items.SHULKER_BOX) == 1, "shulker boxes should be refused");
		finish(helper);
	}

	@GameTest(template = "minersvacuum_test:empty", batch = "automation", timeoutTicks = MAX_TICKS)
	public static void automation(GameTestHelper helper) {
		MinersVacuumBlockEntity box = placeBox(helper, new ItemStack(ModContent.MINERS_VACUUM_ITEM.get()));
		IItemHandler storage = box.getCapability(ForgeCapabilities.ITEM_HANDLER, Direction.UP).orElse(null);

		check(helper, storage != null && storage.getSlots() == MinersVacuumBlockEntity.STORAGE_SIZE, "pipes should see the 27 storage slots");
		check(helper, storage.insertItem(0, new ItemStack(Items.DIAMOND, 7), false).isEmpty(), "pipes should be able to insert");
		check(helper, storage.insertItem(1, new ItemStack(Items.SHULKER_BOX), false).getCount() == 1, "pipes should not insert shulker boxes");

		check(helper, count(box, Items.DIAMOND) == 7, "the inserted items should be stored");

		// A vanilla hopper underneath pulls them out again.
		helper.setBlock(BOX.below(), Blocks.HOPPER);
		helper.startSequence()
				.thenWaitUntil(() -> check(helper, box.isEmpty(), "a hopper should empty the box"))
				.thenExecute(() -> {
					helper.setBlock(BOX.below(), Blocks.AIR);
					finish(helper);
				});
	}

	// ---------------------------------------------------------------- helpers

	/**
	 * Right-clicks an entity the way the server does: Forge's interact event first (where the mod
	 * hooks in), and the vanilla interaction only if nothing handled it.
	 */
	private static void rightClick(Player player, Entity target) {
		InteractionResult result = ForgeHooks.onInteractEntityAt(target, player, Vec3.ZERO, InteractionHand.MAIN_HAND);

		if (result == InteractionResult.PASS) {
			player.interactOn(target, InteractionHand.MAIN_HAND);
		}
	}

	private static void fill(MinersVacuumBlockEntity box) {
		box.setItem(3, new ItemStack(Items.DIAMOND, 12));
		box.getFilter().setItem(2, new ItemStack(Items.EMERALD));
	}

	/** Checks that a broken box dropped once with everything inside, then places it and checks again. */
	private static void checkAndReplaceDrop(GameTestHelper helper, boolean named) {
		List<ItemEntity> drops = helper.getLevel().getEntitiesOfClass(ItemEntity.class, area(helper));
		check(helper, drops.size() == 1, "only the box should drop, found " + drops.size() + " items");
		ItemStack stack = drops.get(0).getItem().copy();
		check(helper, stack.is(ModContent.MINERS_VACUUM_ITEM.get()) && stack.getCount() == 1, "the drop should be one box");
		drops.get(0).discard();

		MinersVacuumBlockEntity again = placeBox(helper, stack);
		check(helper, again.getItem(3).is(Items.DIAMOND) && again.getItem(3).getCount() == 12, "storage should be kept");
		check(helper, again.getFilter().getItem(2).is(Items.EMERALD), "the filter should be kept");
		check(helper, !named || again.getDisplayName().getString().equals("Dusty"), "the name should be kept");
		finish(helper);
	}

	private static MinersVacuumBlockEntity placeBox(GameTestHelper helper, ItemStack stack) {
		BlockPos pos = helper.absolutePos(BOX);
		loadArea(helper, pos);
		Player player = player(helper, GameType.SURVIVAL);
		player.setItemInHand(InteractionHand.MAIN_HAND, stack);
		((BlockItem) stack.getItem()).place(new BlockPlaceContext(helper.getLevel(), player, InteractionHand.MAIN_HAND, stack,
				new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false)));

		if (helper.getLevel().getBlockEntity(pos) instanceof MinersVacuumBlockEntity box) {
			return box;
		}

		throw new IllegalStateException("the box was not placed");
	}

	/**
	 * The test server only keeps the test's own chunk running. Tests land in random places, so items a
	 * few blocks away could be frozen in the next chunk. This keeps the neighbouring chunks running too.
	 */
	private static void loadArea(GameTestHelper helper, BlockPos pos) {
		int chunkX = pos.getX() >> 4;
		int chunkZ = pos.getZ() >> 4;

		for (int dx = -1; dx <= 1; dx++) {
			for (int dz = -1; dz <= 1; dz++) {
				helper.getLevel().setChunkForced(chunkX + dx, chunkZ + dz, true);
			}
		}
	}

	private static Player player(GameTestHelper helper, GameType mode) {
		Player player = helper.makeMockPlayer(mode);
		Vec3 at = Vec3.atCenterOf(helper.absolutePos(BOX.offset(0, 0, 3)));
		player.setPos(at.x, at.y, at.z);
		return player;
	}

	private static LivingEntity allay(GameTestHelper helper) {
		return helper.spawn(EntityType.ALLAY, BOX);
	}

	private static ItemEntity drop(GameTestHelper helper, ItemStack stack, int dx, int dy, int dz) {
		Vec3 at = Vec3.atCenterOf(helper.absolutePos(BOX.offset(dx, dy, dz)));
		ItemEntity item = new ItemEntity(helper.getLevel(), at.x, at.y, at.z, stack, 0.0, 0.0, 0.0);
		item.setNoGravity(true);
		helper.getLevel().addFreshEntity(item);
		return item;
	}

	private static AABB area(GameTestHelper helper) {
		return new AABB(helper.absolutePos(BOX)).inflate(14.0);
	}

	private static int loose(GameTestHelper helper, Item item) {
		return helper.getLevel().getEntitiesOfClass(ItemEntity.class, area(helper), e -> e.getItem().is(item))
				.stream().mapToInt(e -> e.getItem().getCount()).sum();
	}

	private static int count(Player player, Item item) {
		return count(player.getInventory(), item);
	}

	private static int count(Container container, Item item) {
		int total = 0;

		for (int i = 0; i < container.getContainerSize(); i++) {
			if (container.getItem(i).is(item)) {
				total += container.getItem(i).getCount();
			}
		}

		return total;
	}

	private static void check(GameTestHelper helper, boolean ok, String message) {
		helper.assertTrue(ok, message);
	}

	/** Clears up so the next test starts clean, then passes the test. */
	private static void finish(GameTestHelper helper) {
		helper.setBlock(BOX, Blocks.AIR);
		helper.getLevel().getEntitiesOfClass(ItemEntity.class, area(helper)).forEach(Entity::discard);
		helper.succeed();
	}
}
