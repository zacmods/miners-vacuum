package com.zacmods.minersvacuum;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * The Miner's Vacuum: a 27-slot chest that pulls in loose items around it, and keeps its contents
 * when broken, like a shulker box.
 *
 * <p>The block entity itself is the 27-slot storage {@link Container}, so hoppers, comparators and
 * other mods see only the storage. The 9 filter slots live in a separate {@link ItemListContainer}
 * and only hold one-item display copies.
 *
 * <p>When the box is broken, the vanilla container base class copies the storage (and a custom
 * name from an anvil) onto the dropped item as the {@code minecraft:container} component, exactly
 * like a shulker box. The filter row travels along as the {@code minersvacuum:filter} component.
 */
public class MinersVacuumBlockEntity extends RandomizableContainerBlockEntity {
	public static final int STORAGE_SIZE = 27;
	public static final int FILTER_SIZE = 9;

	/** How far (in blocks, in every direction) the box reaches for items. */
	public static final double RADIUS = 16.0;
	/** Items closer than this to the centre of the box are put inside. */
	private static final double COLLECT_DISTANCE = 1.3;
	/** Speed items are pulled at, in blocks per tick. */
	private static final double PULL_SPEED = 0.35;
	/** The box scans every this many ticks. */
	private static final int SCAN_INTERVAL = 2;

	private NonNullList<ItemStack> items = NonNullList.withSize(STORAGE_SIZE, ItemStack.EMPTY);
	private final ItemListContainer filter = new ItemListContainer(FILTER_SIZE, this::setChanged);

	private int tickCounter = 0;
	private int soundCooldown = 0;

	public MinersVacuumBlockEntity(BlockPos pos, BlockState state) {
		super(ModContent.MINERS_VACUUM_BLOCK_ENTITY.get(), pos, state);
	}

	public Container getFilter() {
		return filter;
	}

	/** True when both storage and filter are empty (a brand-new box). */
	public boolean isCompletelyEmpty() {
		return isEmpty() && filter.isEmpty();
	}

	/** Items that can't go inside container items (shulker boxes, other Miner's Vacuums) are refused. */
	public static boolean canStore(ItemStack stack) {
		return stack.getItem().canFitInsideContainerItems();
	}

	// ---------------------------------------------------------------- vacuum

	public static void serverTick(Level level, BlockPos pos, BlockState state, MinersVacuumBlockEntity box) {
		if (box.soundCooldown > 0) {
			box.soundCooldown--;
		}

		if (++box.tickCounter % SCAN_INTERVAL != 0) {
			return;
		}

		// A redstone signal pauses the box, just like a hopper.
		if (level.hasNeighborSignal(pos)) {
			return;
		}

		Vec3 center = Vec3.atCenterOf(pos);
		AABB area = new AABB(pos).inflate(RADIUS);
		// Items with a pickup delay (just thrown by a player, or display items that can never be
		// picked up) are left alone until they become collectable.
		List<ItemEntity> nearby = level.getEntitiesOfClass(ItemEntity.class, area,
				e -> e.isAlive() && !e.hasPickUpDelay());

		boolean collectedSomething = false;

		for (ItemEntity itemEntity : nearby) {
			ItemStack stack = itemEntity.getItem();

			if (stack.isEmpty() || !canStore(stack) || !box.matchesFilter(stack) || !box.hasRoomFor(stack)) {
				continue;
			}

			Vec3 toBox = center.subtract(itemEntity.position());

			if (toBox.length() <= COLLECT_DISTANCE) {
				ItemStack remainder = box.insert(stack.copy());

				if (remainder.getCount() != stack.getCount()) {
					collectedSomething = true;
				}

				if (remainder.isEmpty()) {
					itemEntity.discard();
				} else {
					itemEntity.setItem(remainder);
				}
			} else if (hasClearPath(level, pos, center, itemEntity)) {
				// Pull the item toward the box. A small upward nudge keeps it from dragging along
				// the ground. push() also tells clients about the new velocity right away.
				Vec3 wanted = toBox.normalize().scale(PULL_SPEED).add(0.0, 0.05, 0.0);
				Vec3 current = itemEntity.getDeltaMovement();
				itemEntity.push(wanted.x - current.x, wanted.y - current.y, wanted.z - current.z);
			}
		}

		if (collectedSomething && box.soundCooldown == 0) {
			level.playSound(null, pos, SoundEvents.ALLAY_ITEM_TAKEN, SoundSource.BLOCKS, 0.35F,
					0.9F + level.getRandom().nextFloat() * 0.3F);
			box.soundCooldown = 10;
		}
	}

	/**
	 * True if nothing solid stands between the item and the box, so items behind walls or in
	 * caves below aren't dragged into the stone and left stuck there. Water and other fluids
	 * don't block the path.
	 */
	private static boolean hasClearPath(Level level, BlockPos boxPos, Vec3 boxCenter, ItemEntity item) {
		// Start slightly above the item's feet so items resting on the ground don't hit the floor.
		Vec3 from = item.position().add(0.0, 0.25, 0.0);
		BlockHitResult hit = level.clip(new ClipContext(from, boxCenter,
				ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, item));
		return hit.getType() == HitResult.Type.MISS || hit.getBlockPos().equals(boxPos);
	}

	/** True if the filter is empty, or the item matches one of the filter slots (by item type). */
	public boolean matchesFilter(ItemStack stack) {
		boolean filterEmpty = true;

		for (int i = 0; i < FILTER_SIZE; i++) {
			ItemStack wanted = filter.getItem(i);

			if (wanted.isEmpty()) {
				continue;
			}

			filterEmpty = false;

			if (ItemStack.isSameItem(wanted, stack)) {
				return true;
			}
		}

		return filterEmpty;
	}

	private boolean hasRoomFor(ItemStack stack) {
		for (ItemStack existing : items) {
			if (existing.isEmpty()) {
				return true;
			}

			if (ItemStack.isSameItemSameComponents(existing, stack)
					&& existing.getCount() < Math.min(existing.getMaxStackSize(), getMaxStackSize())) {
				return true;
			}
		}

		return false;
	}

	/** Puts as much of the stack as fits into storage and returns what didn't fit. */
	private ItemStack insert(ItemStack stack) {
		// First top up stacks of the same item, then use empty slots.
		for (int i = 0; i < STORAGE_SIZE && !stack.isEmpty(); i++) {
			ItemStack existing = items.get(i);

			if (!existing.isEmpty() && ItemStack.isSameItemSameComponents(existing, stack)) {
				int limit = Math.min(existing.getMaxStackSize(), getMaxStackSize());
				int moved = Math.min(stack.getCount(), limit - existing.getCount());

				if (moved > 0) {
					existing.grow(moved);
					stack.shrink(moved);
				}
			}
		}

		for (int i = 0; i < STORAGE_SIZE && !stack.isEmpty(); i++) {
			if (items.get(i).isEmpty()) {
				int limit = Math.min(stack.getMaxStackSize(), getMaxStackSize());
				items.set(i, stack.split(limit));
			}
		}

		setChanged();
		return stack;
	}

	// ---------------------------------------------------------------- shulker-style behaviour

	// Breaking the box doesn't spill its contents: before 1.21.5 the game only spills a container
	// when its block does so in onRemove, and MinersVacuumBlock doesn't. The contents go into the
	// dropped item instead (see the loot table), the same as a shulker box.

	/** Reads storage (via super) and the filter row from a placed item. */
	@Override
	protected void applyImplicitComponents(BlockEntity.DataComponentInput components) {
		super.applyImplicitComponents(components);
		filter.getItems().clear();
		components.getOrDefault(ModContent.FILTER_COMPONENT.get(), ItemContainerContents.EMPTY).copyInto(filter.getItems());
	}

	/** Writes storage (via super) and the filter row onto the dropped item. */
	@Override
	protected void collectImplicitComponents(DataComponentMap.Builder components) {
		super.collectImplicitComponents(components);

		if (!filter.isEmpty()) {
			components.set(ModContent.FILTER_COMPONENT.get(), ItemContainerContents.fromItems(filter.getItems()));
		}
	}

	/** Keeps the raw save data from being copied onto the item a second time. */
	@Override
	public void removeComponentsFromTag(CompoundTag tag) {
		super.removeComponentsFromTag(tag);
		tag.remove("Filter");
	}

	// ---------------------------------------------------------------- saving

	@Override
	protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.saveAdditional(tag, registries);
		ContainerHelper.saveAllItems(tag, items, registries);
		tag.put("Filter", ContainerHelper.saveAllItems(new CompoundTag(), filter.getItems(), registries));
	}

	@Override
	protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.loadAdditional(tag, registries);
		items = NonNullList.withSize(STORAGE_SIZE, ItemStack.EMPTY);
		filter.getItems().clear();
		ContainerHelper.loadAllItems(tag, items, registries);
		ContainerHelper.loadAllItems(tag.getCompound("Filter"), filter.getItems(), registries);
	}

	// ---------------------------------------------------------------- container plumbing

	@Override
	protected NonNullList<ItemStack> getItems() {
		return items;
	}

	@Override
	protected void setItems(NonNullList<ItemStack> list) {
		this.items = list;
	}

	@Override
	public int getContainerSize() {
		return STORAGE_SIZE;
	}

	/** Stops hoppers from inserting shulker boxes or other Miner's Vacuums. */
	@Override
	public boolean canPlaceItem(int slot, ItemStack stack) {
		return canStore(stack);
	}

	@Override
	protected Component getDefaultName() {
		return Component.translatable("block.minersvacuum.miners_vacuum");
	}

	@Override
	protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
		return new MinersVacuumMenu(containerId, inventory, this, filter);
	}
}
